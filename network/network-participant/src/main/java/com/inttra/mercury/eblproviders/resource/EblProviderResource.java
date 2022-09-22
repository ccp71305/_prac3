package com.inttra.mercury.eblproviders.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Singleton;
import com.inttra.mercury.eblproviders.model.CarrierEblProvider;
import com.inttra.mercury.eblproviders.model.EblProviderCode;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.util.ArrayList;
import java.util.List;

@Singleton
@Path("/participants")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class EblProviderResource {

    @GET
    @Timed
    @Path("/carrier/eblproviders")
    public List<CarrierEblProvider> findAllCarrierEblProvider() {

        List<CarrierEblProvider> availableEblProviders = new ArrayList<>();
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("MAEU")
            .eblProviders(List.of(EblProviderCode.TRADELENS.getName()))
            .eblProviderCodes(List.of(EblProviderCode.TRADELENS.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("SEAU")
            .eblProviders(List.of(EblProviderCode.TRADELENS.getName()))
            .eblProviderCodes(List.of(EblProviderCode.TRADELENS.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("MCCQ")
            .eblProviders(List.of(EblProviderCode.TRADELENS.getName()))
            .eblProviderCodes(List.of(EblProviderCode.TRADELENS.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("SEJJ")
            .eblProviders(List.of(EblProviderCode.TRADELENS.getName()))
            .eblProviderCodes(List.of(EblProviderCode.TRADELENS.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("SUDU")
            .eblProviders(List.of(EblProviderCode.TRADELENS.getName()))
            .eblProviderCodes(List.of(EblProviderCode.TRADELENS.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("ANRM")
            .eblProviders(List.of(EblProviderCode.TRADELENS.getName()))
            .eblProviderCodes(List.of(EblProviderCode.TRADELENS.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("MSCU")
            .eblProviders(List.of(EblProviderCode.WAVE_BL.getName()))
            .eblProviderCodes(List.of(EblProviderCode.WAVE_BL.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("CA20")
            .eblProviders(List.of(EblProviderCode.TRADELENS.getName(), EblProviderCode.WAVE_BL.getName(), EblProviderCode.CARGO_X.getName(), EblProviderCode.BOLERO.getName(), EblProviderCode.ESSDOCS.getName()))
            .eblProviderCodes(List.of(EblProviderCode.TRADELENS.getCode(), EblProviderCode.WAVE_BL.getCode(), EblProviderCode.CARGO_X.getCode(), EblProviderCode.BOLERO.getCode(), EblProviderCode.ESSDOCS.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("GOSU")
            .eblProviders(List.of(EblProviderCode.WAVE_BL.getName()))
            .eblProviderCodes(List.of(EblProviderCode.WAVE_BL.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("ZIMU")
            .eblProviders(List.of(EblProviderCode.WAVE_BL.getName()))
            .eblProviderCodes(List.of(EblProviderCode.WAVE_BL.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("ONEY")
            .eblProviders(List.of(EblProviderCode.TRADELENS.getName()))
            .eblProviderCodes(List.of(EblProviderCode.TRADELENS.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("HLCU")
            .eblProviders(List.of(EblProviderCode.WAVE_BL.getName()))
            .eblProviderCodes(List.of(EblProviderCode.WAVE_BL.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("CMDU")
            .eblProviders(List.of(EblProviderCode.TRADELENS.getName()))
            .eblProviderCodes(List.of(EblProviderCode.TRADELENS.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("CHNL")
            .eblProviders(List.of(EblProviderCode.TRADELENS.getName()))
            .eblProviderCodes(List.of(EblProviderCode.TRADELENS.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("APLU")
            .eblProviders(List.of(EblProviderCode.TRADELENS.getName()))
            .eblProviderCodes(List.of(EblProviderCode.TRADELENS.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("ANNU")
            .eblProviders(List.of(EblProviderCode.TRADELENS.getName()))
            .eblProviderCodes(List.of(EblProviderCode.TRADELENS.getCode()))
            .build());
        return availableEblProviders;
    }
}
