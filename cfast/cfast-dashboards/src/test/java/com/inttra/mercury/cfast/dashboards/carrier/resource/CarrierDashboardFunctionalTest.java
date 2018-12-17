package com.inttra.mercury.cfast.dashboards.carrier.resource;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cfast.dashboards.TestFixture;
import com.inttra.mercury.cfast.dashboards.carrier.model.CarrierSummary;
import com.inttra.mercury.cfast.dashboards.carrier.model.ContractSummary;
import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocation;
import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;
import com.inttra.mercury.cfast.dashboards.util.NumberUtils;
import com.inttra.mercury.cfast.ddbmodel.Allocation;
import com.inttra.mercury.cfast.ddbmodel.Audit;
import com.inttra.mercury.cfast.ddbmodel.Contract;
import com.inttra.mercury.cfast.ddbmodel.Forecast;
import com.inttra.mercury.cfast.ddbmodel.MqcType;
import com.inttra.mercury.cfast.ddbmodel.RateType;
import com.inttra.mercury.cfast.ddbmodel.Seaport;
import com.inttra.mercury.cfast.ddbmodel.Supply;
import com.inttra.mercury.cfast.ddbmodel.SupplyBy;
import com.inttra.mercury.cfast.ddbmodel.SupplyDetails;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.Rule;
import org.junit.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static com.inttra.mercury.cfast.dashboards.carrier.resource.TestUtil.executeRequest;
import static com.inttra.mercury.cfast.dashboards.carrier.resource.TestUtil.toJson;
import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;

public class CarrierDashboardFunctionalTest extends TestFixture {

    private static final LocalDate CONTRACT_START_DATE = LocalDate.of(2017, 1, 18);
    private static final LocalDate CONTRACT_END_DATE = LocalDate.of(2018, 1, 18);
    private static final LocalDateTime AUDIT_TIME = LocalDateTime.parse("2018-01-18T10:15:30.00");
    private static final String FORECAST_ID = "832";
    private static final int YEAR_AND_WEEK = 201805;
    private static final int CARRIER_ID = 322;
    private static final int SERVICE_ID = 946;
    private static final String TRADE_LANE = "AS-AF";
    private static final String CONTRACT_ID = "932";
    private static final int PRECISION = 0;

