package com.inttra.mercury.cam.forecast.service;

import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.TeuUtil;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.model.ForecastExternalData;

import java.util.List;

import static com.google.common.base.Preconditions.checkNotNull;

public class ForecastEnricher {

    public void enrichWithExternalData(final Forecast forecast, final ForecastExternalData data) {
        forecast.setGlobalParticipantId(data.getGlobalParticipantId());

        final ForecastDetails details = forecast.getDetails();
        enrichForecastSeaports(data, details);

        final List<AllocationPreference> allocationPreferences = details.getAllocationPreferences();
        if (allocationPreferences != null) {
            allocationPreferences.forEach(ap -> enrichAllocationPreference(ap, data));
        }

        final NetworkParticipant customerNetworkParticipant = data.getCustomer();
        if (customerNetworkParticipant != null) {
            details.setCustomerName(customerNetworkParticipant.getName());
        }

        final ContainerType containerType = data.getContainerType();
        if (containerType != null) {
            details.setContainerTypeDescription(containerType.getDescription());
            forecast.setTeuQuantity(TeuUtil.calculateTeu(containerType, forecast.getQuantity()));
        }
    }

    private void enrichForecastSeaports(final ForecastExternalData data, final ForecastDetails details) {
        final Seaport portOfLoad = details.getPortOfLoad();
        final Geography portOfLoadExternal = data.getPortOfLoad();
        if (portOfLoad != null && portOfLoadExternal != null) {
            portOfLoad.setUnlocCode(portOfLoadExternal.getUnLocode());
            portOfLoad.setCountryId(portOfLoadExternal.getCountryId());
            portOfLoad.setPortName(portOfLoadExternal.getFormattedName());
        }

        final Seaport portOfDischarge = details.getPortOfDischarge();
        final Geography portOfDischargeExternal = data.getPortOfDischarge();
        if (portOfDischarge != null && portOfDischargeExternal != null) {
            portOfDischarge.setUnlocCode(portOfDischargeExternal.getUnLocode());
            portOfDischarge.setCountryId(portOfDischargeExternal.getCountryId());
            portOfDischarge.setPortName(portOfDischargeExternal.getFormattedName());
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
