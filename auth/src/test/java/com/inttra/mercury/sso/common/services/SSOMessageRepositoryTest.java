package com.inttra.mercury.sso.common.services;

import com.inttra.mercury.sso.common.model.SSOMessageDetail;
import com.inttra.mercury.sso.common.persistence.SSOMessageDetailDao;
import com.inttra.mercury.util.ResourceHelper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class SSOMessageRepositoryTest {

    private SSOMessageRepository ssoMessageRepository;
    private SSOMessageDetailDao messageDetailDao;

    @Before
    public void setUp() throws Exception {
        messageDetailDao = mock(SSOMessageDetailDao.class);
        ssoMessageRepository = new SSOMessageRepository(messageDetailDao);
    }

    @Test
    public void getSSOMessageDetail() throws IOException {
        SSOMessageDetail messageDetail = ResourceHelper.getJsonResource("sso/common/ssomessagedetail.json", SSOMessageDetail.class);
        String messageId = "86e7d11ef91b4c5a8ca7b11e251ea76b";
        String messageType = "AuthenticationRequest";
        when(messageDetailDao.findById(eq(messageId), eq(messageType))).thenReturn(Optional.of(messageDetail));
        Optional<SSOMessageDetail> result = ssoMessageRepository.getSSOMessageDetail(messageId, messageType);
        Assert.assertNotNull(result);
        Assert.assertTrue(result.isPresent());
        verify(messageDetailDao, times(1)).findById(eq(messageId), eq(messageType));
        verifyNoMoreInteractions(messageDetailDao);
    }

    @Test
    public void saveSSOMessageDetail() {
        SSOMessageDetail messageDetail = ResourceHelper.getJsonResource("sso/common/ssomessagedetail.json", SSOMessageDetail.class);
        ssoMessageRepository.saveSSOMessageDetail(messageDetail);
        verify(messageDetailDao, times(1)).save(any(SSOMessageDetail.class));
        verifyNoMoreInteractions(messageDetailDao);
    }
}
