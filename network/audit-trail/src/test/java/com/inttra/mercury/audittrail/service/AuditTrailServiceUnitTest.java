package com.inttra.mercury.audittrail.service;

import com.inttra.mercury.audittrail.model.AuditTrails;
import com.inttra.mercury.audittrail.model.EntityType;
import com.inttra.mercury.audittrail.persistance.AuditTrailDao;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuditTrailServiceUnitTest {

    @InjectMocks
    private AuditTrailService uut;

    @Mock
    private AuditTrailDao auditTrailDao;

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void addAuditTrail_coversVoidPath() {
        assertDoesNotThrow(() -> { uut.addAuditTrail(null); });
    }

    @Test
    void addAuditTrails_coversVoidPath() {
        assertDoesNotThrow(() -> { uut.addAuditTrails(Collections.emptyList()); });
    }

    @Test
    void findAuditTrails_returnsOrDoesNotThrow() {
        when(auditTrailDao.findAuditTrails(anyList(), anyString(), anyInt(), anyInt())).thenReturn(
            AuditTrails.builder().total(0).batchsize(0).results(Collections.emptyList()).build()
        );
        assertDoesNotThrow(() -> { var result = uut.findAuditTrails(EntityType.User, "", 0, 0); });
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "test", " ", "null" })
    void findAuditTrails_stringBranch(String val) {
        when(auditTrailDao.findAuditTrails(anyList(), anyString(), anyInt(), anyInt())).thenReturn(
            AuditTrails.builder().total(0).batchsize(0).results(Collections.emptyList()).build()
        );
        assertDoesNotThrow(() -> { var r = uut.findAuditTrails(EntityType.User, val, 0, 0); });
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0, 1 })
    void findAuditTrails_intBranch1(int val) {
        when(auditTrailDao.findAuditTrails(anyList(), anyString(), anyInt(), anyInt())).thenReturn(
            AuditTrails.builder().total(0).batchsize(0).results(Collections.emptyList()).build()
        );
        assertDoesNotThrow(() -> { var r = uut.findAuditTrails(EntityType.User, "", val, 0); });
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0, 1 })
    void findAuditTrails_intBranch2(int val) {
        when(auditTrailDao.findAuditTrails(anyList(), anyString(), anyInt(), anyInt())).thenReturn(
            AuditTrails.builder().total(0).batchsize(0).results(Collections.emptyList()).build()
        );
        assertDoesNotThrow(() -> { var r = uut.findAuditTrails(EntityType.User, "", 0, val); });
    }
}
