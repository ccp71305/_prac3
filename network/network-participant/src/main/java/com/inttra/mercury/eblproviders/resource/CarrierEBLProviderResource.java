package com.inttra.mercury.eblproviders.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.eblproviders.model.CarrierEblProvider;
import com.inttra.mercury.eblproviders.model.CarrierEblProviderInfo;
import com.inttra.mercury.eblproviders.service.CarrierEBLProviderConnectionService;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Singleton
@Path("/participants")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class CarrierEBLProviderResource {

        private final CarrierEBLProviderConnectionService carrierEBLProviderConnectionService;

        /**
         * Constructor for dependency injection using Google Guice
         * 
         * @param carrierEBLProviderConnectionService Service for carrier-eBL provider
         *                                            operations
         */
        @Inject
        public CarrierEBLProviderResource(
                        final CarrierEBLProviderConnectionService carrierEBLProviderConnectionService) {
                this.carrierEBLProviderConnectionService = carrierEBLProviderConnectionService;
        }

        @GET
        @Timed
        @Path("/carrier/eblproviders")
        public List<CarrierEblProvider> findAllCarrierEblProvider() {
                List<CarrierEblProvider> providers = carrierEBLProviderConnectionService
                                .getAllActiveCarrierEblProviders();
                log.debug("Retrieved {} active carrier eBL providers", providers.size());
                return providers;
        }

        @GET
        @Timed
        @Path("/carrier/eblprovidersinfo")
        public List<CarrierEblProviderInfo> findAllCarrierEblProviderInfo() {
                List<CarrierEblProviderInfo> providers = carrierEBLProviderConnectionService
                                .getAllActiveCarrierEblProvidersInfo();
                log.debug("Retrieved {} active carrier eBL providers with info structure", providers.size());
                return providers;
        }
}
