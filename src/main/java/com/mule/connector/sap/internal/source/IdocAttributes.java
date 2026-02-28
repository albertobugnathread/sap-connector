package com.mule.connector.sap.internal.source;

import java.io.Serializable;

/**
 * Metadata attributes attached to each IDoc message flowing through the Mule pipeline.
 * Available in Mule expressions as {@code attributes.idocNumber}, {@code attributes.idocType}, etc.
 */
public class IdocAttributes implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String idocNumber;
    private final String idocType;
    private final String idocTypeExtension;
    private final String messageType;
    private final String senderPartnerNumber;
    private final String senderPartnerType;
    private final String receiverPartnerNumber;
    private final String receiverPartnerType;
    private final String creationDate;
    private final String creationTime;
    private final String direction;
    private final String transactionId;

    private IdocAttributes(Builder builder) {
        this.idocNumber = builder.idocNumber;
        this.idocType = builder.idocType;
        this.idocTypeExtension = builder.idocTypeExtension;
        this.messageType = builder.messageType;
        this.senderPartnerNumber = builder.senderPartnerNumber;
        this.senderPartnerType = builder.senderPartnerType;
        this.receiverPartnerNumber = builder.receiverPartnerNumber;
        this.receiverPartnerType = builder.receiverPartnerType;
        this.creationDate = builder.creationDate;
        this.creationTime = builder.creationTime;
        this.direction = builder.direction;
        this.transactionId = builder.transactionId;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getIdocNumber() { return idocNumber; }
    public String getIdocType() { return idocType; }
    public String getIdocTypeExtension() { return idocTypeExtension; }
    public String getMessageType() { return messageType; }
    public String getSenderPartnerNumber() { return senderPartnerNumber; }
    public String getSenderPartnerType() { return senderPartnerType; }
    public String getReceiverPartnerNumber() { return receiverPartnerNumber; }
    public String getReceiverPartnerType() { return receiverPartnerType; }
    public String getCreationDate() { return creationDate; }
    public String getCreationTime() { return creationTime; }
    public String getDirection() { return direction; }
    public String getTransactionId() { return transactionId; }

    @Override
    public String toString() {
        return "IdocAttributes{" +
                "idocNumber='" + idocNumber + '\'' +
                ", idocType='" + idocType + '\'' +
                ", messageType='" + messageType + '\'' +
                ", direction='" + direction + '\'' +
                ", tid='" + transactionId + '\'' +
                '}';
    }

    public static final class Builder {
        private String idocNumber;
        private String idocType;
        private String idocTypeExtension;
        private String messageType;
        private String senderPartnerNumber;
        private String senderPartnerType;
        private String receiverPartnerNumber;
        private String receiverPartnerType;
        private String creationDate;
        private String creationTime;
        private String direction;
        private String transactionId;

        private Builder() {}

        public Builder idocNumber(String val) { idocNumber = val; return this; }
        public Builder idocType(String val) { idocType = val; return this; }
        public Builder idocTypeExtension(String val) { idocTypeExtension = val; return this; }
        public Builder messageType(String val) { messageType = val; return this; }
        public Builder senderPartnerNumber(String val) { senderPartnerNumber = val; return this; }
        public Builder senderPartnerType(String val) { senderPartnerType = val; return this; }
        public Builder receiverPartnerNumber(String val) { receiverPartnerNumber = val; return this; }
        public Builder receiverPartnerType(String val) { receiverPartnerType = val; return this; }
        public Builder creationDate(String val) { creationDate = val; return this; }
        public Builder creationTime(String val) { creationTime = val; return this; }
        public Builder direction(String val) { direction = val; return this; }
        public Builder transactionId(String val) { transactionId = val; return this; }
        public IdocAttributes build() { return new IdocAttributes(this); }
    }
}
