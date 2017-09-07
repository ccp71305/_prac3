package com.inttra.mercury.cam.contract.converter;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.contract.model.Commitment;
import com.inttra.mercury.cam.contract.model.RateType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class CommitmentTypeConverterTest {

    private final CommitmentTypeConverter commitmentTypeConverter = new CommitmentTypeConverter();

    @Test
    public void testConvertEmptyArray() throws Exception {
        // when
        final String json = commitmentTypeConverter.convert(new ArrayList<>());

        // then
        assertThat(json).isEqualTo("[]");
    }

    @Test
    public void testConvertNull() throws Exception {
        // when
        final String json = commitmentTypeConverter.convert(null);

        // then
        assertThat(json).isEqualTo("[]");
    }

    @Test
    public void testConvertWithRecord() throws Exception {
        // given
        final Commitment contract = Commitment.builder()
                .accountName("account")
                .mqcsInTEUs(2)
                .rateType(RateType.FAK)
                .build();

        // when
        final String json = commitmentTypeConverter.convert(ImmutableList.of(contract));

        // then
        assertThat(json).isEqualTo("[{\"rateType\":\"FAK\",\"mqcsInTEUs\":2,\"accountName\":\"account\"}]");
    }
    
    @Test
    public void testUnConvertWithRecord() throws Exception {
        // given
        final String contractAsJson = "[{\"rateType\":\"FAK\",\"mqcsInTEUs\":2,\"accountName\":\"account\"}]";
        final Commitment expectedContract = Commitment.builder()
                .accountName("account")
                .mqcsInTEUs(2)
                .rateType(RateType.FAK)
                .build();

        // when
        final List<Commitment> commitments = commitmentTypeConverter.unconvert(contractAsJson);

        // then
        assertThat(commitments).isNotEmpty().hasSize(1);
        assertThat(commitments).first().isEqualTo(expectedContract);
    }

    @Test
    public void testUnconvertWithNull() throws Exception {
        // when 
        final List<Commitment> commitments = commitmentTypeConverter.unconvert(null);

        // then
        assertThat(commitments).isEmpty();
    }

    @Test
    public void testUnconvertWithErrorString() throws Exception {
        // when
        List<Commitment> commitments = commitmentTypeConverter.unconvert("[kkkk]");

        // then
        assertThat(commitments).isEmpty();
    }
}
