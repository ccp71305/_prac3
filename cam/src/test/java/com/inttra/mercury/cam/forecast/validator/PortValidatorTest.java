package com.inttra.mercury.cam.forecast.validator;

import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.LocationFunction;
import org.junit.Test;

import static java.util.Arrays.asList;
import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;

public class PortValidatorTest {

    private PortValidator validator = new PortValidator();

    @Test
    public void shouldReturnTrueForSeaport() {
        //given
        Geography geography = new Geography();
        geography.setFunctions(asList(
                new LocationFunction(LocationFunction.Code.ROAD_TERMINAL),
                new LocationFunction(LocationFunction.Code.SEAPORT)));

        //when
        boolean actual = validator.isSeaPort(geography);

        //then
        assertThat(actual).isTrue();
    }

    @Test
    public void shouldReturnFalseIfNoFunctionsAvailable() {
        //given
        Geography geography = new Geography();
        geography.setFunctions(null);

        //when
        boolean actual = validator.isSeaPort(geography);

        //then
        assertThat(actual).isFalse();
    }

    @Test
    public void shouldReturnFalseIfNoSeaportFunctionFound() {
        //given
        Geography geography = new Geography();
        geography.setFunctions(singletonList(new LocationFunction(LocationFunction.Code.AIRPORT)));

        //when
        boolean actual = validator.isSeaPort(geography);

        //then
        assertThat(actual).isFalse();
    }

}