package com.inttra.mercury.cam.excel.forecast.mapper;

import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.excel.Cell;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.Result;
import com.inttra.mercury.cam.excel.forecast.ExcelColumn;
import com.inttra.mercury.cam.forecast.model.WeeklyQuantity;
import com.inttra.mercury.cam.forecast.validator.ForecastValidator;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static com.inttra.mercury.cam.core.service.message.ErrorString.wrap;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CONTAINER_QUANTITY_INVALID;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.NO_CONTAINERS_SCHEDULED;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.QUANTITIES_FOR_PAST_PERIOD_ARE_NOT_ALLOWED;
import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class QuantitiesMapperTest {

    @Mock
    private ForecastValidator weeklyQuantityValidatorMock;
    @Mock
    private TenantContext userMock;

    @InjectMocks
    private QuantitiesMapper mapper;

    @Test
    public void shouldReadWeeklyQuantitiesFromRow() {
        //given
        given(weeklyQuantityValidatorMock.isQuantityValid(any())).willReturn(true);
        given(weeklyQuantityValidatorMock.isValidPeriod(any())).willReturn(true);

        ExcelRow headers = createRow("WK 5, 2017", "WK 6, 2017", "WK 7, 2017");
        ExcelRow rowCells = createRow("1", "2", "3");

        //when
        Result<List<WeeklyQuantity>> actual = mapper.map(rowCells, headers, userMock);

        //then
        assertThat(actual.isPresent()).isTrue();
        assertThat(actual.get()).containsExactly(
                new WeeklyQuantity(201705, 1),
                new WeeklyQuantity(201706, 2),
                new WeeklyQuantity(201707, 3));
    }

    @Test
    public void shouldSkipEmptyQuantitiesCells() {
        //given
        given(weeklyQuantityValidatorMock.isQuantityValid(any())).willReturn(true);
        given(weeklyQuantityValidatorMock.isValidPeriod(any())).willReturn(true);

        ExcelRow headers = createRow("WK 5, 2017", "WK 6, 2017", "WK 7, 2017");
        ExcelRow rowCells = createRow("1", null, "3");

        //when
        Result<List<WeeklyQuantity>> actual = mapper.map(rowCells, headers, userMock);

        //then
        assertThat(actual.isPresent()).isTrue();
        assertThat(actual.get()).containsExactly(
                new WeeklyQuantity(201705, 1),
                new WeeklyQuantity(201707, 3));
    }

    @Test
    public void shouldProduceErrorsForInvalidWeeklyQuantities() {
        //given
        given(weeklyQuantityValidatorMock.isQuantityValid(any())).willReturn(false);
        given(weeklyQuantityValidatorMock.isValidPeriod(any())).willReturn(false);

        ExcelRow headers = createRow("WK 5, 2017");
        ExcelRow rowCells = createRow("1");

        //when
        Result<List<WeeklyQuantity>> actual = mapper.map(rowCells, headers, userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).contains(
                wrap(QUANTITIES_FOR_PAST_PERIOD_ARE_NOT_ALLOWED),
                wrap(CONTAINER_QUANTITY_INVALID));
    }

    @Test
    public void shouldProduceErrorIfNoQuantitiesSpecified() {
        //given
        ExcelRow headers = createRow("WK 5, 2017", "WK 6, 2017");
        ExcelRow rowCells = createRow(null, null);

        //when
        Result<List<WeeklyQuantity>> actual = mapper.map(rowCells, headers, userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).containsExactly(wrap(NO_CONTAINERS_SCHEDULED));
    }

    @Test
    public void shouldProduceErrorOnInvalidQuantityFormat() {
        //given
        given(weeklyQuantityValidatorMock.isQuantityValid(any())).willReturn(true);
        given(weeklyQuantityValidatorMock.isValidPeriod(any())).willReturn(true);

        ExcelRow headers = createRow("WK 5, 2017", "WK 6, 2017");
        ExcelRow rowCells = createRow("1", "ab");

        //when
        Result<List<WeeklyQuantity>> actual = mapper.map(rowCells, headers, userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).containsExactly(wrap(CONTAINER_QUANTITY_INVALID));
    }

    private ExcelRow createRow(String... values) {
        List<Cell> emptyCells = Stream.generate(Cell::new)
                .limit(ExcelColumn.WEEK_YEAR_QUANTITY)
                .collect(toList());

        List<Cell> cells = new ArrayList<>(emptyCells);

        for (String value : values) {
            Cell cell = new Cell();
            cell.setV(value);
            cells.add(cell);
        }

        return ExcelRow.fromCells(-1, cells);
    }

}