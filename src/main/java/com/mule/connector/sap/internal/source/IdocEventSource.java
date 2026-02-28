package com.mule.connector.sap.internal.source;

import com.mule.connector.sap.internal.config.SapConfiguration;
import com.mule.connector.sap.internal.connection.SapConnection;
import com.mule.connector.sap.internal.handler.IdocHandlerFactory;
import com.mule.connector.sap.internal.handler.TidHandler;
import com.mule.connector.sap.internal.provider.SapServerDataProvider;
import com.sap.conn.idoc.jco.JCoIDoc;
import com.sap.conn.idoc.jco.JCoIDocServer;
import com.sap.conn.jco.JCoException;
import com.sap.conn.jco.ext.ServerDataProvider;
import org.mule.runtime.api.connection.ConnectionException;
import org.mule.runtime.api.connection.ConnectionProvider;
import org.mule.runtime.api.exception.MuleException;
import org.mule.runtime.extension.api.annotation.Alias;
import org.mule.runtime.extension.api.annotation.param.Connection;
import org.mule.runtime.extension.api.annotation.param.Config;
import org.mule.runtime.extension.api.annotation.param.MediaType;
import org.mule.runtime.extension.api.annotation.param.Optional;
import org.mule.runtime.extension.api.annotation.param.Parameter;
import org.mule.runtime.extension.api.annotation.param.display.DisplayName;
import org.mule.runtime.extension.api.annotation.param.display.Placement;
import org.mule.runtime.extension.api.annotation.param.display.Summary;
import org.mule.runtime.extension.api.runtime.source.Source;
import org.mule.runtime.extension.api.runtime.source.SourceCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.Properties;

/**
 * Event-driven source that listens for incoming IDocs from SAP.
 * <p>
 * Registers a JCo IDoc server with the SAP Gateway using the configured Program ID.
 * When SAP sends IDocs to this Program ID (via tRFC), the source converts each IDoc
 * to XML and dispatches it into the Mule flow.
 * <p>
 * Configuration in SAP:
 * <ul>
 *   <li>SM59: create an RFC destination of type TCP/IP with the matching Program ID</li>
 *   <li>WE21: create a tRFC port pointing to the RFC destination</li>
 *   <li>WE20: configure the partner profile to use the port</li>
 * </ul>
 */
@Alias("idoc-listener")
@MediaType(value = "application/xml", strict = false)
public class IdocEventSource extends Source<InputStream, IdocAttributes> {

    private static final Logger LOGGER = LoggerFactory.getLogger(IdocEventSource.class);

    @Config
    private SapConfiguration configuration;

    @Connection
    private ConnectionProvider<SapConnection> connectionProvider;

    @Parameter
    @DisplayName("Gateway Host")
    @Summary("SAP Gateway host for IDoc server registration (jco.server.gwhost)")
    @Placement(order = 1, tab = "Server")
    private String gatewayHost;

    @Parameter
    @DisplayName("Gateway Service")
    @Summary("SAP Gateway service, e.g. sapgw00 or 3300 (jco.server.gwserv)")
    @Placement(order = 2, tab = "Server")
    private String gatewayService;

    @Parameter
    @DisplayName("Program ID")
    @Summary("Program ID registered in SAP SM59 for this listener (jco.server.progid)")
    @Placement(order = 3, tab = "Server")
    private String programId;

    @Parameter
    @Optional(defaultValue = "2")
    @DisplayName("Connection Count")
    @Summary("Number of connections registered at the SAP Gateway (jco.server.connection_count)")
    @Placement(order = 4, tab = "Server")
    private String connectionCount;

    @Parameter
    @Optional
    @DisplayName("IDoc Type Filter")
    @Summary("Only process IDocs of this type (e.g. ORDERS05, MATMAS05). Leave empty for all types.")
    @Placement(order = 5, tab = "Server")
    private String idocTypeFilter;

    private JCoIDocServer idocServer;
    private SapConnection connection;

    @Override
    public void onStart(SourceCallback<InputStream, IdocAttributes> sourceCallback) throws MuleException {
        LOGGER.info("Starting SAP IDoc listener — Program ID: {}, Gateway: {}:{}",
                programId, gatewayHost, gatewayService);

        try {
            connection = connectionProvider.connect();
        } catch (ConnectionException e) {
            throw new RuntimeException("Cannot start IDoc listener: SAP connection failed", e);
        }

        try {
            SapServerDataProvider.registerIfNeeded();
            SapServerDataProvider.getInstance().addServer(programId, buildServerProperties());

            idocServer = JCoIDoc.getServer(programId);
            idocServer.setRepository(connection.getDestination().getRepository());
            idocServer.setIDocHandlerFactory(new IdocHandlerFactory(sourceCallback, idocTypeFilter));
            idocServer.setTIDHandler(new TidHandler());

            idocServer.addServerErrorListener((server, connectionId, error) ->
                    LOGGER.error("JCo server error [connection={}]: {}", connectionId, error.getMessage(), error));
            idocServer.addServerExceptionListener((server, connectionId, exception) ->
                    LOGGER.error("JCo server exception [connection={}]: {}", connectionId, exception.getMessage(), exception));

            idocServer.start();

            LOGGER.info("SAP IDoc listener started successfully — Program ID: {}", programId);
        } catch (JCoException e) {
            cleanup();
            throw new RuntimeException(
                    String.format("Failed to start IDoc server (progid=%s, gw=%s:%s): %s",
                            programId, gatewayHost, gatewayService, e.getMessage()), e);
        }
    }

    @Override
    public void onStop() {
        LOGGER.info("Stopping SAP IDoc listener — Program ID: {}", programId);
        cleanup();
    }

    private void cleanup() {
        if (idocServer != null) {
            try {
                idocServer.stop();
                LOGGER.info("JCo IDoc server stopped — Program ID: {}", programId);
            } catch (Exception e) {
                LOGGER.warn("Error stopping JCo IDoc server: {}", e.getMessage(), e);
            }
            idocServer = null;
        }

        SapServerDataProvider.getInstance().removeServer(programId);

        if (connection != null) {
            connectionProvider.disconnect(connection);
            connection = null;
        }
    }

    private Properties buildServerProperties() {
        Properties props = new Properties();
        props.setProperty(ServerDataProvider.JCO_GWHOST, gatewayHost);
        props.setProperty(ServerDataProvider.JCO_GWSERV, gatewayService);
        props.setProperty(ServerDataProvider.JCO_PROGID, programId);
        props.setProperty(ServerDataProvider.JCO_CONNECTION_COUNT, connectionCount);
        props.setProperty(ServerDataProvider.JCO_REP_DEST, connection.getDestinationName());
        return props;
    }
}
