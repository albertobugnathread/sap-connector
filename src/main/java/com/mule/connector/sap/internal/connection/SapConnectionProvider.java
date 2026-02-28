package com.mule.connector.sap.internal.connection;

import com.mule.connector.sap.internal.connection.param.SapAdvancedParameters;
import com.mule.connector.sap.internal.connection.param.SapClientParameters;
import com.mule.connector.sap.internal.connection.param.SapPoolParameters;
import com.mule.connector.sap.internal.connection.param.SapSncParameters;
import com.mule.connector.sap.internal.provider.SapDestinationDataProvider;
import com.sap.conn.jco.JCoDestination;
import com.sap.conn.jco.JCoDestinationManager;
import com.sap.conn.jco.JCoException;
import com.sap.conn.jco.ext.DestinationDataProvider;
import org.mule.runtime.api.connection.CachedConnectionProvider;
import org.mule.runtime.api.connection.ConnectionException;
import org.mule.runtime.api.connection.ConnectionValidationResult;
import org.mule.runtime.extension.api.annotation.Alias;
import org.mule.runtime.extension.api.annotation.param.ParameterGroup;
import org.mule.runtime.extension.api.annotation.param.display.DisplayName;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Properties;
import java.util.concurrent.atomic.AtomicInteger;

@DisplayName("SAP Connection")
@Alias("connection")
public class SapConnectionProvider implements CachedConnectionProvider<SapConnection> {

    private static final Logger LOGGER = LoggerFactory.getLogger(SapConnectionProvider.class);
    private static final AtomicInteger DESTINATION_COUNTER = new AtomicInteger(0);

    @ParameterGroup(name = "Client Connection")
    private SapClientParameters clientParams;

    @ParameterGroup(name = "Connection Pool")
    private SapPoolParameters poolParams;

    @ParameterGroup(name = "Secure Network Communications")
    private SapSncParameters sncParams;

    @ParameterGroup(name = "Advanced Settings")
    private SapAdvancedParameters advancedParams;

    @Override
    public SapConnection connect() throws ConnectionException {
        String destinationName = "SAP_DEST_" + DESTINATION_COUNTER.incrementAndGet();
        Properties props = buildDestinationProperties();

        SapDestinationDataProvider.registerIfNeeded();
        SapDestinationDataProvider.getInstance().addDestination(destinationName, props);

        try {
            JCoDestination destination = JCoDestinationManager.getDestination(destinationName);
            destination.ping();
            LOGGER.info("Successfully connected to SAP. Destination: {}, Host: {}, Client: {}",
                    destinationName, clientParams.getHost(), clientParams.getClient());
            return new SapConnection(destinationName, destination);
        } catch (JCoException e) {
            SapDestinationDataProvider.getInstance().removeDestination(destinationName);
            String message = String.format("Failed to connect to SAP at %s (client %s, system %s): %s",
                    clientParams.getHost(), clientParams.getClient(), clientParams.getSystemNumber(), e.getMessage());
            LOGGER.error(message, e);
            throw new ConnectionException(message, e);
        }
    }

    @Override
    public void disconnect(SapConnection connection) {
        LOGGER.info("Disconnecting SAP destination: {}", connection.getDestinationName());
        SapDestinationDataProvider.getInstance().removeDestination(connection.getDestinationName());
    }

    @Override
    public ConnectionValidationResult validate(SapConnection connection) {
        try {
            connection.ping();
            return ConnectionValidationResult.success();
        } catch (JCoException e) {
            return ConnectionValidationResult.failure(
                    "SAP connection validation failed: " + e.getMessage(), e);
        }
    }

    private Properties buildDestinationProperties() {
        Properties props = new Properties();

        props.setProperty(DestinationDataProvider.JCO_ASHOST, clientParams.getHost());
        props.setProperty(DestinationDataProvider.JCO_SYSNR, clientParams.getSystemNumber());
        props.setProperty(DestinationDataProvider.JCO_CLIENT, clientParams.getClient());
        props.setProperty(DestinationDataProvider.JCO_USER, clientParams.getUser());
        props.setProperty(DestinationDataProvider.JCO_PASSWD, clientParams.getPassword());
        props.setProperty(DestinationDataProvider.JCO_LANG, clientParams.getLanguage());

        setIfNotNull(props, DestinationDataProvider.JCO_MSHOST, clientParams.getMessageServerHost());
        setIfNotNull(props, DestinationDataProvider.JCO_MSSERV, clientParams.getMessageServerService());
        setIfNotNull(props, DestinationDataProvider.JCO_R3NAME, clientParams.getSystemId());
        setIfNotNull(props, DestinationDataProvider.JCO_GROUP, clientParams.getLogonGroup());

        props.setProperty(DestinationDataProvider.JCO_PEAK_LIMIT, poolParams.getPeakLimit());
        props.setProperty(DestinationDataProvider.JCO_POOL_CAPACITY, poolParams.getPoolCapacity());
        props.setProperty(DestinationDataProvider.JCO_EXPIRATION_TIME, poolParams.getExpirationTime());
        props.setProperty(DestinationDataProvider.JCO_EXPIRATION_PERIOD, poolParams.getExpirationPeriod());
        props.setProperty(DestinationDataProvider.JCO_MAX_GET_TIME, poolParams.getMaxGetTime());

        setIfNotNull(props, DestinationDataProvider.JCO_SNC_MODE, sncParams.getSncMode());
        setIfNotNull(props, DestinationDataProvider.JCO_SNC_PARTNERNAME, sncParams.getSncPartnerName());
        setIfNotNull(props, DestinationDataProvider.JCO_SNC_QOP, sncParams.getSncQop());
        setIfNotNull(props, DestinationDataProvider.JCO_SNC_MYNAME, sncParams.getSncMyName());
        setIfNotNull(props, DestinationDataProvider.JCO_SNC_LIBRARY, sncParams.getSncLibrary());

        setIfNotNull(props, DestinationDataProvider.JCO_TRACE, advancedParams.getTraceLevel());
        setIfNotNull(props, DestinationDataProvider.JCO_CODEPAGE, advancedParams.getCodepage());
        setIfNotNull(props, DestinationDataProvider.JCO_SAPROUTER, advancedParams.getSapRouter());

        return props;
    }

    private static void setIfNotNull(Properties props, String key, String value) {
        if (value != null && !value.isBlank()) {
            props.setProperty(key, value);
        }
    }
}
