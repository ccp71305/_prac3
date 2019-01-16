package com.inttra.mercury.cam.supply.persistence

import com.amazonaws.services.dynamodbv2.document.DynamoDB
import com.inttra.atlantida.rules.EmbeddedDynamoDBRule
import com.inttra.mercury.cam.allocation.persistence.AllocationDao
import com.inttra.mercury.cam.allocation.persistence.AllocationEnricher
import com.inttra.mercury.cam.config.DynamoDbConfig
import com.inttra.mercury.cam.config.ddbmigrations.DynamoTableCommand
import com.inttra.mercury.cam.core.model.RateType
import com.inttra.mercury.cam.core.model.Seaport
import com.inttra.mercury.cam.core.tenant.TenantContext
import com.inttra.mercury.cam.supply.model.Supply
import com.inttra.mercury.cam.supply.model.SupplyBy
import com.inttra.mercury.cam.supply.model.SupplyDetails
import com.inttra.mercury.cam.supply.model.SupplyHeaderMapper
import org.assertj.core.api.Assertions
import org.junit.Rule
import org.junit.Test

class SupplySearcherTest {
    private val tablePrefix = "test_"

    @get:Rule
    val embeddedDynamoDBRule = EmbeddedDynamoDBRule {
        DynamoTableCommand.createResources(DynamoDbConfig(this, tablePrefix))
    }

    private val dynamoDBMapper = embeddedDynamoDBRule.createDynamoDbMapper(tablePrefix)

    private val allocationDao = AllocationDao(dynamoDBMapper,
            DynamoDB(embeddedDynamoDBRule.dynamoDbClient),
            DynamoDbConfig(embeddedDynamoDBRule.dynamoDbClient, tablePrefix))

    private val supplySearcher = SupplySearcher(
            dynamoDBMapper.newTableMapper<Supply, String, String>(Supply::class.java),
            SupplyHeaderKeyFactory(),
            AllocationEnricher(allocationDao))

    private val supplyDao = SupplyDao(
            dynamoDBMapper,
            AllocationEnricher(allocationDao))

    private val supplyHeaderMapper = SupplyHeaderMapper()
    private val supplyHeaderKeyFactory = SupplyHeaderKeyFactory()

    @Test
    fun `should search for supply using header index`() {
        //given
        val tenantContext = TenantContext.builder()
                .globalParticipantId(4542)
                .build()
        val supply = Supply.builder()
                .globalParticipantId(4542)
                .rateType(RateType.NAC)
                .yearAndWeek(201902)
                .uniqueId("sddssd25")
                .port(Seaport.builder().locationId(152).build())
                .details(SupplyDetails.builder()
                        .carrierParticipantId(1545)
                        .contractId("SUPERSECRET42")
                        .serviceId(154)
                        .tradeLane("EU-NA")
                        .supplyBy(SupplyBy.PORT)
                        .build())
                .build()
        val header = supplyHeaderMapper.toHeader(supply)
        supply.headerHashKey = supplyHeaderKeyFactory.createHeaderHashKey(tenantContext, header)
        supplyDao.save(supply)

        //when
        val supplies = supplySearcher.suppliesByHeaderAndWeekRange(
                tenantContext,
                header,
                201805,
                201905)

        //then
        Assertions.assertThat(supplies).containsExactly(
                supply
        )
    }
}