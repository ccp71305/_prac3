package com.inttra.mercury.booking.dgs.service;

import com.inttra.mercury.booking.model.DGSDetails;

import java.util.List;

public interface DGSService {
    DGSDetails getDGSDetailsByUndgNumberAndVariant(String undgNumber, String variant);
    List<DGSDetails> searchDGS(String undgNumber);
}
