package com.inttra.mercury.cam.forecast.persistence

import com.amazonaws.services.dynamodbv2.document.DynamoDB
import com.inttra.atlantida.rules.EmbeddedDynamoDBRule
import com.inttra.mercury.cam.allocation.persistence.AllocationDao
import com.inttra.mercury.cam.allocation.persistence.AllocationEnricher
import com.inttra.mercury.cam.config.DynamoDbConfig
import com.inttra.mercury.cam.config.ddbmigrations.DynamoTableCommand
import com.inttra.mercury.cam.core.model.RateType
import com.inttra.mercury.cam.core.model.Seaport
import com.inttra.mercury.cam.core.tenant.TenantContext
import com.inttra.mercury.cam.forecast.model.AllocationPreference
import com.inttra.mercury.cam.forecast.model.Forecast
import com.inttra.mercury.cam.forecast.model.ForecastDetails
import com.inttra.mercury.cam.forecast.model.ForecastHeaderMapper
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import java.util.Arrays

class ForecastSearcherTest {
    private val tablePrefix = "test_"

    @get:Rule
    val embeddedDynamoDBRule = EmbeddedDynamoDBRule {
        DynamoTableCommand.createResources(DynamoDbConfig(this, tablePrefix))
    }

    private val dynamoDBMapper = embeddedDynamoDBRule.createDynamoDbMapper(tablePrefix)

    private val allocationDao = AllocationDao(dynamoDBMapper,
            DynamoDB(embeddedDynamoDBRule.dynamoDbClient),
            DynamoDbConfig(embeddedDynamoDBRule.dynamoDbClient, tablePrefix))

    private val forecastSearcher = ForecastSearcher(
            dynamoDBMapper.newTableMapper<Forecast, String, String>(Forecast::class.java),
            ForecastHeaderKeyFactory(),
            AllocationEnricher(allocationDao))

    private val forecastDao = ForecastDao(
            allocationDao,
            dynamoDBMapper,
            AllocationEnricher(allocationDao))

    private val forecastHeaderMapper = ForecastHeaderMapper()
    private val forecastHeaderKeyFactory = ForecastHeaderKeyFactory()

    @Test
    fun `should search for forecast using header index`() {
        //given
        val tenantContext = TenantContext.builder()
                .globalParticipantId(123)
                .build()
        val forecast = Forecast.builder()
                .globalParticipantId(123)
                .uniqueId("45sd4sdds45")
                .yearAndWeek(201901)
                .details(ForecastDetails.builder()
                        .customerKey("Mr.Bond")
                        .portOfLoad(Seaport.builder().locationId(789).build())
                        .portOfDischarge(Seaport.builder().locationId(781).build())
                        .containerType("22G0")
                        .allocationPreferences(Arrays.asList(
                                AllocationPreference.builder()
                                        .rateType(RateType.FAK)
                                        .carrierParticipantId(781)
                                        .contractId("S3CRET452")
                                        .serviceId(824)
                                        .build(),
                                AllocationPreference.builder()
                                        .rateType(RateType.NAC)
                                        .carrierParticipantId(782)
                                        .build()
                        ))
                        .build())
                .build()
        val header = forecastHeaderMapper.toHeader(forecast)
        forecast.headerHashKey = forecastHeaderKeyFactory.createHeaderHashKey(tenantContext, header)
        forecastDao.save(forecast)

        //when
        val forecasts = forecastSearcher.forecastsByHeaderAndWeekRange(
                tenantContext,
                header,
                201805,
                201905
        )

        //then
        assertThat(forecasts).containsExactly(
                forecast
        )
    }
}