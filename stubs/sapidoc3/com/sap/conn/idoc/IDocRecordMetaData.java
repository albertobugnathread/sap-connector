package com.sap.conn.idoc;

public interface IDocRecordMetaData {
    String getName();
    int getNumFields();
    String getFieldName(int index);
    int getFieldLength(int index);
}
