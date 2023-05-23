package com.inttra.mercury.bl.service;

import com.google.inject.Singleton;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.bl.model.EblProviderCode;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@Singleton
public class ActionStatusTranslator {

    public ActionStatusTranslator() {
    }

    public void transformActionStatus(List<EblDocument> eblDocuments, EblProviderCode eblProvider) {
        switch (eblProvider) {
            case WAVE_BL:
                transformWaveblActionStatus(eblDocuments);
                break;
            case CARGO_X:
                transformCargoXActionStatus(eblDocuments);
                break;
            default:
                break;
        }
    }

    private List<EblDocument> transformWaveblActionStatus(List<EblDocument> eblDocuments) {
        // TODO : translator logic for wavebl
        return eblDocuments;
    }

    private List<EblDocument> transformCargoXActionStatus(List<EblDocument> eblDocuments) {
        return eblDocuments;
    }
}
