package com.inttra.mercury.sefeed.handler.impl;

import com.inttra.mercury.common.ilog.NDataFeedType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTypeValues;
import com.inttra.mercury.common.util.CMessageContext;
import com.inttra.mercury.common.vo.ContainerEvent;
import com.inttra.mercury.sefeed.service.SEFeedService;
import com.inttra.mercury.sefeed.service.SupplementationService;
import com.inttra.mercury.sefeed.util.CContentVO;
import com.inttra.mercury.sefeed.util.CDetailsVO;
import com.inttra.mercury.sefeed.util.CEventDetailsVO;
import com.inttra.mercury.sefeed.util.CEventReferenceVO;
import com.inttra.mercury.sefeed.util.CPartiesWithAccessVO;
import com.inttra.mercury.sefeed.util.CPropertiesVO;
import com.inttra.mercury.sefeed.util.CTransactionVO;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static java.util.stream.Collectors.toList;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class CStatusEventFeedHandlerTest {

    @Mock
    private SEFeedService seFeedService;
    @Captor
    private ArgumentCaptor<ContainerEvent> ceCaptor;

    @Before
    public void setUp() throws Exception {
        CContentVO contentVO = new CContentVO();

        CEventDetailsVO eventDetails = new CEventDetailsVO();
        eventDetails.setEventLocationIdentifierValue("USNYC");
        eventDetails.setEventLocationType("ContainerEventLocation");
        eventDetails.setReportingEntity("abc");

        eventDetails.setEventReferences(Arrays.asList(new CEventReferenceVO()));

        CDetailsVO detailsVO = new CDetailsVO();
        contentVO.setDetails(detailsVO);

        detailsVO.setEventDetails(eventDetails);
        detailsVO.setEquipmentIdentifier("ABCDEF");

        CPropertiesVO props = new CPropertiesVO();

        List<CTransactionVO> bkTransactions = new ArrayList<>();
        CTransactionVO transVO = new CTransactionVO();
        transVO.setIdentifierType("INTTRAReference");
        transVO.setIdentifierValue("158170");
        transVO.setType("Booking");
        bkTransactions.add(transVO);
        props.setBkTransactions(bkTransactions);

        CTransactionVO transVOSI = new CTransactionVO();
        transVOSI.setIdentifierType("INTTRAReference");
        transVOSI.setIdentifierValue("118289");
        transVOSI.setType("ShippingInstruction");
        List<CTransactionVO> siTransactions = new ArrayList<>();
        siTransactions.add(transVOSI);
        props.setSiTransactions(siTransactions);

        List<CPartiesWithAccessVO> parties = new ArrayList<>();
        CPartiesWithAccessVO partiesWithAccessVO = new CPartiesWithAccessVO();
        partiesWithAccessVO.setPartyIdentifierType(PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID.value());
        partiesWithAccessVO.setPartyIdentifierValue("800000");
        parties.add(partiesWithAccessVO);
        props.setParties(parties);

        contentVO.setProperties(props);
        when(seFeedService.getContent(any(), any(), any())).thenReturn(contentVO);
    }

    @Test
    public void shouldMatchValuesAndPersistToDB() throws Exception {
        CMessageContext messageContext = new CMessageContext();
        messageContext.setTransactionId(new BigDecimal("2147483647"));
        messageContext.setDataFeedType(NDataFeedType.SE);

        (new SEFeedHandler(seFeedService, new SupplementationService(null))).processMessage(messageContext);
        verify(seFeedService).save(ceCaptor.capture());
        final ContainerEvent containerEvent = ceCaptor.getValue();
        System.out.println(containerEvent);
        Assertions.assertThat(containerEvent.getBkInttraReferenceNumber()).isEqualTo("158170");
        Assertions.assertThat(containerEvent.getSiInttraReferenceNumber()).isEqualTo("118289");
        Assertions.assertThat(containerEvent.getEquipmentIdentifier()).isEqualTo("ABCDEF");
    }
}
