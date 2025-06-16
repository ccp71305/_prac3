package com.inttra.mercury.webbl.persistence;

import com.inttra.mercury.webbl.model.RetryRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


class RetryRequestDaoTest {

    private RetryRequestDao dao;
    private RetryRequestMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = mock(RetryRequestMapper.class);
        dao = new RetryRequestDao();
        dao.mapper = mapper;
    }

    @Test
    void loadRetryRequests_shouldReturnList() {
        List<RetryRequest> expected = List.of(new RetryRequest());
        when(mapper.getRetryRequests()).thenReturn(expected);
        assertThat(dao.loadRetryRequests()).isEqualTo(expected);
    }

    @Test
    void loadRetryRequests_shouldReturnEmptyList() {
        when(mapper.getRetryRequests()).thenReturn(List.of());
        assertThat(dao.loadRetryRequests()).isEmpty();
    }

    @Test
    void getDBDate_shouldReturnDate() {
        Date now = new Date();
        when(mapper.getDBDate()).thenReturn(now);
        assertThat(dao.getDBDate()).isEqualTo(now);
    }

    @Test
    void update_shouldDelegateToMapper() {
        RetryRequest req = new RetryRequest();
        dao.update(req);
        verify(mapper).updateRetryRequest(req);
    }

    @Test
    void insert_shouldDelegateToMapper() {
        RetryRequest req = new RetryRequest();
        dao.insert(req);
        verify(mapper).insertRetryRequest(req);
    }

    @Test
    void delete_shouldDelegateToMapper() {
        RetryRequest req = new RetryRequest();
        dao.delete(req);
        verify(mapper).deleteRetryRequest(req);
    }
}