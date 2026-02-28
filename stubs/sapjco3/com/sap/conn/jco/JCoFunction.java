package com.sap.conn.jco;

public interface JCoFunction {
    String getName();
    JCoParameterList getImportParameterList();
    JCoParameterList getExportParameterList();
    JCoParameterList getTableParameterList();
    JCoParameterList getChangingParameterList();
    void execute(JCoDestination destination) throws JCoException;
}
