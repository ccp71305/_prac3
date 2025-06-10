package com.inttra.mercury.webbl.inbound.service;

import com.inttra.mercury.webbl.model.RetryRequest;
import com.inttra.mercury.webbl.persistence.RetryRequestDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RetryRequestServiceTest {

    private RetryRequestDao requestDao;
    private RetryRequestService service;

    @BeforeEach
    void setUp() {
        requestDao = mock(RetryRequestDao.class);
        service = new RetryRequestService(requestDao);
    }

    @Test
    void getDBDate_returnsDateFromDao() {
        Date now = new Date();
        when(requestDao.getDBDate()).thenReturn(now);

        Date result = service.getDBDate();

        assertThat(result).isEqualTo(now);
        verify(requestDao).getDBDate();
    }

    @Test
    void insert_delegatesToDao() {
        RetryRequest req = mock(RetryRequest.class);

        service.insert(req);

        verify(requestDao).insert(req);
    }

    @Test
    void update_delegatesToDao() {
        RetryRequest req = mock(RetryRequest.class);

        service.update(req);

        verify(requestDao).update(req);
    }

    @Test
    void delete_delegatesToDao() {
        RetryRequest req = mock(RetryRequest.class);

        service.delete(req);

        verify(requestDao).delete(req);
    }

    @Test
    void loadRetryRequests_returnsListFromDao() {
        List<RetryRequest> expected = List.of(mock(RetryRequest.class));
        when(requestDao.loadRetryRequests()).thenReturn(expected);

        List<RetryRequest> result = service.loadRetryRequests();

        assertThat(result).isEqualTo(expected);
        verify(requestDao).loadRetryRequests();
    }
}