package com.inttra.mercury.oceanschedules.translator;

import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import com.inttra.mercury.test.MockUpBase;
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
        new MockUp<ScheduleTranslatorFunction>() {
            @Mock
            Schedule extractScheduleTranslation(Map scheduleMap) {
                return getDummyScheduleList().get(0);
            }
            @Mock
            void applyTransportLegTranslation(Schedule translatedSchedule, List<Map> transportLegs) {
            }
        };
        MockUp<ScheduleTranslator> scheduleTranslatorMockUp = new MockUp<ScheduleTranslator>() {
           @Mock
           <T> List<T> getTransportLegs(T object) {
               return getTransportLegListOfMaps();
           }
        };
        return initializeScheduleTranslatorFunctionType(scheduleTranslatorMockUp.getMockInstance());
    }
    
    public ScheduleTranslatorFunction initializeApplyExtractNullMockUp() {
        new MockUp<ScheduleTranslatorFunction>() {
            @Mock
            Schedule extractScheduleTranslation(Map scheduleMap) {
                return null;
            }
            @Mock
            void applyTransportLegTranslation(Schedule translatedSchedule, List<Map> transportLegs) {
            }
        };
        MockUp<ScheduleTranslator> scheduleTranslatorMockUp = new MockUp<ScheduleTranslator>() {
           @Mock
           <T> List<T> getTransportLegs(T object) {
               return getTransportLegListOfMaps();
           }
        };
        return initializeScheduleTranslatorFunctionType(scheduleTranslatorMockUp.getMockInstance());
    }
    
    public ScheduleTranslatorFunction initializeApplyNullTransportLegsMockUp() {
        new MockUp<ScheduleTranslatorFunction>() {
            @Mock
            Schedule extractScheduleTranslation(Map scheduleMap) {
                return getDummyScheduleList().get(0);
            }
            @Mock
            void applyTransportLegTranslation(Schedule translatedSchedule, List<Map> transportLegs) {
            }
        };
        MockUp<ScheduleTranslator> scheduleTranslatorMockUp = new MockUp<ScheduleTranslator>() {
           @Mock
           <T> List<T> getTransportLegs(T object) {
               return null;
           }
        };
        return initializeScheduleTranslatorFunctionType(scheduleTranslatorMockUp.getMockInstance());
    }
    
    public ScheduleTranslatorFunction initializeApplyExtractExceptionMockUp() {
        new MockUp<ScheduleTranslatorFunction>() {
            @Mock
            Schedule extractScheduleTranslation(Map scheduleMap) {
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.GENERIC_SERVICE_EXCEPTION);
            }
            @Mock
            void applyTransportLegTranslation(Schedule translatedSchedule, List<Map> transportLegs) {
            }
        };
        MockUp<ScheduleTranslator> scheduleTranslatorMockUp = new MockUp<ScheduleTranslator>() {
           @Mock
           <T> List<T> getTransportLegs(T object) {
               return getTransportLegListOfMaps();
           }
        };
        return initializeScheduleTranslatorFunctionType(scheduleTranslatorMockUp.getMockInstance());
    }
    
    public ScheduleTranslatorFunction initializeApplyTransportLegsExceptionMockUp() {
        new MockUp<ScheduleTranslatorFunction>() {
            @Mock
            Schedule extractScheduleTranslation(Map scheduleMap) {
                return getDummyScheduleList().get(0);
            }
            @Mock
            void applyTransportLegTranslation(Schedule translatedSchedule, List<Map> transportLegs) {
            }
        };
        MockUp<ScheduleTranslator> scheduleTranslatorMockUp = new MockUp<ScheduleTranslator>() {
           @Mock
           <T> List<T> getTransportLegs(T object) {
               throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.GENERIC_SERVICE_EXCEPTION);
           }
        };
        return initializeScheduleTranslatorFunctionType(scheduleTranslatorMockUp.getMockInstance());
    }
    
    public ScheduleTranslatorFunction initializeExtractScheduleTranslationSuccessMockUp() {
        MockUp<ScheduleTranslator> scheduleTranslatorMockUp = new MockUp<ScheduleTranslator>() {
           @Mock
           <T> String getScac(T object) {
               return getDummyScheduleList().get(0).getScac();
           }
        };
        return initializeScheduleTranslatorFunctionType(scheduleTranslatorMockUp.getMockInstance());
    }
    
    public ScheduleTranslatorFunction initializeExtractScheduleTranslationExceptionMockUp() {
        MockUp<ScheduleTranslator> scheduleTranslatorMockUp = new MockUp<ScheduleTranslator>() {
           @Mock
           <T> String getScac(T object) {
               throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.GENERIC_SERVICE_EXCEPTION);
           }
        };
        return initializeScheduleTranslatorFunctionType(scheduleTranslatorMockUp.getMockInstance());
    }
    
    public ScheduleTranslatorFunction initializeApplyTransportLegTranslationSuccessMockUp() {
        new MockUp<TransportLegTranslatorFunction>() {
            @Mock
            List<TransportLeg> apply(List<Map> transportLegs) {
                return getDummyTransportLegList();
            }
        };
        MockUp<ScheduleTranslator> scheduleTranslatorMockUp = new MockUp<ScheduleTranslator>() {
           @Mock
           <T> String getScac(T object) {
               throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.GENERIC_SERVICE_EXCEPTION);
           }
        };
        return initializeScheduleTranslatorFunctionType(scheduleTranslatorMockUp.getMockInstance());
    }
    
    private ScheduleTranslatorFunction initializeScheduleTranslatorFunctionType(ScheduleTranslator scheduleTranslator) {
        return new ScheduleTranslatorFunction(scheduleTranslator);
    }
}
