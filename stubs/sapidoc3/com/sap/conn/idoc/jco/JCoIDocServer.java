package com.sap.conn.idoc.jco;

import com.sap.conn.jco.server.JCoServer;

public abstract class JCoIDocServer extends JCoServer {
    public abstract void setIDocHandlerFactory(JCoIDocHandlerFactory factory);
}
