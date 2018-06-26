package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.model.RichAllocation;
import com.inttra.mercury.cam.bookingnotice.mappers.ContainerToRichContainerMapper;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.core.TeuUtil;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.service.external.CachingContainerTypeService;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import org.assertj.core.api.ThrowableAssert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

public class AllocationEquipmentMatcherTest {
    private static final ContainerType CONTAINER_TYPE_22G0 =
            ContainerType.builder()
                    .typeCode("22G0")
                    .displayCategory("G0")
                    .teu(20)
                    .build();
    private static final ContainerType CONTAINER_TYPE_42G1 =
            ContainerType.builder()
                    .typeCode("42G1")
                    .displayCategory("G1")
                    .teu(40)
                    .build();
    private static final ContainerType CONTAINER_TYPE_62G1 =
            ContainerType.builder()
                    .typeCode("62G2")
                    .displayCategory("G1")
                    .teu(60)
                    .build();
    private static final ContainerType CONTAINER_TYPE_UNEXISTING =
            ContainerType.builder()
                    .typeCode("NOPE")
                    .displayCategory("NOPE")
                    .teu(60)
                    .build();
    private static final ContainerType CONTAINER_TYPE_GENERIC =
            ContainerType.TEU1;

    private CachingContainerTypeService cachingContainerTypeService;

    private AllocationEquipmentMatcher allocationEquipmentMatcher;

    @Before
    public void beforeEach() {
        cachingContainerTypeService = mock(CachingContainerTypeService.class);
        given(cachingContainerTypeService.getContainerType(eq(CONTAINER_TYPE_22G0.getTypeCode())))
                .willReturn(Optional.of(CONTAINER_TYPE_22G0));
        given(cachingContainerTypeService.getContainerType(eq(CONTAINER_TYPE_42G1.getTypeCode())))
                .willReturn(Optional.of(CONTAINER_TYPE_42G1));
        given(cachingContainerTypeService.getContainerType(eq(CONTAINER_TYPE_GENERIC.getTypeCode())))
                .willReturn(Optional.of(CONTAINER_TYPE_GENERIC));
        given(cachingContainerTypeService.getContainerType(eq(CONTAINER_TYPE_62G1.getTypeCode())))
                .willReturn(Optional.of(CONTAINER_TYPE_62G1));
        allocationEquipmentMatcher = new AllocationEquipmentMatcher(cachingContainerTypeService, new ContainerToRichContainerMapper(cachingContainerTypeService));
    }

    @Test
    public void shouldMatchWithExactEquipment() {
        //given
        final BookingNotice bookingNotice = createBookingNotice(new Container(CONTAINER_TYPE_42G1.getTypeCode(), 10));
        final RichAllocation exactMatchAllocation = createRichAllocation(CONTAINER_TYPE_42G1, 10);
        final RichAllocation relatedMatchAllocation = createRichAllocation(CONTAINER_TYPE_62G1, 10);
        final RichAllocation genericMatchAllocation = createRichAllocation(CONTAINER_TYPE_GENERIC, 10);
        final RichAllocation noMatchAllocation = createRichAllocation(CONTAINER_TYPE_22G0, 10);

        //when
        final List<AllocationContainerMatch> bestMatches = allocationEquipmentMatcher.getBestMatches(
                Arrays.asList(exactMatchAllocation, relatedMatchAllocation, genericMatchAllocation, noMatchAllocation),
                bookingNotice);

        //then
        assertThat(bestMatches).containsExactly(
                AllocationContainerMatch.builder()
                        .allocation(exactMatchAllocation.getAllocation())
                        .supply(exactMatchAllocation.getSupply())
                        .bookingContainerType(CONTAINER_TYPE_42G1)
                        .bookingContainer(bookingNotice.getContainers().get(0))
                        .bookingNotice(bookingNotice)
                        .build()
        );
    }

