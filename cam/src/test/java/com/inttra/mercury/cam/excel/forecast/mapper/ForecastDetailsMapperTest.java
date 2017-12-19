package com.inttra.mercury.cam.excel.forecast.mapper;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.model.Alias;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.excel.Cell;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.Result;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.validator.PortValidator;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;
import java.util.Optional;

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

    private final static int COMPANY_ID = 1000;
    private final static int GLOBAL_PARTICIPANT_ID = 1;

    @Mock
    private AllocationPreferenceListMapper allocationPreferenceListMapperMock;
    @Mock
    private GeographyClient geographyClientMock;
    @Mock
    private NetworkParticipantServiceClient networkParticipantClientMock;
    @Mock
    private User userMock;
    @Mock
    private PortValidator portValidatorMock;

    private ForecastDetailsMapper forecastDetailsMapper;

    @Before
    public void setUp() {
        given(userMock.getCompanyId()).willReturn(COMPANY_ID);
        given(networkParticipantClientMock.getGlobalParticipantId(COMPANY_ID)).willReturn(GLOBAL_PARTICIPANT_ID);
        given(allocationPreferenceListMapperMock.map(any(), any(), eq(userMock))).willReturn(Result.success(emptyList()));
        given(portValidatorMock.isSeaPort(any())).willReturn(true);

        initPortMocks();
        initAliasToParticipantLink(42, "alias1");

        forecastDetailsMapper = new ForecastDetailsMapper(allocationPreferenceListMapperMock, geographyClientMock, networkParticipantClientMock, portValidatorMock);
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
        assertThat(actual.get().getCustomerParticipantId()).isEqualTo(42);
        assertThat(actual.get().getComments()).isEqualTo("my comments");
        assertThat(actual.get().getContainerType()).isEqualTo("22P1");
        assertThat(actual.get().getPortOfLoad()).matches(seaport -> seaport.getLocationId() == 1);
        assertThat(actual.get().getPortOfDischarge()).matches(seaport -> seaport.getLocationId() == 2);
    }

    @Test
    public void shouldReturnErrorsForFailedAllocationsMapping() {
        //given
        given(allocationPreferenceListMapperMock.map(any(), any(), eq(userMock))).willReturn(Result.failure("failed to map allocations"));

        ExcelRow row = createRow("some name", "alias1", "USNYC", "CNNGB", "my comments", "22P1 - 20 Flat Rack");

        //when
        Result<ForecastDetails> actual = forecastDetailsMapper.map(row, null, userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).contains("failed to map allocations");
    }

    @Test
    public void shouldReturnErrorOnEmptyPoL() {
        //given
        ExcelRow row = createRow("some name", "alias1", null, "CNNGB", "my comments", "22P1 - 20 Flat Rack");

        //when
        Result<ForecastDetails> actual = forecastDetailsMapper.map(row, null, userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).contains(POL_IS_REQUIRED);
    }

    @Test
    public void shouldReturnErrorOnEmptyPoD() {
        //given
        ExcelRow row = createRow("some name", "alias1", "USNYC", null, "my comments", "22P1 - 20 Flat Rack");

        //when
        Result<ForecastDetails> actual = forecastDetailsMapper.map(row, null, userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).contains(POD_IS_REQUIRED);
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
        assertThat(actual.getErrors()).contains(String.format(CANT_FIND_POL_BY_UNLOCODE, "USNYC"));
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
        assertThat(actual.getErrors()).contains(String.format(CANT_FIND_POD_BY_UNLOCODE, "CNNGB"));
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
        assertThat(actual.getErrors()).contains(POL_IS_NOT_SEAPORT);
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
        assertThat(actual.getErrors()).contains(POD_IS_NOT_SEAPORT);
    }

    @Test
    public void shouldReturnErrorForInvalidContainerValue() {
        //given
        ExcelRow row = createRow("some name", "alias1", "USNYC", "CNNGB", "my comments", "asdfghjk");

        //when
        Result<ForecastDetails> actual = forecastDetailsMapper.map(row, null, userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).contains(INVALID_CONTAINER_TYPE);
    }

    @Test
    public void shouldReturnErrorOnEmptyAlias() {
        //given
        ExcelRow row = createRow("some name", null, "USNYC", "CNNGB", "my comments", "22P1 - 20 Flat Rack");

        //when
        Result<ForecastDetails> actual = forecastDetailsMapper.map(row, null, userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).contains(CUSTOMER_ALIAS_IS_REQUIRED);
    }

    @Test
    public void shouldReturnErrorOnInvalidAlias() {
        //given
        ExcelRow row = createRow("some name", "unknown_alias", "USNYC", "CNNGB", "my comments", "22P1 - 20 Flat Rack");

        //when
        Result<ForecastDetails> actual = forecastDetailsMapper.map(row, null, userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).contains(String.format(CUSTOMER_ALIAS_IS_INVALID, "unknown_alias"));
    }

    private ExcelRow createRow(String customerName, String customerAlias, String pOL, String pOD, String comments, String containerType) {
        List<Cell> row = asList(new Cell(customerName), new Cell(customerAlias), new Cell(pOL), new Cell(pOD),
                new Cell(), new Cell(), new Cell(), new Cell(),
                new Cell(), new Cell(), new Cell(), new Cell(),
                new Cell(), new Cell(), new Cell(), new Cell(),
                new Cell(comments), new Cell(containerType));

        return ExcelRow.fromCells(-1, row);
    }

    private void initAliasToParticipantLink(int participantId, String alias) {
        Alias aliasObj = new Alias();
        aliasObj.setRefId(participantId);
        given(networkParticipantClientMock.findAlias(alias, GLOBAL_PARTICIPANT_ID)).willReturn(Optional.of(aliasObj));
    }

}