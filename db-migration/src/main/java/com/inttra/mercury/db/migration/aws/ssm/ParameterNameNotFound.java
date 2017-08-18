package com.inttra.mercury.db.migration.aws.ssm;

public class ParameterNameNotFound extends RuntimeException {
    public ParameterNameNotFound(String msg) {
        super(msg);
    }
}
