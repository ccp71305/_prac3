package com.inttra.mercury.txtracking.service;

import com.inttra.mercury.txtracking.model.ReprocessResponse;

public class ReprocessException extends RuntimeException {
    private final ReprocessResponse reprocessRespone;

    public ReprocessException(Exception ex, ReprocessResponse reprocessRespone) {
        super(ex);
        this.reprocessRespone = reprocessRespone;
    }

    public ReprocessResponse getReprocessResponse() {
        return this.reprocessRespone;
    }
}
