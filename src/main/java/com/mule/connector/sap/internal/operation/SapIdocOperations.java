package com.mule.connector.sap.internal.operation;

import com.mule.connector.sap.api.IdocContent;
import com.mule.connector.sap.api.IdocSegment;
import com.mule.connector.sap.internal.connection.SapConnection;
import com.mule.connector.sap.internal.error.SapErrorTypeProvider;
import com.sap.conn.idoc.IDocDocument;
import com.sap.conn.idoc.IDocDocumentList;
import com.sap.conn.idoc.IDocFactory;
import com.sap.conn.idoc.IDocRepository;
import com.sap.conn.idoc.IDocSegment;
import com.sap.conn.idoc.jco.JCoIDoc;
import com.sap.conn.jco.JCoDestination;
import com.sap.conn.jco.JCoException;
import com.sap.conn.jco.JCoFunction;
import org.mule.runtime.extension.api.annotation.error.Throws;
import org.mule.runtime.extension.api.annotation.param.Connection;
import org.mule.runtime.extension.api.annotation.param.Content;
import org.mule.runtime.extension.api.annotation.param.MediaType;
import org.mule.runtime.extension.api.annotation.param.Optional;
import org.mule.runtime.extension.api.annotation.param.display.DisplayName;
import org.mule.runtime.extension.api.annotation.param.display.Summary;
import org.mule.runtime.extension.api.exception.ModuleException;
import com.mule.connector.sap.internal.error.SapErrorType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.StringJoiner;

public class SapIdocOperations {

    private static final Logger LOGGER = LoggerFactory.getLogger(SapIdocOperations.class);

    /**
     * Sends an IDoc to the SAP system. The IDoc content is provided as XML in the payload.
     * SAP receives the IDoc via tRFC and processes it according to its partner profile configuration.
     */
    @DisplayName("Send IDoc")
    @MediaType(value = "application/xml", strict = false)
    @Throws(SapErrorTypeProvider.class)
    public void sendIdoc(
            @Connection SapConnection connection,
            @Content InputStream idocXml,
            @DisplayName("IDoc Type") @Summary("IDoc type, e.g. ORDERS05") String idocType,
            @DisplayName("Message Type") @Summary("Message type, e.g. ORDERS") String messageType,
            @DisplayName("Receiver Partner Number") @Summary("Receiver partner number (RCVPRN)") String receiverPartnerNumber,
            @DisplayName("Receiver Partner Type") @Summary("Receiver partner type (RCVPRT), e.g. LS, KU, LI") String receiverPartnerType,
            @DisplayName("Sender Partner Number") @Summary("Sender partner number (SNDPRN)") String senderPartnerNumber,
            @DisplayName("Sender Partner Type") @Summary("Sender partner type (SNDPRT), e.g. LS, KU, LI") String senderPartnerType) {

        try {
            JCoDestination destination = connection.getDestination();
            IDocRepository idocRepository = JCoIDoc.getIDocRepository(destination);
            IDocFactory idocFactory = JCoIDoc.getIDocFactory();

            IDocDocument idoc = idocFactory.createIDocDocument(idocRepository, idocType);
            idoc.setMessageType(messageType);
            idoc.setReceiverPartnerNumber(receiverPartnerNumber);
            idoc.setReceiverPartnerType(receiverPartnerType);
            idoc.setSenderPartnerNumber(senderPartnerNumber);
            idoc.setSenderPartnerType(senderPartnerType);

            IDocDocumentList idocList = idocFactory.createIDocDocumentList(idocRepository, idocType, 1);
            idocList.addDocument(idoc);

            JCoFunction function = connection.getFunction("IDOC_INBOUND_ASYNCHRONOUS");
            function.execute(destination);

            LOGGER.info("IDoc sent successfully: type={}, msgType={}, receiver={}",
                    idocType, messageType, receiverPartnerNumber);

        } catch (JCoException e) {
            LOGGER.error("Failed to send IDoc: {}", e.getMessage(), e);
            throw new ModuleException(SapErrorType.IDOC_SEND_FAILED,
                    new RuntimeException("Failed to send IDoc to SAP: " + e.getMessage(), e));
        } catch (Exception e) {
            LOGGER.error("Unexpected error sending IDoc: {}", e.getMessage(), e);
            throw new ModuleException(SapErrorType.IDOC_PROCESSING,
                    new RuntimeException("Unexpected error sending IDoc: " + e.getMessage(), e));
        }
    }

