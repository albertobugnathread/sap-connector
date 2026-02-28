package com.mule.connector.sap;

import com.mule.connector.sap.api.IdocContent;
import com.mule.connector.sap.api.IdocSegment;
import com.mule.connector.sap.internal.source.IdocAttributes;
import org.junit.Test;

import static org.junit.Assert.*;

public class SapIdocExtensionTest {

    @Test
    public void testIdocAttributesBuilder() {
        IdocAttributes attrs = IdocAttributes.builder()
                .idocNumber("0000000001234567")
                .idocType("ORDERS05")
                .idocTypeExtension("")
                .messageType("ORDERS")
                .senderPartnerNumber("SENDER001")
                .senderPartnerType("LS")
                .receiverPartnerNumber("RECEIVER001")
                .receiverPartnerType("LS")
                .creationDate("20260228")
                .creationTime("143000")
                .direction("2")
                .transactionId("TID123456")
                .build();

        assertEquals("0000000001234567", attrs.getIdocNumber());
        assertEquals("ORDERS05", attrs.getIdocType());
        assertEquals("ORDERS", attrs.getMessageType());
        assertEquals("LS", attrs.getSenderPartnerType());
        assertEquals("RECEIVER001", attrs.getReceiverPartnerNumber());
        assertEquals("20260228", attrs.getCreationDate());
        assertEquals("TID123456", attrs.getTransactionId());
        assertNotNull(attrs.toString());
    }

    @Test
    public void testIdocContent() {
        IdocContent content = new IdocContent();
        content.setIdocNumber("0000000001234567");
        content.setIdocType("ORDERS05");
        content.setMessageType("ORDERS");
        content.setDirection("2");
        content.setSenderPartnerNumber("SENDER001");
        content.setSenderPartnerType("LS");
        content.setReceiverPartnerNumber("RECEIVER001");
        content.setReceiverPartnerType("LS");

        IdocSegment headerSegment = new IdocSegment("E1EDK01", "E1EDK01");
        headerSegment.addField("CURCY", "EUR");
        headerSegment.addField("BSART", "NB");
        content.addSegment(headerSegment);

        IdocSegment itemSegment = new IdocSegment("E1EDP01", "E1EDP01");
        itemSegment.addField("POSEX", "000010");
        itemSegment.addField("MENGE", "100.000");

        IdocSegment itemDetailSegment = new IdocSegment("E1EDP19", "E1EDP19");
        itemDetailSegment.addField("QUALF", "002");
        itemDetailSegment.addField("IDTNR", "MAT-001");
        itemSegment.addChild(itemDetailSegment);

        content.addSegment(itemSegment);

        assertEquals("0000000001234567", content.getIdocNumber());
        assertEquals("ORDERS05", content.getIdocType());
        assertEquals(2, content.getSegments().size());
        assertEquals("EUR", content.getSegments().get(0).getFields().get("CURCY"));
        assertEquals(1, content.getSegments().get(1).getChildren().size());
        assertEquals("MAT-001", content.getSegments().get(1).getChildren().get(0).getFields().get("IDTNR"));
    }

    @Test
    public void testIdocSegmentConstruction() {
        IdocSegment segment = new IdocSegment();
        segment.setSegmentName("E1MARAM");
        segment.setSegmentType("E1MARAM");
        segment.addField("MATNR", "000000000000001234");
        segment.addField("MBRSH", "M");

        assertEquals("E1MARAM", segment.getSegmentName());
        assertEquals(2, segment.getFields().size());
        assertEquals("000000000000001234", segment.getFields().get("MATNR"));
        assertTrue(segment.getChildren().isEmpty());
        assertNotNull(segment.toString());
    }
}
