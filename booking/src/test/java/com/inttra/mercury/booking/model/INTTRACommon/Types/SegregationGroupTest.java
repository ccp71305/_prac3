package com.inttra.mercury.booking.model.INTTRACommon.Types;

import com.fasterxml.jackson.databind.exc.ValueInstantiationException;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.util.JsonSupport;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

public class SegregationGroupTest {

    @Test
    public void testInvalidSegregationGroup() throws IOException {
        String contractString = TestSupport.getResourceAsString("request_with_dgs_additional_fields.json");
        contractString = contractString.replace("\"groupCode\": \"SGG5\"", "\"groupCode\": \"SGG5!@#\"");

        String finalContractString = contractString;
        Assertions.assertThrows(ValueInstantiationException.class, () -> {
            JsonSupport.OBJECT_MAPPER.readValue(finalContractString, BookingRequestContract.class);
        });
    }

    @Test
    public void testValidSegregationGroup() throws IOException {
        String contractString = TestSupport.getResourceAsString("request_with_dgs_additional_fields.json");
        BookingRequestContract contract = JsonSupport.OBJECT_MAPPER.readValue(contractString, BookingRequestContract.class);
        assertThat(contract).isNotNull().extracting(contract1 ->
                contract1.getPackageDetails().get(0).getDangerousGoods().get(0).getSegregationGroups().get(0)).isEqualTo(SegregationGroup.CHLORITES);
    }

    @Test
    public void testValidSegregationGroupCode() throws IOException {
        String contractString = TestSupport.getResourceAsString("request_with_dgs_additional_fields_seg.json");
        BookingRequestContract contract = JsonSupport.OBJECT_MAPPER.readValue(contractString, BookingRequestContract.class);
        assertThat(contract).isNotNull().extracting(contract1 ->
                contract1.getPackageDetails().get(0).getDangerousGoods().get(0).getSegregationGroups().get(0)).isEqualTo(SegregationGroup.CHLORITES);
        assertThat(contract).isNotNull().extracting(contract1 ->
                contract1.getPackageDetails().get(0).getDangerousGoods().get(0).getSegregationGroups().get(1)).isEqualTo(SegregationGroup.BROMATES);
    }

}