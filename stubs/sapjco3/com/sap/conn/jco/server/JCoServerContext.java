package com.sap.conn.jco.server;

public interface JCoServerContext {
    String getTID();
    String getConnectionID();
    JCoServer getServer();
}
