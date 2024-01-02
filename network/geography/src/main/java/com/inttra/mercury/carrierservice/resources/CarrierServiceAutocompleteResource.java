package com.inttra.mercury.carrierservice.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.carrierservice.model.CarrierServiceAutocomplete;
import com.inttra.mercury.carrierservice.services.CarrierServiceAutocompleteService;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@Singleton
@Path("/carrier/service-autocomplete")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CarrierServiceAutocompleteResource {

    private final CarrierServiceAutocompleteService carrierServiceAutocompleteService;

    @Inject
    public CarrierServiceAutocompleteResource(CarrierServiceAutocompleteService carrierServiceAutocompleteService) {
        this.carrierServiceAutocompleteService = carrierServiceAutocompleteService;
    }

    @GET
    @Timed
    public List<CarrierServiceAutocomplete> getCarrierServiceAutocompletes() {
        return carrierServiceAutocompleteService.getCarrierServiceAutocompletes();
    }
}
