package com.inttra.mercury.cam.contract.exceptions;

public class ContractAlreadyExistsException extends Exception {

    public static final String MESSAGE = "Contract with given id already exists: ";

    public ContractAlreadyExistsException(final String uniqueId) {
        super(MESSAGE + uniqueId);
    }
}
