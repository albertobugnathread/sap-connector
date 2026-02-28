package com.sap.conn.jco.server;

public interface JCoServerExceptionListener {
    void serverExceptionOccurred(JCoServer server, String connectionId, Exception exception);
}
