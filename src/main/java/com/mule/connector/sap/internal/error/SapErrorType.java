package com.mule.connector.sap.internal.error;

import org.mule.runtime.extension.api.error.ErrorTypeDefinition;

public enum SapErrorType implements ErrorTypeDefinition<SapErrorType> {
    CONNECTIVITY,
    AUTHENTICATION,
    TIMEOUT,
    IDOC_PROCESSING,
    IDOC_SEND_FAILED,
    SERVER_ERROR,
    INVALID_CONFIGURATION,
    METADATA_ERROR
}
