package com.inttra.mercury.cam.contract.service;

import com.inttra.mercury.cam.contract.model.ContractTracker;
import com.inttra.mercury.cam.contract.persistence.ContractTrackerDao;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ContractTrackerTest {

    private static final String CONTRACT_NUMBER = "constract-number-#2";
    private static final String FORCAST_ID = "forecast-id-#1";
    private static final String UNIQUE_ID = "unique-id-1";
    private static final ContractTracker trackerRecord = ContractTracker.builder()
            .uniqueId(UNIQUE_ID)
            .contractId(CONTRACT_NUMBER)
            .forecastId(FORCAST_ID)
            .build();

    @Mock
    private ContractTrackerDao contractTrackerDao;

    @InjectMocks
    private ContractTrackerService contractTrackerService;

    @Before
    public void setUp() throws Exception {
    }

    @Test
    public void isNotUsed_ifReturnsEmptyList() {
        // given
        given(contractTrackerDao.findByContractId(CONTRACT_NUMBER)).willReturn(new ArrayList<>());

        // when / then
        boolean isUsed = contractTrackerService.isContractUsed(CONTRACT_NUMBER);

        assertThat(isUsed).isFalse();
    }

    @Test
    public void isUsed_ifReturnsNotEmptyList() {
        // given
        ContractTracker contractTracker = ContractTracker.builder()
                .contractId(CONTRACT_NUMBER)
                .build();
        given(contractTrackerDao.findByContractId(CONTRACT_NUMBER)).willReturn(Collections.singletonList(contractTracker));

        // when / then
        boolean isUsed = contractTrackerService.isContractUsed(CONTRACT_NUMBER);

        assertThat(isUsed).isTrue();
    }

    @Test
    public void updateForecastTracker_shouldNotCallSave_IfNoNewContract() {
        // given
        ContractTracker existingContractTracker = ContractTracker.builder()
                .contractId(CONTRACT_NUMBER)
                .forecastId(FORCAST_ID)
                .build();
        given(contractTrackerDao.findByForecastId(FORCAST_ID)).willReturn(Collections.singletonList(existingContractTracker));
        List<AllocationPreference> preferences = Collections.singletonList(AllocationPreference.builder()
                .contractId(CONTRACT_NUMBER)
                .build());
        ForecastDetails forecastDetails = ForecastDetails.builder().allocationPreferences(preferences).build();
        Forecast forecast = Forecast.builder()
                .uniqueId(FORCAST_ID)
                .details(forecastDetails)
                .build();

        // when
        contractTrackerService.updateForecastTrackers(forecast);

        // then
        verify(contractTrackerDao).findByForecastId(FORCAST_ID);
        verifyNoMoreInteractions(contractTrackerDao);
    }

    @Test
    public void updateForecastTracker_shouldCallSave_IfNewContractPassedIn() {
        // given
        given(contractTrackerDao.findByForecastId(FORCAST_ID)).willReturn(new ArrayList<>());
        List<AllocationPreference> preferences = Collections.singletonList(
                AllocationPreference.builder()
                .contractId(CONTRACT_NUMBER)
                .build());
        ForecastDetails forecastDetails = ForecastDetails.builder().allocationPreferences(preferences).build();
        Forecast forecast = Forecast.builder()
                .uniqueId(FORCAST_ID)
                .details(forecastDetails)
                .build();

        // when
        contractTrackerService.updateForecastTrackers(forecast);

        // then
        verify(contractTrackerDao).findByForecastId(FORCAST_ID);
        verify(contractTrackerDao).save(eq(trackerRecord));
    }

    @Test
    public void updateForecastTracker_shouldCallOneTime_IfTwoSameContractPassedIn() {
        // given
        List<ContractTracker> existingContractTrackers = new ArrayList<>();
        given(contractTrackerDao.findByForecastId(FORCAST_ID)).willReturn(existingContractTrackers);
        List<AllocationPreference> preferences = Arrays.asList(
                AllocationPreference.builder()
                        .contractId(CONTRACT_NUMBER)
                        .build(),
                AllocationPreference.builder()
                        .contractId(CONTRACT_NUMBER)
                        .build());
        ForecastDetails forecastDetails = ForecastDetails.builder().allocationPreferences(preferences).build();
        Forecast forecast = Forecast.builder()
                .uniqueId(FORCAST_ID)
                .details(forecastDetails)
                .build();

        // when
        contractTrackerService.updateForecastTrackers(forecast);

        // then
        verify(contractTrackerDao).findByForecastId(FORCAST_ID);
        verify(contractTrackerDao).save(eq(trackerRecord));
    }

    @Test
    public void updateForecastTracker_shouldCallDelete_IfOldTracker_NotInTheNewOnesThatPassedIn() {
        // given
        List<ContractTracker> existingContractTrackers = Collections.singletonList(trackerRecord);
        given(contractTrackerDao.findByForecastId(FORCAST_ID)).willReturn(existingContractTrackers);
        ForecastDetails forecastDetails = ForecastDetails.builder().allocationPreferences(new ArrayList<>()).build();
        Forecast forecast = Forecast.builder()
                .uniqueId(FORCAST_ID)
                .details(forecastDetails)
                .build();

        // when
        contractTrackerService.updateForecastTrackers(forecast);

        // then
        verify(contractTrackerDao).findByForecastId(FORCAST_ID);
        verify(contractTrackerDao).delete(UNIQUE_ID);
    }
}