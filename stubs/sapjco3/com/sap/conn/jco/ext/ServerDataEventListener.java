package com.sap.conn.jco.ext;

public interface ServerDataEventListener {
    void updated(String serverName);
    void deleted(String serverName);
}
