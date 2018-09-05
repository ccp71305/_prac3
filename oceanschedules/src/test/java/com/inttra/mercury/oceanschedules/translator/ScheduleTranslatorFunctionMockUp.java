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

    public static final String ELASTIC_PAYLOAD_EXAMPLE_JSON_FILE_PATH = "elastic-payload-sample.json";

    public void initializeApplySuccessMockUp() {
        new MockUp<ScheduleTranslatorFunction>() {
            @Mock
            Schedule extractScheduleTranslation(Map scheduleMap) {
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
    }

    public void initializeApplyExtractNullMockUp() {
        new MockUp<ScheduleTranslatorFunction>() {
            @Mock
            Schedule extractScheduleTranslation(Map scheduleMap) {
                return null;
            }

            @Mock
            void applyTransportLegTranslation(Schedule translatedSchedule,
                    List<Map<String, Object>> transportLegs) {
            }

            @Mock
            List<Map<String, Object>> getTransportLegs(Map<String, Object> object) {
                return getTransportLegListOfMaps();
            }
        };
    }

    public void initializeApplyNullTransportLegsMockUp() {
        new MockUp<ScheduleTranslatorFunction>() {
            @Mock
            Schedule extractScheduleTranslation(Map scheduleMap) {
                return getDummyScheduleList().get(0);
            }

            @Mock
            void applyTransportLegTranslation(Schedule translatedSchedule,
                    List<Map<String, Object>> transportLegs) {
            }

            @Mock
            List<Map<String, Object>> getTransportLegs(Map<String, Object> object) {
                return null;
            }
        };
    }

    public void initializeApplyExtractExceptionMockUp() {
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
            List<Map<String, Object>> getTransportLegs(Map<String, Object> object) {
                return getTransportLegListOfMaps();
            }
        };
    }

    public void initializeApplyTransportLegsExceptionMockUp() {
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
            List<Map<String, Object>> getTransportLegs(Map<String, Object> object) {
                throw new MercuryOSServiceException(
                        MercuryOSServiceException.MER_OSSVC_EX.GENERIC_SERVICE_EXCEPTION);
            }
        };
    }

    public void initializeExtractScheduleTranslationSuccessMockUp() {
        new MockUp<ScheduleTranslatorFunction>() {
            @Mock
            String getScac(Map<String, Object> object) {
                return getDummyScheduleList().get(0).getScac();
            }
        };
    }

    public void initializeExtractScheduleTranslationExceptionMockUp() {
        new MockUp<ScheduleTranslatorFunction>() {
            @Mock
            String getScac(Map<String, Object> object) {
                throw new MercuryOSServiceException(
                        MercuryOSServiceException.MER_OSSVC_EX.GENERIC_SERVICE_EXCEPTION);
            }
        };
    }

    public void initializeApplyTransportLegTranslationSuccessMockUp() {
        MockUp<TransportLegTranslatorFunction> translatorFunctionMockUp =
                new MockUp<TransportLegTranslatorFunction>() {
            @Mock
            List<TransportLeg> translate(List<Map<String, Object>> transportLegs) {
                return getDummyTransportLegList();
            }
        };

        new MockUp<ScheduleTranslatorFunction>() {
            @Mock
            TransportLegTranslatorFunction getTransportLegTranslatorFunction() {
                return translatorFunctionMockUp.getMockInstance();
            }

            @Mock
            String getScac(Map<String, Object> object) {
                throw new MercuryOSServiceException(
                        MercuryOSServiceException.MER_OSSVC_EX.GENERIC_SERVICE_EXCEPTION);
            }
        };
    }

}
