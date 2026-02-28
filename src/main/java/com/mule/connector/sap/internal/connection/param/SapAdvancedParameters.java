package com.mule.connector.sap.internal.connection.param;

import org.mule.runtime.extension.api.annotation.param.Parameter;
import org.mule.runtime.extension.api.annotation.param.Optional;
import org.mule.runtime.extension.api.annotation.param.display.DisplayName;
import org.mule.runtime.extension.api.annotation.param.display.Placement;
import org.mule.runtime.extension.api.annotation.param.display.Summary;

public class SapAdvancedParameters {

    @Parameter
    @Optional(defaultValue = "0")
    @DisplayName("Trace Level")
    @Summary("JCo trace level 0–10 (0=off). Writes trace files to working directory. (jco.client.trace)")
    @Placement(order = 1, tab = "Advanced")
    private String traceLevel;

    @Parameter
    @Optional
    @DisplayName("Codepage")
    @Summary("SAP codepage for non-Unicode systems (jco.client.codepage)")
    @Placement(order = 2, tab = "Advanced")
    private String codepage;

    @Parameter
    @Optional
    @DisplayName("SAP Router")
    @Summary("SAP Router string for connections through firewalls, e.g. /H/firewall/S/3299/H/ (jco.client.saprouter)")
    @Placement(order = 3, tab = "Advanced")
    private String sapRouter;

    public String getTraceLevel() { return traceLevel; }
    public String getCodepage() { return codepage; }
    public String getSapRouter() { return sapRouter; }
}
