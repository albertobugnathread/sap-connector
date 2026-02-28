package com.mule.connector.sap.internal.handler;

import com.sap.conn.jco.server.JCoServerContext;
import com.sap.conn.jco.server.JCoServerTIDHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages SAP tRFC Transaction IDs to guarantee exactly-once delivery of IDocs.
 * SAP uses tRFC (transactional RFC) to send IDocs; this handler tracks TID state
 * so that duplicate deliveries are suppressed.
 */
public class TidHandler implements JCoServerTIDHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(TidHandler.class);

    private final ConcurrentHashMap<String, TidState> tidStore = new ConcurrentHashMap<>();

    @Override
    public boolean checkTID(JCoServerContext serverContext, String tid) {
        TidState existing = tidStore.putIfAbsent(tid, TidState.CREATED);
        if (existing == TidState.COMMITTED) {
            LOGGER.debug("TID {} already committed, rejecting duplicate", tid);
            return false;
        }
        LOGGER.debug("TID {} accepted for processing", tid);
        return true;
    }

    @Override
    public void commit(JCoServerContext serverContext, String tid) {
        tidStore.put(tid, TidState.COMMITTED);
        LOGGER.debug("TID {} committed", tid);
    }

    @Override
    public void rollback(JCoServerContext serverContext, String tid) {
        tidStore.put(tid, TidState.ROLLED_BACK);
        LOGGER.debug("TID {} rolled back", tid);
    }

    @Override
    public void confirmTID(JCoServerContext serverContext, String tid) {
        tidStore.remove(tid);
        LOGGER.debug("TID {} confirmed and removed from store", tid);
    }

    private enum TidState {
        CREATED, COMMITTED, ROLLED_BACK
    }
}
