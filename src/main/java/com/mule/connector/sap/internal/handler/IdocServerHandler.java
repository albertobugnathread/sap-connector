package com.mule.connector.sap.internal.handler;

import com.mule.connector.sap.internal.source.IdocAttributes;
import com.sap.conn.idoc.IDocDocument;
import com.sap.conn.idoc.IDocDocumentList;
import com.sap.conn.idoc.jco.JCoIDocHandler;
import com.sap.conn.jco.server.JCoServerContext;
import org.mule.runtime.extension.api.runtime.operation.Result;
import org.mule.runtime.extension.api.runtime.source.SourceCallback;
import org.mule.runtime.extension.api.runtime.source.SourceCallbackContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Handles incoming IDoc documents from SAP via the JCo server.
 * Converts each IDoc to XML and dispatches it through the Mule SourceCallback
 * so it flows into the associated Mule flow.
 */
public class IdocServerHandler implements JCoIDocHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(IdocServerHandler.class);

    private final SourceCallback<InputStream, IdocAttributes> sourceCallback;
    private final String idocTypeFilter;

    public IdocServerHandler(SourceCallback<InputStream, IdocAttributes> sourceCallback, String idocTypeFilter) {
        this.sourceCallback = sourceCallback;
        this.idocTypeFilter = idocTypeFilter;
    }

    @Override
    public void handleRequest(JCoServerContext serverContext, IDocDocumentList idocList) {
        String tid = serverContext.getTID();
        int docCount = idocList.getNumDocuments();
        LOGGER.info("Received {} IDoc(s) in transaction {}", docCount, tid);

        for (IDocDocument idoc : idocList) {
            try {
                if (shouldProcess(idoc)) {
                    dispatchIdoc(idoc, tid);
                } else {
                    LOGGER.debug("Skipping IDoc {} (type {}) — does not match filter '{}'",
                            idoc.getIDocNumber(), idoc.getIDocType(), idocTypeFilter);
                }
            } catch (Exception e) {
                LOGGER.error("Error processing IDoc {} in TID {}: {}",
                        idoc.getIDocNumber(), tid, e.getMessage(), e);
            }
        }
    }

    private boolean shouldProcess(IDocDocument idoc) {
        if (idocTypeFilter == null || idocTypeFilter.isBlank()) {
            return true;
        }
        return idocTypeFilter.equalsIgnoreCase(idoc.getIDocType());
    }

    private void dispatchIdoc(IDocDocument idoc, String tid) {
        String xml = idoc.toXML();
        InputStream payload = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        IdocAttributes attributes = IdocAttributes.builder()
                .idocNumber(idoc.getIDocNumber())
                .idocType(idoc.getIDocType())
                .idocTypeExtension(idoc.getIDocTypeExtension())
                .messageType(idoc.getMessageType())
                .senderPartnerNumber(idoc.getSenderPartnerNumber())
                .senderPartnerType(idoc.getSenderPartnerType())
                .receiverPartnerNumber(idoc.getReceiverPartnerNumber())
                .receiverPartnerType(idoc.getReceiverPartnerType())
                .creationDate(idoc.getCreationDate())
                .creationTime(idoc.getCreationTime())
                .direction(idoc.getDirection())
                .transactionId(tid)
                .build();

        Result<InputStream, IdocAttributes> result = Result.<InputStream, IdocAttributes>builder()
                .output(payload)
                .attributes(attributes)
                .build();

        SourceCallbackContext context = sourceCallback.createContext();
        context.addVariable("transactionId", tid);
        context.addVariable("idocNumber", idoc.getIDocNumber());

        sourceCallback.handle(result, context);

        LOGGER.info("Dispatched IDoc {} (type={}, msgType={}) to Mule flow",
                idoc.getIDocNumber(), idoc.getIDocType(), idoc.getMessageType());
    }
}
