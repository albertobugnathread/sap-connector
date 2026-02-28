package com.sap.conn.jco.ext;

public interface DestinationDataEventListener {
    void updated(String destinationName);
    void deleted(String destinationName);
}
