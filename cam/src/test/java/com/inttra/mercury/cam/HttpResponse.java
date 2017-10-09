package com.inttra.mercury.cam;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class HttpResponse {
    private final String body;
    private final int status;
}