package com.inttra.mercury.eblproviders.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Singleton;
import com.inttra.mercury.eblproviders.model.CarrierEblProvider;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

import static com.inttra.mercury.eblproviders.model.EblProviderCode.BOLERO;
import static com.inttra.mercury.eblproviders.model.EblProviderCode.CARGO_X;
import static com.inttra.mercury.eblproviders.model.EblProviderCode.ESSDOCS;
import static com.inttra.mercury.eblproviders.model.EblProviderCode.IQAX;
import static com.inttra.mercury.eblproviders.model.EblProviderCode.WAVE_BL;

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
            .carrierScac("MSCU")
            .eblProviders(List.of(WAVE_BL.getName()))
            .eblProviderCodes(List.of(WAVE_BL.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("GOSU")
            .eblProviders(List.of(WAVE_BL.getName()))
            .eblProviderCodes(List.of(WAVE_BL.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("ZIMU")
            .eblProviders(List.of(WAVE_BL.getName()))
            .eblProviderCodes(List.of(WAVE_BL.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("HLCU")
            .eblProviders(List.of(WAVE_BL.getName(), IQAX.getName()))
            .eblProviderCodes(List.of(WAVE_BL.getCode(), IQAX.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("IGTC")
            .eblProviders(List.of(WAVE_BL.getName()))
            .eblProviderCodes(List.of(WAVE_BL.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("ONEY")
            .eblProviders(List.of(WAVE_BL.getName()))
            .eblProviderCodes(List.of(WAVE_BL.getCode()))
            .build());
        availableEblProviders.add(CarrierEblProvider.builder()
            .carrierScac("CMDU")
            .eblProviders(List.of(BOLERO.getName()))
            .eblProviderCodes(List.of(BOLERO.getCode()))
            .build());

        availableEblProviders.add(CarrierEblProvider.builder()
                .carrierScac("CA20")
                .eblProviders(List.of(WAVE_BL.getName(), CARGO_X.getName(), BOLERO.getName(), ESSDOCS.getName(), IQAX.getName()))
                .eblProviderCodes(List.of(WAVE_BL.getCode(), CARGO_X.getCode(), BOLERO.getCode(), ESSDOCS.getCode(), IQAX.getCode()))
                .build());
        availableEblProviders.add(CarrierEblProvider.builder()
                .carrierScac("FC333")
                .eblProviders(List.of(WAVE_BL.getName(), CARGO_X.getName(), BOLERO.getName(), ESSDOCS.getName()))
                .eblProviderCodes(List.of(WAVE_BL.getCode(), CARGO_X.getCode(), BOLERO.getCode(), ESSDOCS.getCode()))
                .build());
        availableEblProviders.add(CarrierEblProvider.builder()
                .carrierScac("TC01")
                .eblProviders(List.of(WAVE_BL.getName(), CARGO_X.getName(), BOLERO.getName(), ESSDOCS.getName()))
                .eblProviderCodes(List.of(WAVE_BL.getCode(), CARGO_X.getCode(), BOLERO.getCode(), ESSDOCS.getCode()))
                .build());
        availableEblProviders.add(CarrierEblProvider.builder()
                .carrierScac("TC02")
                .eblProviders(List.of(WAVE_BL.getName(), CARGO_X.getName(), BOLERO.getName(), ESSDOCS.getName()))
                .eblProviderCodes(List.of(WAVE_BL.getCode(), CARGO_X.getCode(), BOLERO.getCode(), ESSDOCS.getCode()))
                .build());
        availableEblProviders.add(CarrierEblProvider.builder()
                .carrierScac("TC03")
                .eblProviders(List.of(WAVE_BL.getName(), CARGO_X.getName(), BOLERO.getName(), ESSDOCS.getName()))
                .eblProviderCodes(List.of(WAVE_BL.getCode(), CARGO_X.getCode(), BOLERO.getCode(), ESSDOCS.getCode()))
                .build());

        return availableEblProviders;
    }
}
