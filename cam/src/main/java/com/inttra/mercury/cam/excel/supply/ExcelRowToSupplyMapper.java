package com.inttra.mercury.cam.excel.supply;

import com.google.common.collect.ImmutableList;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.model.CarrierService;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.LocationFunction;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.service.external.CarrierServiceServiceClient;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.RatedWeeklyQuantity;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static com.inttra.mercury.cam.excel.supply.SupplyRecordParser.INVALID_CARRIER_SERVICE;

@Singleton
public class ExcelRowToSupplyMapper {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    public static final String CARRIER_CONNECTION_TYPE = "carrier";
    public static final String INVALID_PORT_OF_LOAD = "Invalid port of load.";
    private final NetworkParticipantServiceClient networkParticipantClient;
    private final CarrierServiceServiceClient carrierServiceServiceClient;
    private final GeographyClient geographyClient;

    @Inject
    public ExcelRowToSupplyMapper(NetworkParticipantServiceClient networkParticipantClient, CarrierServiceServiceClient carrierServiceServiceClient, GeographyClient geographyClient) {
        this.networkParticipantClient = networkParticipantClient;
        this.carrierServiceServiceClient = carrierServiceServiceClient;
        this.geographyClient = geographyClient;
    }

    public ProcessedRecord<MultiSupply> convert(InttraPrincipal inttraPrincipal, ProcessedRecord<SupplyExcelRow> supplyRow) {
        MultiSupply multiSupply = new MultiSupply();
        SupplyDetails details = new SupplyDetails();
        List<String> errors = new ArrayList<>();

        final Integer globalParticipantId = networkParticipantClient.getGlobalParticipantId(inttraPrincipal.getCompanyId());

        SupplyExcelRow supplyExcelRow = supplyRow.getBean();
        setCarrier(globalParticipantId, supplyExcelRow, details, errors);

        if (details.getCarrierParticipantId() != null) {
            String portOfLoadCode = supplyExcelRow.getPortOfLoadCode();
            details.setSupplyBy(portOfLoadCode == null ? SupplyBy.SERVICE : SupplyBy.PORT);
            details.setTradeLane(supplyExcelRow.getTradeLane());
            setCarrierService(details, supplyExcelRow, errors);

            List<RatedWeeklyQuantity> ratedWeeklyQuantities = getWeeklyQuantities(errors, supplyExcelRow, portOfLoadCode);

            setContract(globalParticipantId, details, supplyExcelRow, errors);

            multiSupply.setDetails(details);
            multiSupply.setSupplies(ratedWeeklyQuantities);

            Set<ConstraintViolation<MultiSupply>> constraintViolations = validator.validate(multiSupply);
            constraintViolations.forEach(constraintViolation ->
                    errors.add(constraintViolation.getPropertyPath() + " " + constraintViolation.getMessage()));
        }

        return new ProcessedRecord<>(supplyRow.getRowIndex(), multiSupply, errors);
    }

    private List<RatedWeeklyQuantity> getWeeklyQuantities(List<String> errors, SupplyExcelRow supplyExcelRow, String portOfLoadCode) {
        List<RatedWeeklyQuantity> ratedWeeklyQuantities = new ArrayList<>();
        if (portOfLoadCode != null) {
            Optional<Geography> byUnlocCode = geographyClient.getByUnlocCode(portOfLoadCode);
            if (byUnlocCode.isPresent() && isSeaport(byUnlocCode.get())) {
                int locationId = byUnlocCode.get().getLocationId();

                for (SupplyExcelRow.RateTypeWeekQty rateTypeWeekQty : supplyExcelRow.getWeeklyQuantities()) {
                    RatedWeeklyQuantity ratedWeeklyQuantity = getRatedWeeklyQuantity(locationId, rateTypeWeekQty);
                    ratedWeeklyQuantities.add(ratedWeeklyQuantity);
                }
            } else {
                errors.add(INVALID_PORT_OF_LOAD);
            }
        } else {
            for (SupplyExcelRow.RateTypeWeekQty rateTypeWeekQty : supplyExcelRow.getWeeklyQuantities()) {
                RatedWeeklyQuantity ratedWeeklyQuantity = getRatedWeeklyQuantity(null, rateTypeWeekQty);
                ratedWeeklyQuantities.add(ratedWeeklyQuantity);
            }
        }
        return ratedWeeklyQuantities;
    }

    private RatedWeeklyQuantity getRatedWeeklyQuantity(Integer locationId, SupplyExcelRow.RateTypeWeekQty rateTypeWeekQty) {
        RatedWeeklyQuantity ratedWeeklyQuantity = new RatedWeeklyQuantity();
        ratedWeeklyQuantity.setPortLocationId(locationId);
        ratedWeeklyQuantity.setYearAndWeek(rateTypeWeekQty.getYearAndWeek());
        ratedWeeklyQuantity.setTeuQuantity(rateTypeWeekQty.getQty());
        ratedWeeklyQuantity.setRateType(rateTypeWeekQty.getRateType());
        return ratedWeeklyQuantity;
    }

    private boolean isSeaport(Geography geography) {
        return geography.getFunctions() != null &&
                geography.getFunctions().stream()
                        .anyMatch(locationFunction -> locationFunction.getFunctionCode()
                                .equals(LocationFunction.Code.SEAPORT));
    }

    private void setContract(Integer globalParticipantId, SupplyDetails details, SupplyExcelRow supplyExcelRow, List<String> errors) {
        String contractId = Contract.constructPrimaryKey(globalParticipantId, supplyExcelRow.getContractNumber(),
                supplyExcelRow.getContractFrom(), supplyExcelRow.getContractTo());
        details.setContractId(contractId);
    }

    private void setCarrierService(SupplyDetails details, SupplyExcelRow supplyExcelRow, List<String> errors) {
        List<CarrierService> carrierServices = carrierServiceServiceClient.findServicesBy(details.getCarrierParticipantId(), null, null, null, supplyExcelRow.getCarrierServiceName());
        if (!carrierServices.isEmpty()) {
            CarrierService service = carrierServices.get(0);
            details.setServiceId(service.getId());
            details.setServiceName(service.getName());
        } else {
            errors.add(String.format(INVALID_CARRIER_SERVICE, supplyExcelRow.getCarrierScac()));
        }
    }

    private void setCarrier(Integer globalParticipantId, SupplyExcelRow supplyExcelRow, SupplyDetails details, List<String> errors) {
        Optional<NetworkParticipant> carrierOptional = networkParticipantClient.findNetworkParticipantByScac(supplyExcelRow.getCarrierScac());
        if (carrierOptional.isPresent()) {
            NetworkParticipant carrier = carrierOptional.get();
            Map<Integer, Boolean> connections = networkParticipantClient
                    .verifyConnectionBetweenParticipants(globalParticipantId, CARRIER_CONNECTION_TYPE, ImmutableList.of(carrier.getId()));
            if (connections.getOrDefault(carrier.getId(), false)) {
                details.setCarrierParticipantId(carrier.getId());
                details.setCarrierName(carrier.getName());
            } else {
                errors.add(String.format(SupplyRecordParser.CARRIER_SCAC_INVALID, supplyExcelRow.getCarrierScac()));
            }
        } else {
            errors.add(String.format(SupplyRecordParser.CARRIER_SCAC_INVALID, supplyExcelRow.getCarrierScac()));
        }
    }
}
