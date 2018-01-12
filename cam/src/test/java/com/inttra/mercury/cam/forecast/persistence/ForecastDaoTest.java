package com.inttra.mercury.cam.forecast.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.document.Index;
import com.amazonaws.services.dynamodbv2.document.Table;
import com.amazonaws.services.dynamodbv2.model.AttributeDefinition;
import com.amazonaws.services.dynamodbv2.model.CreateGlobalSecondaryIndexAction;
import com.amazonaws.services.dynamodbv2.model.GlobalSecondaryIndexDescription;
import com.amazonaws.services.dynamodbv2.model.Projection;
import com.amazonaws.services.dynamodbv2.model.ProjectionType;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.amazonaws.services.dynamodbv2.model.ScalarAttributeType;
import com.amazonaws.services.dynamodbv2.model.TableDescription;
import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.allocation.persistence.AllocationDao;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.rules.LocalDynamoDBCreationRule;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.model.MultiForecast;
import com.inttra.mercury.cam.forecast.model.WeeklyQuantity;
import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

public class ForecastDaoTest {
    @ClassRule
    public static final LocalDynamoDBCreationRule dynamoDB = new LocalDynamoDBCreationRule();
    private static final int GLOBAL_PARTICIPANT_ID = 123;

    private DynamoDBMapper mapper = new DynamoDBMapper(dynamoDB.getAmazonDynamoDB());
    private DynamoDBTableMapper<Forecast, String, ?> tableMapper = mapper.newTableMapper(Forecast.class);

    private AllocationDao allocationDao = mock(AllocationDao.class);

    private ForecastDao forecastDao = new ForecastDao(mapper, allocationDao);

    private List<Forecast> forecasts;

    @Before
    public void setUp() throws Exception {
        createTable();
        prepareData();
    }

    @After
    public void tearDown() throws Exception {
        tableMapper.deleteTableIfExists();
    }

    private void prepareData() {
        ForecastDetails details = new ForecastDetails();
        details.setPortOfLoad(Seaport.builder()
                .locationId(123213)
                .unlocCode("USGNS")
                .locationName("Gulfport")
                .subdivisionName("Mississippi")
                .countryName("UNITED STATES")
                .countryId(1)
                .continent("AS")
                .build());
        details.setPortOfDischarge(Seaport.builder()
                .locationId(435323)
                .unlocCode("CNNNG")
                .locationName("Newport News")
                .subdivisionName("Virginia")
                .countryName("UNITED STATES")
                .countryId(1)
                .continent("AS")
                .build());

        MultiForecast multiForecast = new MultiForecast();
        multiForecast.setDetails(details);
        multiForecast.setForecasts(Arrays.asList(
                new WeeklyQuantity(new YearAndWeek(2017, 35).toInt(), 10),
                new WeeklyQuantity(new YearAndWeek(2017, 36).toInt(), 20),
                new WeeklyQuantity(new YearAndWeek(2017, 37).toInt(), 30),
                new WeeklyQuantity(new YearAndWeek(2017, 38).toInt(), 40),
                new WeeklyQuantity(new YearAndWeek(2017, 39).toInt(), 50)
        ));
        forecasts = multiForecast.toSingleWeekForecasts();
        forecasts.forEach(forecast -> forecast.setGlobalParticipantId(GLOBAL_PARTICIPANT_ID));
    }

    private void createTable() throws InterruptedException {
        tableMapper.createTableIfNotExists(new ProvisionedThroughput(3L, 3L));

//        // The default creation only allows KEYS_ONLY projection. Have to drop and recreate the GSI with ALL projection
//        TableDescription tableDescription = tableMapper.createTable(new ProvisionedThroughput(3L, 3L));
//        GlobalSecondaryIndexDescription globalSecondaryIndexDescription = tableDescription.getGlobalSecondaryIndexes().get(0);
//
//        // Delete index
//        Table table = dynamoDB.getDynamoDB().getTable(tableDescription.getTableName());
//        Index index = table.getIndex(globalSecondaryIndexDescription.getIndexName());
//        index.deleteGSI();
//        index.waitForDelete();
//
//        // Create index
//        CreateGlobalSecondaryIndexAction createGlobalSecondaryIndexAction = new CreateGlobalSecondaryIndexAction()
//                .withIndexName(globalSecondaryIndexDescription.getIndexName())
//                .withProjection(new Projection().withProjectionType(ProjectionType.ALL))
//                .withKeySchema(globalSecondaryIndexDescription.getKeySchema())
//                .withProvisionedThroughput(new ProvisionedThroughput(3L, 3L));
//        Index newIndex = table.createGSI(createGlobalSecondaryIndexAction,
//                new AttributeDefinition("globalParticipantId", ScalarAttributeType.N),
//                new AttributeDefinition("yearAndWeek", ScalarAttributeType.N));
//        newIndex.waitForActive();

    }

