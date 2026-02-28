package com.mule.connector.sap.internal.error;

import org.mule.runtime.extension.api.annotation.error.ErrorTypeProvider;
import org.mule.runtime.extension.api.error.ErrorTypeDefinition;

import java.util.HashSet;
import java.util.Set;

public class SapErrorTypeProvider implements ErrorTypeProvider {

    @Override
    public Set<ErrorTypeDefinition> getErrorTypes() {
        Set<ErrorTypeDefinition> errors = new HashSet<>();
        errors.add(SapErrorType.CONNECTIVITY);
        errors.add(SapErrorType.AUTHENTICATION);
        errors.add(SapErrorType.TIMEOUT);
        errors.add(SapErrorType.IDOC_PROCESSING);
        errors.add(SapErrorType.IDOC_SEND_FAILED);
        errors.add(SapErrorType.SERVER_ERROR);
        errors.add(SapErrorType.INVALID_CONFIGURATION);
        errors.add(SapErrorType.METADATA_ERROR);
        return errors;
    }
}
