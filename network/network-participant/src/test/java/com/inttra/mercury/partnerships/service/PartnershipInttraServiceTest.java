package com.inttra.mercury.partnerships.service;

import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import com.inttra.mercury.partnerships.model.Partnership;
import com.inttra.mercury.partnerships.persistence.PartnershipInttraRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class PartnershipInttraServiceTest {

    @Mock
    private NetworkParticipantDao networkparticipantDao;

    @Mock
    private PartnershipInttraRepository partnershipInttraRepository;

    @InjectMocks
    private PartnershipInttraService partnershipInttraService;

    private List<Partnership> partnerships;
    private Partnership partnership;
    private Integer modifiedUserId = 802287;

    @Before
    public void setUp() {
        initializePartnershipListObject();
        initializePartnershipObject();

        NetworkParticipant sourceNp = NetworkParticipant.builder().id(200).inttraCompanyId(802441).build();
        when(networkparticipantDao.getNetworkParticipantById(eq(200))).thenReturn(sourceNp);

        NetworkParticipant targetNp = NetworkParticipant.builder().id(201).inttraCompanyId(802442).build();
        when(networkparticipantDao.getNetworkParticipantById(eq(201))).thenReturn(targetNp);
    }

    private void initializePartnershipObject() {
        partnership = Partnership.builder().sourceNetworkParticipantId(200).targetNetworkParticipantId(201).build();
    }

    private void initializePartnershipListObject() {
        partnerships = new ArrayList<>();
        partnerships.add(Partnership.builder().sourceNetworkParticipantId(200).targetNetworkParticipantId(201).build());
    }

    @Test
    public void shouldAbleToAddParticipantPartnerships() {
        partnershipInttraService.addParticipantPartnerships(modifiedUserId, partnerships);

        verify(networkparticipantDao, times(1)).getNetworkParticipantById(200);
        verify(networkparticipantDao, times(1)).getNetworkParticipantById(201);
        verify(partnershipInttraRepository, times(1)).addPartnership(modifiedUserId, 802441, 802442);
        verifyNoMoreInteractions(networkparticipantDao, partnershipInttraRepository);
    }

    @Test
    public void shouldAbleToDeleteParticipantPartnerships() {
        partnershipInttraService.deleteParticipantPartnerships(modifiedUserId, partnership);

        verify(networkparticipantDao, times(1)).getNetworkParticipantById(200);
        verify(networkparticipantDao, times(1)).getNetworkParticipantById(201);
        verify(partnershipInttraRepository, times(1)).deletePartnership(modifiedUserId, 802441, 802442);
        verifyNoMoreInteractions(networkparticipantDao, partnershipInttraRepository);
    }
}
