package com.sap.conn.idoc;

import com.sap.conn.jco.JCoException;

public abstract class IDocFactory {
    public abstract IDocDocument createIDocDocument(IDocRepository repository, String idocType) throws JCoException;
    public abstract IDocDocument createIDocDocument(IDocRepository repository, String idocType, String idocTypeExtension, String systemRelease) throws JCoException;
    public abstract IDocDocumentList createIDocDocumentList(IDocRepository repository, String idocType, int numDocuments) throws JCoException;
}
