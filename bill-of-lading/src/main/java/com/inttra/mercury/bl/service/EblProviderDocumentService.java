package com.inttra.mercury.bl.service;

import com.google.inject.Inject;
import com.inttra.mercury.bl.persistence.EblProviderDocumentDao;

public class EblProviderDocumentService {

    private EblProviderDocumentDao eblProviderDocumentDao;

    @Inject
    public EblProviderDocumentService(EblProviderDocumentDao eblProviderDocumentDao) {
        this.eblProviderDocumentDao = eblProviderDocumentDao;
    }

    public void saveDocument() {

    }

    public void getDocument() {

    }
}
