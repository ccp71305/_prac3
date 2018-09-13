package com.inttra.mercury.rates.commons.infrastructure.aliases;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.rates.commons.infrastructure.MaerskAliasService;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class AliasProviderTest {
    private MaerskAliasService aliasService;

    @Before
    public void setUp() {
        Injector injector = Guice.createInjector(new AliasModule());
        aliasService = injector.getInstance(MaerskAliasService.class);
    }

    @Test
    public void shouldReturnChargeCodeDescription() {
        //given
        //when
        Optional<String> chargeCodeDescription = aliasService.getChargeCodeDescription("ASO");

        //then
        assertThat(chargeCodeDescription).isPresent();
        assertThat(chargeCodeDescription.get()).isEqualTo("Algerian Stamp Origin");
    }

    @Test
    public void shouldReturnEmptyDescriptionForNonExistentChargeCode() {
        //given
        //when
        Optional<String> chargeCodeDescription = aliasService.getChargeCodeDescription("CHARGE CODE");

        //then
        assertThat(chargeCodeDescription).isEmpty();
    }

    @Test
    public void shouldReturnIdForCompanyName() {
        //given
        //when
        Optional<Integer> companyId = aliasService.getCompanyIdByName("INTTRA");

        //then
        assertThat(companyId).isPresent();
        assertThat(companyId.get()).isEqualTo(1000);
    }

    @Test
    public void shouldReturnEmptyIdForNonExistentCompany() {
        //given
        //when
        Optional<Integer> companyId = aliasService.getCompanyIdByName("COMPANY NAME");

        //then
        assertThat(companyId).isEmpty();
    }

    @Test
    public void shouldReturnInttraCodeForContainerCode() {
        //given
        //when
        Optional<String> inttraContainerCode = aliasService.getContainerCode("20DRY");

        //then
        assertThat(inttraContainerCode).isPresent();
        assertThat(inttraContainerCode.get()).isEqualTo("22G3");
    }

    @Test
    public void shouldReturnEmptyInttraCodeForContainerCode() {
        //given
        //when
        Optional<String> inttraContainerCode = aliasService.getContainerCode("CONTAINER CODE");

        //then
        assertThat(inttraContainerCode).isEmpty();
    }

    @Test
    public void shouldReturnUnlocCodeForLocation() {
        //given
        //when
        Optional<String> unlocCode = aliasService.getUnlocCodeByAlias("AEAMN");

        //then
        assertThat(unlocCode).isPresent();
        assertThat(unlocCode.get()).isEqualTo("AEAJM");
    }

    @Test
    public void shouldReturnEmptyUnlocCode() {
        //given
        //when
        Optional<String> unlocCode = aliasService.getUnlocCodeByAlias("LOCATION");

        //then
        assertThat(unlocCode).isEmpty();
    }

    @Test
    public void shouldReturnMoveTypeWhitespaceAgnostic() {
        //given
        //when
        Optional<String> moveType = aliasService.getMoveType("  CY    /       CY");

        //then
        assertThat(moveType).hasValue("PORT_TO_PORT");
    }

    @Test
    public void shouldReturnMoveTypeCaseInsensitive() {
        //given
        //when
        Optional<String> moveType = aliasService.getMoveType("cy/Cy");

        //then
        assertThat(moveType).hasValue("PORT_TO_PORT");
    }

    @Test
    public void shouldReturnEmptyMoveType() {
        //given
        //when
        Optional<String> moveType = aliasService.getMoveType("PL/BE");

        //then
        assertThat(moveType).isEmpty();
    }

    @Test
    public void shouldReturnRateBasis() {
        //given
        //when
        Optional<String> rateBasis = aliasService.getRateBasis("PeR_DoC");

        //then
        assertThat(rateBasis).hasValue("DOCUMENT");
    }

    @Test
    public void shouldReturnEmptyRateBasis() {
        //given
        //when
        Optional<String> rateBasis = aliasService.getRateBasis("PER_PLANET");

        //then
        assertThat(rateBasis).isEmpty();
    }
}