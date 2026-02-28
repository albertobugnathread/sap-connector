package com.sap.conn.idoc.jco;

import com.sap.conn.jco.server.JCoServerContext;

public interface JCoIDocHandlerFactory {
    JCoIDocHandler getIDocHandler(JCoServerContext serverContext);
}
