package com.inttra.mercury.rates.infrastructure.persistence

import com.google.inject.Guice
import com.inttra.mercury.rates.api.domain.model.SearchHistory
import com.inttra.mercury.rates.api.domain.model.SearchQuery
import com.inttra.mercury.rates.api.infrastructure.persistence.mapping.MappingModule
import com.inttra.mercury.rates.api.infrastructure.persistence.model.SearchHistoryDynamoDB
import com.inttra.mercury.rates.api.infrastructure.persistence.model.SearchHistoryQueryDynamoDB
import com.inttra.mercury.rates.batch.utils.shouldBe
import com.inttra.mercury.rates.batch.utils.toJson
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation
import org.junit.Test
import org.modelmapper.ModelMapper
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.LinkedList

class SearchHistoryMappingTest {
    private val modelMapper = Guice.createInjector(MappingModule()).getInstance(ModelMapper::class.java)

    @Test
    fun `should validate mapping`() {
        modelMapper.validate()
    }

    @Test
    fun `should map SearchHistory to SearchHistoryDynamoDB properly`() {
        //given
        val searchHistory = SearchHistory(
                123,
                456,
                0,
                LinkedList(listOf(SearchQuery(
                        canonicalLocation("BEANR"),
                                canonicalLocation("BEZEE"),
                        LocalDate.of(2019, 1, 10),
                        LocalDate.of(2019, 1, 17),
                        LocalDateTime.of(2019, 2, 27, 10, 11),
                        1)))
        )

        //when
        val searchHistoryDynamoDB = modelMapper.map(searchHistory, SearchHistoryDynamoDB::class.java)

        //then
        searchHistoryDynamoDB.toJson() shouldBe """
        {
            "hashKey": "123|456",
            "globalParticipantId": 123,
            "userId": 456,
            "version": 0,
            "queries": [
                {
                    "origin": {
                        "locationId": 0,
                        "unloCode": "BEANR",
                        "countryId": 0
                    },
                    "destination": {
                        "locationId": 0,
                        "unloCode": "BEZEE",
                        "countryId": 0
                    },
                    "effectiveFrom": "2019-01-10",
                    "effectiveUntil": "2019-01-17",
                    "timeOfSearch": "2019-02-27T10:11:00",
                    "amountOfWeeksOut": 1
                }
            ]
        }
        """.trimIndent()
    }

    @Test
    fun `should map SearchHistoryDynamoDB to SearchHistory properly`() {
        //given
        val searchHistoryDynamoDB = SearchHistoryDynamoDB.builder()
                .hashKey("random")
                .globalParticipantId(123)
                .userId(456)
                .version(1)
                .queries(LinkedList(listOf(SearchHistoryQueryDynamoDB.builder()
                        .origin(canonicalLocation("BEANR"))
                        .destination(canonicalLocation("BEZEE"))
                        .effectiveFrom(LocalDate.of(2019, 1, 10))
                        .effectiveUntil(LocalDate.of(2019, 1, 15))
                        .timeOfSearch(LocalDateTime.of(2019, 2, 27, 10, 11))
                        .build())))
                .build()

        //when
        val searchHistory = modelMapper.map(searchHistoryDynamoDB, SearchHistory::class.java)

        //then
        searchHistory.toJson() shouldBe """
        {
            "globalParticipantId": 123,
            "userId": 456,
            "version": 1,
            "queries": [
                {
                    "origin": {
                        "locationId": 0,
                        "unloCode": "BEANR",
                        "countryId": 0
                    },
                    "destination": {
                        "locationId": 0,
                        "unloCode": "BEZEE",
                        "countryId": 0
                    },
                    "effectiveFrom": "2019-01-10",
                    "effectiveUntil": "2019-01-15",
                    "timeOfSearch": "2019-02-27T10:11:00",
                    "amountOfWeeksOut": 0
                }
            ]
        }
        """.trimIndent()
    }

    private fun canonicalLocation(unLoCode: String): CanonicalLocation {
        return CanonicalLocation.builder()
                .unloCode(unLoCode)
                .build()
    }
}