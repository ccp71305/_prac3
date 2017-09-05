package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.MockUpBase;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import java.util.List;
import java.util.Map;
import mockit.Mock;
import mockit.MockUp;

/**
 * handles initialization of mock ups for ScheduleTranslatorFunctionTest class
 *
 */
public class ScheduleTranslatorFunctionMockUp extends MockUpBase {

    public ScheduleTranslatorFunction initializeApplySuccessMockUp() {
        MockUp<ScheduleTranslatorFunction> scheduleTranslatorMockUp =
                new MockUp<ScheduleTranslatorFunction>() {
            @Mock
            Schedule extractScheduleTranslation(Map<String, Object> scheduleMap) {
                return getDummyScheduleList().get(0);
            }

            @Mock
            void applyTransportLegTranslation(Schedule translatedSchedule,
                    List<Map<String, Object>> transportLegs) {
            }

            @Mock
            <T> List<T> getTransportLegs(T object) {
                return getTransportLegListOfMaps();
            }
        };
        return scheduleTranslatorMockUp.getMockInstance();
    }

    public ScheduleTranslatorFunction initializeApplyExtractNullMockUp() {
        MockUp<ScheduleTranslatorFunction> scheduleTranslatorMockUp =
                new MockUp<ScheduleTranslatorFunction>() {
            @Mock
            Schedule extractScheduleTranslation(Map<String, Object> scheduleMap) {
                return null;
            }

            @Mock
            void applyTransportLegTranslation(Schedule translatedSchedule,
                    List<Map<String, Object>> transportLegs) {
            }

            @Mock
            <T> List<T> getTransportLegs(T object) {
                return getTransportLegListOfMaps();
            }
        };
        return scheduleTranslatorMockUp.getMockInstance();
    }

    public ScheduleTranslatorFunction initializeApplyNullTransportLegsMockUp() {
        MockUp<ScheduleTranslatorFunction> scheduleTranslatorMockUp =
                new MockUp<ScheduleTranslatorFunction>() {
            @Mock
            Schedule extractScheduleTranslation(Map<String, Object> scheduleMap) {
                return getDummyScheduleList().get(0);
            }

            @Mock
            void applyTransportLegTranslation(Schedule translatedSchedule,
                    List<Map<String, Object>> transportLegs) {
            }

            @Mock
            <T> List<T> getTransportLegs(T object) {
                return null;
            }
        };
        return scheduleTranslatorMockUp.getMockInstance();
    }

    public ScheduleTranslatorFunction initializeApplyExtractExceptionMockUp() {
        MockUp<ScheduleTranslatorFunction> scheduleTranslatorMockUp =
                new MockUp<ScheduleTranslatorFunction>() {
            @Mock
            Schedule extractScheduleTranslation(Map<String, Object> scheduleMap) {
                throw new MercuryOSServiceException(
                        MercuryOSServiceException.MER_OSSVC_EX.GENERIC_SERVICE_EXCEPTION);
            }

            @Mock
            void applyTransportLegTranslation(Schedule translatedSchedule,
                    List<Map<String, Object>> transportLegs) {
            }

            @Mock
            <T> List<T> getTransportLegs(T object) {
                return getTransportLegListOfMaps();
            }
        };
        return scheduleTranslatorMockUp.getMockInstance();
    }

    public ScheduleTranslatorFunction initializeApplyTransportLegsExceptionMockUp() {
        MockUp<ScheduleTranslatorFunction> scheduleTranslatorMockUp =
                new MockUp<ScheduleTranslatorFunction>() {
            @Mock
            Schedule extractScheduleTranslation(Map<String, Object> scheduleMap) {
                return getDummyScheduleList().get(0);
            }

            @Mock
            void applyTransportLegTranslation(Schedule translatedSchedule,
                    List<Map<String, Object>> transportLegs) {
            }

            @Mock
            <T> List<T> getTransportLegs(T object) {
                throw new MercuryOSServiceException(
                        MercuryOSServiceException.MER_OSSVC_EX.GENERIC_SERVICE_EXCEPTION);
            }
        };
        return scheduleTranslatorMockUp.getMockInstance();
    }

    public ScheduleTranslatorFunction initializeExtractScheduleTranslationSuccessMockUp() {
        MockUp<ScheduleTranslatorFunction> scheduleTranslatorMockUp =
                new MockUp<ScheduleTranslatorFunction>() {
            @Mock
            <T> String getScac(T object) {
                return getDummyScheduleList().get(0).getScac();
            }
        };
        return scheduleTranslatorMockUp.getMockInstance();
    }

    public ScheduleTranslatorFunction initializeExtractScheduleTranslationExceptionMockUp() {
        MockUp<ScheduleTranslatorFunction> scheduleTranslatorMockUp =
                new MockUp<ScheduleTranslatorFunction>() {
            @Mock
            <T> String getScac(T object) {
                throw new MercuryOSServiceException(
                        MercuryOSServiceException.MER_OSSVC_EX.GENERIC_SERVICE_EXCEPTION);
            }
        };
        return scheduleTranslatorMockUp.getMockInstance();
    }

    public ScheduleTranslatorFunction initializeApplyTransportLegTranslationSuccessMockUp() {
        new MockUp<TransportLegTranslatorFunction>() {
            @Mock
            List<TransportLeg> translate(List<Map> transportLegs) {
                return getDummyTransportLegList();
            }
        };
        MockUp<ElasticSearchScheduleTranslatorFunction> scheduleTranslatorMockUp =
                new MockUp<ElasticSearchScheduleTranslatorFunction>() {
            @Mock
            <T> String getScac(T object) {
                throw new MercuryOSServiceException(
                        MercuryOSServiceException.MER_OSSVC_EX.GENERIC_SERVICE_EXCEPTION);
            }
        };
        return scheduleTranslatorMockUp.getMockInstance();
    }

}
