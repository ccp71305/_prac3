package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.service.external.CachingContainerTypeService;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

public class SupplyMatchPrioritizerTest {
    private CachingContainerTypeService cachingContainerTypeService = mock(CachingContainerTypeService.class);
    private SupplyMatchPrioritizer supplyMatchPrioritizer;

    @Before
    public void beforeEach() {
        given(cachingContainerTypeService.getContainerType(any())).willReturn(Optional.of(ContainerType.builder().typeCode("22G0").length(20d)
                .height(8.5d).shortDescription("SAI").teu(1).build()));
        ContainerCalculator containerCalculator = new ContainerCalculator(cachingContainerTypeService);
        supplyMatchPrioritizer = new SupplyMatchPrioritizer(containerCalculator);
    }

    @Test
    public void shouldPrioritizePortSuppliesOverTeuMatch() {
        //given
        final BookingNotice bookingNotice = createBookingNotice(40);
        final Supply portSupply = createSupply(SupplyBy.PORT, 60);
        final Supply serviceSupply = createSupply(SupplyBy.SERVICE, 40);

        //when
        final Optional<Supply> bestMatchedSupply = supplyMatchPrioritizer.getBestMatch(Arrays.asList(portSupply, serviceSupply), bookingNotice);

        //then
        assertThat(bestMatchedSupply).hasValue(portSupply);
    }

    @Test
    public void shouldPrioritizeExactTeuMatch() {
        //given
        final BookingNotice bookingNotice = createBookingNotice(40);
        final Supply supply1 = createSupply(SupplyBy.SERVICE, 20);
        final Supply supply2 = createSupply(SupplyBy.SERVICE, 40);
        final Supply supply3 = createSupply(SupplyBy.SERVICE, 60);

        //when
        final Optional<Supply> bestMatchedSupply = supplyMatchPrioritizer.getBestMatch(Arrays.asList(supply1, supply2, supply3), bookingNotice);

        //then
        assertThat(bestMatchedSupply).hasValue(supply2);
    }

    @Test
    public void shouldPrioritizeUnderbookingOverOverbooking() {
        //given
        final BookingNotice bookingNotice = createBookingNotice(45);
        final Supply supply1 = createSupply(SupplyBy.SERVICE, 20);
        final Supply supply2 = createSupply(SupplyBy.SERVICE, 60);

        //when
        final Optional<Supply> bestMatchedSupply = supplyMatchPrioritizer.getBestMatch(Arrays.asList(supply1, supply2), bookingNotice);

        //then
        assertThat(bestMatchedSupply).hasValue(supply2);
    }

    private BookingNotice createBookingNotice(int teu) {
        return BookingNotice.builder()
                .containers(Collections.singletonList(new Container("1CO", teu)))
                .build();
    }

    private Supply createSupply(SupplyBy supplyBy, int teu) {
        return Supply.builder()
                .details(SupplyDetails.builder().supplyBy(supplyBy).build())
                .teuQuantity(teu)
                .build();
    }
}
