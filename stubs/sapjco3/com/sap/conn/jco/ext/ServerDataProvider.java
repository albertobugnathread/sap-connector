package com.sap.conn.jco.ext;

import java.util.Properties;

public interface ServerDataProvider {
    String JCO_GWHOST = "jco.server.gwhost";
    String JCO_GWSERV = "jco.server.gwserv";
    String JCO_PROGID = "jco.server.progid";
    String JCO_CONNECTION_COUNT = "jco.server.connection_count";
    String JCO_REP_DEST = "jco.server.repository_destination";

    Properties getServerProperties(String serverName);
    void setServerDataEventListener(ServerDataEventListener listener);
    boolean supportsEvents();
}
