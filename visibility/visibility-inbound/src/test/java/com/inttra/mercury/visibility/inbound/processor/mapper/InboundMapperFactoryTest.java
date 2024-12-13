package com.inttra.mercury.visibility.inbound.processor.mapper;

import com.inttra.mercury.visibility.inbound.processor.model.DataSourceType;
import com.inttra.mercury.visibility.inbound.processor.model.EdiContainerEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class InboundMapperFactoryTest {
    private IFTSTAMapper edifactMapper = new IFTSTAMapper();
    private T315Mapper ansiMapper = new T315Mapper();

    private Set<InboundToSubmissionMapper> mappers = Set.of(edifactMapper, ansiMapper);

    private InboundMapperFactory inboundMapperFactory;

    @BeforeEach
    public void setup() {
        inboundMapperFactory = new  InboundMapperFactory(mappers);
    }

    @Test //(expected = IllegalArgumentException.class)
    public void testNullEdiMessage() {
        EdiContainerEvent ediContainerEvent = new EdiContainerEvent();
        assertThrows(IllegalArgumentException.class, ()-> inboundMapperFactory.getMapper(ediContainerEvent.getDataSourceType()));
    }

    @Test
    public void testValidMapper() {
        EdiContainerEvent ediContainerEvent = new EdiContainerEvent();
        ediContainerEvent.setDataSourceType(DataSourceType.IFTSTA);
        InboundToSubmissionMapper actualMapper = inboundMapperFactory.getMapper(ediContainerEvent.getDataSourceType());
        assertEquals(edifactMapper, actualMapper);
    }
}