    @Rule
    public final ResourceTestRule resource = ResourceTestRule.builder()
            .setTestContainerFactory(SocketUtils.createTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(injector.getInstance(CarrierDashboardResource.class))
            .build();

    @Test
    public void shouldReturnCarrierSummaries() {
        //given
        final Contract contract1 = createContract(500);
        final Contract contract2 = createContract(600);
        final Supply supply1 = createSupply(100, CARRIER_ID, SERVICE_ID, TRADE_LANE, contract1.getUniqueId());
        final Supply supply2 = createSupply(200, CARRIER_ID, SERVICE_ID, TRADE_LANE, contract2.getUniqueId());
        final Supply supply3 = createSupply(200, CARRIER_ID, SERVICE_ID + 1, TRADE_LANE, contract2.getUniqueId());
        final Allocation allocation1 = createAllocation(supply1, 40, 30);
        final Allocation allocation2 = createAllocation(supply2, 20, 35);
        processData(contract1, contract2, supply1, supply2, supply3, allocation1, allocation2);

        //when
        HttpResponse response = executeRequest(() -> resource.target("/carriers")
                .queryParam("carrierId", CARRIER_ID)
                .queryParam("serviceId", SERVICE_ID)
                .request()
                .header("Authorization", "Bearer TOKEN")
                .get());

        //then
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo(toJson(
                Collections.singletonList(
                        createCarrierSummary(
                                supply1.getTeuQuantity() + supply2.getTeuQuantity(),
                                allocation1.getQuantity() + allocation2.getQuantity(),
                                (int) (allocation1.getBookedTeu() + allocation2.getBookedTeu()),
                                contract1.getContractLevelMqcs() + contract2.getContractLevelMqcs()
                        )
                )
        ));
    }

    @Test
    public void shouldReturnContractSummaries() {
        //given
        final Contract contract1 = createContract(500);
        final Contract contract2 = createContract(600);
        final Supply supply1 = createSupply(100, CARRIER_ID, SERVICE_ID, TRADE_LANE, contract1.getUniqueId());
        final Supply supply2 = createSupply(200, CARRIER_ID, SERVICE_ID, TRADE_LANE, contract2.getUniqueId());
        final Allocation allocation1 = createAllocation(supply1, 40, 30);
        final Allocation allocation2 = createAllocation(supply2, 20, 35);
        processData(contract1, contract2, supply1, supply2, allocation1, allocation2);

        //when

        HttpResponse response = executeRequest(() -> resource.target("/carriers")
                .path(Integer.toString(CARRIER_ID))
                .queryParam("serviceId", SERVICE_ID)
                .request()
                .header("Authorization", "Bearer TOKEN")
                .get());

        //then
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo(toJson(
                asList(
                        createContractSummary(contract2.getUniqueId(), contract2.getContractLevelMqcs(),
                                (int) allocation2.getBookedTeu(), supply2.getTeuQuantity(), allocation2.getQuantity()),
                        createContractSummary(contract1.getUniqueId(), contract1.getContractLevelMqcs(),
                                (int) allocation1.getBookedTeu(), supply1.getTeuQuantity(), allocation1.getQuantity())
                )
        ));
    }

    @Test
    public void shouldReturnSupplies() {
        //given
        final Contract contract = createContract(100);
        final Supply supply1 = createSupply(100, CARRIER_ID, SERVICE_ID, TRADE_LANE, contract.getUniqueId());
        final Supply supply2 = createSupply(200, CARRIER_ID, SERVICE_ID, TRADE_LANE, contract.getUniqueId(), 22);
        processData(contract, supply1, supply2);

        //when
        HttpResponse response = executeRequest(() -> resource.target("/carriers")
                .path(Integer.toString(CARRIER_ID))
                .path(contract.getUniqueId())
                .queryParam("tradeLane", TRADE_LANE)
                .request()
                .header("Authorization", "Bearer TOKEN")
                .get());

        //then
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo(toJson(
                asList(
                        createLightSupply(supply2),
                        createLightSupply(supply1)
                )
        ));
    }

    @Test
    public void shouldReturnAllocations() {
        //given
        final Supply supply = createSupply(100, CARRIER_ID, SERVICE_ID, TRADE_LANE, CONTRACT_ID);
        final Allocation allocation1 = createAllocation(supply, 40, 30);
        final Allocation allocation2 = createAllocation(supply, 20, 35);
        processData(supply, allocation1, allocation2);

        //when
        HttpResponse response = executeRequest(() -> resource.target("/carriers")
                .path(Integer.toString(CARRIER_ID))
                .path(CONTRACT_ID)
                .path(supply.getUniqueId())
                .queryParam("tradeLane", TRADE_LANE)
                .request()
                .header("Authorization", "Bearer TOKEN")
                .get());

        //then
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo(toJson(
                asList(
                        createLightAllocation(allocation2),
                        createLightAllocation(allocation1)
                )
        ));
    }

    private ContractSummary createContractSummary(String contractId, int totalMqc, int totalBooked,
                                                  int totalSupplied, int totalAllocated) {
        return ContractSummary.builder()
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .carrierId(CARRIER_ID)
                .contractId(contractId)
                .contractNumber(CONTRACT_ID)
                .totalMqc(totalMqc)
                .bookedQty(totalBooked)
                .suppliedQty(totalSupplied)
                .allocatedQty(totalAllocated)
                .bookedPercentage(NumberUtils.divideToPercentage(totalBooked, totalMqc, PRECISION))
                .suppliedPercentage(NumberUtils.divideToPercentage(totalSupplied, totalMqc, PRECISION))
                .allocatedPercentage(NumberUtils.divideToPercentage(totalAllocated, totalMqc, PRECISION))
                .effectiveFrom(CONTRACT_START_DATE)
                .effectiveUntil(CONTRACT_END_DATE)
                .build();
    }

    private CarrierSummary createCarrierSummary(int totalSupplied, int totalAllocated, int totalBooked, int totalMqc) {
        return CarrierSummary.builder()
                .carrierId(CARRIER_ID)
                .suppliedQty(totalSupplied)
                .allocatedQty(totalAllocated)
                .bookedQty(totalBooked)
                .totalMqc(totalMqc)
                .suppliedPercentage(NumberUtils.divideToPercentage(totalSupplied, totalMqc, PRECISION))
                .allocatedPercentage(NumberUtils.divideToPercentage(totalAllocated, totalMqc, PRECISION))
                .bookedPercentage(NumberUtils.divideToPercentage(totalBooked, totalMqc, PRECISION))
                .build();
    }

    private LightSupply createLightSupply(Supply supply) {
        return LightSupply.builder()
                .uniqueId(supply.getUniqueId())
                .globalParticipantId(supply.getGlobalParticipantId())
                .carrierParticipantId(supply.getDetails().getCarrierParticipantId())
                .serviceId(supply.getDetails().getServiceId())
                .contractId(supply.getDetails().getContractId())
                .tradeLane(supply.getDetails().getTradeLane())
                .qty(supply.getTeuQuantity())
                .yearAndWeek(supply.getYearAndWeek())
                .rateType(supply.getRateType())
                .version(supply.getVersion())
                .portOfLoad(supply.getPort() != null ? supply.getPort().getLocationId() : LightSupply.NO_PORT)
                .build();
    }

    private LightAllocation createLightAllocation(Allocation allocation) {
        return LightAllocation.builder()
                .allocationId(allocation.getAllocationId())
                .supplyId(allocation.getSupplyId())
                .forecastId(allocation.getForecastId())
                .globalParticipantId(allocation.getGlobalParticipantId())
                .yearAndWeek(allocation.getYearAndWeek())
                .lastModified(allocation.getAudit().getLastModifiedDateUtc())
                .bookedTeu((int) allocation.getBookedTeu())
                .quantity(allocation.getQuantity())
                .build();
    }

    private Contract createContract(int totalMqc) {
        return Contract.builder()
                .uniqueId(UUID.randomUUID().toString())
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .carrierParticipantId(CARRIER_ID)
                .mqcType(MqcType.CONTRACT)
                .contractLevelMqcs(totalMqc)
                .contractNumber(CONTRACT_ID)
                .effectiveFrom(CONTRACT_START_DATE)
                .effectiveUntil(CONTRACT_END_DATE)
                .audit(Audit.builder()
                        .createdDateUtc(AUDIT_TIME)
                        .lastModifiedDateUtc(AUDIT_TIME).build())
                .build();
    }

    private Supply createSupply(int quantity, int carrierId, int serviceId, String tradeLane, String contractId) {
        return createSupply(quantity, carrierId, serviceId, tradeLane, contractId, LightSupply.NO_PORT);
    }

    private Supply createSupply(int quantity, int carrierId, int serviceId, String tradeLane, String contractId, int portOfLoad) {
        return Supply.builder()
                .uniqueId(UUID.randomUUID().toString())
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .yearAndWeek(YEAR_AND_WEEK)
                .rateType(RateType.FAK)
                .teuQuantity(quantity)
                .details(SupplyDetails.builder()
                        .tradeLane(tradeLane)
                        .contractId(contractId)
                        .carrierParticipantId(carrierId)
                        .supplyBy(portOfLoad != LightSupply.NO_PORT ? SupplyBy.PORT : SupplyBy.SERVICE)
                        .serviceId(serviceId).build())
                .audit(Audit.builder()
                        .createdDateUtc(AUDIT_TIME)
                        .lastModifiedDateUtc(AUDIT_TIME).build())
                .port(portOfLoad != LightSupply.NO_PORT ? Seaport.builder().locationId(portOfLoad).build() : null)
                .version(0)
                .build();
    }

    private Allocation createAllocation(Supply supply, int bookedTeu, int quantity) {
        String allocationId = UUID.randomUUID().toString();
        return Allocation.builder()
                .allocationId(allocationId)
                .yearAndWeek(supply.getYearAndWeek())
                .globalParticipantId(supply.getGlobalParticipantId())
                .forecastId(FORECAST_ID)
                .supplyId(supply.getUniqueId())
                .bookedTeu(bookedTeu)
                .quantity(quantity)
                .audit(Audit.builder()
                        .createdDateUtc(AUDIT_TIME)
                        .lastModifiedDateUtc(AUDIT_TIME).build())
                .distinguishedName(Forecast.ALLOCATION_ENTITY_TYPE + "_" + allocationId)
                .build();
    }
}
