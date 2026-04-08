package com.inttra.mercury.alliancepartner.persistance;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.alliancepartner.model.AlliancePartner;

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
        when(alliancePartnerMapper.searchAlliancePartner(300, "Atlas", "US", "Chicago")).thenReturn(expected);

        List<AlliancePartner> actual = dao.searchAlliancePartner(300, "Atlas", "US", "Chicago");

        assertSame(expected, actual);
        verify(alliancePartnerMapper).searchAlliancePartner(300, "Atlas", "US", "Chicago");
    }

    @Test
    void searchAlliancePartner_forwardsPartialFiltersToMapper() {
        List<AlliancePartner> expected = Arrays.asList();
        when(alliancePartnerMapper.searchAlliancePartner(300, null, null, "Chicago")).thenReturn(expected);

        List<AlliancePartner> actual = dao.searchAlliancePartner(300, null, null, "Chicago");

        assertSame(expected, actual);
        verify(alliancePartnerMapper).searchAlliancePartner(300, null, null, "Chicago");
    }

    @Test
    void insertAlliancePartner_delegatesToMapperAndReturnsPayload() {
        AlliancePartner payload = new AlliancePartner();

        AlliancePartner actual = dao.insertAlliancePartner(payload);

        assertSame(payload, actual);
        verify(alliancePartnerMapper).insertAlliancePartner(payload);
    }

    @Test
    void getAlliancePartner_returnsNull_whenMapperReturnsNull() {
        when(alliancePartnerMapper.getAlliancePartner(999)).thenReturn(null);

        AlliancePartner actual = dao.getAlliancePartner(999);

        assertSame(null, actual);
        verify(alliancePartnerMapper).getAlliancePartner(999);
    }
}