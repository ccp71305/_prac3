package com.inttra.mercury.cam.excel.supply;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.helper.ErrorString;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.model.CarrierService;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.service.external.CarrierServiceServiceClient;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.excel.ExcelErrorMessages;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import com.inttra.mercury.cam.excel.TradeLaneExtractor;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.RatedWeeklyQuantity;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import org.apache.commons.lang3.StringUtils;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import static com.inttra.atlantida.helper.ErrorString.wrap;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.INVALID_CARRIER_SERVICE;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.INVALID_CARRIER_SERVICE_FOR_TRADELANE;
import static java.util.stream.Collectors.toList;

@Singleton
public class ExcelRowToSupplyMapper {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private static final String INVALID_PORT_OF_LOAD = "Invalid port of load.";
    private final NetworkParticipantServiceClient networkParticipantClient;
    private final CarrierServiceServiceClient carrierServiceServiceClient;
    private final GeographyClient geographyClient;
    private final TradeLaneExtractor tradeLaneExtractor;

    @Inject
    public ExcelRowToSupplyMapper(NetworkParticipantServiceClient networkParticipantClient, CarrierServiceServiceClient carrierServiceServiceClient, GeographyClient geographyClient, TradeLaneExtractor tradeLaneExtractor) {
        this.networkParticipantClient = networkParticipantClient;
        this.carrierServiceServiceClient = carrierServiceServiceClient;
        this.geographyClient = geographyClient;
        this.tradeLaneExtractor = tradeLaneExtractor;
    }

    public ProcessedRecord<MultiSupply> convert(TenantContext context, ProcessedRecord<SupplyExcelRow> supplyRow) {
        MultiSupply multiSupply = new MultiSupply();
        SupplyDetails details = new SupplyDetails();
        List<ErrorString> errors = supplyRow.getErrors();

        final Integer globalParticipantId = context.getGlobalParticipantId();

        SupplyExcelRow supplyExcelRow = supplyRow.getBean();
        setCarrier(supplyExcelRow, details, errors);

        Integer carrierParticipantId = details.getCarrierParticipantId();
        if (carrierParticipantId != null) {
            String portOfLoadCode = supplyExcelRow.getPortOfLoadCode();
            details.setSupplyBy(portOfLoadCode == null ? SupplyBy.SERVICE : SupplyBy.PORT);
            Optional<Integer> portLocationId = getPortOfLoadId(portOfLoadCode, errors);

            Optional<String> tradeLaneOptional = setTradeLane(details, supplyExcelRow, errors);
            Optional<CarrierService> carrierServiceOptional = setCarrierService(details, supplyExcelRow, errors);
            if (tradeLaneOptional.isPresent() && carrierServiceOptional.isPresent()) {
                String tradeLane = tradeLaneOptional.get();
                CarrierService carrierService = carrierServiceOptional.get();
                String tradeLaneTextual = supplyExcelRow.getTradeLane();
                checkServiceBelongsToTradeLane(carrierParticipantId, tradeLane, carrierService, tradeLaneTextual, errors);
            }

            List<RatedWeeklyQuantity> ratedWeeklyQuantities = getWeeklyQuantities(supplyExcelRow, portLocationId.orElse(null));

            setContract(globalParticipantId, details, supplyExcelRow);
            details.setComments(supplyExcelRow.getComments());
            multiSupply.setDetails(details);
            multiSupply.setSupplies(ratedWeeklyQuantities);

            Set<ConstraintViolation<MultiSupply>> constraintViolations = validator.validate(multiSupply);
            constraintViolations.forEach(constraintViolation ->
                    errors.add(wrap(constraintViolation.getMessage())));
        }

        return new ProcessedRecord<>(supplyRow.getRowIndex(), multiSupply, errors);
    }

    private void checkServiceBelongsToTradeLane(Integer carrierParticipantId, String tradeLane, CarrierService carrierService, String tradeLaneTextual, List<ErrorString> errors) {
        List<CarrierService> servicesByTradeLane = carrierServiceServiceClient.findServicesBy(carrierParticipantId, null, null, tradeLane, null);
        if (servicesByTradeLane != null) {
            boolean serviceBelongsToTradeLane = servicesByTradeLane.stream()
                    .map(CarrierService::getId)
                    .anyMatch(carrierServiceId -> Objects.equals(carrierServiceId, carrierService.getId()));
            if (!serviceBelongsToTradeLane) {
                errors.add(wrap(INVALID_CARRIER_SERVICE_FOR_TRADELANE, tradeLaneTextual));
            }
        }
    }

