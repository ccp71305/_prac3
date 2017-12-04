package com.inttra.mercury.cam.contract.exceptions;

public class ContractAssociationExistsException extends Exception {

    public static final String MESSAGE = "Can not delete due to contract used: ";

    public ContractAssociationExistsException(final String uniqueId) {
        super(MESSAGE + uniqueId);
    }
}
