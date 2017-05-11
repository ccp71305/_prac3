package com.inttra.mercury.config;

import javax.validation.constraints.NotNull;

/**
 * Object for holding the apiParameters yml config elements
 *
 */
public class ApiParameters {

    @NotNull
    private String servletContext;

    public String getServletContext() {
        return servletContext;
    }

    public void setServletContext(String servletContext) {
        this.servletContext = servletContext;
    }
}
