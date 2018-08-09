package com.inttra.mercury.rates.infrastructure.validation;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Result {
    @Getter
    private boolean valid = true;

    private final List<String> errors = new ArrayList<>();

    public void failure(String error) {
        valid = false;
        errors.add(error);
    }

    public String getErrorMessagesAsString() {
        return errors.stream().collect(Collectors.joining("; "));
    }
}
