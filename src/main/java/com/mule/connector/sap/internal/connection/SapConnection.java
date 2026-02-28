package com.mule.connector.sap.internal.connection;

import com.sap.conn.jco.JCoDestination;
import com.sap.conn.jco.JCoException;
import com.sap.conn.jco.JCoFunction;
import com.sap.conn.jco.JCoRepository;

public final class SapConnection {

    private final String destinationName;
    private final JCoDestination destination;

    public SapConnection(String destinationName, JCoDestination destination) {
        this.destinationName = destinationName;
        this.destination = destination;
    }

    public String getDestinationName() {
        return destinationName;
    }

    public JCoDestination getDestination() {
        return destination;
    }

    public JCoRepository getRepository() throws JCoException {
        return destination.getRepository();
    }

    public JCoFunction getFunction(String functionName) throws JCoException {
        JCoFunction function = destination.getRepository().getFunction(functionName);
        if (function == null) {
            throw new JCoException(
                    JCoException.JCO_ERROR_RESOURCE,
                    "FUNCTION_NOT_FOUND",
                    "SAP function module not found: " + functionName
            );
        }
        return function;
    }

    public void ping() throws JCoException {
        destination.ping();
    }

    public boolean isValid() {
        try {
            destination.ping();
            return true;
        } catch (JCoException e) {
            return false;
        }
    }
}
