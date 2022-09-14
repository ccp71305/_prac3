package com.inttra.mercury.booking.dgs;

import com.inttra.mercury.booking.model.DGSDetails;

public interface DGSService {
    DGSDetails getDGSDetailsById(String undgNumber, String variant);
}
