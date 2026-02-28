package com.sap.conn.idoc.jco;

import com.sap.conn.idoc.IDocFactory;
import com.sap.conn.idoc.IDocRepository;
import com.sap.conn.jco.JCoDestination;
import com.sap.conn.jco.JCoException;
import com.sap.conn.jco.server.JCoServer;

public class JCoIDoc {
    public static IDocRepository getIDocRepository(JCoDestination destination) throws JCoException {
        throw new JCoException(0, "STUB", "Stub implementation");
    }
    public static IDocFactory getIDocFactory() {
        throw new UnsupportedOperationException("Stub implementation");
    }
    public static JCoIDocServer getServer(String serverName) throws JCoException {
        throw new JCoException(0, "STUB", "Stub implementation");
    }
}
