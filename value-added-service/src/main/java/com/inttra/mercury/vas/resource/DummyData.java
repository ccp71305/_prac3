package com.inttra.mercury.vas.resource;

public class DummyData {
    public static  final String ROUTINGS = "{\n" +
            "  \"id\": \"2176e4a2-0b68-47bf-a448-eb792e189cf9\",\n" +
            "  \"carrierUniqueResponseId\": \"e8a4d8ef61b0953362087272\",\n" +
            "  \"routings\": [\n" +
            "    {\n" +
            "      \"routingId\": \"DUMMYID1\",\n" +
            "      \"startLocationName\": \"BREMERHAVEN\",\n" +
            "      \"startLocationCode\": \"DEBRV\",\n" +
            "      \"endLocationName\": \"SINGAPORE\",\n" +
            "      \"endLocationCode\": \"SGSIN\",\n" +
            "      \"nameOfVesselOnMainCarriage\": \"HAMBURG Express\",\n" +
            "      \"scheduledVoyageNumberOnMainCarriage\": \"13331\",\n" +
            "      \"serviceOnMainCarriage\": \"FE5\",\n" +
            "      \"departureDateTime\": \"2021-12-01T01:01:00Z\",\n" +
            "      \"arrivalDateTime\": \"2021-12-28T01:01:00Z\",\n" +
            "      \"transitTime\": 27,\n" +
            "      \"numberOfTransshipments\": 1,\n" +
            "      \"details\": [\n" +
            "        {\n" +
            "          \"arrivalDateTime\": \"2021-12-03T01:01:00Z\",\n" +
            "          \"departureDateTime\": \"2021-12-01T01:01:00Z\",\n" +
            "          \"startLocationCode\": \"DEHAM\",\n" +
            "          \"startLocationName\": \"Hamburg\",\n" +
            "          \"endLocationCode\": \"DEHAM\",\n" +
            "          \"endLocationName\": \"Hamburg\",\n" +
            "          \"modeOfTransport\": \"VE\",\n" +
            "          \"voyageNumber\": 123456,\n" +
            "          \"scheduledVoyageNumber\": \"013wn\",\n" +
            "          \"vesselName\": \"BREMERHAVEN EXPRESS\",\n" +
            "          \"service\": \"FE5\",\n" +
            "          \"transitTime\": \"2\",\n" +
            "          \"isMainCarriage\": false\n" +
            "        },\n" +
            "        {\n" +
            "          \"arrivalDateTime\": \"2021-12-28T01:01:00Z\",\n" +
            "          \"departureDateTime\": \"2021-12-04T01:01:00Z\",\n" +
            "          \"startLocationCode\": \"DEHAM\",\n" +
            "          \"startLocationName\": \"Hamburg\",\n" +
            "          \"endLocationCode\": \"DEHAM\",\n" +
            "          \"endLocationName\": \"Hamburg\",\n" +
            "          \"modeOfTransport\": \"VE\",\n" +
            "          \"voyageNumber\": 999999,\n" +
            "          \"scheduledVoyageNumber\": \"015wn\",\n" +
            "          \"vesselName\": \"HAMBURG EXPRESS\",\n" +
            "          \"service\": \"FE5\",\n" +
            "          \"transitTime\": \"23\",\n" +
            "          \"isMainCarriage\": true\n" +
            "        }\n" +
            "      ],\n" +
            "      \"availablityStatus\": \"AVAILABLE\",\n" +
            "      \"displayRestriction\": false\n" +
            "    },\n" +
            "    {\n" +
            "      \"routingId\": \"DUMMYID2\",\n" +
            "      \"startLocationName\": \"BREMERHAVEN\",\n" +
            "      \"startLocationCode\": \"DEBRV\",\n" +
            "      \"endLocationName\": \"SINGAPORE\",\n" +
            "      \"endLocationCode\": \"SGSIN\",\n" +
            "      \"nameOfVesselOnMainCarriage\": \"HAMBURG Express\",\n" +
            "      \"scheduledVoyageNumberOnMainCarriage\": \"13332\",\n" +
            "      \"serviceOnMainCarriage\": \"FE5\",\n" +
            "      \"departureDateTime\": \"2021-12-04T01:01:00Z\",\n" +
            "      \"arrivalDateTime\": \"2022-01-02T01:01:00Z\",\n" +
            "      \"transitTime\": 28,\n" +
            "      \"numberOfTransshipments\": 1,\n" +
            "      \"details\": [\n" +
            "        {\n" +
            "          \"arrivalDateTime\": \"2021-12-06T01:01:00Z\",\n" +
            "          \"departureDateTime\": \"2021-12-04T01:01:00Z\",\n" +
            "          \"startLocationCode\": \"DEHAM\",\n" +
            "          \"startLocationName\": \"Hamburg\",\n" +
            "          \"endLocationCode\": \"DEHAM\",\n" +
            "          \"endLocationName\": \"Hamburg\",\n" +
            "          \"modeOfTransport\": \"VE\",\n" +
            "          \"voyageNumber\": 123456,\n" +
            "          \"scheduledVoyageNumber\": \"013wn\",\n" +
            "          \"vesselName\": \"BREMERHAVEN EXPRESS\",\n" +
            "          \"service\": \"FE5\",\n" +
            "          \"transitTime\": \"2\",\n" +
            "          \"isMainCarriage\": false\n" +
            "        },\n" +
            "        {\n" +
            "          \"arrivalDateTime\": \"2021-01-02T01:01:00Z\",\n" +
            "          \"departureDateTime\": \"2021-12-07T01:01:00Z\",\n" +
            "          \"startLocationCode\": \"DEHAM\",\n" +
            "          \"startLocationName\": \"Hamburg\",\n" +
            "          \"endLocationCode\": \"DEHAM\",\n" +
            "          \"endLocationName\": \"Hamburg\",\n" +
            "          \"modeOfTransport\": \"VE\",\n" +
            "          \"voyageNumber\": 999999,\n" +
            "          \"scheduledVoyageNumber\": \"015wn\",\n" +
            "          \"vesselName\": \"HAMBURG EXPRESS\",\n" +
            "          \"service\": \"FE5\",\n" +
            "          \"transitTime\": \"23\",\n" +
            "          \"isMainCarriage\": true\n" +
            "        }\n" +
            "      ],\n" +
            "      \"availablityStatus\": \"AVAILABLE\",\n" +
            "      \"displayRestriction\": true,\n" +
            "      \"restrictionReason\": [\n" +
            "        {\n" +
            "          \"restrictionCode\": \"LIMITED_SPACE_AVAILABLE\",\n" +
            "          \"restrictionDescription\": \"Limited space capacity on vessel\",\n" +
            "          \"openTeuForStandardContainer\": 5,\n" +
            "          \"openPlugsForActiveReefer\": 2,\n" +
            "          \"openWeightInKgm\": 10000\n" +
            "        }\n" +
            "      ]\n" +
            "    },\n" +
            "    {\n" +
            "      \"routingId\": \"DUMMYID3\",\n" +
            "      \"startLocationName\": \"BREMERHAVEN\",\n" +
            "      \"startLocationCode\": \"DEBRV\",\n" +
            "      \"endLocationName\": \"SINGAPORE\",\n" +
            "      \"endLocationCode\": \"SGSIN\",\n" +
            "      \"nameOfVesselOnMainCarriage\": \"HAMBURG Express\",\n" +
            "      \"scheduledVoyageNumberOnMainCarriage\": \"13332\",\n" +
            "      \"serviceOnMainCarriage\": \"FE5\",\n" +
            "      \"departureDateTime\": \"2021-12-07T01:01:00Z\",\n" +
            "      \"arrivalDateTime\": \"2022-01-05T01:01:00Z\",\n" +
            "      \"transitTime\": 28,\n" +
            "      \"numberOfTransshipments\": 1,\n" +
            "      \"details\": [\n" +
            "        {\n" +
            "          \"arrivalDateTime\": \"2021-12-10T01:01:00Z\",\n" +
            "          \"departureDateTime\": \"2021-12-07T01:01:00Z\",\n" +
            "          \"startLocationCode\": \"DEHAM\",\n" +
            "          \"startLocationName\": \"Hamburg\",\n" +
            "          \"endLocationCode\": \"DEHAM\",\n" +
            "          \"endLocationName\": \"Hamburg\",\n" +
            "          \"modeOfTransport\": \"VE\",\n" +
            "          \"voyageNumber\": 123456,\n" +
            "          \"scheduledVoyageNumber\": \"013wn\",\n" +
            "          \"vesselName\": \"BREMERHAVEN EXPRESS\",\n" +
            "          \"service\": \"FE5\",\n" +
            "          \"transitTime\": \"2\",\n" +
            "          \"isMainCarriage\": false\n" +
            "        },\n" +
            "        {\n" +
            "          \"arrivalDateTime\": \"2021-01-05T01:01:00Z\",\n" +
            "          \"departureDateTime\": \"2021-12-11T01:01:00Z\",\n" +
            "          \"startLocationCode\": \"DEHAM\",\n" +
            "          \"startLocationName\": \"Hamburg\",\n" +
            "          \"endLocationCode\": \"DEHAM\",\n" +
            "          \"endLocationName\": \"Hamburg\",\n" +
            "          \"modeOfTransport\": \"VE\",\n" +
            "          \"voyageNumber\": 999999,\n" +
            "          \"scheduledVoyageNumber\": \"015wn\",\n" +
            "          \"vesselName\": \"HAMBURG EXPRESS\",\n" +
            "          \"service\": \"FE5\",\n" +
            "          \"transitTime\": \"23\",\n" +
            "          \"isMainCarriage\": true\n" +
            "        }\n" +
            "      ],\n" +
            "      \"availablityStatus\": \"NOT_AVAILABLE\",\n" +
            "      \"displayRestriction\": true,\n" +
            "      \"restrictionReason\": [\n" +
            "        {\n" +
            "          \"restrictionCode\": \"SPACE_NOT_AVAILABLE\",\n" +
            "          \"restrictionDescription\": \"No Space available on vessel\"\n" +
            "        }\n" +
            "      ]\n" +
            "    },\n" +
            "    {\n" +
            "      \"routingId\": \"DUMMYID4\",\n" +
            "      \"startLocationName\": \"BREMERHAVEN\",\n" +
            "      \"startLocationCode\": \"DEBRV\",\n" +
            "      \"endLocationName\": \"SINGAPORE\",\n" +
            "      \"endLocationCode\": \"SGSIN\",\n" +
            "      \"nameOfVesselOnMainCarriage\": \"HAMBURG Express\",\n" +
            "      \"scheduledVoyageNumberOnMainCarriage\": \"13332\",\n" +
            "      \"serviceOnMainCarriage\": \"FE5\",\n" +
            "      \"departureDateTime\": \"2021-12-12T01:01:00Z\",\n" +
            "      \"arrivalDateTime\": \"2022-01-10T01:01:00Z\",\n" +
            "      \"transitTime\": 28,\n" +
            "      \"numberOfTransshipments\": 1,\n" +
            "      \"details\": [\n" +
            "        {\n" +
            "          \"arrivalDateTime\": \"2021-12-15T01:01:00Z\",\n" +
            "          \"departureDateTime\": \"2021-12-12T01:01:00Z\",\n" +
            "          \"startLocationCode\": \"DEHAM\",\n" +
            "          \"startLocationName\": \"Hamburg\",\n" +
            "          \"endLocationCode\": \"DEHAM\",\n" +
            "          \"endLocationName\": \"Hamburg\",\n" +
            "          \"modeOfTransport\": \"VE\",\n" +
            "          \"voyageNumber\": 123456,\n" +
            "          \"scheduledVoyageNumber\": \"013wn\",\n" +
            "          \"vesselName\": \"BREMERHAVEN EXPRESS\",\n" +
            "          \"service\": \"FE5\",\n" +
            "          \"transitTime\": \"2\",\n" +
            "          \"isMainCarriage\": false\n" +
            "        },\n" +
            "        {\n" +
            "          \"arrivalDateTime\": \"2021-01-11T01:01:00Z\",\n" +
            "          \"departureDateTime\": \"2021-12-16T01:01:00Z\",\n" +
            "          \"startLocationCode\": \"DEHAM\",\n" +
            "          \"startLocationName\": \"Hamburg\",\n" +
            "          \"endLocationCode\": \"DEHAM\",\n" +
            "          \"endLocationName\": \"Hamburg\",\n" +
            "          \"modeOfTransport\": \"VE\",\n" +
            "          \"voyageNumber\": 999999,\n" +
            "          \"scheduledVoyageNumber\": \"015wn\",\n" +
            "          \"vesselName\": \"HAMBURG EXPRESS\",\n" +
            "          \"service\": \"FE5\",\n" +
            "          \"transitTime\": \"23\",\n" +
            "          \"isMainCarriage\": true\n" +
            "        }\n" +
            "      ],\n" +
            "      \"availablityStatus\": \"MAYBE_AVAILABLE\",\n" +
            "      \"displayRestriction\": true,\n" +
            "      \"restrictionReason\": [\n" +
            "        {\n" +
            "          \"restrictionCode\": \"CONTRACT_UNKNOWN\",\n" +
            "          \"restrictionDescription\": \"Contract information necessary to check vessel capacity\"\n" +
            "        }\n" +
            "      ]\n" +
            "    }\n" +
            "  ],\n" +
            "  \"error\": null\n" +
            "}";
}
