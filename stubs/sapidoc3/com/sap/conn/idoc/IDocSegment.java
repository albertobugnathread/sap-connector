package com.sap.conn.idoc;

import java.util.Iterator;

public interface IDocSegment {
    String getSegmentType();
    IDocSegmentMetaData getSegmentMetaData();
    IDocRecordMetaData getRecordMetaData();
    int getNumFields();
    String getString(String fieldName);
    void setValue(String fieldName, String value);
    Iterator<IDocSegment> getChildren();
    Iterator<IDocSegment> getChildren(String segmentType);
    IDocSegment addChild(String segmentType);
    boolean hasChildren();
    String getDefinition();
}
