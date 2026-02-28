package com.sap.conn.idoc;

public interface IDocDocument {
    String getIDocNumber();
    String getIDocType();
    String getIDocTypeExtension();
    String getMessageType();
    String getSenderPartnerNumber();
    String getSenderPartnerType();
    String getReceiverPartnerNumber();
    String getReceiverPartnerType();
    String getCreationDate();
    String getCreationTime();
    String getDirection();
    IDocSegment getRootSegment();
    String toXML();
    void setIDocType(String type);
    void setIDocTypeExtension(String ext);
    void setMessageType(String type);
    void setSenderPartnerNumber(String number);
    void setSenderPartnerType(String type);
    void setReceiverPartnerNumber(String number);
    void setReceiverPartnerType(String type);
}
