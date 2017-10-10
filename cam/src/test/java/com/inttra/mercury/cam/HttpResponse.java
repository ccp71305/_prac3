package com.inttra.mercury.cam;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@AllArgsConstructor
@Getter
@ToString
public class HttpResponse {
    private final String body;
    private final int status;
}