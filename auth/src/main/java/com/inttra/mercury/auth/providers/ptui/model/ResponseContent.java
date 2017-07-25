package com.inttra.mercury.auth.providers.ptui.model;

import lombok.Data;

/**
 * WARN: do not change field name, name is associated with json name
 */
@Data
public class ResponseContent {
    private String message;
    private String status;
    private UserDetails userDetails;
}