    /**
     * Retrieves the metadata structure of an IDoc type from the SAP system.
     * Returns the IDoc type definition as XML including all segments and fields.
     */
    @DisplayName("Get IDoc Metadata")
    @MediaType(value = "application/xml", strict = false)
    @Throws(SapErrorTypeProvider.class)
    public String getIdocMetadata(
            @Connection SapConnection connection,
            @DisplayName("IDoc Type") @Summary("IDoc type to retrieve metadata for, e.g. ORDERS05") String idocType,
            @DisplayName("IDoc Type Extension") @Optional @Summary("IDoc type extension (optional)") String idocTypeExtension) {

        try {
            JCoDestination destination = connection.getDestination();
            IDocRepository idocRepository = JCoIDoc.getIDocRepository(destination);
            IDocFactory idocFactory = JCoIDoc.getIDocFactory();

            IDocDocument idoc = (idocTypeExtension != null && !idocTypeExtension.isBlank())
                    ? idocFactory.createIDocDocument(idocRepository, idocType, idocTypeExtension, null)
                    : idocFactory.createIDocDocument(idocRepository, idocType);

            StringBuilder xml = new StringBuilder();
            xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            xml.append("<idocMetadata idocType=\"").append(escapeXml(idocType)).append("\"");
            if (idocTypeExtension != null && !idocTypeExtension.isBlank()) {
                xml.append(" idocTypeExtension=\"").append(escapeXml(idocTypeExtension)).append("\"");
            }
            xml.append(">\n");

            IDocSegment rootSegment = idoc.getRootSegment();
            if (rootSegment != null) {
                buildSegmentXml(rootSegment, xml, 1);
            }

            xml.append("</idocMetadata>");

            LOGGER.info("Retrieved metadata for IDoc type: {}", idocType);
            return xml.toString();

        } catch (JCoException e) {
            LOGGER.error("Failed to retrieve IDoc metadata for type {}: {}", idocType, e.getMessage(), e);
            throw new ModuleException(SapErrorType.METADATA_ERROR,
                    new RuntimeException("Failed to retrieve IDoc metadata: " + e.getMessage(), e));
        }
    }

    /**
     * Tests the SAP connection by executing a ping.
     * Returns a simple status message confirming the connection is alive.
     */
    @DisplayName("Test Connection")
    @MediaType(value = "text/plain", strict = false)
    @Throws(SapErrorTypeProvider.class)
    public String testConnection(@Connection SapConnection connection) {
        try {
            connection.ping();
            String destName = connection.getDestinationName();
            LOGGER.info("SAP connection test successful for destination: {}", destName);
            return "Connection OK — destination: " + destName;
        } catch (JCoException e) {
            throw new ModuleException(SapErrorType.CONNECTIVITY,
                    new RuntimeException("SAP connection test failed: " + e.getMessage(), e));
        }
    }

    private void buildSegmentXml(IDocSegment segment, StringBuilder xml, int depth) {
        String indent = "  ".repeat(depth);
        xml.append(indent).append("<segment type=\"").append(escapeXml(segment.getSegmentType())).append("\">\n");

        if (segment.getRecordMetaData() != null) {
            int numFields = segment.getRecordMetaData().getNumFields();
            for (int i = 0; i < numFields; i++) {
                String fieldName = segment.getRecordMetaData().getFieldName(i);
                int fieldLength = segment.getRecordMetaData().getFieldLength(i);
                xml.append(indent).append("  <field name=\"").append(escapeXml(fieldName))
                        .append("\" length=\"").append(fieldLength).append("\"/>\n");
            }
        }

        if (segment.hasChildren()) {
            Iterator<IDocSegment> childIterator = segment.getChildren();
            while (childIterator.hasNext()) {
                buildSegmentXml(childIterator.next(), xml, depth + 1);
            }
        }

        xml.append(indent).append("</segment>\n");
    }

    private static String escapeXml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }
}
