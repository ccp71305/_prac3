package com.inttra.mercury.shippinginstruction.service;

import com.google.inject.Inject;
import com.inttra.mercury.shippinginstruction.resources.SummaryResponse;
import io.searchbox.client.JestClient;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SIService {
    private JestClient client;

    @Inject
    public SIService(JestClient client) {
        this.client = client;
    }

    public SummaryResponse siSummary(int companyId, int daysInRange) {
        return new SummaryResponse(1, 1, 1, 1, 1, 1);
    }

}
