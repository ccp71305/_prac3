package com.inttra.mercury.eblproviders.resource;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.eblproviders.model.CarrierEblProvider;
import com.inttra.mercury.eblproviders.model.EBLProviderCode;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import java.util.ArrayList;
import java.util.List;

@Path("/participants")
public class EblProviderResource {

    @GET
    @Timed
    @Path("/carrier/eblproviders")
    public List<CarrierEblProvider> findAllCarrierEblProvider() {

        List<CarrierEblProvider> availableEblProviders = new ArrayList<>();
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("MAEU")
            .eblProviders(List.of(EBLProviderCode.TRADELENS.getName()))
            .eblProviderCodes(List.of(EBLProviderCode.TRADELENS.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("SEAU")
            .eblProviders(List.of(EBLProviderCode.TRADELENS.getName()))
            .eblProviderCodes(List.of(EBLProviderCode.TRADELENS.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("MCCQ")
            .eblProviders(List.of(EBLProviderCode.TRADELENS.getName()))
            .eblProviderCodes(List.of(EBLProviderCode.TRADELENS.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("SEJJ")
            .eblProviders(List.of(EBLProviderCode.TRADELENS.getName()))
            .eblProviderCodes(List.of(EBLProviderCode.TRADELENS.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("SUDU")
            .eblProviders(List.of(EBLProviderCode.TRADELENS.getName()))
            .eblProviderCodes(List.of(EBLProviderCode.TRADELENS.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("ANRM")
            .eblProviders(List.of(EBLProviderCode.TRADELENS.getName()))
            .eblProviderCodes(List.of(EBLProviderCode.TRADELENS.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("MSCU")
            .eblProviders(List.of(EBLProviderCode.WAVE_BL.getName()))
            .eblProviderCodes(List.of(EBLProviderCode.WAVE_BL.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("CA20")
            .eblProviders(List.of(EBLProviderCode.TRADELENS.getName(), EBLProviderCode.WAVE_BL.getName(), EBLProviderCode.CARGO_X.getName(), EBLProviderCode.BOLERO.getName(), EBLProviderCode.ESSDOCS.getName()))
            .eblProviderCodes(List.of(EBLProviderCode.TRADELENS.getCode(), EBLProviderCode.WAVE_BL.getCode(), EBLProviderCode.CARGO_X.getCode(), EBLProviderCode.BOLERO.getCode(), EBLProviderCode.ESSDOCS.getCode()))
            .build());
        return availableEblProviders;
    }
}
