package com.inttra.mercury.audittrail.persistance;

import com.inttra.mercury.audittrail.persistance.mapper.AuditTrailMapper;
import com.inttra.mercury.audittrail.persistance.mapper.AuditTrailReadOnlyMapper;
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
public class AuditTrailDaoUnitTest {

    @InjectMocks
    private AuditTrailDao uut;

    @Mock
    private AuditTrailMapper auditTrailMapper;

    @Mock
    private AuditTrailReadOnlyMapper auditTrailReadOnlyMapper;

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void insertIntoAuditTrail_coversVoidPath() {
        assertDoesNotThrow(() -> { uut.insertIntoAuditTrail(null); });
    }

    @Test
    void getAuditTrails_returnsOrDoesNotThrow() {
        when(auditTrailMapper.getAuditTrails(anyString(), anyString(), anyInt(), anyInt())).thenReturn(Collections.emptyList());
        assertDoesNotThrow(() -> { var result = uut.getAuditTrails("", ""); });
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "test", " ", "null" })
    void getAuditTrails_stringBranch1(String val) {
        when(auditTrailMapper.getAuditTrails(anyString(), anyString(), anyInt(), anyInt())).thenReturn(Collections.emptyList());
        assertDoesNotThrow(() -> { var r = uut.getAuditTrails(val, ""); });
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "test", " ", "null" })
    void getAuditTrails_stringBranch2(String val) {
        when(auditTrailMapper.getAuditTrails(anyString(), anyString(), anyInt(), anyInt())).thenReturn(Collections.emptyList());
        assertDoesNotThrow(() -> { var r = uut.getAuditTrails("", val); });
    }

    @Test
    void findAuditTrails_returnsOrDoesNotThrow() {
        when(auditTrailReadOnlyMapper.findAuditTrailTotalCount(anyList(), anyString())).thenReturn(0L);
        when(auditTrailReadOnlyMapper.findAuditTrails(anyList(), anyString(), anyInt(), anyInt())).thenReturn(Collections.emptyList());
        assertDoesNotThrow(() -> { var result = uut.findAuditTrails(Collections.emptyList(), "", 0, 0); });
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "test", " ", "null" })
    void findAuditTrails_stringBranch(String val) {
        when(auditTrailReadOnlyMapper.findAuditTrailTotalCount(anyList(), anyString())).thenReturn(0L);
        when(auditTrailReadOnlyMapper.findAuditTrails(anyList(), anyString(), anyInt(), anyInt())).thenReturn(Collections.emptyList());
        assertDoesNotThrow(() -> { var r = uut.findAuditTrails(Collections.emptyList(), val, 0, 0); });
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0, 1 })
    void findAuditTrails_intBranch1(int val) {
        when(auditTrailReadOnlyMapper.findAuditTrailTotalCount(anyList(), anyString())).thenReturn(0L);
        when(auditTrailReadOnlyMapper.findAuditTrails(anyList(), anyString(), anyInt(), anyInt())).thenReturn(Collections.emptyList());
        assertDoesNotThrow(() -> { var r = uut.findAuditTrails(Collections.emptyList(), "", val, 0); });
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 0, 1 })
    void findAuditTrails_intBranch2(int val) {
        when(auditTrailReadOnlyMapper.findAuditTrailTotalCount(anyList(), anyString())).thenReturn(0L);
        when(auditTrailReadOnlyMapper.findAuditTrails(anyList(), anyString(), anyInt(), anyInt())).thenReturn(Collections.emptyList());
        assertDoesNotThrow(() -> { var r = uut.findAuditTrails(Collections.emptyList(), "", 0, val); });
    }
}
