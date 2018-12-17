package com.inttra.mercury.cam.excel.supply;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.model.CarrierService;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.TradeLane;
import com.inttra.mercury.cam.core.service.external.CarrierServiceServiceClient;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.service.message.ErrorString;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.excel.ExcelErrorMessages;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.RatedWeeklyQuantity;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import org.apache.commons.lang3.StringUtils;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.inttra.mercury.cam.core.service.message.ErrorString.wrap;
import static com.inttra.mercury.cam.excel.supply.SupplyRecordParser.CANNOT_GET_TRADE_LANE;
import static com.inttra.mercury.cam.excel.supply.SupplyRecordParser.INVALID_CARRIER_SERVICE;
import static java.util.stream.Collectors.toList;

@Singleton
public class ExcelRowToSupplyMapper {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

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

    public ProcessedRecord<MultiSupply> convert(TenantContext context, ProcessedRecord<SupplyExcelRow> supplyRow) {
        MultiSupply multiSupply = new MultiSupply();
        SupplyDetails details = new SupplyDetails();
        List<ErrorString> errors = supplyRow.getErrors();

        final Integer globalParticipantId = context.getGlobalParticipantId();

        SupplyExcelRow supplyExcelRow = supplyRow.getBean();
        setCarrier(supplyExcelRow, details, errors);

        if (details.getCarrierParticipantId() != null) {
            String portOfLoadCode = supplyExcelRow.getPortOfLoadCode();
            details.setSupplyBy(portOfLoadCode == null ? SupplyBy.SERVICE : SupplyBy.PORT);
            Optional<Integer> portLocationId = getPortOfLoadId(portOfLoadCode, errors);

            setCarrierService(details, portLocationId.orElse(null), supplyExcelRow, errors);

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

    private void setCarrierService(SupplyDetails details, Integer portLocationId, SupplyExcelRow supplyExcelRow, List<ErrorString> errors) {
        String carrierServiceName = supplyExcelRow.getCarrierServiceName();
        if (StringUtils.isBlank(carrierServiceName)) {
            errors.add(wrap(INVALID_CARRIER_SERVICE, supplyExcelRow.getCarrierScac()));
        }
        List<CarrierService> carrierServices = carrierServiceServiceClient.findServicesBy(details.getCarrierParticipantId(), null, null, null, carrierServiceName);
        if (!carrierServices.isEmpty()) {
            CarrierService service = carrierServices.get(0);
            details.setServiceId(service.getId());
            details.setServiceName(service.getName());

            Optional<TradeLane> tradeLaneOptional = carrierServiceServiceClient.getTradeLane(service.getId(), portLocationId);
            if (tradeLaneOptional.isPresent()) {
                details.setTradeLane(tradeLaneOptional.get().getKey());
            } else {
                errors.add(wrap(CANNOT_GET_TRADE_LANE, supplyExcelRow.getPortOfLoadCode(), supplyExcelRow.getCarrierServiceName()));
            }
        } else {
            errors.add(wrap(INVALID_CARRIER_SERVICE, supplyExcelRow.getCarrierScac()));
        }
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
