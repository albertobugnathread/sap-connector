package com.sap.conn.jco.server;

public interface JCoServerTIDHandler {
    boolean checkTID(JCoServerContext serverContext, String tid);
    void commit(JCoServerContext serverContext, String tid);
    void rollback(JCoServerContext serverContext, String tid);
    void confirmTID(JCoServerContext serverContext, String tid);
}
