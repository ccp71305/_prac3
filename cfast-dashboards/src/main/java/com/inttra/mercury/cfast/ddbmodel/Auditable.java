package com.inttra.mercury.cfast.ddbmodel;

public interface Auditable {
    
    Audit getAudit();
    
    void setAudit(final Audit audit);
}
