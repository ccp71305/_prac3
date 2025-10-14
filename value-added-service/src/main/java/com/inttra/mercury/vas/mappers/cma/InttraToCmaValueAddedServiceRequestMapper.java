package com.inttra.mercury.vas.mappers.cma;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.mappers.InttraToCarrierValueAddedServiceRequestMapper;
import com.inttra.mercury.vas.model.cma.Cargo;
import com.inttra.mercury.vas.model.cma.CmaValueAddedServiceRequest;
import com.inttra.mercury.vas.model.cma.constants.Channel;
import com.inttra.mercury.vas.model.cma.constants.HaulageMode;
import com.inttra.mercury.vas.model.cma.constants.Locale;
import com.inttra.mercury.vas.model.cma.constants.MovementType;
import com.inttra.mercury.vas.model.cma.constants.VolumeUom;
import com.inttra.mercury.vas.model.cma.constants.WeightUom;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.vas.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.vas.networkservices.participant.model.ParticipantIdentifier;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class InttraToCmaValueAddedServiceRequestMapper implements InttraToCarrierValueAddedServiceRequestMapper<CmaValueAddedServiceRequest> {
    private static final LocalTime LOCAL_START_OF_DAY = LocalTime.of(0, 0, 0, 0);
    private final NetworkParticipantClient networkParticipantClient;

    @Inject
    public InttraToCmaValueAddedServiceRequestMapper(NetworkParticipantClient networkParticipantClient) {
        this.networkParticipantClient = networkParticipantClient;
    }

    /**
     * Maps INTTRA's Value Added Service Request to CMA's Value Added Service Request request
     *
     * @param inttraValueAddedServiceRequest Validated INTTRA VAS request
     * @return CMA VAS Request
     */
    @Override
    public CmaValueAddedServiceRequest mapRequest(ValueAddedServiceRequest inttraValueAddedServiceRequest, InttraPrincipal actor) {
        LocalDateTime startDateTime = LocalDateTime.now();
        try {
            if (inttraValueAddedServiceRequest == null) {
                throw new WebApplicationException("Request cannot be null", Response.Status.BAD_REQUEST);
            }
            CmaValueAddedServiceRequest cmaValueAddedServiceRequest = new CmaValueAddedServiceRequest();
            mapCompany(inttraValueAddedServiceRequest, cmaValueAddedServiceRequest);
            mapPlaceOfReceipt(inttraValueAddedServiceRequest, cmaValueAddedServiceRequest);
            mapPortOfLoading(inttraValueAddedServiceRequest, cmaValueAddedServiceRequest);
            mapPortOfDischarge(inttraValueAddedServiceRequest, cmaValueAddedServiceRequest);
            mapPlaceOfDelivery(inttraValueAddedServiceRequest, cmaValueAddedServiceRequest);
            mapImportMovementType(inttraValueAddedServiceRequest, cmaValueAddedServiceRequest);
            mapImportHaulageMode(inttraValueAddedServiceRequest, cmaValueAddedServiceRequest);
            mapExportMovementType(inttraValueAddedServiceRequest, cmaValueAddedServiceRequest);
            mapExportHaulageMode(inttraValueAddedServiceRequest, cmaValueAddedServiceRequest);
            mapDepartureDate(inttraValueAddedServiceRequest, cmaValueAddedServiceRequest);
            mapLocale(inttraValueAddedServiceRequest, cmaValueAddedServiceRequest);
            mapChannel(inttraValueAddedServiceRequest, cmaValueAddedServiceRequest);
            mapCargoes(inttraValueAddedServiceRequest, cmaValueAddedServiceRequest);
            return cmaValueAddedServiceRequest;
        } finally {
            LocalDateTime endDateTime = LocalDateTime.now();
            log.debug("Mapping INTTRA VAS Request to CMA VAS Request took {} ms", ChronoUnit.MILLIS.between(startDateTime, endDateTime));
        }
    }

    private void mapCompany(ValueAddedServiceRequest inttraValueAddedServiceRequest, CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        NetworkParticipant networkParticipant = networkParticipantClient.getByScacCode(inttraValueAddedServiceRequest.getScacCode());
        if (networkParticipant == null) {
            throw new WebApplicationException(String.format("Network Participant not found for scac code %s", inttraValueAddedServiceRequest.getScacCode()), Response.Status.BAD_REQUEST);
        } else if (networkParticipant.getIdentifier() == null || networkParticipant.getIdentifier().isEmpty()) {
            throw new WebApplicationException(String.format("Network Participant is missing identifiers for scac code %s", inttraValueAddedServiceRequest.getScacCode()), Response.Status.BAD_REQUEST);
        }
        String cmaShippingId = networkParticipant.getIdentifier()
                .stream()
                .filter(id -> "externalCompanyId".equals(id.getType()))
                .findFirst()
                .map(ParticipantIdentifier::getValue)
                .orElse(null);
        if (cmaShippingId == null) {
            throw new WebApplicationException(String.format("Could not find externalCompanyId for scac code %s", inttraValueAddedServiceRequest.getScacCode()), Response.Status.BAD_REQUEST);
        }
        cmaValueAddedServiceRequest.setShippingCompany(cmaShippingId);
    }

    private void mapPlaceOfReceipt(ValueAddedServiceRequest inttraValueAddedServiceRequest, CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        cmaValueAddedServiceRequest.setPlaceOfReceipt(inttraValueAddedServiceRequest.getPlaceOfReceipt());
    }

    private void mapPortOfLoading(ValueAddedServiceRequest inttraValueAddedServiceRequest, CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        cmaValueAddedServiceRequest.setPortOfLoading(inttraValueAddedServiceRequest.getPortOfLoad());
    }

    private void mapPortOfDischarge(ValueAddedServiceRequest inttraValueAddedServiceRequest, CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        cmaValueAddedServiceRequest.setPortOfDischarge(inttraValueAddedServiceRequest.getPortOfDischarge());
    }

    private void mapPlaceOfDelivery(ValueAddedServiceRequest inttraValueAddedServiceRequest, CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        cmaValueAddedServiceRequest.setPlaceOfDelivery(inttraValueAddedServiceRequest.getPlaceOfDelivery());
    }

    private void mapImportMovementType(ValueAddedServiceRequest inttraValueAddedServiceRequest, CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        if (inttraValueAddedServiceRequest.getMovementType() != null) {
            switch (inttraValueAddedServiceRequest.getMovementType()) {
                case DoorToDoor:
                case PortToDoor:
                    cmaValueAddedServiceRequest.setImportMovementType(MovementType.Door);
                    break;
                case DoorToPort:
                case PortToPort:
                    cmaValueAddedServiceRequest.setImportMovementType(MovementType.Port);
                    break;
            }
        }
    }

    private void mapImportHaulageMode(ValueAddedServiceRequest inttraValueAddedServiceRequest, CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        if (inttraValueAddedServiceRequest.getHaulage() != null) {
            switch (inttraValueAddedServiceRequest.getHaulage()) {
                case CarrierToCarrier:
                case MerchantToCarrier:
                    cmaValueAddedServiceRequest.setImportHaulageMode(HaulageMode.Carrier);
                    break;
                case CarrierToMerchant:
                case MerchantToMerchant:
                    cmaValueAddedServiceRequest.setImportHaulageMode(HaulageMode.Merchant);
                    break;
            }
        }
    }

    private void mapExportMovementType(ValueAddedServiceRequest inttraValueAddedServiceRequest, CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        if (inttraValueAddedServiceRequest.getMovementType() != null) {
            switch (inttraValueAddedServiceRequest.getMovementType()) {
                case DoorToPort:
                case DoorToDoor:
                    cmaValueAddedServiceRequest.setExportMovementType(MovementType.Door);
                    break;
                case PortToPort:
                case PortToDoor:
                    cmaValueAddedServiceRequest.setExportMovementType(MovementType.Port);
                    break;
            }
        }
    }

    private void mapExportHaulageMode(ValueAddedServiceRequest inttraValueAddedServiceRequest, CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        if (inttraValueAddedServiceRequest.getHaulage() != null) {
            switch (inttraValueAddedServiceRequest.getHaulage()) {
                case CarrierToCarrier:
                case CarrierToMerchant:
                    cmaValueAddedServiceRequest.setExportHaulageMode(HaulageMode.Carrier);
                    break;
                case MerchantToCarrier:
                case MerchantToMerchant:
                    cmaValueAddedServiceRequest.setExportHaulageMode(HaulageMode.Merchant);
                    break;
            }
        }
    }

    private void mapDepartureDate(ValueAddedServiceRequest inttraValueAddedServiceRequest, CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        if (inttraValueAddedServiceRequest.getDepartureDate() != null) {
            LocalDate localDepartureDate = LocalDate.parse(inttraValueAddedServiceRequest.getDepartureDate(), DateTimeFormatter.ISO_DATE);
            ZonedDateTime zonedDepartureDateTime = ZonedDateTime.of(localDepartureDate, LOCAL_START_OF_DAY, ZoneId.of("UTC"));
            cmaValueAddedServiceRequest.setDepartureDate(zonedDepartureDateTime.format(DateTimeFormatter.ISO_INSTANT));
        }
    }

    private void mapLocale(ValueAddedServiceRequest inttraValueAddedServiceRequest, CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        com.inttra.mercury.vas.model.inttra.constants.Locale inttraLocale =
                (inttraValueAddedServiceRequest.getLocale() == null)
                        ? com.inttra.mercury.vas.model.inttra.constants.Locale.EN
                        : inttraValueAddedServiceRequest.getLocale();
        switch (inttraLocale) {
            case EN:
            case EN_US:
                cmaValueAddedServiceRequest.setLocale(Locale.en_US);
                break;

            case ES:
                cmaValueAddedServiceRequest.setLocale(Locale.es_ES);
                break;

            case FR:
            case FR_FR:
                cmaValueAddedServiceRequest.setLocale(Locale.fr_FR);
                break;

            case PT:
                cmaValueAddedServiceRequest.setLocale(Locale.pt_PT);
                break;

            case ZH_DASH_CN:
            case ZH_DASH_HK:
            case ZH_DASH_TW:
            case ZH_UNDERSCORE_CN:
            case ZH_UNDERSCORE_HK:
            case ZH_UNDERSCORE_TW:
                cmaValueAddedServiceRequest.setLocale(Locale.zh_CN);
                break;

            default:
                cmaValueAddedServiceRequest.setLocale(Locale.en_US);
                break;
        }
    }

    private void mapChannel(ValueAddedServiceRequest inttraValueAddedServiceRequest, CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        cmaValueAddedServiceRequest.setChannel(Channel.BKG);
    }

    private void mapCargoes(ValueAddedServiceRequest inttraValueAddedServiceRequest, CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        if (inttraValueAddedServiceRequest.getContainers() != null) {
            cmaValueAddedServiceRequest.setCargoes(
                    inttraValueAddedServiceRequest.getContainers()
                            .stream()
                            .filter(Objects::nonNull)
                            .map(inttraContainer -> {
                                Cargo cargo = new Cargo();
                                cargo.setCommodityCode(inttraContainer.getHsCode());
                                //commented as part of moving to CMA VAS V2 ION-2755 
                                cargo.setHazardous(inttraContainer.isHazardous());
                                cargo.setOversize(inttraContainer.isOverSized());
                                //renamed as part of moving to CMA VAS V2 ION-2755 - start
                                cargo.setReefer(inttraContainer.isRefrigerated());
                                cargo.setShipperOwnedContainer(inttraContainer.isShipperOwned());
                                cargo.setNumberOfPackages(inttraContainer.getQuantity());
                                //renamed as part of moving to CMA VAS V2 ION-2755 - end
                                cargo.setTotalNetWeight(inttraContainer.getTotalNetWeight());

                                //renamed as part of moving to CMA VAS V2 ION-2755
                                cargo.setWeightUom(mapCmaWeightUom(inttraContainer.getTotalNetWeightUom()));
                                cargo.setVolume(inttraContainer.getTotalVolume());

                                //renamed as part of moving to CMA VAS V2 ION-2755
                                cargo.setVolumeUom(mapCmaVolumeUom(inttraContainer.getTotalVolumeUom()));
                                ////added as part of moving to CMA VAS V2 ION-2755
                                cargo.setEquipmentIsoCode(inttraContainer.getIsoCode());
                                return cargo;
                            })
                            .collect(Collectors.toList())
            );
        }
    }

    private WeightUom mapCmaWeightUom(com.inttra.mercury.vas.model.inttra.constants.WeightUom inttraWeightUom) {
        WeightUom cmaWeightUom = null;
        if (inttraWeightUom != null) {
            if (inttraWeightUom == com.inttra.mercury.vas.model.inttra.constants.WeightUom.KG){
                cmaWeightUom = WeightUom.KG;
            } else if (inttraWeightUom == com.inttra.mercury.vas.model.inttra.constants.WeightUom.LBS){
                cmaWeightUom = WeightUom.LB;
            }
        }
        return cmaWeightUom;
    }

    private VolumeUom mapCmaVolumeUom(com.inttra.mercury.vas.model.inttra.constants.VolumeUom inttraVolumeUom) {
        VolumeUom cmaVolumeUom = null;
        if (inttraVolumeUom != null) {
            if(inttraVolumeUom == com.inttra.mercury.vas.model.inttra.constants.VolumeUom.CBM){
                cmaVolumeUom = VolumeUom.CM;
            } else if (inttraVolumeUom == com.inttra.mercury.vas.model.inttra.constants.VolumeUom.CFT){
                cmaVolumeUom = VolumeUom.CF;
            }
        }
        return cmaVolumeUom;
    }

}