    @Test
    public void shouldMatchWithRelatedEquipment() {
        //given
        final BookingNotice bookingNotice = createBookingNotice(new Container(CONTAINER_TYPE_42G1.getTypeCode(), 10));
        final RichAllocation relatedMatchAllocation = createRichAllocation(CONTAINER_TYPE_62G1, 10);
        final RichAllocation genericMatchAllocation = createRichAllocation(CONTAINER_TYPE_GENERIC, 10);
        final RichAllocation noMatchAllocation = createRichAllocation(CONTAINER_TYPE_22G0, 10);

        //when
        final List<AllocationContainerMatch> bestMatches = allocationEquipmentMatcher.getBestMatches(
                Arrays.asList(relatedMatchAllocation, genericMatchAllocation, noMatchAllocation),
                bookingNotice);

        //then
        assertThat(bestMatches).containsExactly(
                AllocationContainerMatch.builder()
                        .allocation(relatedMatchAllocation.getAllocation())
                        .supply(relatedMatchAllocation.getSupply())
                        .bookingContainerType(CONTAINER_TYPE_42G1)
                        .bookingContainer(bookingNotice.getContainers().get(0))
                        .bookingNotice(bookingNotice)
                        .build()
        );
    }

    @Test
    public void shouldMatchWithGenericEquipment() {
        //given
        final BookingNotice bookingNotice = createBookingNotice(new Container(CONTAINER_TYPE_42G1.getTypeCode(), 10));
        final RichAllocation genericMatchAllocation = createRichAllocation(CONTAINER_TYPE_GENERIC, 10);
        final RichAllocation noMatchAllocation = createRichAllocation(CONTAINER_TYPE_22G0, 10);

        //when
        final List<AllocationContainerMatch> bestMatches = allocationEquipmentMatcher.getBestMatches(
                Arrays.asList(genericMatchAllocation, noMatchAllocation),
                bookingNotice);

        //then
        assertThat(bestMatches).containsExactly(
                AllocationContainerMatch.builder()
                        .allocation(genericMatchAllocation.getAllocation())
                        .supply(genericMatchAllocation.getSupply())
                        .bookingContainerType(CONTAINER_TYPE_42G1)
                        .bookingContainer(bookingNotice.getContainers().get(0))
                        .bookingNotice(bookingNotice)
                        .build()
        );
    }

    @Test
    public void shouldMatchWithoutEquipment() {
        //given
        final BookingNotice bookingNotice = createBookingNotice(new Container(CONTAINER_TYPE_42G1.getTypeCode(), 10));
        final RichAllocation noMatchAllocation = createRichAllocation(CONTAINER_TYPE_22G0, 10);

        //when
        final List<AllocationContainerMatch> bestMatches = allocationEquipmentMatcher.getBestMatches(
                Collections.singletonList(noMatchAllocation),
                bookingNotice);

        //then
        assertThat(bestMatches).containsExactly(
                AllocationContainerMatch.builder()
                        .allocation(noMatchAllocation.getAllocation())
                        .supply(noMatchAllocation.getSupply())
                        .bookingContainerType(CONTAINER_TYPE_42G1)
                        .bookingContainer(bookingNotice.getContainers().get(0))
                        .bookingNotice(bookingNotice)
                        .build()
        );
    }

    @Test
    public void shouldMatchFirstWithMaxTeuForWithoutEquipment() {
        //given
        final BookingNotice bookingNotice = createBookingNotice(
                new Container(CONTAINER_TYPE_42G1.getTypeCode(), 10),
                new Container(CONTAINER_TYPE_62G1.getTypeCode(), 10));
        final RichAllocation allocation1 = createRichAllocation(CONTAINER_TYPE_22G0, 10);
        final RichAllocation allocation2 = createRichAllocation(CONTAINER_TYPE_22G0, 40);

        //when
        final List<AllocationContainerMatch> bestMatches = allocationEquipmentMatcher.getBestMatches(
                Arrays.asList(allocation1, allocation2),
                bookingNotice);

        //then
        assertThat(bestMatches).containsExactly(
                AllocationContainerMatch.builder()
                        .allocation(allocation2.getAllocation())
                        .supply(allocation2.getSupply())
                        .bookingContainerType(CONTAINER_TYPE_42G1)
                        .bookingContainer(bookingNotice.getContainers().get(0))
                        .bookingNotice(bookingNotice)
                        .build(),
                AllocationContainerMatch.builder()
                        .allocation(allocation2.getAllocation())
                        .supply(allocation2.getSupply())
                        .bookingContainerType(CONTAINER_TYPE_62G1)
                        .bookingContainer(bookingNotice.getContainers().get(1))
                        .bookingNotice(bookingNotice)
                        .build()
        );
    }

