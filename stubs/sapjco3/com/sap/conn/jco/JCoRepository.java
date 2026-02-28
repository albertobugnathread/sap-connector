package com.sap.conn.jco;

public interface JCoRepository {
    String getName();
    JCoFunction getFunction(String functionName) throws JCoException;
}
