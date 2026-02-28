package com.mule.connector.sap.internal.config;

import com.mule.connector.sap.internal.connection.SapConnectionProvider;
import com.mule.connector.sap.internal.operation.SapIdocOperations;
import com.mule.connector.sap.internal.source.IdocEventSource;
import org.mule.runtime.extension.api.annotation.Configuration;
import org.mule.runtime.extension.api.annotation.Operations;
import org.mule.runtime.extension.api.annotation.Sources;
import org.mule.runtime.extension.api.annotation.connectivity.ConnectionProviders;

@Configuration(name = "config")
@Operations(SapIdocOperations.class)
@Sources(IdocEventSource.class)
@ConnectionProviders(SapConnectionProvider.class)
public class SapConfiguration {
}
