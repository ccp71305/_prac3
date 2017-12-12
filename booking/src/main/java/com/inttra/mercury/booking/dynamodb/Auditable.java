package com.inttra.mercury.booking.dynamodb;

public interface Auditable {
    
    Audit getAudit();
    
    void setAudit(final Audit audit);
}