    @Test
    public void shouldRetrieveForecastsForGivenDateAndParticipant() {
        //given
        tableMapper.batchSave(forecasts);

        // when
        List<Forecast> forecasts = forecastDao.findForecasts(
                GLOBAL_PARTICIPANT_ID,
                new YearAndWeek(2017, 38),
                new YearAndWeek(2017, 38));

        // then
        assertThat(forecasts).hasSize(1);
        Forecast forecast = forecasts.get(0);
        assertThat(forecast.getYearAndWeek()).isEqualTo(new YearAndWeek(2017, 38).toInt());
        assertThat(forecast.getQuantity()).isEqualTo(40);
    }

    @Test
    public void shouldRetrieveForecastsForGivenDateRangeAndParticipant() {
        //given
        tableMapper.batchSave(forecasts);

        YearAndWeek from = new YearAndWeek(2017, 37);
        YearAndWeek to = new YearAndWeek(2017, 39);

        // when
        List<Forecast> forecasts = forecastDao.findForecasts(GLOBAL_PARTICIPANT_ID, from, to);

        // then
        assertThat(forecasts).hasSize(3);

        forecasts.sort(Comparator.comparingInt(Forecast::getYearAndWeek));

        assertThat(forecasts.get(0).getYearAndWeek()).isEqualTo(from.toInt());
        assertThat(forecasts.get(2).getYearAndWeek()).isEqualTo(to.toInt());
    }

    @Test
    public void shouldSaveForecasts() {
        // given
        Forecast forecast1 = createForecast(201701, 200);
        Forecast forecast2 = createForecast(201701, 300);

        // when
        forecastDao.saveAll(Arrays.asList(forecast1, forecast2));

        // then
        assertThat(forecast1.getUniqueId()).isNotBlank();
        assertThat(forecast2.getUniqueId()).isNotBlank();

        Forecast loaded1 = tableMapper.load(forecast1.getUniqueId());
        assertThat(loaded1).isEqualTo(forecast1);

        Forecast loaded2 = tableMapper.load(forecast2.getUniqueId());
        assertThat(loaded2).isEqualTo(forecast2);
    }

    private Forecast createForecast(int yearAndWeek, int quantity) {
        final Forecast forecast = new Forecast();
        forecast.setGlobalParticipantId(GLOBAL_PARTICIPANT_ID);
        forecast.setYearAndWeek(yearAndWeek);
        forecast.setQuantity(quantity);
        forecast.setAudit(Audit.builder()
                                  .createdBy("Admin")
                                  .createdDateUtc(LocalDateTime.now())
                                  .lastModifiedBy("Admin")
                                  .lastModifiedDateUtc(LocalDateTime.now())
                                  .build());

        final AllocationPreference allocationPreference = AllocationPreference.builder()
                .carrierName("MSCU")
                .carrierParticipantId(125)
                .contractId("1584657|2017-12-30|2017-12-31")
                .contractNumber("1584657")
                .rateType(RateType.FAK)
                .serviceId(1)
                .serviceName("A3C ANL")
                .build();
        forecast.setDetails(ForecastDetails.builder()
                                    .customerParticipantId(18)
                                    .portOfLoad(Seaport.builder()
                                            .locationId(1234324)
                                            .unlocCode("USNGG")
                                            .locationName("Gulfport")
                                            .subdivisionName("Mississippi")
                                            .countryName("UNITED STATES")
                                            .countryId(1)
                                            .continent("AS")
                                            .build())
                                    .portOfDischarge(Seaport.builder()
                                            .locationId(12335465)
                                            .unlocCode("CNNNG")
                                            .locationName("Newport News")
                                            .subdivisionName("Virginia")
                                            .countryName("UNITED STATES")
                                            .countryId(1)
                                            .continent("AS")
                                            .build())
                                    .comments("No comments.")
                                    .containerType("P5G0")
                                    .allocationPreferences(ImmutableList.of(allocationPreference))
                                    .build());
        return forecast;
    }
}
