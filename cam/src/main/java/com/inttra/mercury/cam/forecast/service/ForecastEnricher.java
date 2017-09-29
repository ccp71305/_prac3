package com.inttra.mercury.cam.forecast.service;

import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.LocationUtil;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.model.ForecastExternalData;
import com.inttra.mercury.cam.forecast.model.Seaport;

import java.util.List;

import static com.google.common.base.Preconditions.checkNotNull;

public class ForecastEnricher {

    static final String UNLOCODE = "UNLOCODE";

    public void enrichWithExternalData(final Forecast forecast, final ForecastExternalData data) {
        forecast.setGlobalParticipantId(data.getGlobalParticipantId());

        final ForecastDetails details = forecast.getDetails();
        enrichForecastSeaports(data, details);

        final List<AllocationPreference> allocationPreferences = details.getAllocationPreferences();
        if (allocationPreferences != null) {
            allocationPreferences.forEach(ap -> enrichAllocationPreference(ap, data));
        }

        final NetworkParticipant customerNetworkParticipant = data.getCustomer();
        if (customerNetworkParticipant != null && forecast.getDetails() != null) {
            forecast.getDetails().setCustomerName(customerNetworkParticipant.getName());
        }
    }

    private void enrichForecastSeaports(final ForecastExternalData data, final ForecastDetails details) {
        final Seaport portOfLoad = details.getPortOfLoad();
        if (portOfLoad != null) {
            portOfLoad.setUnlocCode(LocationUtil.getIdentifier(data.getPortOfLoad(), UNLOCODE).orElse(null));
        }

        final Seaport portOfDischarge = details.getPortOfDischarge();
        if (portOfDischarge != null) {
            portOfDischarge.setUnlocCode(LocationUtil.getIdentifier(data.getPortOfDischarge(), UNLOCODE).orElse(null));
        }
    }

    private void enrichAllocationPreference(final AllocationPreference ap, final ForecastExternalData data) {
        final String contractId = ap.getContractId();
        if (contractId != null) {
            final Contract contract = data.getContracts().get(contractId);
            checkNotNull(contract);
            ap.setContractNumber(contract.getContractNumber());
            ap.setCarrierName(contract.getCarrierName());
        }
    }

}
