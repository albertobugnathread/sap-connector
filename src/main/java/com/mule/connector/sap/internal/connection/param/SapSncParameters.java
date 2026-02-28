package com.mule.connector.sap.internal.connection.param;

import org.mule.runtime.extension.api.annotation.param.Parameter;
import org.mule.runtime.extension.api.annotation.param.Optional;
import org.mule.runtime.extension.api.annotation.param.display.DisplayName;
import org.mule.runtime.extension.api.annotation.param.display.Placement;
import org.mule.runtime.extension.api.annotation.param.display.Summary;

public class SapSncParameters {

    @Parameter
    @Optional(defaultValue = "0")
    @DisplayName("SNC Mode")
    @Summary("Enable Secure Network Communications: 0 = off, 1 = on (jco.client.snc_mode)")
    @Placement(order = 1, tab = "SNC")
    private String sncMode;

    @Parameter
    @Optional
    @DisplayName("SNC Partner Name")
    @Summary("SNC name of the SAP server, e.g. p:CN=SID, O=MyOrg, C=US (jco.client.snc_partnername)")
    @Placement(order = 2, tab = "SNC")
    private String sncPartnerName;

    @Parameter
    @Optional(defaultValue = "3")
    @DisplayName("SNC Quality of Protection")
    @Summary("1=Authentication, 2=Integrity, 3=Privacy, 8=Default, 9=Maximum (jco.client.snc_qop)")
    @Placement(order = 3, tab = "SNC")
    private String sncQop;

    @Parameter
    @Optional
    @DisplayName("SNC My Name")
    @Summary("Own SNC name, e.g. p:CN=MuleApp, O=MyOrg, C=US (jco.client.snc_myname)")
    @Placement(order = 4, tab = "SNC")
    private String sncMyName;

    @Parameter
    @Optional
    @DisplayName("SNC Library Path")
    @Summary("Full path to the SNC library (e.g. sapcrypto or GSS-API library) (jco.client.snc_lib)")
    @Placement(order = 5, tab = "SNC")
    private String sncLibrary;

    public String getSncMode() { return sncMode; }
    public String getSncPartnerName() { return sncPartnerName; }
    public String getSncQop() { return sncQop; }
    public String getSncMyName() { return sncMyName; }
    public String getSncLibrary() { return sncLibrary; }
}
