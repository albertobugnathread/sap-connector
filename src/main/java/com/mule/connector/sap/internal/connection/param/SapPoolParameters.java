package com.mule.connector.sap.internal.connection.param;

import org.mule.runtime.extension.api.annotation.param.Parameter;
import org.mule.runtime.extension.api.annotation.param.Optional;
import org.mule.runtime.extension.api.annotation.param.display.DisplayName;
import org.mule.runtime.extension.api.annotation.param.display.Placement;
import org.mule.runtime.extension.api.annotation.param.display.Summary;

public class SapPoolParameters {

    @Parameter
    @Optional(defaultValue = "10")
    @DisplayName("Peak Limit")
    @Summary("Maximum number of active connections (jco.destination.peak_limit)")
    @Placement(order = 1, tab = "Pool")
    private String peakLimit;

    @Parameter
    @Optional(defaultValue = "1")
    @DisplayName("Pool Capacity")
    @Summary("Number of idle connections kept open (jco.destination.pool_capacity)")
    @Placement(order = 2, tab = "Pool")
    private String poolCapacity;

    @Parameter
    @Optional(defaultValue = "120000")
    @DisplayName("Expiration Time (ms)")
    @Summary("Time in ms after which idle connections are closed (jco.destination.expiration_time)")
    @Placement(order = 3, tab = "Pool")
    private String expirationTime;

    @Parameter
    @Optional(defaultValue = "120000")
    @DisplayName("Expiration Check Period (ms)")
    @Summary("Interval in ms for checking expired connections (jco.destination.expiration_check_period)")
    @Placement(order = 4, tab = "Pool")
    private String expirationPeriod;

    @Parameter
    @Optional(defaultValue = "30000")
    @DisplayName("Max Get Time (ms)")
    @Summary("Max wait time in ms for getting a connection from pool (jco.destination.max_get_client_time)")
    @Placement(order = 5, tab = "Pool")
    private String maxGetTime;

    public String getPeakLimit() { return peakLimit; }
    public String getPoolCapacity() { return poolCapacity; }
    public String getExpirationTime() { return expirationTime; }
    public String getExpirationPeriod() { return expirationPeriod; }
    public String getMaxGetTime() { return maxGetTime; }
}
