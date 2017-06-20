package com.inttra.mercury.oceanschedules.resources;

import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.VesselDetails;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.util.Optional;

 /*
  * This class is used to send carrier data with transshipments
  * It will mimic external carrier response (after enrichment etc.)
  */
@Singleton
@Path("/testCarrier")
@Slf4j
public class TestCarrierResource {

    private final String result = "[{" +
            "		\"scac\": \"CA20\"," +
            "		\"carriername\": \"Imperial Shipping Lines Inc.\"," +
            "		\"terminalcutoff\": \"2017-03-19T20:00:00\"," +
            "		\"bkcutoff\": \"2017-03-14T20:00:00\"," +
            "		\"sicutoff\": \"2017-03-14T20:00:00\"," +
            "		\"hazbkcutoff\": \"2017-03-10T20:00:00\"," +
            "		\"vgmcutoff\": \"2017-03-17T20:00:00\"," +
            "		\"reefercutoff\": \"2017-03-11T20:00:00\"," +
            "		\"servicename\": \"ISL-45292\"," +
            "		\"vesselname\": \"Vessel - CE380A5\"," +
            "		\"voyagenumber\": \"720E\"," +
            "		\"imonumber\": \"9142281\"," +
            "		\"originunloc\": \"SGSIN\"," +
            "		\"origincityname\": \"SINGAPORE\"," +
            "		\"originsubdivision\": null," +
            "		\"origincountry\": \"SINGAPORE\"," +
            "		\"originterminal\": \"PORT-578\"," +
            "		\"origindeparturedate\": \"2017-03-25T20:00:00\"," +
            "		\"destinationunloc\": \"JPFKY\"," +
            "		\"destinationcityname\": \"FUKUYAMA\"," +
            "		\"destinationsubdivision\": \"HIROSIMA (HIROSHIMA)\"," +
            "		\"destinationcountry\": \"JAPAN\"," +
            "		\"destinationterminal\": \"PORT-1DC\"," +
            "		\"destinationarrivaldate\": \"2017-05-14T00:00:00\"," +
            "		\"totalduration\": 50," +
            "		\"legs\": [" +
            "			[\"1\", \"ISL-45292\", \"Ocean Vessel\", \"Vessel - CE380A5\", \"720E\", \"9142281\", \"SGSIN\", \"SINGAPORE\", \"\", \"SINGAPORE\", \"PORT-578\", \"2017-03-25 20:00:00\", \"NZLYT\", \"LYTTELTON\", \"CANTERBURY\", \"NEW ZEALAND\", \"PORT-601\", \"2017-04-17 00:00:00\", \"24\", \"Y\"]," +
            "			[\"2\", \"ISL-26610365\", \"Ocean Vessel\", \"Vessel - 32B1BEA\", \"130N\", \"9256681\", \"NZLYT\", \"LYTTELTON\", \"CANTERBURY\", \"NEW ZEALAND\", \"PORT-601\", \"2017-04-18 00:00:00\", \"JPYOK\", \"YOKOHAMA\", \"KANAGAWA\", \"JAPAN\", \"PORT-995\", \"2017-05-08 00:00:00\", \"21\", \"Y\"]," +
            "			[\"3\", \"ISL-29347\", \"Ocean Vessel\", \"Vessel - 012347NW\", \"782N\", \"9293873\", \"JPYOK\", \"YOKOHAMA\", \"KANAGAWA\", \"JAPAN\", \"PORT-995\", \"2017-05-10 00:00:00\", \"JPFKY\", \"FUKUYAMA\", \"HIROSIMA (HIROSHIMA)\", \"JAPAN\", \"PORT-1DC\", \"2017-05-14 00:00:00\", \"4\", \"Y\"]" +
            "		]" +
            "	}," +
            "	{" +
            "		\"scac\": \"CA20\"," +
            "		\"carriername\": \"Imperial Shipping Lines Inc.\"," +
            "		\"terminalcutoff\": \"2017-03-29T11:54:00\"," +
            "		\"bkcutoff\": \"2017-03-22T11:54:00\"," +
            "		\"sicutoff\": \"2017-03-26T11:54:00\"," +
            "		\"hazbkcutoff\": \"2017-03-21T11:54:00\"," +
            "		\"vgmcutoff\": \"2017-03-27T11:54:00\"," +
            "		\"reefercutoff\": \"2017-03-21T11:54:00\"," +
            "		\"servicename\": \"ISL-B0180\"," +
            "		\"vesselname\": \"Vessel - 2E20F9E\"," +
            "		\"voyagenumber\": \"487E\"," +
            "		\"imonumber\": \"9646642\"," +
            "		\"originunloc\": \"KRPUS\"," +
            "		\"origincityname\": \"BUSAN\"," +
            "		\"originsubdivision\": null," +
            "		\"origincountry\": \"KOREA, SOUTH\"," +
            "		\"originterminal\": \"PORT-BCE\"," +
            "		\"origindeparturedate\": \"2017-04-04T11:54:00\"," +
            "		\"destinationunloc\": \"JPFKY\"," +
            "		\"destinationcityname\": \"FUKUYAMA\"," +
            "		\"destinationsubdivision\": \"HIROSIMA (HIROSHIMA)\"," +
            "		\"destinationcountry\": \"JAPAN\"," +
            "		\"destinationterminal\": \"PORT-1DC\"," +
            "		\"destinationarrivaldate\": \"2017-05-14T00:00:00\"," +
            "		\"totalduration\": 40," +
            "		\"legs\": [" +
            "			[\"1\", \"ISL-B0180\", \"Ocean Vessel\", \"Vessel - 2E20F9E\", \"487E\", \"9646642\", \"KRPUS\", \"BUSAN\", \"\", \"KOREA, SOUTH\", \"PORT-BCE\", \"2017-04-04 11:54:00\", \"CNCGS\", \"CHANGSHU PT\", \"SHANGHAI\", \"CHINA\", \"PORT-93B\", \"2017-04-15 00:00:00\", \"12\", \"Y\"]," +
            "			[\"2\", \"ISL-50188203\", \"Ocean Vessel\", \"Vessel - 2D8CCAD\", \"309E\", \"9276807\", \"CNCGS\", \"CHANGSHU PT\", \"SHANGHAI\", \"CHINA\", \"PORT-93B\", \"2017-04-17 00:00:00\", \"JPYOK\", \"YOKOHAMA\", \"KANAGAWA\", \"JAPAN\", \"PORT-995\", \"2017-05-09 00:00:00\", \"23\", \"Y\"]," +
            "			[\"3\", \"ISL-DS923784\", \"Ocean Vessel\", \"Vessel - 98h32\", \"562E\", \"9192376\", \"JPYOK\", \"YOKOHAMA\", \"KANAGAWA\", \"JAPAN\", \"PORT-995\", \"2017-05-10 00:00:00\", \"JPFKY\", \"FUKUYAMA\", \"HIROSIMA (HIROSHIMA)\", \"JAPAN\", \"PORT-1DC\", \"2017-05-14 00:00:00\", \"4\", \"Y\"]" +
            "		]" +
            "	}," +
            "	{" +
            "		\"scac\": \"CA20\"," +
            "		\"carriername\": \"Imperial Shipping Lines Inc.\"," +
            "		\"terminalcutoff\": \"2017-04-09T19:00:00\"," +
            "		\"bkcutoff\": \"2017-04-02T19:00:00\"," +
            "		\"sicutoff\": \"2017-04-06T19:00:00\"," +
            "		\"hazbkcutoff\": \"2017-04-02T19:00:00\"," +
            "		\"vgmcutoff\": \"2017-04-06T19:00:00\"," +
            "		\"reefercutoff\": \"2017-04-01T19:00:00\"," +
            "		\"servicename\": \"ISL-20C45\"," +
            "		\"vesselname\": \"Vessel - FF0999B\"," +
            "		\"voyagenumber\": \"751E\"," +
            "		\"imonumber\": \"9363497\"," +
            "		\"originunloc\": \"CNNGB\"," +
            "		\"origincityname\": \"NINGBO\"," +
            "		\"originsubdivision\": \"ZHEJIANG\"," +
            "		\"origincountry\": \"CHINA\"," +
            "		\"originterminal\": \"PORT-165\"," +
            "		\"origindeparturedate\": \"2017-04-11T19:00:00\"," +
            "		\"destinationunloc\": \"CNCKG\"," +
            "		\"destinationcityname\": \"CHONGQING\"," +
            "		\"destinationsubdivision\": \"SICHUAN\"," +
            "		\"destinationcountry\": \"CHINA\"," +
            "		\"destinationterminal\": \"PORT-D3B\"," +
            "		\"destinationarrivaldate\": \"2017-05-03T00:00:00\"," +
            "		\"totalduration\": 21," +
            "		\"legs\": [" +
            "			[\"1\", \"ISL-20C45\", \"Ocean Vessel\", \"Vessel - FF0999B\", \"751E\", \"9363497\", \"CNNGB\", \"NINGBO\", \"ZHEJIANG\", \"CHINA\", \"PORT-165\", \"2017-04-11 19:00:00\", \"CNWHI\", \"WUHU\", \"ANHUI\", \"CHINA\", \"PORT-AF6\", \"2017-04-21 00:00:00\", \"11\", \"Y\"]," +
            "			[\"2\", \"ISL-76273174\", \"Ocean Vessel\", \"Vessel - 1960C0F\", \"511N\", \"9458283\", \"CNWHI\", \"WUHU\", \"ANHUI\", \"CHINA\", \"PORT-AF6\", \"2017-04-21 00:00:00\", \"CNWUH\", \"WUHAN\", \"HUBEI\", \"CHINA\", \"PORT-10C\", \"2017-04-25 00:00:00\", \"5\", \"Y\"]," +
            "			[\"3\", \"ISL-IAGDF8\", \"Ocean Vessel\", \"Vessel - JDGU&13\", \"824E\", \"9163251\", \"CNWUH\", \"WUHAN\", \"HUBEI\", \"CHINA\", \"PORT-10C\", \"2017-04-25 00:00:00\", \"CNCKG\", \"CHONGQING\", \"SICHUAN\", \"CHINA\", \"PORT-D3B\", \"2017-05-03 00:00:00\", \"8\", \"Y\"]" +
            "		]" +
            "	}" +
            "]";

    public TestCarrierResource() {
    }

    /**
     * {@inheritDoc}
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response get() {
        try {
            return Response.status(Response.Status.OK).entity(result).build();
        } catch (Exception e) {
            log.error("Error happens when parsing json", e);
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        }
    }
}
