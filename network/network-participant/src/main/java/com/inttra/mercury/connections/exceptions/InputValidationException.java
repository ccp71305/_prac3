package com.inttra.mercury.connections.exceptions;

import java.util.Set;

public class InputValidationException extends RuntimeException {

    private final Set<String> violations;

    public InputValidationException(Set<String> violations) {
        super(violations.toString());
        this.violations = violations;
    }

    public Set<String> getViolations() {
        return violations;
    }

}
