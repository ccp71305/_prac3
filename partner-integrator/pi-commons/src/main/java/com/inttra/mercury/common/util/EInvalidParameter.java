package com.inttra.mercury.common.util;

import com.inttra.mercury.common.exception.EException;

public class EInvalidParameter extends EException {
    /**
     *
     */
    private static final long serialVersionUID = 8926294496143900600L;
    private static final String DEFAULT_ERR_MESSAGE = "Invalid parameter";
    private String strName;

    public EInvalidParameter() {
        super(DEFAULT_ERR_MESSAGE);
    }

    public EInvalidParameter(String strParamName) {
        super(DEFAULT_ERR_MESSAGE + ": " + strParamName);
        strName = strParamName;
    }

    public String getParamName() {
        return strName;
    }
}
