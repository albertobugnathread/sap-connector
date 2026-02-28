package com.sap.conn.jco.server;

public interface JCoServerErrorListener {
    void serverErrorOccurred(JCoServer server, String connectionId, Error error);
}
