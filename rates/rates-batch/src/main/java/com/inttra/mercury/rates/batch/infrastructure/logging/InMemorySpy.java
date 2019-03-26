package com.inttra.mercury.rates.batch.infrastructure.logging;

import com.inttra.mercury.rates.batch.infrastructure.Spy;

import java.util.ArrayList;
import java.util.List;

public class InMemorySpy implements Spy {
    private final List<String> messages = new ArrayList<>();

    @Override
    public void obtainInfoData(String message) {
        messages.add(message);
    }

    @Override
    public void obtainDebugData(String message) {
        messages.add(message);
    }

    @Override
    public void obtainWarnData(String message) {
        messages.add(message);
    }

    @Override
    public void obtainErrorData(String message) {
        messages.add(message);
    }

    @Override
    public void obtainErrorData(String message, Exception ex) {
        messages.add(message + " with exception: " + ex);
    }

    @Override
    public List<String> getData() {
        return messages;
    }
}