    @Test
    public void shouldMatchFirstWithUnmatchedAllocationWithEquipment() {
        //given
        final BookingNotice bookingNotice = createBookingNotice(
                new Container(CONTAINER_TYPE_42G1.getTypeCode(), 5),
                new Container(CONTAINER_TYPE_42G1.getTypeCode(), 6),
                new Container(CONTAINER_TYPE_42G1.getTypeCode(), 5));
        final RichAllocation allocation1 = createRichAllocation(CONTAINER_TYPE_42G1, 100);
        final RichAllocation allocation2 = createRichAllocation(CONTAINER_TYPE_42G1, 10);

        //when
        final List<AllocationContainerMatch> bestMatches = allocationEquipmentMatcher.getBestMatches(
                Arrays.asList(allocation1, allocation2),
                bookingNotice);

        //then
        assertThat(bestMatches).containsExactly(
                AllocationContainerMatch.builder()
                        .allocation(allocation1.getAllocation())
                        .supply(allocation1.getSupply())
                        .bookingContainerType(CONTAINER_TYPE_42G1)
                        .bookingContainer(bookingNotice.getContainers().get(0))
                        .bookingNotice(bookingNotice)
                        .build(),
                AllocationContainerMatch.builder()
                        .allocation(allocation2.getAllocation())
                        .supply(allocation2.getSupply())
                        .bookingContainerType(CONTAINER_TYPE_42G1)
                        .bookingContainer(bookingNotice.getContainers().get(1))
                        .bookingNotice(bookingNotice)
                        .build(),
                AllocationContainerMatch.builder()
                        .allocation(allocation1.getAllocation())
                        .supply(allocation1.getSupply())
                        .bookingContainerType(CONTAINER_TYPE_42G1)
                        .bookingContainer(bookingNotice.getContainers().get(2))
                        .bookingNotice(bookingNotice)
                        .build()
        );
    }

    @Test
    public void shouldThrowExceptionWhenBookingNoticeContainerTypeCannotBeResolved() {
        //given
        final BookingNotice bookingNotice = createBookingNotice(new Container("RANDOM", 10));
        final RichAllocation allocation = createRichAllocation(CONTAINER_TYPE_42G1, 10);

        //when
        final ThrowableAssert.ThrowingCallable throwingCallable = () ->
                allocationEquipmentMatcher.getBestMatches(Collections.singletonList(allocation), bookingNotice);

        //then
        assertThatThrownBy(throwingCallable).isInstanceOf(RuntimeException.class);
    }

    @Test
    public void shouldIgnoreAllocationIfContainerTypeCannotBeResolved() {
        //given
        final BookingNotice bookingNotice = createBookingNotice(new Container(CONTAINER_TYPE_22G0.getTypeCode(), 10));
        final RichAllocation allocation1 = createRichAllocation(CONTAINER_TYPE_42G1, 10);
        final RichAllocation allocation2 = createRichAllocation(CONTAINER_TYPE_UNEXISTING, 20);

        //when
        final List<AllocationContainerMatch> bestMatches = allocationEquipmentMatcher.getBestMatches(
                Arrays.asList(allocation1, allocation2),
                bookingNotice);

        //then
        assertThat(bestMatches).containsExactly(
                AllocationContainerMatch.builder()
                        .allocation(allocation1.getAllocation())
                        .supply(allocation1.getSupply())
                        .bookingContainerType(CONTAINER_TYPE_22G0)
                        .bookingContainer(bookingNotice.getContainers().get(0))
                        .bookingNotice(bookingNotice)
                        .build()
        );
    }

    private RichAllocation createRichAllocation(ContainerType containerType, int containerQuantity) {
        return RichAllocation.builder()
                .allocation(Allocation.builder()
                        .allocationId(UUID.randomUUID().toString())
                        .forecastId(UUID.randomUUID().toString())
                        .supplyId(UUID.randomUUID().toString())
                        .quantity(TeuUtil.calculateRoundedUpTeu(containerType, containerQuantity))
                        .build())
                .forecast(Forecast.builder()
                        .details(ForecastDetails.builder()
                                .containerType(containerType.getTypeCode())
                                .build())
                        .build())
                .build();
    }

    private BookingNotice createBookingNotice(Container... containers) {
        return BookingNotice.builder()
                .containers(Arrays.asList(containers))
                .freightForwarderReference(UUID.randomUUID().toString())
                .build();
    }
}