    private Optional<String> setTradeLane(SupplyDetails details, SupplyExcelRow supplyExcelRow, List<ErrorString> errors) {
        Optional<String> tradeLane = tradeLaneExtractor.extract(supplyExcelRow.getTradeLane(), errors);
        tradeLane.ifPresent(details::setTradeLane);
        return tradeLane;
    }

    private Optional<Integer> getPortOfLoadId(String portOfLoadCode, List<ErrorString> errors) {
        if (portOfLoadCode != null) {
            Optional<Geography> byUnlocCode = geographyClient.getByUnlocCode(portOfLoadCode);
            if (byUnlocCode.isPresent()) {
                int locationId = byUnlocCode.get().getLocationId();
                return Optional.of(locationId);
            } else {
                errors.add(wrap(INVALID_PORT_OF_LOAD));
            }
        }
        return Optional.empty();
    }

    private List<RatedWeeklyQuantity> getWeeklyQuantities(SupplyExcelRow supplyExcelRow, Integer portOfLoadId) {
        return supplyExcelRow.getWeeklyQuantities().stream()
                .map(rateTypeWeekQty -> getRatedWeeklyQuantity(portOfLoadId, rateTypeWeekQty))
                .collect(toList());
    }

    private RatedWeeklyQuantity getRatedWeeklyQuantity(Integer locationId, SupplyExcelRow.RateTypeWeekQty rateTypeWeekQty) {
        RatedWeeklyQuantity ratedWeeklyQuantity = new RatedWeeklyQuantity();
        ratedWeeklyQuantity.setPortLocationId(locationId);
        ratedWeeklyQuantity.setYearAndWeek(rateTypeWeekQty.getYearAndWeek());
        ratedWeeklyQuantity.setTeuQuantity(rateTypeWeekQty.getQty());
        ratedWeeklyQuantity.setRateType(rateTypeWeekQty.getRateType());
        return ratedWeeklyQuantity;
    }

    private void setContract(Integer globalParticipantId, SupplyDetails details, SupplyExcelRow supplyExcelRow) {
        String contractId = Contract.constructPrimaryKey(globalParticipantId, supplyExcelRow.getContractNumber(),
                supplyExcelRow.getContractFrom(), supplyExcelRow.getContractTo());
        details.setContractId(contractId);
    }

    private Optional<CarrierService> setCarrierService(SupplyDetails details, SupplyExcelRow supplyExcelRow, List<ErrorString> errors) {
        String carrierServiceName = supplyExcelRow.getCarrierServiceName();
        if (StringUtils.isBlank(carrierServiceName)) {
            errors.add(wrap(INVALID_CARRIER_SERVICE, supplyExcelRow.getCarrierScac()));
            return Optional.empty();
        }
        List<CarrierService> carrierServices = carrierServiceServiceClient.findServicesBy(details.getCarrierParticipantId(), null, null, null, carrierServiceName);
        if (carrierServices != null && !carrierServices.isEmpty()) {
            CarrierService service = carrierServices.get(0);
            details.setServiceId(service.getId());
            details.setServiceName(service.getName());
            return Optional.of(service);
        } else {
            errors.add(wrap(INVALID_CARRIER_SERVICE, supplyExcelRow.getCarrierScac()));
        }
        return Optional.empty();
    }

    private void setCarrier(SupplyExcelRow supplyExcelRow, SupplyDetails details, List<ErrorString> errors) {
        Optional<NetworkParticipant> carrierOptional = networkParticipantClient.findNetworkParticipantByScac(supplyExcelRow.getCarrierScac());
        if (carrierOptional.isPresent()) {
            details.setCarrierParticipantId(carrierOptional.get().getId());
        } else {
            errors.add(wrap(ExcelErrorMessages.CARRIER_SCAC_INVALID, supplyExcelRow.getCarrierScac()));
        }
    }
}
