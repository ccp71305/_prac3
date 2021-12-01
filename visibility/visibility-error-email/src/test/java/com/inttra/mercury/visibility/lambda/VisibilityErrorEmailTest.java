package com.inttra.mercury.visibility.lambda;

import org.junit.Test;

public class VisibilityErrorEmailTest {
    VisibilityErrorEmail visibilityErrorEmail;

    @Test
    public void sendEmail() {
        visibilityErrorEmail = new VisibilityErrorEmail("int");
        visibilityErrorEmail.handleRequest(null);
    }
}