package com.inttra.mercury.providers.common.service;

import com.inttra.mercury.providers.common.model.status.Status;
import com.inttra.mercury.providers.common.model.status.Transition;
import com.inttra.mercury.providers.common.model.status.TransitionResult;
import com.inttra.mercury.providers.ebl.testProvider.model.TestProviderStatus;
import com.inttra.mercury.providers.ebl.testProvider.service.TestProviderInvocationService;
import org.junit.Before;
import org.junit.Test;

import jakarta.validation.ValidationException;
import java.util.Map;

public class StatusTransitionServiceTest {

    private static class TestProviderForStateTransition extends StatusTransitionService {

        public void validate(Status fromStatus, Status toStatus) {
            this.validateStateTransition(fromStatus, toStatus);
        }

        @Override
        protected Map<Transition, TransitionResult> getStatusTransitionMap() {
            return TestProviderInvocationService.STATUS_TRANSITION_MAPPING;
        }
    }


    private TestProviderForStateTransition testProviderForStateTransition;

    @Before
    public void setUp() throws Exception {
        testProviderForStateTransition = new TestProviderForStateTransition();
    }

    @Test
    public void validateStateTransition() {
        testProviderForStateTransition.validate(TestProviderStatus.NONE, TestProviderStatus.SUCCESS);
        testProviderForStateTransition.validate(TestProviderStatus.NONE, TestProviderStatus.FAILURE);
        testProviderForStateTransition.validate(TestProviderStatus.SUCCESS, TestProviderStatus.SUCCESS);
    }

    @Test(expected = ValidationException.class)
    public void validaStateTransition01() {
        testProviderForStateTransition.validate(TestProviderStatus.NONE, TestProviderStatus.NONE);
    }

    @Test(expected = ValidationException.class)
    public void validaStateTransition02() {
        testProviderForStateTransition.validate(TestProviderStatus.SUCCESS, TestProviderStatus.NONE);
    }

    @Test(expected = ValidationException.class)
    public void validaStateTransition03() {
        testProviderForStateTransition.validate(TestProviderStatus.SUCCESS, TestProviderStatus.FAILURE);
    }

    @Test(expected = ValidationException.class)
    public void validaStateTransition04() {
        testProviderForStateTransition.validate(TestProviderStatus.FAILURE, TestProviderStatus.NONE);
    }

    @Test(expected = ValidationException.class)
    public void validaStateTransition05() {
        testProviderForStateTransition.validate(TestProviderStatus.FAILURE, TestProviderStatus.SUCCESS);
    }

    @Test(expected = ValidationException.class)
    public void validaStateTransition6() {
        testProviderForStateTransition.validate(TestProviderStatus.FAILURE, TestProviderStatus.FAILURE);
    }
}