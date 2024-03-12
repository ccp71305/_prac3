package com.inttra.mercury.webbl.model;

import com.inttra.mercury.webbl.validation.ValidationError;
import lombok.Builder;

import java.util.List;

@Builder
public class WebBLResult {

    private WebBL webBL;

    private Disposition disposition;

    private List<ValidationError> errors;
}
