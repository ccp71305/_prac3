package com.inttra.mercury.cam.excel.forecast.mapper;

import com.inttra.atlantida.helper.Result;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerByAliasLoader;
import com.inttra.mercury.cam.excel.Cell;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.validator.PortValidator;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;
import java.util.Optional;

import static com.inttra.atlantida.helper.ErrorString.wrap;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CANT_FIND_POD_BY_UNLOCODE;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CANT_FIND_POL_BY_UNLOCODE;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CUSTOMER_ALIAS_IS_INVALID;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CUSTOMER_ALIAS_IS_REQUIRED;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.INVALID_CONTAINER_TYPE;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.POD_IS_NOT_SEAPORT;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.POD_IS_REQUIRED;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.POL_IS_NOT_SEAPORT;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.POL_IS_REQUIRED;
import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class ForecastDetailsMapperTest {

    @Mock
    private AllocationPreferenceListMapper allocationPreferenceListMapperMock;
    @Mock
    private GeographyClient geographyClientMock;
    @Mock
    private CustomerByAliasLoader customerByAliasLoader;
    @Mock
    private TenantContext userMock;
    @Mock
    private PortValidator portValidatorMock;
    @Mock
    private CarrierMapper carrierMapper;

    private ForecastDetailsMapper forecastDetailsMapper;

    @Before
    public void setUp() {
        given(customerByAliasLoader.getByAlias(userMock, "alias1")).willReturn(Optional.of(Customer.builder()
                .customerKey("customerHashKey")
                .build()));
        given(allocationPreferenceListMapperMock.map(any(), any(), eq(userMock))).willReturn(Result.success(emptyList()));
        given(portValidatorMock.isSeaPort(any())).willReturn(true);
        given(carrierMapper.map(any(), any())).willReturn(Result.success());

        initPortMocks();

        forecastDetailsMapper = new ForecastDetailsMapper(allocationPreferenceListMapperMock, geographyClientMock, customerByAliasLoader, portValidatorMock, carrierMapper);
    }

    private void initPortMocks() {
        Geography port1 = new Geography();
        port1.setLocationId(1);
        given(geographyClientMock.getByUnlocCode("USNYC")).willReturn(Optional.of(port1));
        Geography port2 = new Geography();
        port2.setLocationId(2);
        given(geographyClientMock.getByUnlocCode("CNNGB")).willReturn(Optional.of(port2));
    }

    @Test
    public void shouldReturnForecastDetails() {
        //given
        ExcelRow row = createRow("some name", "alias1", "USNYC", "CNNGB", "my comments", "22P1 - 20 Flat Rack");

        //when
        Result<ForecastDetails> actual = forecastDetailsMapper.map(row, null, userMock);

        //then
        assertThat(actual.isPresent()).isTrue();

        assertThat(actual.get().getAllocationPreferences()).isNotNull();
        assertThat(actual.get().getCustomerName()).isEqualTo("some name");
        assertThat(actual.get().getCustomerKey()).isEqualTo("customerHashKey");
        assertThat(actual.get().getComments()).isEqualTo("my comments");
        assertThat(actual.get().getContainerType()).isEqualTo("22P1");
        assertThat(actual.get().getPortOfLoad()).matches(seaport -> seaport.getLocationId() == 1);
        assertThat(actual.get().getPortOfDischarge()).matches(seaport -> seaport.getLocationId() == 2);
    }

    @Test
    public void shouldReturnErrorsForFailedAllocationsMapping() {
        //given
        given(allocationPreferenceListMapperMock.map(any(), any(), eq(userMock)))
                .willReturn(Result.failure(wrap("failed to map allocations")));

        ExcelRow row = createRow("some name", "alias1", "USNYC", "CNNGB", "my comments", "22P1 - 20 Flat Rack");

        //when
        Result<ForecastDetails> actual = forecastDetailsMapper.map(row, null, userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).contains(wrap("failed to map allocations"));
    }

    @Test
    public void shouldReturnErrorOnEmptyPoL() {
        //given
        ExcelRow row = createRow("some name", "alias1", null, "CNNGB", "my comments", "22P1 - 20 Flat Rack");

        //when
        Result<ForecastDetails> actual = forecastDetailsMapper.map(row, null, userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).contains(wrap(POL_IS_REQUIRED));
    }

    @Test
    public void shouldReturnErrorOnEmptyPoD() {
        //given
        ExcelRow row = createRow("some name", "alias1", "USNYC", null, "my comments", "22P1 - 20 Flat Rack");

        //when
        Result<ForecastDetails> actual = forecastDetailsMapper.map(row, null, userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).contains(wrap(POD_IS_REQUIRED));
    }

    @Test
    public void shouldReturnErrorIfPoLNotFound() {
        //given
        given(geographyClientMock.getByUnlocCode("USNYC")).willReturn(Optional.empty());
        ExcelRow row = createRow("some name", "alias1", "USNYC", "CNNGB", "my comments", "22P1 - 20 Flat Rack");

        //when
        Result<ForecastDetails> actual = forecastDetailsMapper.map(row, null, userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).contains(wrap(CANT_FIND_POL_BY_UNLOCODE, "USNYC"));
    }

    @Test
    public void shouldReturnErrorIfPoDNotFound() {
        //given
        given(geographyClientMock.getByUnlocCode("CNNGB")).willReturn(Optional.empty());
        ExcelRow row = createRow("some name", "alias1", "USNYC", "CNNGB", "my comments", "22P1 - 20 Flat Rack");

        //when
        Result<ForecastDetails> actual = forecastDetailsMapper.map(row, null, userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).contains(wrap(CANT_FIND_POD_BY_UNLOCODE, "CNNGB"));
    }

    @Test
    public void shouldReturnErrorOnInvalidPoL() {
        //given
        given(portValidatorMock.isSeaPort(argThat(geography -> geography.getLocationId() == 1))).willReturn(false);
        ExcelRow row = createRow("some name", "alias1", "USNYC", "CNNGB", "my comments", "22P1 - 20 Flat Rack");

        //when
        Result<ForecastDetails> actual = forecastDetailsMapper.map(row, null, userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).contains(wrap(POL_IS_NOT_SEAPORT));
    }

    @Test
    public void shouldReturnErrorInvalidPoD() {
        //given
        given(portValidatorMock.isSeaPort(argThat(geography -> geography.getLocationId() == 2))).willReturn(false);
        ExcelRow row = createRow("some name", "alias1", "USNYC", "CNNGB", "my comments", "22P1 - 20 Flat Rack");

        //when
        Result<ForecastDetails> actual = forecastDetailsMapper.map(row, null, userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).contains(wrap(POD_IS_NOT_SEAPORT));
    }

    @Test
    public void shouldReturnErrorForInvalidContainerValue() {
        //given
        final String containerType = "asdfghjk";
        ExcelRow row = createRow("some name", "alias1", "USNYC", "CNNGB", "my comments", containerType);

        //when
        Result<ForecastDetails> actual = forecastDetailsMapper.map(row, null, userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).contains(wrap(INVALID_CONTAINER_TYPE, containerType));
    }

    @Test
    public void shouldReturnErrorOnEmptyAlias() {
        //given
        ExcelRow row = createRow("some name", null, "USNYC", "CNNGB", "my comments", "22P1 - 20 Flat Rack");

        //when
        Result<ForecastDetails> actual = forecastDetailsMapper.map(row, null, userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).contains(wrap(CUSTOMER_ALIAS_IS_REQUIRED));
    }

    @Test
    public void shouldReturnErrorOnInvalidAlias() {
        //given
        ExcelRow row = createRow("some name", "unknown_alias", "USNYC", "CNNGB", "my comments", "22P1 - 20 Flat Rack");

        //when
        Result<ForecastDetails> actual = forecastDetailsMapper.map(row, null, userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).contains(wrap(CUSTOMER_ALIAS_IS_INVALID, "unknown_alias"));
    }

    private ExcelRow createRow(String customerName, String customerAlias, String pOL, String pOD, String comments, String containerType) {
        List<Cell> row = asList(new Cell(customerName), new Cell(customerAlias), new Cell(pOL), new Cell(pOD),
                new Cell(), new Cell(), new Cell(), new Cell(),
                new Cell(), new Cell(), new Cell(), new Cell(),
                new Cell(), new Cell(), new Cell(), new Cell(),
                new Cell(), new Cell(), new Cell(), new Cell(),
                new Cell(), new Cell(), new Cell(),
                new Cell(comments), new Cell(containerType));

        return ExcelRow.fromCells(-1, row);
    }
}