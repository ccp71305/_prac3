package com.inttra.mercury.rates.batch.application.parsing.maersk;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.ThrowableAssert;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CsvRecordToUnresolvedRateMapperTest {
    private final CsvRecordToUnresolvedRateMapper mapper = new CsvRecordToUnresolvedRateMapper();

    @Test
    public void shouldSplitByContainerType() {
        //given
        CsvRecord csvRecord = CsvRecord.builder()
                .key(csvRecordKeyBuilder().build())
                .charge("BAS")
                .rateBasis("PER_CONTAINER")
                .containers(Arrays.asList(
                        CsvContainer.builder()
                                .containerType("CNTR_20DRY")
                                .cost(CsvCost.builder()
                                        .amount("1370")
                                        .currency("NOK")
                                        .build())
                                .build(),
                        CsvContainer.builder()
                                .containerType("CNTR_40DRY")
                                .cost(CsvCost.builder()
                                        .amount("6954")
                                        .currency("EUR")
                                        .build())
                                .build()))
                .build();

        //when
        List<UnresolvedRate> rates = mapper.map(Collections.singletonList(csvRecord));

        //then
        Assertions.assertThat(rates).containsExactlyInAnyOrder(
                UnresolvedRate.builder()
                        .key(unresolvedRateKeyFrom(csvRecord.getKey(), csvRecord.getContainers().get(0).getContainerType(), false))
                        .charges(Collections.singletonList(
                                CsvCharge.builder()
                                        .cost(csvRecord.getContainers().get(0).getCost())
                                        .chargeCode(csvRecord.getCharge())
                                        .rateBasis(csvRecord.getRateBasis())
                                        .build()))
                        .build(),
                UnresolvedRate.builder()
                        .key(unresolvedRateKeyFrom(csvRecord.getKey(), csvRecord.getContainers().get(1).getContainerType(), false))
                        .charges(Collections.singletonList(
                                CsvCharge.builder()
                                        .cost(csvRecord.getContainers().get(1).getCost())
                                        .chargeCode(csvRecord.getCharge())
                                        .rateBasis(csvRecord.getRateBasis())
                                        .build()))
                        .build()
        );
    }

    @Test
    public void shouldSquashByKey() {
        //given
        CsvRecordKey key = csvRecordKeyBuilder().build();
        CsvRecord csvRecord1 = CsvRecord.builder()
                .key(key)
                .charge("BAS")
                .rateBasis("PER_CONTAINER")
                .containers(Collections.singletonList(
                        CsvContainer.builder()
                                .containerType("CNTR_20DRY")
                                .cost(CsvCost.builder()
                                        .amount("1370")
                                        .currency("NOK")
                                        .build())
                                .build()))
                .build();
        CsvRecord csvRecord2 = CsvRecord.builder()
                .key(key)
                .charge("CFO")
                .rateBasis("PER_DOC")
                .containers(Collections.singletonList(
                        CsvContainer.builder()
                                .containerType("CNTR_40DRY")
                                .cost(CsvCost.builder()
                                        .amount("152")
                                        .currency("NOK")
                                        .build())
                                .build()))
                .build();

        //when
        List<UnresolvedRate> rates = mapper.map(Arrays.asList(csvRecord1, csvRecord2));

        //then
        Assertions.assertThat(rates).containsExactlyInAnyOrder(
                UnresolvedRate.builder()
                        .key(unresolvedRateKeyFrom(key, csvRecord1.getContainers().get(0).getContainerType(), false))
                        .charges(Collections.singletonList(
                                CsvCharge.builder()
                                        .cost(csvRecord1.getContainers().get(0).getCost())
                                        .chargeCode(csvRecord1.getCharge())
                                        .rateBasis(csvRecord1.getRateBasis())
                                        .build()))
                        .build(),
                UnresolvedRate.builder()
                        .key(unresolvedRateKeyFrom(key, csvRecord2.getContainers().get(0).getContainerType(), false))
                        .charges(Collections.singletonList(
                                CsvCharge.builder()
                                        .cost(csvRecord2.getContainers().get(0).getCost())
                                        .chargeCode(csvRecord2.getCharge())
                                        .rateBasis(csvRecord2.getRateBasis())
                                        .build()))
                        .build()
        );
    }

    @Test
    public void shouldOnlyAcceptRecordsWithTheSameKey() {
        //given
        CsvRecord csvRecord1 = CsvRecord.builder()
                .key(csvRecordKeyBuilder().carrier("MAEU").build())
                .charge("BAS")
                .rateBasis("PER_CONTAINER")
                .containers(Collections.singletonList(
                        CsvContainer.builder()
                                .containerType("CNTR_20DRY")
                                .cost(CsvCost.builder()
                                        .amount("1370")
                                        .currency("NOK")
                                        .build())
                                .build()))
                .build();
        CsvRecord csvRecord2 = CsvRecord.builder()
                .key(csvRecordKeyBuilder().carrier("GRNWAY").build())
                .charge("CFO")
                .rateBasis("PER_DOC")
                .containers(Collections.singletonList(
                        CsvContainer.builder()
                                .containerType("CNTR_40DRY")
                                .cost(CsvCost.builder()
                                        .amount("152")
                                        .currency("NOK")
                                        .build())
                                .build()))
                .build();

        //when
        ThrowableAssert.ThrowingCallable callable = () -> mapper.map(Arrays.asList(csvRecord1, csvRecord2));

        //then
        Assertions.assertThatThrownBy(callable)
                .hasMessage(CsvRecordToUnresolvedRateMapper.RECORDS_NOT_SAME_KEY_ERROR);
    }

    @Test
    public void shouldMapMultipleRecordsProperly() {
        //given
        CsvRecordKey key = csvRecordKeyBuilder().build();
        CsvRecord csvRecord1 = CsvRecord.builder()
                .key(key)
                .charge("BAS")
                .rateBasis("PER_CONTAINER")
                .containers(Arrays.asList(
                        CsvContainer.builder()
                                .containerType("CNTR_20DRY")
                                .cost(CsvCost.builder()
                                        .amount("1370")
                                        .currency("NOK")
                                        .build())
                                .build(),
                        CsvContainer.builder()
                                .containerType("CNTR_40DRY")
                                .cost(CsvCost.builder()
                                        .amount("6954")
                                        .currency("EUR")
                                        .build())
                                .build()))
                .build();
        CsvRecord csvRecord2 = CsvRecord.builder()
                .key(key)
                .charge("IHI")
                .rateBasis("PER_DOC")
                .containers(Arrays.asList(
                        CsvContainer.builder()
                                .containerType("CNTR_20DRY")
                                .cost(CsvCost.builder()
                                        .amount("170")
                                        .currency("NOK")
                                        .build())
                                .build(),
                        CsvContainer.builder()
                                .containerType("CNTR_40DRY")
                                .cost(CsvCost.builder()
                                        .amount("624")
                                        .currency("EUR")
                                        .build())
                                .build()))
                .build();
        CsvRecord csvRecord3 = CsvRecord.builder()
                .key(key)
                .charge("ODF")
                .rateBasis("PER_CONTAINER")
                .containers(Arrays.asList(
                        CsvContainer.builder()
                                .containerType("CNTR_20DRY")
                                .cost(CsvCost.builder()
                                        .amount("870")
                                        .currency("NOK")
                                        .build())
                                .build(),
                        CsvContainer.builder()
                                .containerType("CNTR_40DRY")
                                .cost(CsvCost.builder()
                                        .amount("60954")
                                        .currency("EUR")
                                        .build())
                                .build()))
                .build();

        //when
        List<UnresolvedRate> rates = mapper.map(Arrays.asList(csvRecord1, csvRecord2, csvRecord3));

        //then
        Assertions.assertThat(rates).containsExactlyInAnyOrder(
                UnresolvedRate.builder()
                        .key(unresolvedRateKeyFrom(key, csvRecord1.getContainers().get(0).getContainerType(), false))
                        .charges(Arrays.asList(
                                CsvCharge.builder()
                                        .cost(csvRecord1.getContainers().get(0).getCost())
                                        .chargeCode(csvRecord1.getCharge())
                                        .rateBasis(csvRecord1.getRateBasis())
                                        .build(),
                                CsvCharge.builder()
                                        .cost(csvRecord2.getContainers().get(0).getCost())
                                        .chargeCode(csvRecord2.getCharge())
                                        .rateBasis(csvRecord2.getRateBasis())
                                        .build(),
                                CsvCharge.builder()
                                        .cost(csvRecord3.getContainers().get(0).getCost())
                                        .chargeCode(csvRecord3.getCharge())
                                        .rateBasis(csvRecord3.getRateBasis())
                                        .build()))
                        .build(),
                UnresolvedRate.builder()
                        .key(unresolvedRateKeyFrom(key, csvRecord1.getContainers().get(1).getContainerType(), false))
                        .charges(Arrays.asList(
                                CsvCharge.builder()
                                        .cost(csvRecord1.getContainers().get(1).getCost())
                                        .chargeCode(csvRecord1.getCharge())
                                        .rateBasis(csvRecord1.getRateBasis())
                                        .build(),
                                CsvCharge.builder()
                                        .cost(csvRecord2.getContainers().get(1).getCost())
                                        .chargeCode(csvRecord2.getCharge())
                                        .rateBasis(csvRecord2.getRateBasis())
                                        .build(),
                                CsvCharge.builder()
                                        .cost(csvRecord3.getContainers().get(1).getCost())
                                        .chargeCode(csvRecord3.getCharge())
                                        .rateBasis(csvRecord3.getRateBasis())
                                        .build()))
                        .build()
        );
    }

    private CsvRecordKey.CsvRecordKeyBuilder csvRecordKeyBuilder() {
        return CsvRecordKey.builder()
                .receipt("CNAQG")
                .portOfLoad("")
                .portOfDischarge("")
                .delivery("NOAES")
                .effectiveDate("20-Jul-2018")
                .expiryDate("31-Jul-2018")
                .serviceMode("CY / CY")
                .commodityName("FAK")
                .inclusiveSurcharges(Arrays.asList("DPA", "ERS", "OPA", "SBF"))
                .quoteNumber("QT-MAEU-30521236-2")
                .customerName("AGILITY LOGISTICS")
                .lastAcceptance("07-20-2018 00:00:00")
                .contractNumber("7720083")
                .carrier("MAEU");
    }

    private UnresolvedRateKey unresolvedRateKeyFrom(CsvRecordKey csvRecordKey, String containerType, boolean isNonOperatingReefer) {
        return UnresolvedRateKey.builder()
                .containerType(containerType)
                .isNonOperatingReefer(isNonOperatingReefer)
                .receipt(csvRecordKey.getReceipt())
                .portOfLoad(csvRecordKey.getPortOfLoad())
                .portOfDischarge(csvRecordKey.getPortOfDischarge())
                .delivery(csvRecordKey.getDelivery())
                .effectiveDate(csvRecordKey.getEffectiveDate())
                .expiryDate(csvRecordKey.getExpiryDate())
                .serviceMode(csvRecordKey.getServiceMode())
                .commodityName(csvRecordKey.getCommodityName())
                .inclusiveSurcharges(csvRecordKey.getInclusiveSurcharges())
                .quoteNumber(csvRecordKey.getQuoteNumber())
                .customerName(csvRecordKey.getCustomerName())
                .lastAcceptance(csvRecordKey.getLastAcceptance())
                .contractNumber(csvRecordKey.getContractNumber())
                .carrier(csvRecordKey.getCarrier())
                .build();
    }
}
