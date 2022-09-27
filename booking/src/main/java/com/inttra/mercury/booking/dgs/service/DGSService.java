package com.inttra.mercury.booking.dgs.service;

import com.inttra.mercury.booking.model.DGSDetails;

public interface DGSService {
    DGSDetails getDGSDetailsByUndgNumberAndVariant(String undgNumber, String variant);
}
