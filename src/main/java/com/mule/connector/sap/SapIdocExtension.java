package com.mule.connector.sap;

import com.mule.connector.sap.internal.config.SapConfiguration;
import com.mule.connector.sap.internal.error.SapErrorType;
import org.mule.runtime.extension.api.annotation.Configurations;
import org.mule.runtime.extension.api.annotation.Extension;
import org.mule.runtime.extension.api.annotation.dsl.xml.Xml;
import org.mule.runtime.extension.api.annotation.error.ErrorTypes;
import org.mule.sdk.api.annotation.JavaVersionSupport;
import static org.mule.sdk.api.meta.JavaVersion.JAVA_8;
import static org.mule.sdk.api.meta.JavaVersion.JAVA_11;
import static org.mule.sdk.api.meta.JavaVersion.JAVA_17;

@Xml(prefix = "sap-idoc")
@Extension(name = "SAP IDoc", vendor = "Custom")
@JavaVersionSupport({JAVA_8, JAVA_11, JAVA_17})
@ErrorTypes(SapErrorType.class)
@Configurations(SapConfiguration.class)
public class SapIdocExtension {
}
