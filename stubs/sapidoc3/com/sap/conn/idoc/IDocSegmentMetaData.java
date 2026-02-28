package com.sap.conn.idoc;

public interface IDocSegmentMetaData {
    String getName();
    int getNumFields();
    String getFieldName(int index);
    int getFieldLength(int index);
    String getDescription();
}
