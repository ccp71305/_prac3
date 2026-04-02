package com.inttra.mercury.webbl.inbound.service;

import com.inttra.mercury.webbl.model.WebBLProcessRequest;
import com.inttra.mercury.webbl.model.schema.BlCrossReferenceType;
import com.inttra.mercury.webbl.persistence.WebBLDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class WebBLServiceTest {

    private WebBLDao webBLDao;
    private WebBLService webBLService;

    @BeforeEach
    void setUp() {
        webBLDao = mock(WebBLDao.class);
        webBLService = new WebBLService();
        // Inject mock via reflection since field is package-private
        try {
            var field = WebBLService.class.getDeclaredField("webBLDao");
            field.setAccessible(true);
            field.set(webBLService, webBLDao);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void loadWebBLProcessRequestList_returnsList() {
        List<WebBLProcessRequest> expected = List.of(WebBLProcessRequest.builder().webBLFeedId(1).build());
        when(webBLDao.loadRetryRequests()).thenReturn(expected);

        List<WebBLProcessRequest> result = webBLService.loadWebBLProcessRequestList();

        assertThat(result).isEqualTo(expected);
        verify(webBLDao).loadRetryRequests();
    }

    @Test
    void claimAndLoadWebBLProcessRequests_delegatesToDao() {
        List<WebBLProcessRequest> expected = List.of(WebBLProcessRequest.builder().webBLFeedId(1).blId(100).build());
        when(webBLDao.claimAndLoadRequests()).thenReturn(expected);

        List<WebBLProcessRequest> result = webBLService.claimAndLoadWebBLProcessRequests();

        assertThat(result).isEqualTo(expected);
        verify(webBLDao).claimAndLoadRequests();
    }

    @Test
    void claimAndLoadWebBLProcessRequests_returnsEmptyList_whenNoneAvailable() {
        when(webBLDao.claimAndLoadRequests()).thenReturn(List.of());

        List<WebBLProcessRequest> result = webBLService.claimAndLoadWebBLProcessRequests();

        assertThat(result).isEmpty();
        verify(webBLDao).claimAndLoadRequests();
    }

    @Test
    void updateWebBLProcessRequests_delegatesToDao() {
        List<WebBLProcessRequest> requests = List.of(WebBLProcessRequest.builder().webBLFeedId(2).build());
        String status = "COMPLETED";

        webBLService.updateWebBLProcessRequests(requests, status);

        verify(webBLDao).updateWebBLProcessRequests(requests, status);
    }

    @Test
    void purgeWebBLProcessRequests_returnsCount() {
        when(webBLDao.purgeWebBLProcessRequests()).thenReturn(3);

        Integer result = webBLService.purgeWebBLProcessRequests();

        assertThat(result).isEqualTo(3);
        verify(webBLDao).purgeWebBLProcessRequests();
    }

    @Test
    void getBlCrossReferenceType_returnsType() {
        BlCrossReferenceType expected = mock(BlCrossReferenceType.class);
        when(webBLDao.getBlCrossReferenceType(42)).thenReturn(expected);

        BlCrossReferenceType result = webBLService.getBlCrossReferenceType(42);

        assertThat(result).isSameAs(expected);
        verify(webBLDao).getBlCrossReferenceType(42);
    }
}