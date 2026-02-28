package com.mule.connector.sap.internal.connection.param;

import org.mule.runtime.extension.api.annotation.param.Parameter;
import org.mule.runtime.extension.api.annotation.param.Optional;
import org.mule.runtime.extension.api.annotation.param.display.DisplayName;
import org.mule.runtime.extension.api.annotation.param.display.Password;
import org.mule.runtime.extension.api.annotation.param.display.Placement;
import org.mule.runtime.extension.api.annotation.param.display.Summary;

public class SapClientParameters {

    @Parameter
    @DisplayName("Application Server Host")
    @Summary("SAP application server hostname or IP address (jco.client.ashost)")
    @Placement(order = 1, tab = "Connection")
    private String host;

    @Parameter
    @DisplayName("System Number")
    @Summary("SAP system number, 00–99 (jco.client.sysnr)")
    @Placement(order = 2, tab = "Connection")
    private String systemNumber;

    @Parameter
    @DisplayName("Client")
    @Summary("SAP client number, 000–999 (jco.client.client)")
    @Placement(order = 3, tab = "Connection")
    private String client;

    @Parameter
    @DisplayName("Username")
    @Summary("SAP logon user (jco.client.user)")
    @Placement(order = 4, tab = "Connection")
    private String user;

    @Parameter
    @Password
    @DisplayName("Password")
    @Summary("SAP logon password (jco.client.passwd)")
    @Placement(order = 5, tab = "Connection")
    private String password;

    @Parameter
    @Optional(defaultValue = "EN")
    @DisplayName("Language")
    @Summary("SAP logon language, e.g. EN, DE, IT (jco.client.lang)")
    @Placement(order = 6, tab = "Connection")
    private String language;

    @Parameter
    @Optional
    @DisplayName("Message Server Host")
    @Summary("SAP message server hostname for load-balanced connections (jco.client.mshost)")
    @Placement(order = 7, tab = "Load Balancing")
    private String messageServerHost;

    @Parameter
    @Optional
    @DisplayName("Message Server Service")
    @Summary("SAP message server port or service name (jco.client.msserv)")
    @Placement(order = 8, tab = "Load Balancing")
    private String messageServerService;

    @Parameter
    @Optional
    @DisplayName("System ID (R3Name)")
    @Summary("SAP system ID for load-balanced connections (jco.client.r3name)")
    @Placement(order = 9, tab = "Load Balancing")
    private String systemId;

    @Parameter
    @Optional
    @DisplayName("Logon Group")
    @Summary("SAP logon group for load-balanced connections (jco.client.group)")
    @Placement(order = 10, tab = "Load Balancing")
    private String logonGroup;

    public String getHost() { return host; }
    public String getSystemNumber() { return systemNumber; }
    public String getClient() { return client; }
    public String getUser() { return user; }
    public String getPassword() { return password; }
    public String getLanguage() { return language; }
    public String getMessageServerHost() { return messageServerHost; }
    public String getMessageServerService() { return messageServerService; }
    public String getSystemId() { return systemId; }
    public String getLogonGroup() { return logonGroup; }
}
