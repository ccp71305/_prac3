package com.inttra.mercury.bl.service.providers;

import com.google.inject.Singleton;
import com.inttra.mercury.bl.model.Audit;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.bl.resources.dto.wavebl.TitleDocumentSummaryADto;

@Singleton
public class CargoXDocumentService implements EblProviderDocumentService {

    @Override
    public EblDocument saveIncomingDocument(TitleDocumentSummaryADto titleDocumentSummaryADto, Audit audit) {
        return null;
    }

    @Override
    public EblDocument saveOutgoingDocument(TitleDocumentSummaryADto titleDocumentSummaryADto, Audit audit) {
        return null;
    }

    @Override
    public String generateActionPageUrl(int inttraCompanyId, String inttraUserId, String key) {
        return null;
    }

}
