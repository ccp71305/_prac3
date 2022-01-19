package com.inttra.mercury.txtracking.report;

import com.inttra.mercury.txtracking.config.TxReportConfig;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

@Singleton
@Slf4j
public class ReportScheduler {
    private final ScheduledExecutorService executorService = Executors.newScheduledThreadPool(1);
    private final ReportService reportService;

    @Inject
    public ReportScheduler(ReportService reportService,
                           TxReportConfig config) {
        this.reportService = reportService;
        String[] scheduledTime = config.getScheduledTime().split(":");
        startExecutionAt(Integer.parseInt(scheduledTime[0]), Integer.parseInt(scheduledTime[1]), Integer.parseInt(scheduledTime[2]));
    }

    public void startExecutionAt(int targetHour, int targetMin, int targetSec) {
        log.info("inside scheduler");
        Runnable taskWrapper = () -> {
            reportService.executeSubscriptionReports();
            startExecutionAt(targetHour, targetMin, targetSec);
        };
        long delay = computeNextDelay(targetHour, targetMin, targetSec);
        executorService.schedule(taskWrapper, delay, TimeUnit.SECONDS);
    }

    private long computeNextDelay(int targetHour, int targetMin, int targetSec) {
        LocalDateTime localNow = LocalDateTime.now();
        ZoneId currentZone = ZoneId.systemDefault();
        ZonedDateTime zonedNow = ZonedDateTime.of(localNow, currentZone);
        ZonedDateTime zonedNextTarget = zonedNow.withHour(targetHour).withMinute(targetMin).withSecond(targetSec);
        if (zonedNow.compareTo(zonedNextTarget) > 0) {
            zonedNextTarget = zonedNextTarget.plusDays(1);
        }

        Duration duration = Duration.between(zonedNow, zonedNextTarget);
        return duration.getSeconds();
    }

    public void stop() {
        executorService.shutdown();
        try {
            executorService.awaitTermination(1, TimeUnit.DAYS);
        } catch (InterruptedException ex) {
            Logger.getLogger(ReportScheduler.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}
