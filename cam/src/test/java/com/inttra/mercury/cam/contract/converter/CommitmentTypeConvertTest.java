package com.inttra.mercury.cam.contract.converter;

import com.inttra.mercury.cam.contract.model.Commitment;
import com.inttra.mercury.cam.contract.model.RateType;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class CommitmentTypeConvertTest {

    private CommitmentTypeConverter commitmentTypeConverter;

    @Before
    public void setUp() throws Exception {
        commitmentTypeConverter = new CommitmentTypeConverter();
    }

    @Test
    public void testConvertEmptyArray() throws Exception {
        String json = commitmentTypeConverter.convert(new ArrayList<>());
        assert (json.equals("[]"));
    }

    @Test
    public void testConvertNull() throws Exception {
        String json = commitmentTypeConverter.convert(null);
        assert (json.equals("[]"));
    }

    @Test
    public void testConvertWithRecord() throws Exception {
        List<Commitment> commitments = new ArrayList<>();
        Commitment contract = Commitment.builder().accountName("account").mqcsInTEUs(2).rateType(RateType.FAK).build();
        commitments.add(contract);
        String json = commitmentTypeConverter.convert(commitments);
        assert (json.equals("[{\"rateType\":\"FAK\",\"mqcsInTEUs\":2,\"accountName\":\"account\"}]"));
    }

    @Test
    public void testUnconvertWithNull() throws Exception {
        List<Commitment> commitments = commitmentTypeConverter.unconvert(null);
        assert(commitments.isEmpty());
    }

    @Test
    public void testUnconvertWithErrorString() throws Exception {
        List<Commitment> commitments = commitmentTypeConverter.unconvert("[kkkk]");
        assert(commitments.isEmpty());
    }
}
