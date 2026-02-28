package com.mule.connector.sap.api;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the structured content of an IDoc document.
 * Used as an alternative to raw XML when programmatic access to IDoc data is needed.
 */
public class IdocContent implements Serializable {

    private static final long serialVersionUID = 1L;

    private String idocNumber;
    private String idocType;
    private String idocTypeExtension;
    private String messageType;
    private String senderPartnerNumber;
    private String senderPartnerType;
    private String receiverPartnerNumber;
    private String receiverPartnerType;
    private String direction;
    private List<IdocSegment> segments;

    public IdocContent() {
        this.segments = new ArrayList<>();
    }

    public String getIdocNumber() { return idocNumber; }
    public void setIdocNumber(String idocNumber) { this.idocNumber = idocNumber; }

    public String getIdocType() { return idocType; }
    public void setIdocType(String idocType) { this.idocType = idocType; }

    public String getIdocTypeExtension() { return idocTypeExtension; }
    public void setIdocTypeExtension(String idocTypeExtension) { this.idocTypeExtension = idocTypeExtension; }

    public String getMessageType() { return messageType; }
    public void setMessageType(String messageType) { this.messageType = messageType; }

    public String getSenderPartnerNumber() { return senderPartnerNumber; }
    public void setSenderPartnerNumber(String senderPartnerNumber) { this.senderPartnerNumber = senderPartnerNumber; }

    public String getSenderPartnerType() { return senderPartnerType; }
    public void setSenderPartnerType(String senderPartnerType) { this.senderPartnerType = senderPartnerType; }

    public String getReceiverPartnerNumber() { return receiverPartnerNumber; }
    public void setReceiverPartnerNumber(String receiverPartnerNumber) { this.receiverPartnerNumber = receiverPartnerNumber; }

    public String getReceiverPartnerType() { return receiverPartnerType; }
    public void setReceiverPartnerType(String receiverPartnerType) { this.receiverPartnerType = receiverPartnerType; }

    public String getDirection() { return direction; }
    public void setDirection(String direction) { this.direction = direction; }

    public List<IdocSegment> getSegments() { return segments; }
    public void setSegments(List<IdocSegment> segments) { this.segments = segments; }

    public void addSegment(IdocSegment segment) { this.segments.add(segment); }

    @Override
    public String toString() {
        return "IdocContent{" +
                "idocNumber='" + idocNumber + '\'' +
                ", idocType='" + idocType + '\'' +
                ", messageType='" + messageType + '\'' +
                ", segments=" + segments.size() +
                '}';
    }
}
