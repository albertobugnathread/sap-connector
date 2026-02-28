package com.sap.conn.idoc;

import java.util.Iterator;

public interface IDocDocumentList extends Iterable<IDocDocument> {
    int getNumDocuments();
    IDocDocument get(int index);
    Iterator<IDocDocument> iterator();
    void addDocument(IDocDocument document);
}
