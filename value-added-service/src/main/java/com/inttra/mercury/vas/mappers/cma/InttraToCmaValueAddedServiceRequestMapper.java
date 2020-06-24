package com.inttra.mercury.vas.mappers.cma;

import com.google.inject.Inject;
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
import com.inttra.mercury.vas.model.inttra.constants.Haulage;
import com.inttra.mercury.vas.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.vas.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.vas.networkservices.participant.model.ParticipantIdentifier;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class InttraToCmaValueAddedServiceRequestMapper implements InttraToCarrierValueAddedServiceRequestMapper<CmaValueAddedServiceRequest> {
    private final static LocalTime LOCAL_START_OF_DAY = LocalTime.of(0, 0, 0,0);
    private static final Map<String, Locale> INTTRA_TO_CMA_LOCALE_MAP = Map.of(
            com.inttra.mercury.vas.model.inttra.constants.Locale.EN.name(), Locale.en_US,
            com.inttra.mercury.vas.model.inttra.constants.Locale.ES.name(), Locale.es_ES,
            com.inttra.mercury.vas.model.inttra.constants.Locale.FR.name(), Locale.fr_FR,
            com.inttra.mercury.vas.model.inttra.constants.Locale.PT.name(), Locale.pt_PT,
            com.inttra.mercury.vas.model.inttra.constants.Locale.ZH_DASH_CN.name(), Locale.zh_CN,
            com.inttra.mercury.vas.model.inttra.constants.Locale.ZH_DASH_HK.name(), Locale.zh_CN,
            com.inttra.mercury.vas.model.inttra.constants.Locale.ZH_DASH_TW.name(), Locale.zh_CN,
            com.inttra.mercury.vas.model.inttra.constants.Locale.ZH_UNDERSCORE_CN.name(), Locale.zh_CN,
            com.inttra.mercury.vas.model.inttra.constants.Locale.ZH_UNDERSCORE_HK.name(), Locale.zh_CN,
            com.inttra.mercury.vas.model.inttra.constants.Locale.ZH_UNDERSCORE_TW.name(), Locale.zh_CN
    );

    private static final Map<String, WeightUom> INTTRA_TO_CMA_WEIGHT_UOM_MAP = Map.of(
            com.inttra.mercury.vas.model.inttra.constants.WeightUom.KG.name(), WeightUom.KG,
            com.inttra.mercury.vas.model.inttra.constants.WeightUom.LBS.name(), WeightUom.LB
    );

    private static final Map<String, com.inttra.mercury.vas.model.cma.constants.VolumeUom> INTTRA_TO_CMA_VOLUME_UOM_MAP = Map.of(
            com.inttra.mercury.vas.model.inttra.constants.VolumeUom.CBM.name(), VolumeUom.CM,
            com.inttra.mercury.vas.model.inttra.constants.VolumeUom.CFT.name(), VolumeUom.CF
    );

    private final NetworkParticipantClient networkParticipantClient;

    @Inject
    public InttraToCmaValueAddedServiceRequestMapper(NetworkParticipantClient networkParticipantClient) {
        this.networkParticipantClient = networkParticipantClient;
    }

    /**
     * Maps INTTRA's Value Added Service Request to CMA's Value Added Service Request request
     * @param inttraValueAddedServiceRequest Validated INTTRA VAS request
     * @return CMA VAS Request
     */
    @Override
    public CmaValueAddedServiceRequest mapRequest(ValueAddedServiceRequest inttraValueAddedServiceRequest) {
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
    }

    private void mapCompany(ValueAddedServiceRequest inttraValueAddedServiceRequest,  CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        NetworkParticipant networkParticipant = networkParticipantClient.getByScacCode(inttraValueAddedServiceRequest.getScacCode());
        if (networkParticipant == null) {
            throw new WebApplicationException(String.format("Network Participant not found for scac code %s", inttraValueAddedServiceRequest.getScacCode()), Response.Status.BAD_REQUEST);
        } else if ( networkParticipant.getIdentifier() == null || networkParticipant.getIdentifier() .isEmpty()) {
            throw new WebApplicationException(String.format("Network Participant is missing identifiers for scac code %s", inttraValueAddedServiceRequest.getScacCode()), Response.Status.BAD_REQUEST);
        }
        String cmaShippingId = networkParticipant.getIdentifier()
                .stream()
                .filter(id -> id.getType().equals("externalCompanyId"))
                .findFirst()
                .map(ParticipantIdentifier::getValue)
                .orElse(null);
        if (cmaShippingId == null) {
            throw new WebApplicationException(String.format("Could not find externalCompanyId for scac code %s", inttraValueAddedServiceRequest.getScacCode()), Response.Status.BAD_REQUEST);
        }
        cmaValueAddedServiceRequest.setShippingCompany(cmaShippingId);
    }

    private void mapPlaceOfReceipt(ValueAddedServiceRequest inttraValueAddedServiceRequest,  CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        cmaValueAddedServiceRequest.setPlaceOfReceipt( inttraValueAddedServiceRequest.getPlaceOfReceipt());
    }

    private void mapPortOfLoading(ValueAddedServiceRequest inttraValueAddedServiceRequest,  CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        cmaValueAddedServiceRequest.setPortOfLoading( inttraValueAddedServiceRequest.getPortOfLoad());
    }

    private void mapPortOfDischarge(ValueAddedServiceRequest inttraValueAddedServiceRequest,  CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        cmaValueAddedServiceRequest.setPortOfDischarge( inttraValueAddedServiceRequest.getPortOfDischarge());
    }

    private void mapPlaceOfDelivery(ValueAddedServiceRequest inttraValueAddedServiceRequest,  CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        cmaValueAddedServiceRequest.setPlaceOfDelivery( inttraValueAddedServiceRequest.getPlaceOfDelivery());
    }

    private void mapImportMovementType(ValueAddedServiceRequest inttraValueAddedServiceRequest,  CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        if (inttraValueAddedServiceRequest.getMovementType() != null) {
            switch (com.inttra.mercury.vas.model.inttra.constants.MovementType.valueOf(inttraValueAddedServiceRequest.getMovementType())) {
                case DOOR_DOOR:
                case PORT_DOOR:
                    cmaValueAddedServiceRequest.setImportMovementType(MovementType.Door);
                    break;
                case DOOR_PORT:
                case PORT_PORT:
                    cmaValueAddedServiceRequest.setImportMovementType(MovementType.Port);
                    break;
            }
        }
    }

    private void mapImportHaulageMode(ValueAddedServiceRequest inttraValueAddedServiceRequest,  CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        if (inttraValueAddedServiceRequest.getHaulage() != null) {
            switch (Haulage.valueOf(inttraValueAddedServiceRequest.getHaulage())) {
                case CARRIER_CARRIER:
                case MERCHANT_CARRIER:
                    cmaValueAddedServiceRequest.setImportHaulageMode(HaulageMode.Carrier);
                    break;
                case CARRIER_MERCHANT:
                case MERCHANT_MERCHANT:
                    cmaValueAddedServiceRequest.setImportHaulageMode(HaulageMode.Merchant);
                    break;
            }
        }
    }

    private void mapExportMovementType(ValueAddedServiceRequest inttraValueAddedServiceRequest,  CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        if (inttraValueAddedServiceRequest.getMovementType() != null) {
            switch (com.inttra.mercury.vas.model.inttra.constants.MovementType.valueOf(inttraValueAddedServiceRequest.getMovementType())) {
                case DOOR_PORT:
                case DOOR_DOOR:
                    cmaValueAddedServiceRequest.setExportMovementType(MovementType.Door);
                    break;
                case PORT_PORT:
                case PORT_DOOR:
                    cmaValueAddedServiceRequest.setExportMovementType(MovementType.Port);
                    break;
            }
        }
    }

    private void mapExportHaulageMode(ValueAddedServiceRequest inttraValueAddedServiceRequest,  CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        if (inttraValueAddedServiceRequest.getHaulage() != null) {
            switch (Haulage.valueOf(inttraValueAddedServiceRequest.getHaulage())) {
                case CARRIER_CARRIER:
                case CARRIER_MERCHANT:
                    cmaValueAddedServiceRequest.setExportHaulageMode(HaulageMode.Carrier);
                    break;
                case MERCHANT_CARRIER:
                case MERCHANT_MERCHANT:
                    cmaValueAddedServiceRequest.setExportHaulageMode(HaulageMode.Merchant);
                    break;
            }
        }
    }

    private void mapDepartureDate(ValueAddedServiceRequest inttraValueAddedServiceRequest,  CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        if (inttraValueAddedServiceRequest.getDepartureDate() != null) {
            LocalDate localDepartureDate = LocalDate.parse(inttraValueAddedServiceRequest.getDepartureDate(), DateTimeFormatter.ISO_DATE);
            ZonedDateTime zonedDepartureDateTime = ZonedDateTime.of(localDepartureDate, LOCAL_START_OF_DAY, ZoneId.of("UTC"));
            cmaValueAddedServiceRequest.setDepartureDate(zonedDepartureDateTime.format(DateTimeFormatter.ISO_INSTANT));
        }
    }

    private void mapLocale(ValueAddedServiceRequest inttraValueAddedServiceRequest,  CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        Locale cmaLocale = INTTRA_TO_CMA_LOCALE_MAP.get(inttraValueAddedServiceRequest.getLocale());
        if (cmaLocale == null) {
            log.warn("INTTRA Locale '{}' could not be mapped. Defaulting to English", inttraValueAddedServiceRequest.getLocale());
            cmaLocale = com.inttra.mercury.vas.model.cma.constants.Locale.en_US;
        }
        cmaValueAddedServiceRequest.setLocale(cmaLocale);
    }

    private void mapChannel(ValueAddedServiceRequest inttraValueAddedServiceRequest,  CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        cmaValueAddedServiceRequest.setChannel(Channel.BKG);
    }

    private void mapCargoes(ValueAddedServiceRequest inttraValueAddedServiceRequest,  CmaValueAddedServiceRequest cmaValueAddedServiceRequest) {
        if (inttraValueAddedServiceRequest.getContainers() != null) {
            cmaValueAddedServiceRequest.setCargoes(
                    inttraValueAddedServiceRequest.getContainers()
                            .stream()
                            .filter(Objects::nonNull)
                            .map(inttraContainer -> {
                                Cargo cargo = new Cargo();
                                cargo.setCommodityCode(inttraContainer.getHsCode());
                                cargo.setEquipmentSizeType(inttraContainer.getIsoCode());
                                cargo.setHazardous(inttraContainer.isHazardous());
                                cargo.setOversize(inttraContainer.isOverSized());
                                cargo.setRefrigerated(inttraContainer.isRefrigerated());
                                cargo.setShipperOwned(inttraContainer.isShipperOwned());
                                cargo.setQuantity(inttraContainer.getQuantity());
                                cargo.setTotalNetWeight(inttraContainer.getTotalNetWeight());
                                if (inttraContainer.getTotalNetWeightUom() != null) {
                                    cargo.setUomWeight(INTTRA_TO_CMA_WEIGHT_UOM_MAP.get(inttraContainer.getTotalNetWeightUom()));
                                }
                                cargo.setVolume(inttraContainer.getTotalVolume());
                                if (inttraContainer.getTotalVolumeUom() != null) {
                                    cargo.setUomVolume(INTTRA_TO_CMA_VOLUME_UOM_MAP.get(inttraContainer.getTotalVolumeUom()));
                                }
                                return cargo;
                            })
                            .collect(Collectors.toList())
            );
        }
    }
}
