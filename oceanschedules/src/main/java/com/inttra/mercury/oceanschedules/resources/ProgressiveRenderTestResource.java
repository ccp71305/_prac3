package com.inttra.mercury.oceanschedules.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.service.TestCarrierService;
import java.io.IOException;
import java.util.List;
import javax.annotation.security.RolesAllowed;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import lombok.extern.slf4j.Slf4j;
import org.glassfish.jersey.server.ChunkedOutput;

/**
 * Test resource for progressive rendering
 *
 * Exclude from swagger
 *
 * @exclude
 */
@Singleton
@Path("/testPR")
@Slf4j
public class ProgressiveRenderTestResource {

    private final TestCarrierService scheduleService;

    @Inject
    public ProgressiveRenderTestResource(TestCarrierService scheduleService) {
        this.scheduleService = scheduleService;
    }

    /**
     * {@inheritDoc}
     */
    @GET
    @RolesAllowed({"OCEANSCHEDULE_USER"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public ChunkedOutput<Schedule> chunk() {
        try {
            List<Schedule> schedules = scheduleService.getSchedules("USNYC", "SGSIN", "2017-07-12",
                    "ByRequestedDate");
            final ChunkedOutput<Schedule> output = new ChunkedOutput<>(Schedule.class);

            new Thread(() -> {
                try {

                    int limit = 0;
                    int delay = 1000;
                    for (Schedule chunk : schedules) {
                        output.write(chunk);
                        Thread.sleep(delay);
                        log.debug("Sleeping {} ms", delay);
                    }
                } catch (IOException | InterruptedException e) {
                    e.printStackTrace();
                } finally {
                    try {
                        log.debug("Closing output");
                        output.close();
                    } catch (IOException e2) {
                        e2.printStackTrace();
                    }
                }
            }).start();
            return output;

        } catch (Exception e) {
            log.error("Error happens when parsing json", e);
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        }
    }

}
