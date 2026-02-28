package com.sap.conn.jco;

public interface JCoRecord {
    void setValue(String name, String value);
    void setValue(String name, int value);
    void setValue(String name, Object value);
    String getString(String name);
    int getInt(String name);
    Object getValue(String name);
    int getFieldCount();
    String getName();
}
