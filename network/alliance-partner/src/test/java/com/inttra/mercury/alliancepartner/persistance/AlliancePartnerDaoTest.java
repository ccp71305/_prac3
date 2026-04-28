package com.inttra.mercury.alliancepartner.persistance;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mockingDetails;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.alliancepartner.model.AlliancePartner;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerType;
import com.inttra.mercury.alliancepartner.model.Partnership;

import org.mockito.invocation.Invocation;

@ExtendWith(MockitoExtension.class)
class AlliancePartnerDaoTest {

    @Mock
    private AlliancePartnerMapper alliancePartnerMapper;

    private AlliancePartnerDao dao;

    @BeforeEach
    void setUp() {
        dao = new AlliancePartnerDao(alliancePartnerMapper);
    }

    @Test
    void getMapper_returnsInjectedMapper() {
        assertSame(alliancePartnerMapper, dao.getMapper());
    }

    @Test
    void getAlliancePartner_returnsMapperResult() {
        AlliancePartner expected = new AlliancePartner();
        expected.setId(55);
        when(alliancePartnerMapper.getAlliancePartner(55)).thenReturn(expected);

        AlliancePartner actual = dao.getAlliancePartner(55);

        assertSame(expected, actual);
        verify(alliancePartnerMapper).getAlliancePartner(55);
    }

    @Test
    void searchAlliancePartner_returnsMapperResult() {
        AlliancePartner first = new AlliancePartner();
        first.setId(21);
        AlliancePartner second = new AlliancePartner();
        second.setId(22);
        List<AlliancePartner> expected = Arrays.asList(first, second);
        when(alliancePartnerMapper.searchAlliancePartner(300, "Atlas", "US", "Chicago", null, null)).thenReturn(expected);

        List<AlliancePartner> actual = dao.searchAlliancePartner(300, "Atlas", "US", "Chicago", null, null);

        assertSame(expected, actual);
        verify(alliancePartnerMapper).searchAlliancePartner(300, "Atlas", "US", "Chicago", null, null);
    }

    @Test
    void searchAlliancePartner_forwardsPartialFiltersToMapper() {
        List<AlliancePartner> expected = Arrays.asList();
        when(alliancePartnerMapper.searchAlliancePartner(300, null, null, "Chicago", null, null)).thenReturn(expected);

        List<AlliancePartner> actual = dao.searchAlliancePartner(300, null, null, "Chicago", null, null);

        assertSame(expected, actual);
        verify(alliancePartnerMapper).searchAlliancePartner(300, null, null, "Chicago", null, null);
    }

    @Test
    void exportAlliancePartners_returnsMapperResult() {
        List<AlliancePartner> expected = Arrays.asList(new AlliancePartner());
        when(alliancePartnerMapper.exportAlliancePartners(Arrays.asList(1, 2))).thenReturn(expected);

        List<AlliancePartner> actual = dao.exportAlliancePartners(Arrays.asList(1, 2));

        assertSame(expected, actual);
        verify(alliancePartnerMapper).exportAlliancePartners(Arrays.asList(1, 2));
    }

    @Test
    void insertAlliancePartner_delegatesToMapperAndReturnsPayload() {
        AlliancePartner payload = new AlliancePartner();

        AlliancePartner actual = dao.insertAlliancePartner(payload);

        assertSame(payload, actual);
        verify(alliancePartnerMapper).insertAlliancePartner(payload);
    }

    @Test
    void mapPartners_delegatesAlliancePartnerIdPayloadAndUserToMapper() {
        AlliancePartner payload = new AlliancePartner();

        invokeMapPartners(1, payload, "testUser");

        Invocation invocation = findInvocationByMethodName(alliancePartnerMapper, "mapPartners");
        assertNotNull(invocation,
                "Expected AlliancePartnerMapper.mapPartners(Integer, AlliancePartner, String) to be invoked");
        assertEquals(Integer.valueOf(1), invocation.getArgument(0));
        assertSame(payload, invocation.getArgument(1));
        assertEquals("testUser", invocation.getArgument(2));
    }

    @Test
    void demapPartners_delegatesAlliancePartnerIdAndNetworkParticipantIdToMapper() {
        dao.demapPartners(1, 202);

        verify(alliancePartnerMapper).demapPartners(1, 202);
    }

    @Test
    void getMappedAlliancePartnerIdsByNetworkParticipantId_returnsMapperResult() {
        List<Integer> expected = Arrays.asList(1, 2);
        when(alliancePartnerMapper.getMappedAlliancePartnerIdsByNetworkParticipantId(202)).thenReturn(expected);

        List<Integer> actual = dao.getMappedAlliancePartnerIdsByNetworkParticipantId(202);

        assertSame(expected, actual);
        verify(alliancePartnerMapper).getMappedAlliancePartnerIdsByNetworkParticipantId(202);
    }

    @Test
    void getPartnerships_returnsMapperResult() {
        Partnership partnership = new Partnership();
        partnership.setPartnerName("Ocean Link");
        List<Partnership> expected = Arrays.asList(partnership);
        when(alliancePartnerMapper.getPartnerships(202)).thenReturn(expected);

        List<Partnership> actual = dao.getPartnerships(202);

        assertSame(expected, actual);
        verify(alliancePartnerMapper).getPartnerships(202);
    }

