package com.inttra.mercury.selfservicereportsengine.reports.autobookingreminder;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.DisplayParameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportFile;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportInfo;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ExcelWriter;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ResultSheet;
import com.inttra.mercury.selfservicereportsengine.engine.services.Report;
import com.inttra.mercury.selfservicereportsengine.engine.services.ReportRequestService;
import com.inttra.mercury.selfservicereportsengine.engine.utils.DateUtils;
import com.inttra.mercury.selfservicereportsengine.reports.autobookingreminder.model.AutoBookingReminderDetail;
import com.inttra.mercury.selfservicereportsengine.reports.autobookingreminder.persistance.AutoBookingReminderDao;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.InputStream;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.ABR_REPORT_FILE_NAME;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.EXT_XLSX;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REPORT_DATE_FORMAT;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REVISION_BATCH_SIZE;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.UI_PARAMETER_SHEET_NAME;

/**
 * Class created to process Auto BK reminder reports.
 *
 */
@Slf4j
public class AutoBookingReminderReport extends Report {
    List<AutoBookingReminderDetail> detailList = new ArrayList<>();
    AutoBookingReminderDao autoBookingReminderDao;

    private ExcelWriter excelWriter;

    final String TEMPLATE_PATH = "templates/excel/auto_booking_reminder/autobookingreminderreport.xlsx";
    private static final String BK_DETAILS = "BK Details";

    InputStream outputTemplate;
    private List<LocationCode> locationCodes;

    /**
     * @param reportRequestService
     * @param autoBookingReminderDao
     * @param revisionBatchSize
     * @param excelWriter
     */
    @Inject
    public AutoBookingReminderReport(ReportRequestService reportRequestService,
                                     AutoBookingReminderDao autoBookingReminderDao,
                                     @Named(REVISION_BATCH_SIZE) Integer revisionBatchSize,
                                     ExcelWriter excelWriter) {
        super(reportRequestService, revisionBatchSize);
        this.autoBookingReminderDao = autoBookingReminderDao;
        this.excelWriter = excelWriter;
    }

    @Override
    protected Report getNewInstance() {
        return new AutoBookingReminderReport(this.reportRequestService,
                this.autoBookingReminderDao, this.revisionBatchSize, this.excelWriter);

    }

    @Override
    protected void validateReportDependencies() {
        if (this.autoBookingReminderDao == null) {
            throw new IllegalStateException(AutoBookingReminderDao.class.getName() + " Object is not loaded. ");
        }
    }


    /**
     *  //preloading all countries that exist in the region provided in input
     */
    @Override
    protected void preExecute() {
        loadRegionCountries();
    }

    /**
     * get the data from db to create the report
     */
    @Override
    protected void execute() {
        loadABRDetails();
    }

    /**
     * create the excel work book with the data fetched in execute
     * parameter sheet has input params and details sheet has the actual report data
     */
    @Override
    protected void postExecute() {
        try {
            log.info(String.format("RequestId: %s - Auto BK Details Count - %s", this.getRequestId(), detailList.size()));
            byte[] reportData = excelWriter.write(Arrays.asList(getParameterSheet(), getDetailSheet()));
            log.info("---Creating report file---");
            ReportFile reportFile = ReportFile.builder()
                    .data(reportData)
                    .name(ABR_REPORT_FILE_NAME)
                    .fileExtension(EXT_XLSX)
                    .build();
            //to be saved to db
            log.info("---Saving report file---");
            this.getReportOutput().addReportFile(reportFile);
            log.info("---Exiting postExecute---");
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }

    }

    @Override
    public void close() throws Exception {
        this.locationCodes = null;
        this.detailList = null;
        if (this.getReportOutput() != null) {
            this.getReportOutput().close();
        }
    }

    private void loadRegionCountries() {
        locationCodes = new ArrayList<>();
        //input param - region
        String regionId = this.requestParameters.getString(Parameter.P_REGION);
        if (StringUtils.isNotBlank(regionId)) {
            //un loc codes belonging to the input region
            this.locationCodes = this.autoBookingReminderDao.getLocationCodesForRegion(regionId);
        }
    }


    private void loadABRDetails() {
        // load details from db
        this.detailList.addAll(autoBookingReminderDao.getAutoBookingReminderDetail(requestParameters, locationCodes, this.revisionBatchSize));
    }

    /**
     * build the detail sheet with the data fetched.
     * name is the sheet name
     * rows offset indicates where the values must start from after the header
     * results are the details from db
     * header class AutoBookingReminderDetail has the mapping between the
     * excel columns and column names.
     */
    private ResultSheet getDetailSheet() {
        log.info("---Entering getDetailSheet---");
        return ResultSheet.builder()
                .name(BK_DETAILS)
                .rowsOffSet(1)
                .results(Arrays.asList(detailList.toArray()))
                .headerClass(AutoBookingReminderDetail.class)
                .build();
    }

    /**
     * specifically overridden for auto bk reminder since the
     * param sheet also has an info part to it.
     *
     */
    @Override
    protected ResultSheet getParameterSheet() {

        log.info("---Entering getParameterSheet---");
        /**this is the latest time the booking data was
        aggregated into edw_booking_report table in redshift**/
        Instant start = Instant.now();
        String batchProcessedDate = autoBookingReminderDao.getBatchProcessedUptoDate();

        //info eg : AUTO BK REMINDER   Run Date: 07/27/2022 01:55:10    Reflects Processing up to: 07/27/2022 01:55:10
        String info = "AUTO BK REMINDER   Run Date: " +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern(REPORT_DATE_FORMAT)) +
                "    Reflects Processing up to: " +
                DateUtils.convertDateFormat("yyyy-MM-dd HH:mm:ss.SSS",REPORT_DATE_FORMAT,
                        batchProcessedDate)
                /*(DateUtils.convertDateFormat(REPORT_DATE_FORMAT,getEndDateTime()))*/;
        log.info("Info ::"+info + " diff "+ Duration.between(start,Instant.now()));
        //below params need not be displayed in the parameter sheet. hence removed.
        this.getDisplayParameterList()
                .removeIf(param ->
                        StringUtils.equalsAnyIgnoreCase(param.getName(), "ReportID", "Report Start time", "Report End time"
                        ));

        //build param sheet
        return ResultSheet.builder()
                .name(UI_PARAMETER_SHEET_NAME)
                .rowsOffSet(3)
                //build info
                .info(ReportInfo.builder().info(Arrays.asList(info)).createAtCellIndex(0).createAtRowIndex(0).build())
                .results(Arrays.asList(this.getDisplayParameterList().toArray()))
                .headerClass(DisplayParameter.class)
                .build();
    }
}
