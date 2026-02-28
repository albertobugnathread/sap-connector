package com.sap.conn.jco;

public abstract class JCoDestination {
    public abstract void ping() throws JCoException;
    public abstract JCoRepository getRepository() throws JCoException;
    public abstract String getDestinationName();
    public abstract JCoFunction getFunction(String functionName) throws JCoException;
}