        @Test
        void findAlliancePartnerByNetworkParticipantIdAndType_returnsMapperResult() {
        AlliancePartner expected = new AlliancePartner();
        expected.setId(91);
        when(alliancePartnerMapper.findAlliancePartnerByNetworkParticipantIdAndType(77,
            AlliancePartnerType.RESELLER.getValue())).thenReturn(expected);

        AlliancePartner actual = dao.findAlliancePartnerByNetworkParticipantIdAndType(77,
            AlliancePartnerType.RESELLER.getValue());

        assertSame(expected, actual);
        verify(alliancePartnerMapper).findAlliancePartnerByNetworkParticipantIdAndType(77,
            AlliancePartnerType.RESELLER.getValue());
        }

    @Test
    void getAlliancePartner_returnsNull_whenMapperReturnsNull() {
        when(alliancePartnerMapper.getAlliancePartner(999)).thenReturn(null);

        AlliancePartner actual = dao.getAlliancePartner(999);

        assertSame(null, actual);
        verify(alliancePartnerMapper).getAlliancePartner(999);
    }

    @Test
    void editAlliancePartner_delegatesToMapperAndReturnsRefreshedEntity() {
        AlliancePartner payload = new AlliancePartner();
        payload.setId(42);
        payload.setAlliancePartnerType(AlliancePartnerType.RESELLER.getValue());

        AlliancePartner refreshed = new AlliancePartner();
        refreshed.setId(42);
        refreshed.setAlliancePartnerType(AlliancePartnerType.INTERMEDIARY.getValue());
        when(alliancePartnerMapper.getAlliancePartner(42)).thenReturn(refreshed);

        AlliancePartner actual = invokeEditAlliancePartner(42, payload, "testUser");

        assertSame(refreshed, actual);
        Invocation invocation = findInvocationByMethodName(alliancePartnerMapper, "editAlliancePartner");
        assertNotNull(invocation,
                "Expected AlliancePartnerMapper.editAlliancePartner(Integer, AlliancePartner, String, Date) to be invoked");
        assertEquals(Integer.valueOf(42), invocation.getArgument(0));
        assertSame(payload, invocation.getArgument(1));
        assertEquals("testUser", invocation.getArgument(2));
    }

    private void invokeMapPartners(Integer alliancePartnerId, AlliancePartner alliancePartner, String updatedBy) {
        try {
            Method method = AlliancePartnerDao.class.getMethod("mapPartners", Integer.class, AlliancePartner.class,
                    String.class);
            method.invoke(dao, alliancePartnerId, alliancePartner, updatedBy);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected AlliancePartnerDao.mapPartners(Integer, AlliancePartner, String) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access AlliancePartnerDao.mapPartners", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("AlliancePartnerDao.mapPartners threw checked exception", cause);
        }
    }

    @Test
    void exportAlliancePartners_withNullIdList_callsMapperWithNull() {
        List<AlliancePartner> expected = Arrays.asList();
        when(alliancePartnerMapper.exportAlliancePartners(null)).thenReturn(expected);

        List<AlliancePartner> actual = dao.exportAlliancePartners(null);

        assertSame(expected, actual);
        verify(alliancePartnerMapper).exportAlliancePartners(null);
    }

    @Test
    void exportAlliancePartners_withEmptyIdList_callsMapperWithEmpty() {
        List<AlliancePartner> expected = Arrays.asList();
        when(alliancePartnerMapper.exportAlliancePartners(Arrays.asList())).thenReturn(expected);

        List<AlliancePartner> actual = dao.exportAlliancePartners(Arrays.asList());

        assertSame(expected, actual);
        verify(alliancePartnerMapper).exportAlliancePartners(Arrays.asList());
    }

    @Test
    void exportAlliancePartners_withMultipleIds_callsMapperWithIds() {
        AlliancePartner partner1 = new AlliancePartner();
        AlliancePartner partner2 = new AlliancePartner();
        List<AlliancePartner> expected = Arrays.asList(partner1, partner2);
        when(alliancePartnerMapper.exportAlliancePartners(Arrays.asList(5, 10, 15))).thenReturn(expected);

        List<AlliancePartner> actual = dao.exportAlliancePartners(Arrays.asList(5, 10, 15));

        assertEquals(2, actual.size());
        assertSame(expected, actual);
        verify(alliancePartnerMapper).exportAlliancePartners(Arrays.asList(5, 10, 15));
    }

    @Test
    void demapAllPartnersByAlliancePartnerId_delegatesAlliancePartnerIdToMapper() {
        dao.demapAllPartnersByAlliancePartnerId(500);

        verify(alliancePartnerMapper).demapAllPartnersByAlliancePartnerId(500);
    }

    @Test
    void demapAllPartnersByAlliancePartnerId_deletesAllMappingsForAlliancePartner() {
        Integer alliancePartnerId = 750;
        
        dao.demapAllPartnersByAlliancePartnerId(alliancePartnerId);

        verify(alliancePartnerMapper).demapAllPartnersByAlliancePartnerId(750);
    }

    private AlliancePartner invokeEditAlliancePartner(Integer alliancePartnerId, AlliancePartner alliancePartner,
            String updatedBy) {
        try {
            Method method = AlliancePartnerDao.class.getMethod("editAlliancePartner", Integer.class,
                    AlliancePartner.class, String.class);
            return (AlliancePartner) method.invoke(dao, alliancePartnerId, alliancePartner, updatedBy);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected AlliancePartnerDao.editAlliancePartner(Integer, AlliancePartner, String) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access AlliancePartnerDao.editAlliancePartner", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("AlliancePartnerDao.editAlliancePartner threw checked exception", cause);
        }
    }

    private Invocation findInvocationByMethodName(Object mock, String methodName) {
        return mockingDetails(mock).getInvocations().stream()
                .filter(invocation -> invocation.getMethod().getName().equals(methodName))
                .findFirst()
                .orElse(null);
    }
}