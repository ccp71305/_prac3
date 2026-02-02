package com.inttra.mercury.eblproviders.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.eblproviders.model.CarrierEblProvider;
import com.inttra.mercury.eblproviders.model.CarrierEblProviderInfo;
import com.inttra.mercury.eblproviders.service.CarrierEBLProviderConnectionService;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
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
        private final NetworkParticipantReadService networkParticipantReadService;

        /**
         * Constructor for dependency injection using Google Guice
         * 
         * @param carrierEBLProviderConnectionService Service for carrier-eBL provider
         *                                            operations
         */
        @Inject
        public CarrierEBLProviderResource(
                        final CarrierEBLProviderConnectionService carrierEBLProviderConnectionService,
                        final NetworkParticipantReadService networkParticipantReadService) {
                this.carrierEBLProviderConnectionService = carrierEBLProviderConnectionService;
                this.networkParticipantReadService = networkParticipantReadService;     
        }

        @GET
        @Timed
        @Path("/carrier/eblproviders")
        @Deprecated
        public List<CarrierEblProvider> findAllCarrierEblProvider() {
                List<CarrierEblProvider> providers = carrierEBLProviderConnectionService
                                .getAllActiveCarrierEblProviders();
                log.debug("Retrieved {} active carrier eBL providers", providers.size());
                return providers;
        }


        @GET
        @Timed
        @Path("/carrier/eblprovidersinfo")
        public List<CarrierEblProviderInfo> findCarrierEblProviderInfo(
                        @NotNull @Positive @QueryParam("carrierNetworkParticipantId") Long carrierNetworkParticipantId) {
                networkParticipantReadService
                                .validateAndGetCarrierNetworkParticipant(carrierNetworkParticipantId);
                return carrierEBLProviderConnectionService
                                .findCarrierEblProvidersInfo(carrierNetworkParticipantId);        
        }
}
