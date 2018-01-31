package com.inttra.mercury.booking.enrichment;

import com.inttra.mercury.booking.model.Contract;
import java.util.List;

interface Enrichment<T> {
    List<T> enrichTransactionLocation(Contract contract,String ownerInttraCompanyId);
}
