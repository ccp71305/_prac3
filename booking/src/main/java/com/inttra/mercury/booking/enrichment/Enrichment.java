package com.inttra.mercury.booking.enrichment;

import com.inttra.mercury.booking.model.Contract;
import java.util.List;

public interface Enrichment<T> {
    List<T> enrichTransactionLocation(Contract contract, String ownerInttraCompanyId);
}
