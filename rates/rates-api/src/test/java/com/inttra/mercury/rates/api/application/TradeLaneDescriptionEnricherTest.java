package com.inttra.mercury.rates.api.application;

import com.inttra.mercury.rates.commons.application.aliasing.TradeLaneToDescriptionLookup;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.Carrier;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;

public class TradeLaneDescriptionEnricherTest {
    private static final String EVERGREEN_SCAC = "EGLV";
    private static final String MAERSK_SCAC = "MAEU";
    private static final String SAFM_SCAC = "SAFM";

    private final TradeLaneToDescriptionLookup maerskLookup = Mockito.mock(TradeLaneToDescriptionLookup.class);
    private final TradeLaneToDescriptionLookup evergreenLookup = Mockito.mock(TradeLaneToDescriptionLookup.class);

    private TradeLaneDescriptionEnricher enricher;

    @Before
    public void setUp() {
        enricher = new TradeLaneDescriptionEnricher(maerskLookup, evergreenLookup);
    }

    @Test
    public void shouldEnrichRateWithMaerskDescription() {
        //given
        given(maerskLookup.lookupTradeLaneDescription("A2S")).willReturn(Optional.of("FAR EAST (NORTH & CHINA) - OCEANIA (AUSTRALIA & PACIFIC ISLANDS"));
        CanonicalRate rate = createRate(MAERSK_SCAC, "A2S");

        //when
        enricher.enrichWithTradeLaneDesription(rate);

        //then
        assertThat(rate.getTradeLaneDescription()).isNotBlank().isEqualTo("FAR EAST (NORTH & CHINA) - OCEANIA (AUSTRALIA & PACIFIC ISLANDS");
    }

    @Test
    public void shouldEnrichRateWithSafmDescription() {
        //given
        given(maerskLookup.lookupTradeLaneDescription("A2S")).willReturn(Optional.of("FAR EAST (NORTH & CHINA) - OCEANIA (AUSTRALIA & PACIFIC ISLANDS"));
        CanonicalRate rate = createRate(SAFM_SCAC, "A2S");

        //when
        enricher.enrichWithTradeLaneDesription(rate);

        //then
        assertThat(rate.getTradeLaneDescription()).isNotBlank().isEqualTo("FAR EAST (NORTH & CHINA) - OCEANIA (AUSTRALIA & PACIFIC ISLANDS");
    }

    @Test
    public void shouldEnrichRateWithEvergreenDescription() {
        //given
        given(evergreenLookup.lookupTradeLaneDescription("603")).willReturn(Optional.of("USA, PUERTO RICO TO FAR EAST & I.S.C."));
        CanonicalRate rate = createRate(EVERGREEN_SCAC, "603");

        //when
        enricher.enrichWithTradeLaneDesription(rate);

        //then
        assertThat(rate.getTradeLaneDescription()).isNotBlank().isEqualTo("USA, PUERTO RICO TO FAR EAST & I.S.C.");
    }

    @Test
    public void shouldEnrichRateWithTradeLaneAsDescription() {
        //given
        given(maerskLookup.lookupTradeLaneDescription(anyString())).willReturn(Optional.empty());
        given(evergreenLookup.lookupTradeLaneDescription(anyString())).willReturn(Optional.empty());
        CanonicalRate maerskRate = createRate(MAERSK_SCAC, "603");
        CanonicalRate evergreenRate = createRate(EVERGREEN_SCAC, "A2S");

        //when
        enricher.enrichWithTradeLaneDesription(maerskRate);
        enricher.enrichWithTradeLaneDesription(evergreenRate);

        //then
        assertThat(maerskRate.getTradeLaneDescription()).isNotBlank().isEqualTo(maerskRate.getTradeLane());
        assertThat(evergreenRate.getTradeLaneDescription()).isNotBlank().isEqualTo(evergreenRate.getTradeLane());
    }

    @Test
    public void shouldNotIntersectWithCarriersSpecificDescription() {
        //given
        given(maerskLookup.lookupTradeLaneDescription("A2S")).willReturn(Optional.of("FAR EAST (NORTH & CHINA) - OCEANIA (AUSTRALIA & PACIFIC ISLANDS"));
        given(evergreenLookup.lookupTradeLaneDescription("603")).willReturn(Optional.of("USA, PUERTO RICO TO FAR EAST & I.S.C."));
        CanonicalRate maerskRate = createRate(MAERSK_SCAC, "603");
        CanonicalRate evergreenRate = createRate(EVERGREEN_SCAC, "A2S");

        //when
        enricher.enrichWithTradeLaneDesription(maerskRate);
        enricher.enrichWithTradeLaneDesription(evergreenRate);

        //then
        assertThat(maerskRate.getTradeLaneDescription()).isNotBlank().isEqualTo(maerskRate.getTradeLane());
        assertThat(evergreenRate.getTradeLaneDescription()).isNotBlank().isEqualTo(evergreenRate.getTradeLane());
    }

    private CanonicalRate createRate(String scac, String tradeLane) {
        return CanonicalRate.builder()
                .carrier(Carrier.builder().scac(scac).build())
                .tradeLane(tradeLane)
                .build();
    }
}