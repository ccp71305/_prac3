package com.inttra.mercury.sefeed.service;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.document.ItemUtils;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.common.support.Json;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.sefeed.dao.EquipmentDetails;
import com.inttra.mercury.sefeed.dao.SERepository;
import com.inttra.mercury.sefeed.dao.StatusEventHeaderInfo;
import com.inttra.mercury.sefeed.util.CContentVO;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@Slf4j
@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class SEFeedServiceTest {
    @Mock
    private SERepository repository;

    @Mock
    AmazonDynamoDB dbClient;

    @Test
    public void testAllMethods() throws Exception {
        String transactionId = "385393121";
        StatusEventHeaderInfo statusEventHeaderInfo = new StatusEventHeaderInfo();
        statusEventHeaderInfo.setTransactionId(transactionId);
        statusEventHeaderInfo.setCarrierId("972276");
        statusEventHeaderInfo.setCarrier("ONEY");
        statusEventHeaderInfo.setCarrierReferenceNum("LIVC42652900");
        statusEventHeaderInfo.setBk2_match_ind(true);
        statusEventHeaderInfo.setSi_match_ind(false);
        statusEventHeaderInfo.setBl_match_ind(false);
        statusEventHeaderInfo.setFour_f_match_ind(true);
        Booking booking = getBooking();
        log.info("Booking = {}", booking);

        EquipmentDetails equipmentDetails = new EquipmentDetails();
        equipmentDetails.setEquipmentIdentifier("GCXU5282430");
        equipmentDetails.setEquipmentSizeCodeValue("45G0");
        equipmentDetails.setFullIndicator("True");
        when(repository.getEquipmentDetailsAndFullIndicator(any())).thenReturn(equipmentDetails);

        SEFeedService service = new SEFeedService(null, repository, null, null);
        CContentVO contentVO = service.getContent(transactionId, booking, statusEventHeaderInfo);
        Assertions.assertThat(contentVO.getProperties().getParties().size()).isEqualTo(1);
    }

    private Booking getBooking() {
        String lastCarrierBk  = "{\n" +
                " \"bookingId\": \"baf62fd48a5c49be8d6fc7225ae000a4\",\n" +
                " \"sequenceNumber\": \"m_1664792098079_CONFIRM_202907576\",\n" +
                " \"audit\": {\n" +
                "  \"createdByChannel\": \"EDI\",\n" +
                "  \"createdDateUtc\": \"2022-10-03T10:14:37Z\"\n" +
                " },\n" +
                " \"carrierId\": \"972276\",\n" +
                " \"carrierName\": \"ONE\",\n" +
                " \"carrierReferenceNumber\": \"LIVC42652900\",\n" +
                " \"channel\": \"EDI\",\n" +
                " \"consigneeName\": \"JAGUAR LAND ROVER NORTH AMERICA,\",\n" +
                " \"coreBooking\": 1,\n" +
                " \"enrichedAttributes\": {\n" +
                "  \"bookingWithMigratedParties\": 0,\n" +
                "  \"containerTypeList\": [\n" +
                "   {\n" +
                "    \"description\": \"Unventilated general purpose container - Openings at one or both ends\",\n" +
                "    \"displayCategory\": \"General Purpose\",\n" +
                "    \"displayFlag\": 0,\n" +
                "    \"groupCode\": \"42GP\",\n" +
                "    \"height\": 8.5,\n" +
                "    \"id\": 2359,\n" +
                "    \"lastModifiedBy\": \"Admin\",\n" +
                "    \"lastModifiedDateUtc\": \"2018-02-27T16:59:38.000Z\",\n" +
                "    \"length\": 40,\n" +
                "    \"listHeight\": \"8ft 6in\",\n" +
                "    \"listLength\": \"40ft\",\n" +
                "    \"listWidth\": \"8ft\",\n" +
                "    \"nonStandardType\": \"8\",\n" +
                "    \"oogFlag\": 0,\n" +
                "    \"shortDescription\": \"40 Standard Dry (42GP)\",\n" +
                "    \"spareIndicator\": 0,\n" +
                "    \"statusCode\": \"Active\",\n" +
                "    \"teu\": 2,\n" +
                "    \"typeCategory\": \"Not Controlled\",\n" +
                "    \"typeCode\": \"42GP\",\n" +
                "    \"width\": 8\n" +
                "   }\n" +
                "  ],\n" +
                "  \"multiVersionAttributes\": {\n" +
                "   \"partyMap\": {}\n" +
                "  },\n" +
                "  \"packageTypeList\": [\n" +
                "  ],\n" +
                "  \"transactionLocationInfoList\": [\n" +
                "   {\n" +
                "    \"country\": {\n" +
                "     \"id\": 1919,\n" +
                "     \"identifiers\": [\n" +
                "      {\n" +
                "       \"id\": 5719,\n" +
                "       \"type\": \"ISOAlpha2\",\n" +
                "       \"value\": \"GB\"\n" +
                "      },\n" +
                "      {\n" +
                "       \"id\": 5720,\n" +
                "       \"type\": \"ISOAlpha3\",\n" +
                "       \"value\": \"GBR\"\n" +
                "      },\n" +
                "      {\n" +
                "       \"id\": 5721,\n" +
                "       \"type\": \"ISONumericUNM49\",\n" +
                "       \"value\": \"826\"\n" +
                "      }\n" +
                "     ],\n" +
                "     \"standardName\": \"UNITED KINGDOM\",\n" +
                "     \"status\": \"active\"\n" +
                "    },\n" +
                "    \"countryIdentifierValue\": \"GB\",\n" +
                "    \"geography\": {\n" +
                "     \"countryCode\": \"GB\",\n" +
                "     \"countryId\": 1919,\n" +
                "     \"countryName\": \"UNITED KINGDOM\",\n" +
                "     \"locationId\": 256678,\n" +
                "     \"locationName\": \"Desford\",\n" +
                "     \"subdivisionName\": \"Flintshire [Sir y Fflint GB-FFL]\",\n" +
                "     \"unLocode\": \"GBDES\"\n" +
                "    },\n" +
                "    \"identifierValue\": \"GBDES\",\n" +
                "    \"locationIdentifierType\": \"UNLOC\",\n" +
                "    \"locationType\": \"PlaceOfLoad\"\n" +
                "   },\n" +
                "   {\n" +
                "    \"country\": {\n" +
                "     \"id\": 1919,\n" +
                "     \"identifiers\": [\n" +
                "      {\n" +
                "       \"id\": 5719,\n" +
                "       \"type\": \"ISOAlpha2\",\n" +
                "       \"value\": \"GB\"\n" +
                "      },\n" +
                "      {\n" +
                "       \"id\": 5720,\n" +
                "       \"type\": \"ISOAlpha3\",\n" +
                "       \"value\": \"GBR\"\n" +
                "      },\n" +
                "      {\n" +
                "       \"id\": 5721,\n" +
                "       \"type\": \"ISONumericUNM49\",\n" +
                "       \"value\": \"826\"\n" +
                "      }\n" +
                "     ],\n" +
                "     \"standardName\": \"UNITED KINGDOM\",\n" +
                "     \"status\": \"active\"\n" +
                "    },\n" +
                "    \"countryIdentifierValue\": \"GB\",\n" +
                "    \"geography\": {\n" +
                "     \"countryCode\": \"GB\",\n" +
                "     \"countryId\": 1919,\n" +
                "     \"countryName\": \"UNITED KINGDOM\",\n" +
                "     \"locationId\": 255678,\n" +
                "     \"locationName\": \"Birmingham\",\n" +
                "     \"subdivisionName\": \"Birmingham\",\n" +
                "     \"unLocode\": \"GBBHM\"\n" +
                "    },\n" +
                "    \"identifierValue\": \"GBBHM\",\n" +
                "    \"locationIdentifierType\": \"UNLOC\",\n" +
                "    \"locationType\": \"PlaceOfLoad\"\n" +
                "   },\n" +
                "   {\n" +
                "    \"country\": {\n" +
                "     \"id\": 1919,\n" +
                "     \"identifiers\": [\n" +
                "      {\n" +
                "       \"id\": 5719,\n" +
                "       \"type\": \"ISOAlpha2\",\n" +
                "       \"value\": \"GB\"\n" +
                "      },\n" +
                "      {\n" +
                "       \"id\": 5720,\n" +
                "       \"type\": \"ISOAlpha3\",\n" +
                "       \"value\": \"GBR\"\n" +
                "      },\n" +
                "      {\n" +
                "       \"id\": 5721,\n" +
                "       \"type\": \"ISONumericUNM49\",\n" +
                "       \"value\": \"826\"\n" +
                "      }\n" +
                "     ],\n" +
                "     \"standardName\": \"UNITED KINGDOM\",\n" +
                "     \"status\": \"active\"\n" +
                "    },\n" +
                "    \"countryIdentifierValue\": \"GB\",\n" +
                "    \"geography\": {\n" +
                "     \"countryCode\": \"GB\",\n" +
                "     \"countryId\": 1919,\n" +
                "     \"countryName\": \"UNITED KINGDOM\",\n" +
                "     \"locationId\": 259895,\n" +
                "     \"locationName\": \"Southampton\",\n" +
                "     \"subdivisionName\": \"Hampshire\",\n" +
                "     \"unLocode\": \"GBSOU\"\n" +
                "    },\n" +
                "    \"identifierValue\": \"GBSOU\",\n" +
                "    \"locationIdentifierType\": \"UNLOC\",\n" +
                "    \"locationType\": \"PlaceOfLoad\"\n" +
                "   },\n" +
                "   {\n" +
                "    \"country\": {\n" +
                "     \"id\": 2075,\n" +
                "     \"identifiers\": [\n" +
                "      {\n" +
                "       \"id\": 6187,\n" +
                "       \"type\": \"ISOAlpha2\",\n" +
                "       \"value\": \"US\"\n" +
                "      },\n" +
                "      {\n" +
                "       \"id\": 6188,\n" +
                "       \"type\": \"ISOAlpha3\",\n" +
                "       \"value\": \"USA\"\n" +
                "      },\n" +
                "      {\n" +
                "       \"id\": 6189,\n" +
                "       \"type\": \"ISONumericUNM49\",\n" +
                "       \"value\": \"840\"\n" +
                "      }\n" +
                "     ],\n" +
                "     \"standardName\": \"UNITED STATES\",\n" +
                "     \"status\": \"active\"\n" +
                "    },\n" +
                "    \"countryIdentifierValue\": \"US\",\n" +
                "    \"geography\": {\n" +
                "     \"countryCode\": \"US\",\n" +
                "     \"countryId\": 2075,\n" +
                "     \"countryName\": \"UNITED STATES\",\n" +
                "     \"locationId\": 305431,\n" +
                "     \"locationName\": \"Philadelphia\",\n" +
                "     \"subdivisionName\": \"Pennsylvania\",\n" +
                "     \"unLocode\": \"USPHL\"\n" +
                "    },\n" +
                "    \"identifierValue\": \"USPHL\",\n" +
                "    \"locationIdentifierType\": \"UNLOC\",\n" +
                "    \"locationType\": \"PlaceOfLoad\"\n" +
                "   },\n" +
                "   {\n" +
                "    \"country\": {\n" +
                "     \"id\": 2075,\n" +
                "     \"identifiers\": [\n" +
                "      {\n" +
                "       \"id\": 6187,\n" +
                "       \"type\": \"ISOAlpha2\",\n" +
                "       \"value\": \"US\"\n" +
                "      },\n" +
                "      {\n" +
                "       \"id\": 6188,\n" +
                "       \"type\": \"ISOAlpha3\",\n" +
                "       \"value\": \"USA\"\n" +
                "      },\n" +
                "      {\n" +
                "       \"id\": 6189,\n" +
                "       \"type\": \"ISONumericUNM49\",\n" +
                "       \"value\": \"840\"\n" +
                "      }\n" +
                "     ],\n" +
                "     \"standardName\": \"UNITED STATES\",\n" +
                "     \"status\": \"active\"\n" +
                "    },\n" +
                "    \"countryIdentifierValue\": \"US\",\n" +
                "    \"geography\": {\n" +
                "     \"countryCode\": \"US\",\n" +
                "     \"countryId\": 2075,\n" +
                "     \"countryName\": \"UNITED STATES\",\n" +
                "     \"locationId\": 302864,\n" +
                "     \"locationName\": \"Mickleton\",\n" +
                "     \"subdivisionName\": \"New Jersey\",\n" +
                "     \"unLocode\": \"USXIQ\"\n" +
                "    },\n" +
                "    \"identifierValue\": \"USXIQ\",\n" +
                "    \"locationIdentifierType\": \"UNLOC\",\n" +
                "    \"locationType\": \"PlaceOfLoad\"\n" +
                "   },\n" +
                "   {\n" +
                "    \"country\": {\n" +
                "     \"id\": 1919,\n" +
                "     \"identifiers\": [\n" +
                "      {\n" +
                "       \"id\": 5719,\n" +
                "       \"type\": \"ISOAlpha2\",\n" +
                "       \"value\": \"GB\"\n" +
                "      },\n" +
                "      {\n" +
                "       \"id\": 5720,\n" +
                "       \"type\": \"ISOAlpha3\",\n" +
                "       \"value\": \"GBR\"\n" +
                "      },\n" +
                "      {\n" +
                "       \"id\": 5721,\n" +
                "       \"type\": \"ISONumericUNM49\",\n" +
                "       \"value\": \"826\"\n" +
                "      }\n" +
                "     ],\n" +
                "     \"standardName\": \"UNITED KINGDOM\",\n" +
                "     \"status\": \"active\"\n" +
                "    },\n" +
                "    \"countryIdentifierValue\": \"GB\",\n" +
                "    \"geography\": {\n" +
                "     \"countryCode\": \"GB\",\n" +
                "     \"countryId\": 1919,\n" +
                "     \"countryName\": \"UNITED KINGDOM\",\n" +
                "     \"locationId\": 255678,\n" +
                "     \"locationName\": \"Birmingham\",\n" +
                "     \"subdivisionName\": \"Birmingham\",\n" +
                "     \"unLocode\": \"GBBHM\"\n" +
                "    },\n" +
                "    \"identifierValue\": \"GBBHM\",\n" +
                "    \"locationIdentifierType\": \"UNLOC\",\n" +
                "    \"locationType\": \"PlaceOfDischarge\"\n" +
                "   },\n" +
                "   {\n" +
                "    \"country\": {\n" +
                "     \"id\": 1919,\n" +
                "     \"identifiers\": [\n" +
                "      {\n" +
                "       \"id\": 5719,\n" +
                "       \"type\": \"ISOAlpha2\",\n" +
                "       \"value\": \"GB\"\n" +
                "      },\n" +
                "      {\n" +
                "       \"id\": 5720,\n" +
                "       \"type\": \"ISOAlpha3\",\n" +
                "       \"value\": \"GBR\"\n" +
                "      },\n" +
                "      {\n" +
                "       \"id\": 5721,\n" +
                "       \"type\": \"ISONumericUNM49\",\n" +
                "       \"value\": \"826\"\n" +
                "      }\n" +
                "     ],\n" +
                "     \"standardName\": \"UNITED KINGDOM\",\n" +
                "     \"status\": \"active\"\n" +
                "    },\n" +
                "    \"countryIdentifierValue\": \"GB\",\n" +
                "    \"geography\": {\n" +
                "     \"countryCode\": \"GB\",\n" +
                "     \"countryId\": 1919,\n" +
                "     \"countryName\": \"UNITED KINGDOM\",\n" +
                "     \"locationId\": 259895,\n" +
                "     \"locationName\": \"Southampton\",\n" +
                "     \"subdivisionName\": \"Hampshire\",\n" +
                "     \"unLocode\": \"GBSOU\"\n" +
                "    },\n" +
                "    \"identifierValue\": \"GBSOU\",\n" +
                "    \"locationIdentifierType\": \"UNLOC\",\n" +
                "    \"locationType\": \"PlaceOfDischarge\"\n" +
                "   },\n" +
                "   {\n" +
                "    \"country\": {\n" +
                "     \"id\": 2075,\n" +
                "     \"identifiers\": [\n" +
                "      {\n" +
                "       \"id\": 6187,\n" +
                "       \"type\": \"ISOAlpha2\",\n" +
                "       \"value\": \"US\"\n" +
                "      },\n" +
                "      {\n" +
                "       \"id\": 6188,\n" +
                "       \"type\": \"ISOAlpha3\",\n" +
                "       \"value\": \"USA\"\n" +
                "      },\n" +
                "      {\n" +
                "       \"id\": 6189,\n" +
                "       \"type\": \"ISONumericUNM49\",\n" +
                "       \"value\": \"840\"\n" +
                "      }\n" +
                "     ],\n" +
                "     \"standardName\": \"UNITED STATES\",\n" +
                "     \"status\": \"active\"\n" +
                "    },\n" +
                "    \"countryIdentifierValue\": \"US\",\n" +
                "    \"geography\": {\n" +
                "     \"countryCode\": \"US\",\n" +
                "     \"countryId\": 2075,\n" +
                "     \"countryName\": \"UNITED STATES\",\n" +
                "     \"locationId\": 305431,\n" +
                "     \"locationName\": \"Philadelphia\",\n" +
                "     \"subdivisionName\": \"Pennsylvania\",\n" +
                "     \"unLocode\": \"USPHL\"\n" +
                "    },\n" +
                "    \"identifierValue\": \"USPHL\",\n" +
                "    \"locationIdentifierType\": \"UNLOC\",\n" +
                "    \"locationType\": \"PlaceOfDischarge\"\n" +
                "   },\n" +
                "   {\n" +
                "    \"country\": {\n" +
                "     \"id\": 2075,\n" +
                "     \"identifiers\": [\n" +
                "      {\n" +
                "       \"id\": 6187,\n" +
                "       \"type\": \"ISOAlpha2\",\n" +
                "       \"value\": \"US\"\n" +
                "      },\n" +
                "      {\n" +
                "       \"id\": 6188,\n" +
                "       \"type\": \"ISOAlpha3\",\n" +
                "       \"value\": \"USA\"\n" +
                "      },\n" +
                "      {\n" +
                "       \"id\": 6189,\n" +
                "       \"type\": \"ISONumericUNM49\",\n" +
                "       \"value\": \"840\"\n" +
                "      }\n" +
                "     ],\n" +
                "     \"standardName\": \"UNITED STATES\",\n" +
                "     \"status\": \"active\"\n" +
                "    },\n" +
                "    \"countryIdentifierValue\": \"US\",\n" +
                "    \"geography\": {\n" +
                "     \"countryCode\": \"US\",\n" +
                "     \"countryId\": 2075,\n" +
                "     \"countryName\": \"UNITED STATES\",\n" +
                "     \"locationId\": 302864,\n" +
                "     \"locationName\": \"Mickleton\",\n" +
                "     \"subdivisionName\": \"New Jersey\",\n" +
                "     \"unLocode\": \"USXIQ\"\n" +
                "    },\n" +
                "    \"identifierValue\": \"USXIQ\",\n" +
                "    \"locationIdentifierType\": \"UNLOC\",\n" +
                "    \"locationType\": \"PlaceOfDischarge\"\n" +
                "   },\n" +
                "   {\n" +
                "    \"country\": {\n" +
                "     \"id\": 2075,\n" +
                "     \"identifiers\": [\n" +
                "      {\n" +
                "       \"id\": 6187,\n" +
                "       \"type\": \"ISOAlpha2\",\n" +
                "       \"value\": \"US\"\n" +
                "      },\n" +
                "      {\n" +
                "       \"id\": 6188,\n" +
                "       \"type\": \"ISOAlpha3\",\n" +
                "       \"value\": \"USA\"\n" +
                "      },\n" +
                "      {\n" +
                "       \"id\": 6189,\n" +
                "       \"type\": \"ISONumericUNM49\",\n" +
                "       \"value\": \"840\"\n" +
                "      }\n" +
                "     ],\n" +
                "     \"standardName\": \"UNITED STATES\",\n" +
                "     \"status\": \"active\"\n" +
                "    },\n" +
                "    \"countryIdentifierValue\": \"US\",\n" +
                "    \"geography\": {\n" +
                "     \"countryCode\": \"US\",\n" +
                "     \"countryId\": 2075,\n" +
                "     \"countryName\": \"UNITED STATES\",\n" +
                "     \"locationId\": 305431,\n" +
                "     \"locationName\": \"Philadelphia\",\n" +
                "     \"subdivisionName\": \"Pennsylvania\",\n" +
                "     \"unLocode\": \"USPHL\"\n" +
                "    },\n" +
                "    \"identifierValue\": \"USPHL\",\n" +
                "    \"locationIdentifierType\": \"UNLOC\",\n" +
                "    \"locationType\": \"PlaceOfDischarge\"\n" +
                "   }\n" +
                "  ],\n" +
                "  \"transactionPartyList\": [\n" +
                "   {\n" +
                "    \"address\": {\n" +
                "     \"city\": \"Singapore\",\n" +
                "     \"country\": {\n" +
                "      \"countryName\": \"SINGAPORE\"\n" +
                "     },\n" +
                "     \"postalCode\": \"018936\",\n" +
                "     \"state\": \"SG\",\n" +
                "     \"unstructuredAddress01\": \"7 Straits View Marina One East\",\n" +
                "     \"unstructuredAddress02\": \"Tower #17-01\"\n" +
                "    },\n" +
                "    \"charges\": [\n" +
                "    ],\n" +
                "    \"contacts\": [\n" +
                "    ],\n" +
                "    \"partyId\": \"972276\",\n" +
                "    \"partyINTTRACompanyId\": \"972276\",\n" +
                "    \"partyName1\": \"Ocean Network Express Pte. Ltd.\",\n" +
                "    \"partyRole\": \"Carrier\",\n" +
                "    \"partyScac\": \"ONEY\",\n" +
                "    \"requestedDocuments\": [\n" +
                "    ]\n" +
                "   }\n" +
                "  ]\n" +
                " },\n" +
                " \"expiresOn\": 1699352098,\n" +
                " \"forwarderName\": \"JAGUAR LAND ROVER CO NEOVIA LOGISTI\",\n" +
                " \"inttraReferenceNumber\": \"202907576\",\n" +
                " \"nonInttraBooking\": 1,\n" +
                " \"payload\": \"com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage:{\\\"acknowledgedCharges\\\":[],\\\"bookingResponseType\\\":\\\"Accepted\\\",\\\"bookingState\\\":\\\"CONFIRM\\\",\\\"cargoControlledEnvironmentIndicator\\\":null,\\\"cargoEnvironmentalPollutantIndicator\\\":null,\\\"cargoHazardousIndicator\\\":null,\\\"cargoOutofGaugeIndicator\\\":null,\\\"carrierCommoditySummary\\\":[],\\\"carrierHazardousSummary\\\":[],\\\"carrierReasonForChange\\\":[],\\\"carrierReferenceNumber\\\":\\\"LIVC42652900\\\",\\\"carrierTermsAndConditions\\\":[],\\\"channel\\\":\\\"EDI\\\",\\\"complianceDetails\\\":null,\\\"creationDate\\\":{\\\"dateFormat\\\":\\\"CCYYMMDDHHMMSS\\\",\\\"dateValue\\\":\\\"20221003101437\\\"},\\\"equipments\\\":[{\\\"airFlow\\\":null,\\\"atmosphere\\\":null,\\\"comments\\\":null,\\\"count\\\":10,\\\"equipmentOutOfGaugeDetails\\\":null,\\\"equipmentSizeCode\\\":{\\\"sizeCodeType\\\":\\\"ISO\\\",\\\"sizeCodeValue\\\":\\\"42GP\\\",\\\"sizeCodeDescription\\\":\\\"40 Standard Dry (42GP)\\\"},\\\"fullIndicator\\\":true,\\\"haulage\\\":{\\\"arrangement\\\":\\\"CarrierCarrier\\\",\\\"points\\\":[]},\\\"identifierIsActual\\\":false,\\\"identifierValue\\\":null,\\\"netVolume\\\":null,\\\"netWeight\\\":{\\\"weightType\\\":\\\"KGM\\\",\\\"weightValue\\\":\\\"8000\\\"},\\\"nonActiveReefer\\\":false,\\\"reeferHandling\\\":null,\\\"references\\\":[],\\\"serviceType\\\":\\\"FCLFCL\\\",\\\"specialServices\\\":null,\\\"supplierType\\\":null,\\\"temperature\\\":null}],\\\"generalComments\\\":[],\\\"globalId\\\":null,\\\"inttraReference\\\":\\\"202907576\\\",\\\"messageDate\\\":{\\\"dateFormat\\\":\\\"CCYYMMDDHHMMSS\\\",\\\"dateValue\\\":\\\"20221003101437\\\"},\\\"moveType\\\":\\\"DoorToDoor\\\",\\\"packageDetails\\\":null,\\\"parties\\\":[{\\\"address\\\":{\\\"city\\\":null,\\\"country\\\":null,\\\"postalCode\\\":null,\\\"state\\\":null,\\\"street01\\\":null,\\\"street02\\\":null,\\\"unstructuredAddress01\\\":\\\"100 HUFF ROAD MICKLETON NJ 08056\\\",\\\"unstructuredAddress02\\\":null,\\\"unstructuredAddress03\\\":null,\\\"unstructuredAddress04\\\":null},\\\"charges\\\":[],\\\"contacts\\\":null,\\\"dunsNumber\\\":null,\\\"partyAlias\\\":null,\\\"partyINTTRACompanyId\\\":null,\\\"partyName\\\":\\\"JAGUAR LAND ROVER NORTH AMERICA,\\\",\\\"partyName1\\\":\\\"JAGUAR LAND ROVER NORTH AMERICA,\\\",\\\"partyName2\\\":null,\\\"partyResolvedAlias\\\":null,\\\"partyRole\\\":\\\"Consignee\\\",\\\"passThroughCode\\\":null,\\\"requestedDocuments\\\":[]},{\\\"address\\\":{\\\"city\\\":null,\\\"country\\\":{\\\"countryCodeType\\\":\\\"ISO\\\",\\\"countryCodeValue\\\":\\\"GB\\\",\\\"countryName\\\":null},\\\"postalCode\\\":null,\\\"state\\\":null,\\\"street01\\\":null,\\\"street02\\\":null,\\\"unstructuredAddress01\\\":\\\"PO BOX 6526, PECKLETON LANE,DESFORD\\\",\\\"unstructuredAddress02\\\":\\\", LEICESTERSHIRE LE9 9JU\\\",\\\"unstructuredAddress03\\\":null,\\\"unstructuredAddress04\\\":null},\\\"charges\\\":[],\\\"contacts\\\":null,\\\"dunsNumber\\\":null,\\\"partyAlias\\\":null,\\\"partyINTTRACompanyId\\\":null,\\\"partyName\\\":\\\"JAGUAR LAND ROVER CO NEOVIA LOGISTI\\\",\\\"partyName1\\\":\\\"JAGUAR LAND ROVER CO NEOVIA LOGISTI\\\",\\\"partyName2\\\":null,\\\"partyResolvedAlias\\\":null,\\\"partyRole\\\":\\\"Forwarder\\\",\\\"passThroughCode\\\":null,\\\"requestedDocuments\\\":[]},{\\\"address\\\":{\\\"city\\\":null,\\\"country\\\":{\\\"countryCodeType\\\":\\\"ISO\\\",\\\"countryCodeValue\\\":\\\"GB\\\",\\\"countryName\\\":null},\\\"postalCode\\\":null,\\\"state\\\":null,\\\"street01\\\":null,\\\"street02\\\":null,\\\"unstructuredAddress01\\\":\\\"PO BOX 6526, PECKLETON LANE,DESFORD\\\",\\\"unstructuredAddress02\\\":\\\", LEICESTERSHIRE LE9 9JU\\\",\\\"unstructuredAddress03\\\":null,\\\"unstructuredAddress04\\\":null},\\\"charges\\\":[],\\\"contacts\\\":null,\\\"dunsNumber\\\":null,\\\"partyAlias\\\":null,\\\"partyINTTRACompanyId\\\":null,\\\"partyName\\\":\\\"JAGUAR LAND ROVER CO NEOVIA LOGISTI\\\",\\\"partyName1\\\":\\\"JAGUAR LAND ROVER CO NEOVIA LOGISTI\\\",\\\"partyName2\\\":null,\\\"partyResolvedAlias\\\":null,\\\"partyRole\\\":\\\"Shipper\\\",\\\"passThroughCode\\\":null,\\\"requestedDocuments\\\":[]},{\\\"address\\\":null,\\\"charges\\\":[],\\\"contacts\\\":null,\\\"dunsNumber\\\":null,\\\"partyAlias\\\":null,\\\"partyINTTRACompanyId\\\":\\\"972276\\\",\\\"partyName\\\":\\\"ONE\\\",\\\"partyName1\\\":\\\"ONE\\\",\\\"partyName2\\\":null,\\\"partyResolvedAlias\\\":null,\\\"partyRole\\\":\\\"Carrier\\\",\\\"passThroughCode\\\":null,\\\"requestedDocuments\\\":[]}],\\\"payloadID\\\":\\\"9de42461-3d33-48e3-8842-236e2aec5d9f\\\",\\\"pendingDescription\\\":null,\\\"pendingReason\\\":null,\\\"references\\\":[{\\\"dateFormat\\\":null,\\\"expiryDate\\\":null,\\\"issueDate\\\":null,\\\"referenceType\\\":\\\"BookingNumber\\\",\\\"referenceValue\\\":\\\"LIVC42652900\\\"},{\\\"dateFormat\\\":null,\\\"expiryDate\\\":null,\\\"issueDate\\\":null,\\\"referenceType\\\":\\\"BillOfLadingNumber\\\",\\\"referenceValue\\\":\\\"ONEYLIVC42652900\\\"}],\\\"senderID\\\":\\\"INTTRA\\\",\\\"serviceType\\\":null,\\\"siDueDate\\\":{\\\"dateFormat\\\":\\\"CCYYMMDDHHMM\\\",\\\"dateValue\\\":\\\"202210201600\\\"},\\\"split\\\":false,\\\"splitDetails\\\":null,\\\"transactionContact\\\":{\\\"contactType\\\":\\\"InformationContact\\\",\\\"emails\\\":[],\\\"faxes\\\":[\\\"1-888-695-4790\\\"],\\\"name\\\":\\\"ONE Customer Service\\\",\\\"phones\\\":[\\\"1-888-695-7447\\\"]},\\\"transactionLocations\\\":[],\\\"transportLegs\\\":[{\\\"sequenceNumber\\\":\\\"1\\\",\\\"stage\\\":\\\"PreCarriage\\\",\\\"carrierScac\\\":\\\"ONEY\\\",\\\"mode\\\":\\\"RoadTransport\\\",\\\"means\\\":null,\\\"vesselName\\\":null,\\\"lloydsCode\\\":null,\\\"vesselFlagCountry\\\":null,\\\"serviceName\\\":null,\\\"conveyanceNumber\\\":\\\"Truck\\\",\\\"startLocation\\\":{\\\"locationType\\\":\\\"PlaceOfLoad\\\",\\\"identifierType\\\":\\\"UNLOC\\\",\\\"identifierValue\\\":\\\"GBDES\\\",\\\"city\\\":null,\\\"subdivision\\\":null,\\\"country\\\":null,\\\"locationSystemLiteral\\\":\\\"DESFORD,LEICESTERSHIRE,UNITED KINGDOM\\\",\\\"locationDates\\\":[{\\\"dateFormat\\\":\\\"CCYYMMDDHHMM\\\",\\\"dateValue\\\":\\\"202210221230\\\",\\\"type\\\":\\\"EstimatedDepartureDate\\\"}],\\\"locationResolvedAlias\\\":null},\\\"endLocation\\\":{\\\"locationType\\\":\\\"PlaceOfDischarge\\\",\\\"identifierType\\\":\\\"UNLOC\\\",\\\"identifierValue\\\":\\\"GBBHM\\\",\\\"city\\\":null,\\\"subdivision\\\":null,\\\"country\\\":null,\\\"locationSystemLiteral\\\":\\\"BIRMINGHAM,WEST MIDLANDS,UNITED KINGDOM\\\",\\\"locationDates\\\":[{\\\"dateFormat\\\":\\\"CCYYMMDDHHMM\\\",\\\"dateValue\\\":\\\"202210221430\\\",\\\"type\\\":\\\"EstimatedArrivalDate\\\"}],\\\"locationResolvedAlias\\\":null},\\\"meansDescription\\\":null},{\\\"sequenceNumber\\\":\\\"2\\\",\\\"stage\\\":\\\"PreCarriage\\\",\\\"carrierScac\\\":\\\"ONEY\\\",\\\"mode\\\":\\\"RailTransport\\\",\\\"means\\\":null,\\\"vesselName\\\":null,\\\"lloydsCode\\\":null,\\\"vesselFlagCountry\\\":null,\\\"serviceName\\\":null,\\\"conveyanceNumber\\\":\\\"Rail\\\",\\\"startLocation\\\":{\\\"locationType\\\":\\\"PlaceOfLoad\\\",\\\"identifierType\\\":\\\"UNLOC\\\",\\\"identifierValue\\\":\\\"GBBHM\\\",\\\"city\\\":null,\\\"subdivision\\\":null,\\\"country\\\":null,\\\"locationSystemLiteral\\\":\\\"BIRMINGHAM,WEST MIDLANDS,UNITED KINGDOM\\\",\\\"locationDates\\\":[{\\\"dateFormat\\\":\\\"CCYYMMDDHHMM\\\",\\\"dateValue\\\":\\\"202210222030\\\",\\\"type\\\":\\\"EstimatedDepartureDate\\\"}],\\\"locationResolvedAlias\\\":null},\\\"endLocation\\\":{\\\"locationType\\\":\\\"PlaceOfDischarge\\\",\\\"identifierType\\\":\\\"UNLOC\\\",\\\"identifierValue\\\":\\\"GBSOU\\\",\\\"city\\\":null,\\\"subdivision\\\":null,\\\"country\\\":null,\\\"locationSystemLiteral\\\":\\\"SOUTHAMPTON,HAMPSHIRE,UNITED KINGDOM\\\",\\\"locationDates\\\":[{\\\"dateFormat\\\":\\\"CCYYMMDDHHMM\\\",\\\"dateValue\\\":\\\"202210230230\\\",\\\"type\\\":\\\"EstimatedArrivalDate\\\"}],\\\"locationResolvedAlias\\\":null},\\\"meansDescription\\\":null},{\\\"sequenceNumber\\\":\\\"3\\\",\\\"stage\\\":\\\"MainCarriage\\\",\\\"carrierScac\\\":\\\"ONEY\\\",\\\"mode\\\":\\\"MaritimeTransport\\\",\\\"means\\\":null,\\\"vesselName\\\":\\\"TOLTEN\\\",\\\"lloydsCode\\\":\\\"9612870\\\",\\\"vesselFlagCountry\\\":null,\\\"serviceName\\\":null,\\\"conveyanceNumber\\\":\\\"0007\\\",\\\"startLocation\\\":{\\\"locationType\\\":\\\"PlaceOfLoad\\\",\\\"identifierType\\\":\\\"UNLOC\\\",\\\"identifierValue\\\":\\\"GBSOU\\\",\\\"city\\\":\\\"SOUTHAMPTON, HAMPSHIRE\\\",\\\"subdivision\\\":null,\\\"country\\\":null,\\\"locationSystemLiteral\\\":\\\"SOUTHAMPTON,HAMPSHIRE,UNITED KINGDOM\\\",\\\"locationDates\\\":[{\\\"dateFormat\\\":\\\"CCYYMMDDHHMM\\\",\\\"dateValue\\\":\\\"202210250100\\\",\\\"type\\\":\\\"EstimatedDepartureDate\\\"}],\\\"locationResolvedAlias\\\":null},\\\"endLocation\\\":{\\\"locationType\\\":\\\"PlaceOfDischarge\\\",\\\"identifierType\\\":\\\"UNLOC\\\",\\\"identifierValue\\\":\\\"USPHL\\\",\\\"city\\\":\\\"PHILADELPHIA, PA\\\",\\\"subdivision\\\":null,\\\"country\\\":null,\\\"locationSystemLiteral\\\":\\\"PHILADELPHIA,PENNSYLVANIA,UNITED STATES\\\",\\\"locationDates\\\":[{\\\"dateFormat\\\":\\\"CCYYMMDDHHMM\\\",\\\"dateValue\\\":\\\"202211121300\\\",\\\"type\\\":\\\"EstimatedArrivalDate\\\"}],\\\"locationResolvedAlias\\\":null},\\\"meansDescription\\\":null},{\\\"sequenceNumber\\\":\\\"4\\\",\\\"stage\\\":\\\"OnCarriage\\\",\\\"carrierScac\\\":\\\"ONEY\\\",\\\"mode\\\":\\\"RoadTransport\\\",\\\"means\\\":null,\\\"vesselName\\\":null,\\\"lloydsCode\\\":null,\\\"vesselFlagCountry\\\":null,\\\"serviceName\\\":null,\\\"conveyanceNumber\\\":\\\"Truck\\\",\\\"startLocation\\\":{\\\"locationType\\\":\\\"PlaceOfLoad\\\",\\\"identifierType\\\":\\\"UNLOC\\\",\\\"identifierValue\\\":\\\"USPHL\\\",\\\"city\\\":null,\\\"subdivision\\\":null,\\\"country\\\":null,\\\"locationSystemLiteral\\\":\\\"PHILADELPHIA,PENNSYLVANIA,UNITED STATES\\\",\\\"locationDates\\\":[{\\\"dateFormat\\\":\\\"CCYYMMDDHHMM\\\",\\\"dateValue\\\":\\\"202211130300\\\",\\\"type\\\":\\\"EstimatedDepartureDate\\\"}],\\\"locationResolvedAlias\\\":null},\\\"endLocation\\\":{\\\"locationType\\\":\\\"PlaceOfDischarge\\\",\\\"identifierType\\\":\\\"UNLOC\\\",\\\"identifierValue\\\":\\\"USXIQ\\\",\\\"city\\\":null,\\\"subdivision\\\":null,\\\"country\\\":null,\\\"locationSystemLiteral\\\":\\\"MICKLETON,NEW JERSEY,UNITED STATES\\\",\\\"locationDates\\\":[{\\\"dateFormat\\\":\\\"CCYYMMDDHHMM\\\",\\\"dateValue\\\":\\\"202211140300\\\",\\\"type\\\":\\\"EstimatedArrivalDate\\\"}],\\\"locationResolvedAlias\\\":null},\\\"meansDescription\\\":null},{\\\"sequenceNumber\\\":\\\"5\\\",\\\"stage\\\":\\\"OnCarriage\\\",\\\"carrierScac\\\":\\\"ONEY\\\",\\\"mode\\\":\\\"RoadTransport\\\",\\\"means\\\":null,\\\"vesselName\\\":null,\\\"lloydsCode\\\":null,\\\"vesselFlagCountry\\\":null,\\\"serviceName\\\":null,\\\"conveyanceNumber\\\":\\\"Truck\\\",\\\"startLocation\\\":{\\\"locationType\\\":\\\"PlaceOfLoad\\\",\\\"identifierType\\\":\\\"UNLOC\\\",\\\"identifierValue\\\":\\\"USXIQ\\\",\\\"city\\\":null,\\\"subdivision\\\":null,\\\"country\\\":null,\\\"locationSystemLiteral\\\":\\\"MICKLETON,NEW JERSEY,UNITED STATES\\\",\\\"locationDates\\\":[{\\\"dateFormat\\\":\\\"CCYYMMDDHHMM\\\",\\\"dateValue\\\":\\\"202211140500\\\",\\\"type\\\":\\\"EstimatedDepartureDate\\\"}],\\\"locationResolvedAlias\\\":null},\\\"endLocation\\\":{\\\"locationType\\\":\\\"PlaceOfDischarge\\\",\\\"identifierType\\\":\\\"UNLOC\\\",\\\"identifierValue\\\":\\\"USPHL\\\",\\\"city\\\":null,\\\"subdivision\\\":null,\\\"country\\\":null,\\\"locationSystemLiteral\\\":\\\"PHILADELPHIA,PENNSYLVANIA,UNITED STATES\\\",\\\"locationDates\\\":[{\\\"dateFormat\\\":\\\"CCYYMMDDHHMM\\\",\\\"dateValue\\\":\\\"202211140600\\\",\\\"type\\\":\\\"EstimatedArrivalDate\\\"}],\\\"locationResolvedAlias\\\":null},\\\"meansDescription\\\":null}],\\\"vesselRateOfExchange\\\":[],\\\"vgmDueDate\\\":{\\\"dateFormat\\\":\\\"CCYYMMDDHHMMSS\\\",\\\"dateValue\\\":\\\"20221021000000\\\"}}\",\n" +
                " \"payloadType\": \"ConfirmPending\",\n" +
                " \"shipperName\": \"JAGUAR LAND ROVER CO NEOVIA LOGISTI\",\n" +
                " \"splitCopy\": 0,\n" +
                " \"state\": \"CONFIRM\",\n" +
                " \"version\": 1\n" +
                "}";
        Map<String, AttributeValue> items = new HashMap<>();
        Map<String, Object> objs = Json.fromJsonArrayString(lastCarrierBk, new TypeReference<>() {});
        Map<String, AttributeValue> attributes = ItemUtils.fromSimpleMap(objs);
        DynamoDBMapper dbMapper = createMapper();
        BookingDetail bookingDetail = dbMapper.marshallIntoObject(BookingDetail.class, attributes);
        return new Booking(List.of(bookingDetail));
    }

    private DynamoDBMapper createMapper() {
        DynamoDbConfig dynamoDbConfig = new DynamoDbConfig();
        dynamoDbConfig.setEnvironment("inttra_int");
        dynamoDbConfig.setSseEnabled(false);
        dynamoDbConfig.setWriteCapacityUnits(25L);
        dynamoDbConfig.setReadCapacityUnits(25L);

        String prefix = (dynamoDbConfig.getEnvironment() != null) ? dynamoDbConfig.getEnvironment() : "";
        DynamoDBMapperConfig dynamoDBMapperConfig = DynamoDBMapperConfig.builder()
                .withTableNameResolver((Class<?> arg0, DynamoDBMapperConfig arg1) -> {
                    if (BookingDetail.class.equals(arg0)) {
                        String prefixStr = prefix + "_booking";
                        return String.format("%s_%s", prefixStr, Optional.ofNullable(arg0.getAnnotation(DynamoDBTable.class)).map(DynamoDBTable::tableName).orElse(arg0.getSimpleName()));
                    } else {
                        return String.format("%s_%s", prefix, Optional.ofNullable(arg0.getAnnotation(DynamoDBTable.class)).map(DynamoDBTable::tableName).orElse(arg0.getSimpleName()));
                    }
                })
                .build();

        DynamoDBMapper mapper;
        String environment = dynamoDbConfig.getEnvironment();
        if (environment != null && !"".equals(environment.trim())) {
            mapper = new DynamoDBMapper(dbClient, dynamoDBMapperConfig);
        } else {
            mapper = new DynamoDBMapper(dbClient);
        }
        return mapper;
    }
}