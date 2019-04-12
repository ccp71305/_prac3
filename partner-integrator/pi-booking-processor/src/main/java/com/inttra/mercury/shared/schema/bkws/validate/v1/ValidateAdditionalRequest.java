package com.inttra.mercury.shared.schema.bkws.validate.v1;

import com.inttra.mercury.shared.schema.shared.v3.IPayloadHeaderType;

public class ValidateAdditionalRequest {
	protected IPayloadHeaderType iPayloadHeader;
	protected ValidateAdditionalSyncIPayloadBodyType iPayloadBody;
	public ValidateAdditionalRequest(ValidateAdditionalSync createBkTxn){
		this.iPayloadHeader = createBkTxn.getIPayloadHeader();
		this.iPayloadBody = createBkTxn.getIPayloadBody();
	}
	public ValidateAdditionalRequest(ValidateAdditionalAsync createBkTxn){
		this.iPayloadHeader = createBkTxn.getIPayloadHeader();
		this.iPayloadBody = createBkTxn.getIPayloadBody();
	}
    public IPayloadHeaderType getIPayloadHeader() {
        return iPayloadHeader;
    }
    public void setIPayloadHeader(IPayloadHeaderType value) {
        this.iPayloadHeader = value;
    }
    public ValidateAdditionalSyncIPayloadBodyType getIPayloadBody() {
        return iPayloadBody;
    }
    public void setIPayloadBody(ValidateAdditionalSyncIPayloadBodyType value) {
        this.iPayloadBody = value;
    }

}
