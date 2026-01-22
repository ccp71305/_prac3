package com.inttra.mercury.audittrail.resource;

import com.inttra.mercury.audittrail.model.AuditTrails;
import com.inttra.mercury.audittrail.service.AuditTrailService;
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
public class AuditTrailResourceUnitTest {

    @InjectMocks
    private AuditTrailResource uut;

    @Mock
    private AuditTrailService auditTrailService;

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void findAuditTrails_returnsOrDoesNotThrow() {
        when(auditTrailService.findAuditTrails(any(), anyString(), anyInt(), anyInt())).thenReturn(
            AuditTrails.builder().total(0).batchsize(0).results(Collections.emptyList()).build()
        );
        assertDoesNotThrow(() -> { var result = uut.findAuditTrails("User", "1", 0, 0); });
    }

    @ParameterizedTest
    @ValueSource(strings = { "User", "NetworkParticipant", "Alias" })
    void findAuditTrails_stringBranch1(String val) {
        when(auditTrailService.findAuditTrails(any(), anyString(), anyInt(), anyInt())).thenReturn(
            AuditTrails.builder().total(0).batchsize(0).results(Collections.emptyList()).build()
        );
        assertDoesNotThrow(() -> { var r = uut.findAuditTrails(val, "1", 0, 0); });
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "test", " ", "null" })
    void findAuditTrails_stringBranch2(String val) {
        when(auditTrailService.findAuditTrails(any(), anyString(), anyInt(), anyInt())).thenReturn(
            AuditTrails.builder().total(0).batchsize(0).results(Collections.emptyList()).build()
        );
        assertDoesNotThrow(() -> { var r = uut.findAuditTrails("User", val, 0, 0); });
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0, 1 })
    void findAuditTrails_intBranch1(int val) {
        when(auditTrailService.findAuditTrails(any(), anyString(), anyInt(), anyInt())).thenReturn(
            AuditTrails.builder().total(0).batchsize(0).results(Collections.emptyList()).build()
        );
        assertDoesNotThrow(() -> { var r = uut.findAuditTrails("User", "1", val, 0); });
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0, 1 })
    void findAuditTrails_intBranch2(int val) {
        when(auditTrailService.findAuditTrails(any(), anyString(), anyInt(), anyInt())).thenReturn(
            AuditTrails.builder().total(0).batchsize(0).results(Collections.emptyList()).build()
        );
        assertDoesNotThrow(() -> { var r = uut.findAuditTrails("User", "1", 0, val); });
    }
}
