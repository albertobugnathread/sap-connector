package com.sap.conn.idoc.jco;

import com.sap.conn.idoc.IDocDocumentList;
import com.sap.conn.jco.server.JCoServerContext;

public interface JCoIDocHandler {
    void handleRequest(JCoServerContext serverContext, IDocDocumentList idocList);
}
