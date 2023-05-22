package com.inttra.mercury.bl.service.providers;

import com.inttra.mercury.bl.model.Audit;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.bl.resources.dto.wavebl.TitleDocumentSummaryADto;

public interface EblProviderDocumentService {

    EblDocument saveIncomingDocument(TitleDocumentSummaryADto titleDocumentSummaryADto, Audit audit);

    EblDocument saveOutgoingDocument(TitleDocumentSummaryADto titleDocumentSummaryADto, Audit audit);

    String generateActionPageUrl(int inttraCompanyId, String inttraUserId, String key);
}
