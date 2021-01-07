package com.inttra.mercury.visibility.processor.inbound.mapper;

import com.inttra.mercury.visibility.processor.inbound.model.DataSourceType;
import com.inttra.mercury.visibility.processor.inbound.model.EdiContainerEvent;
import org.junit.Before;
import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.assertEquals;

public class InboundMapperFactoryTest {
    private IFTSTAMapper edifactMapper = new IFTSTAMapper();
    private T315Mapper ansiMapper = new T315Mapper();

    private Set<InboundToSubmissionMapper> mappers = Set.of(edifactMapper, ansiMapper);

    private InboundMapperFactory inboundMapperFactory;

    @Before
    public void setup() {
        inboundMapperFactory = new  InboundMapperFactory(mappers);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNullEdiMessage() {
        EdiContainerEvent ediContainerEvent = new EdiContainerEvent();
        inboundMapperFactory.getMapper(ediContainerEvent.getDataSourceType());
    }

    @Test
    public void testValidMapper() {
        EdiContainerEvent ediContainerEvent = new EdiContainerEvent();
        ediContainerEvent.setDataSourceType(DataSourceType.IFTSTA);
        InboundToSubmissionMapper actualMapper = inboundMapperFactory.getMapper(ediContainerEvent.getDataSourceType());
        assertEquals(edifactMapper, actualMapper);
    }
}