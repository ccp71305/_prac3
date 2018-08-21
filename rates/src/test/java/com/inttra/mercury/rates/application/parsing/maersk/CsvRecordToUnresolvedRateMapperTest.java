package com.inttra.mercury.rates.application.parsing.maersk;

import org.assertj.core.api.ThrowableAssert;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class CsvRecordToUnresolvedRateMapperTest {
    private final CsvRecordToUnresolvedRateMapper mapper = new CsvRecordToUnresolvedRateMapper();

    @Test
    public void shouldSplitByContainerType() {
        //given
        CsvRecord csvRecord = CsvRecord.builder()
                .key(unresolvedRateKeyBuilder().build())
                .charge("BAS")
                .rateBasis("PER_CONTAINER")
                .containers(Arrays.asList(
                        Container.builder()
                                .containerType("CNTR_20DRY")
                                .cost("1370 NOK")
                                .build(),
                        Container.builder()
                                .containerType("CNTR_40DRY")
                                .cost("6954 EUR")
                                .build()))
                .build();

        //when
        List<UnresolvedRate> rates = mapper.map(Collections.singletonList(csvRecord));

        //then
        assertThat(rates).containsExactlyInAnyOrder(
                UnresolvedRate.builder()
                        .key(csvRecord.getKey())
                        .containerType(csvRecord.getContainers().get(0).getContainerType())
                        .charges(Collections.singletonList(
                                Charge.builder()
                                        .cost(csvRecord.getContainers().get(0).getCost())
                                        .chargeCode(csvRecord.getCharge())
                                        .rateBasis(csvRecord.getRateBasis())
                                        .build()))
                        .build(),
                UnresolvedRate.builder()
                        .key(csvRecord.getKey())
                        .containerType(csvRecord.getContainers().get(1).getContainerType())
                        .charges(Collections.singletonList(
                                Charge.builder()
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
        UnresolvedRateKey key = unresolvedRateKeyBuilder().build();
        CsvRecord csvRecord1 = CsvRecord.builder()
                .key(key)
                .charge("BAS")
                .rateBasis("PER_CONTAINER")
                .containers(Collections.singletonList(
                        Container.builder()
                                .containerType("CNTR_20DRY")
                                .cost("1370 NOK")
                                .build()))
                .build();
        CsvRecord csvRecord2 = CsvRecord.builder()
                .key(key)
                .charge("CFO")
                .rateBasis("PER_DOC")
                .containers(Collections.singletonList(
                        Container.builder()
                                .containerType("CNTR_40DRY")
                                .cost("152 NOK")
                                .build()))
                .build();

        //when
        List<UnresolvedRate> rates = mapper.map(Arrays.asList(csvRecord1, csvRecord2));

        //then
        assertThat(rates).containsExactlyInAnyOrder(
                UnresolvedRate.builder()
                        .key(key)
                        .containerType(csvRecord1.getContainers().get(0).getContainerType())
                        .charges(Collections.singletonList(
                                Charge.builder()
                                        .cost(csvRecord1.getContainers().get(0).getCost())
                                        .chargeCode(csvRecord1.getCharge())
                                        .rateBasis(csvRecord1.getRateBasis())
                                        .build()))
                        .build(),
                UnresolvedRate.builder()
                        .key(key)
                        .containerType(csvRecord2.getContainers().get(0).getContainerType())
                        .charges(Collections.singletonList(
                                Charge.builder()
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
                .key(unresolvedRateKeyBuilder().carrier("MAEU").build())
                .charge("BAS")
                .rateBasis("PER_CONTAINER")
                .containers(Collections.singletonList(
                        Container.builder()
                                .containerType("CNTR_20DRY")
                                .cost("1370 NOK")
                                .build()))
                .build();
        CsvRecord csvRecord2 = CsvRecord.builder()
                .key(unresolvedRateKeyBuilder().carrier("GRNWAY").build())
                .charge("CFO")
                .rateBasis("PER_DOC")
                .containers(Collections.singletonList(
                        Container.builder()
                                .containerType("CNTR_40DRY")
                                .cost("152 NOK")
                                .build()))
                .build();

        //when
        ThrowableAssert.ThrowingCallable callable = () -> mapper.map(Arrays.asList(csvRecord1, csvRecord2));

        //then
        assertThatThrownBy(callable)
                .hasMessage(CsvRecordToUnresolvedRateMapper.RECORDS_NOT_SAME_KEY_ERROR);
    }

    @Test
    public void shouldMapMultipleRecordsProperly() {
        //given
        UnresolvedRateKey key = unresolvedRateKeyBuilder().build();
        CsvRecord csvRecord1 = CsvRecord.builder()
                .key(key)
                .charge("BAS")
                .rateBasis("PER_CONTAINER")
                .containers(Arrays.asList(
                        Container.builder()
                                .containerType("CNTR_20DRY")
                                .cost("1370 NOK")
                                .build(),
                        Container.builder()
                                .containerType("CNTR_40DRY")
                                .cost("6954 EUR")
                                .build()))
                .build();
        CsvRecord csvRecord2 = CsvRecord.builder()
                .key(key)
                .charge("IHI")
                .rateBasis("PER_DOC")
                .containers(Arrays.asList(
                        Container.builder()
                                .containerType("CNTR_20DRY")
                                .cost("170 NOK")
                                .build(),
                        Container.builder()
                                .containerType("CNTR_40DRY")
                                .cost("624 EUR")
                                .build()))
                .build();
        CsvRecord csvRecord3 = CsvRecord.builder()
                .key(key)
                .charge("ODF")
                .rateBasis("PER_CONTAINER")
                .containers(Arrays.asList(
                        Container.builder()
                                .containerType("CNTR_20DRY")
                                .cost("870 NOK")
                                .build(),
                        Container.builder()
                                .containerType("CNTR_40DRY")
                                .cost("60954 EUR")
                                .build()))
                .build();

        //when
        List<UnresolvedRate> rates = mapper.map(Arrays.asList(csvRecord1, csvRecord2, csvRecord3));

        //then
        assertThat(rates).containsExactlyInAnyOrder(
                UnresolvedRate.builder()
                        .key(key)
                        .containerType(csvRecord1.getContainers().get(0).getContainerType())
                        .charges(Arrays.asList(
                                Charge.builder()
                                        .cost(csvRecord1.getContainers().get(0).getCost())
                                        .chargeCode(csvRecord1.getCharge())
                                        .rateBasis(csvRecord1.getRateBasis())
                                        .build(),
                                Charge.builder()
                                        .cost(csvRecord2.getContainers().get(0).getCost())
                                        .chargeCode(csvRecord2.getCharge())
                                        .rateBasis(csvRecord2.getRateBasis())
                                        .build(),
                                Charge.builder()
                                        .cost(csvRecord3.getContainers().get(0).getCost())
                                        .chargeCode(csvRecord3.getCharge())
                                        .rateBasis(csvRecord3.getRateBasis())
                                        .build()))
                        .build(),
                UnresolvedRate.builder()
                        .key(key)
                        .containerType(csvRecord1.getContainers().get(1).getContainerType())
                        .charges(Arrays.asList(
                                Charge.builder()
                                        .cost(csvRecord1.getContainers().get(1).getCost())
                                        .chargeCode(csvRecord1.getCharge())
                                        .rateBasis(csvRecord1.getRateBasis())
                                        .build(),
                                Charge.builder()
                                        .cost(csvRecord2.getContainers().get(1).getCost())
                                        .chargeCode(csvRecord2.getCharge())
                                        .rateBasis(csvRecord2.getRateBasis())
                                        .build(),
                                Charge.builder()
                                        .cost(csvRecord3.getContainers().get(1).getCost())
                                        .chargeCode(csvRecord3.getCharge())
                                        .rateBasis(csvRecord3.getRateBasis())
                                        .build()))
                        .build()
        );
    }

    private UnresolvedRateKey.UnresolvedRateKeyBuilder unresolvedRateKeyBuilder() {
        return UnresolvedRateKey.builder()
                .receipt("CNAQG")
                .portOfLoad("")
                .portOfDischarge("")
                .delivery("NOAES")
                .effectiveDate("20-Jul-2018")
                .expiryDate("31-Jul-2018")
                .serviceMode("CY / CY")
                .commodityName("FAK")
                .inclusiveSurcharge("DPA,ERS,OPA,SBF,")
                .quoteNumber("QT-MAEU-30521236-2")
                .customerName("AGILITY LOGISTICS")
                .lastAcceptance("07-20-2018 00:00:00")
                .contractNumber("7720083")
                .carrier("MAEU");
    }
}
