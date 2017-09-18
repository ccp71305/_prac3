package com.inttra.mercury.cam.forecast.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedScanList;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.inttra.mercury.cam.core.rules.LocalDynamoDBCreationRule;
import com.inttra.mercury.cam.forecast.model.WeeklyQuantity;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.model.MultiForecast;
import com.inttra.mercury.cam.forecast.model.Seaport;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class ForecastDaoTest {
    @ClassRule
    public static final LocalDynamoDBCreationRule dynamoDB = new LocalDynamoDBCreationRule();
    public static final int GLOBAL_PARTICIPANT_ID = 123;

    private DynamoDBMapper mapper = new DynamoDBMapper(dynamoDB.getAmazonDynamoDB());
    private DynamoDBTableMapper<Forecast, String, ?> tableMapper = mapper.newTableMapper(Forecast.class);
    private ForecastDao forecastDao = new ForecastDao(mapper);

    @Before
    public void setUp() throws Exception {
        createTable();
        prepareData();
    }

    private void prepareData() {
        ForecastDetails details = new ForecastDetails();
        details.setPortOfLoad(new Seaport(123213, "USGNS"));
        details.setPorOfDischarge(new Seaport(435323, "CNNNG"));

        MultiForecast multiForecast = new MultiForecast();
        multiForecast.setDetails(details);
        multiForecast.setForecasts(Arrays.asList(
                new WeeklyQuantity(new YearAndWeek(2017, 35).toInt(), 10),
                new WeeklyQuantity(new YearAndWeek(2017, 36).toInt(), 20),
                new WeeklyQuantity(new YearAndWeek(2017, 37).toInt(), 30),
                new WeeklyQuantity(new YearAndWeek(2017, 38).toInt(), 40),
                new WeeklyQuantity(new YearAndWeek(2017, 39).toInt(), 50)
        ));
        multiForecast.setGlobalParticipantId(GLOBAL_PARTICIPANT_ID);
        List<Forecast> forecasts = multiForecast.toSingleWeekForecasts();

        forecastDao.saveAll(forecasts);
    }

    private void createTable() {
        tableMapper.createTableIfNotExists(new ProvisionedThroughput(3L, 3L));
    }

    @Test
    public void shouldRetrieveForecastsForGivenDateAndParticipant() {
        List<Forecast> forecasts = forecastDao.findForecasts(GLOBAL_PARTICIPANT_ID, new YearAndWeek(2017, 38));

        assertThat(forecasts).hasSize(1);
        Forecast forecast = forecasts.get(0);
        assertThat(forecast.getYearAndWeek()).isEqualTo(new YearAndWeek(2017, 38).toInt());
        assertThat(forecast.getQuantity()).isEqualTo(40);

        PaginatedScanList<Forecast> scan = tableMapper.scan(new DynamoDBScanExpression());
        List<Forecast> singleWeekForecasts = tableMapper.batchLoad(scan);
        System.out.println(singleWeekForecasts);
    }
}
