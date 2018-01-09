package com.inttra.mercury.booking;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.booking.model.Common.Artifacts.AirFlow;
import com.inttra.mercury.booking.model.Common.Artifacts.HumidityPercentage;
import com.inttra.mercury.booking.model.Common.Artifacts.Temperature;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import com.inttra.mercury.booking.model.Common.Types.VolumeType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.AirFlowType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.HumidityPercentageType;
import com.inttra.mercury.util.JsonSupport;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.Random;

public final class TestSupport {

    public static final String ALPHABET =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final Random random = new Random();
    private static final ObjectMapper om = JsonSupport.newObjectMapper();

    public static final String genRandomString(String prefix) {
        return genRandomString(prefix, 5 + random.nextInt(5));
    }

    public static final String genRandomString(String prefix, int numChars) {
        StringBuilder sb = new StringBuilder(prefix);
        for (int i = 0, alen = ALPHABET.length(); i < numChars; i++) {
            sb.append(ALPHABET.charAt(random.nextInt(alen)));
        }
        return sb.toString();
    }

    /** Generate a string of random words separated by a space. */
    public static final String genRandomSentence() {
        StringBuilder sb = new StringBuilder();
        int numWords = 5 + random.nextInt(25);
        for (int i = 0; i < numWords; i++) {
            sb.append(genRandomString(""));
            if (i < numWords - 1) {
                sb.append(" ");
            } else {
                sb.append(". ");
            }
        }
        return sb.toString();
    }

    public static final InputStream getResource(String resource) throws Exception {
        return TestSupport.class.getClassLoader().getResourceAsStream(resource);
    }

    public static final <E> E getJsonResource(String resource, Class<E> clazz) throws Exception {
        return om.readValue(getResource(resource), clazz);
    }

    public static <E> E getRandomEnumValue(Class<E> enumObj) {
        return enumObj.getEnumConstants()[new Random().nextInt(enumObj.getEnumConstants().length)];
    }

    public static final Integer getRandomNumber() {
        return new Random().nextInt(10000);
    }

    public static final Double getRandomDoubleValue() {
        return new Random().nextDouble() * 1000;
    }

    public static final Weight genRandomWeight() {
        return new Weight(
            getRandomEnumValue(WeightType.class),
            BigDecimal.valueOf(TestSupport.getRandomDoubleValue()));
    }

    public static final Volume genRandomVolume() {
        return new Volume(
            getRandomEnumValue(VolumeType.class),
            BigDecimal.valueOf(TestSupport.getRandomDoubleValue()));
    }

    public static final Temperature genRandomTemperature() {
        return new Temperature(
            getRandomEnumValue(TemperatureType.class),
            BigDecimal.valueOf(TestSupport.getRandomDoubleValue()));
    }

    public static final AirFlow genRandomAirFlowValue() {
        return new AirFlow(
            getRandomEnumValue(AirFlowType.class),
            BigDecimal.valueOf(TestSupport.getRandomDoubleValue()));
    }

    public static final HumidityPercentage genRandomHumidityPercentage() {
        return new HumidityPercentage(
            getRandomEnumValue(HumidityPercentageType.class),
            BigDecimal.valueOf(TestSupport.getRandomDoubleValue()));
    }
}
