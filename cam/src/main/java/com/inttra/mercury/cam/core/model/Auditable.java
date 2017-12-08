package com.inttra.mercury.cam.core.model;

public interface Auditable {
    
    Audit getAudit();
    
    void setAudit(final Audit audit);
}
