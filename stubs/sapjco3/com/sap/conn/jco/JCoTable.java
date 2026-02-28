package com.sap.conn.jco;

public interface JCoTable extends JCoRecord {
    int getNumRows();
    void setRow(int index);
    void appendRow();
    void appendRows(int numRows);
    boolean isEmpty();
    void firstRow();
    boolean nextRow();
    void deleteRow();
}
