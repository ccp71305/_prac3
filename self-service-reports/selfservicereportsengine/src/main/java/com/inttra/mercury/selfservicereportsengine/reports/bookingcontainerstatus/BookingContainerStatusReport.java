package com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.AdditionalParameters;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportFile;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ExcelWriter;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ResultSheet;
import com.inttra.mercury.selfservicereportsengine.engine.services.Report;
import com.inttra.mercury.selfservicereportsengine.engine.services.ReportRequestService;
import com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus.model.BookingContainerStatusDetail;
import com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus.model.BookingContainerStatusSummary;
import com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus.persistance.BookingContainerStatusDao;
import com.inttra.mercury.util.ResourceHelper;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REVISION_BATCH_SIZE;

@Slf4j
public class BookingContainerStatusReport extends Report {

    AdditionalParameters additionalParameters;
    List<BookingContainerStatusSummary> summaryList = new ArrayList<>();
    List<BookingContainerStatusDetail> detailList = new ArrayList<>();
    BookingContainerStatusDao bookingContainerStatusDao;
    final String TEMPLATE_PATH = "templates/excel/bk_container_status/bookingcontainerstatusreport.xlsx";

    @Inject
    public BookingContainerStatusReport(ReportRequestService reportRequestService,
                                        BookingContainerStatusDao bookingContainerStatusDao,
                                        @Named(REVISION_BATCH_SIZE) Integer revisionBatchSize) {
        super(reportRequestService, revisionBatchSize);
        this.bookingContainerStatusDao = bookingContainerStatusDao;
    }

    @Override
    protected Report getNewInstance() {
        return new BookingContainerStatusReport(this.reportRequestService, this.bookingContainerStatusDao, this.revisionBatchSize);
    }

    @Override
    protected void preExecute() {
        additionalParameters = AdditionalParameters.builder().locationCodeList(getLocationCodes()).build();
    }

    @Override
    protected void execute() {
        List<String> filteredIdList = bookingContainerStatusDao.getFilteredIdList(requestParameters, additionalParameters, getRequestId());
        log.info(String.format("RequestId: %s - FilteredId count", this.getRequestId(), filteredIdList.size()));
        summaryList = bookingContainerStatusDao.getBookingContainerStatusSummaries(filteredIdList, this.revisionBatchSize, getRequestId());
        detailList = bookingContainerStatusDao.getBookingContainerStatusDetails(filteredIdList, this.revisionBatchSize, getRequestId());
    }

    @Override
    protected void postExecute() {
        try {
            InputStream outputTemplate = ResourceHelper.getResource(TEMPLATE_PATH);
            log.info(String.format("RequestId: %s - Booking Container Summary count - %s; Booking Container Details count - %s", this.getRequestId(), summaryList.size(), detailList.size()));
            ByteArrayInputStream inputStream = ExcelWriter.write(Arrays.asList(getParameterSheet(), getSummarySheet(), getDetailSheet()), outputTemplate);
            ReportFile reportFile = ReportFile.builder()
                    .dataStream(inputStream)
                    .name("BookingContainerStatusReport")
                    .fileExtension("xlsx")
                    .build();
            this.getReportOutput().addReportFile(reportFile);
        }
        catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override
    public void close() throws Exception {
        log.debug("Invoking close to release all the used resources");
        this.additionalParameters = null;
        this.detailList = null;
        this.summaryList = null;
        if(this.getReportOutput() != null) {
            this.getReportOutput().close();
        }
    }

    private List<LocationCode> getLocationCodes() {
        List<String> geographyIdList = new ArrayList<>();
        geographyIdList.addAll(this.requestParameters.getStringCollection(Parameter.PORT_OF_LOAD_ID));
        geographyIdList.addAll(this.requestParameters.getStringCollection(Parameter.PLACE_OF_RECEIPT_ID));
        geographyIdList = geographyIdList.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if(!geographyIdList.isEmpty()) {
            return this.reportRequestService.getLocationCodes(geographyIdList);
        }
        return Collections.emptyList();
    }

    private ResultSheet getSummarySheet() {
        return ResultSheet.builder()
                .name("Container Events - Summary")
                .rowsOffSet(1)
                .results(Arrays.asList(summaryList.toArray()))
                .build();
    }

    private ResultSheet getDetailSheet() {
        return ResultSheet.builder()
                .name("Container Events - Detail")
                .rowsOffSet(1)
                .results(Arrays.asList(detailList.toArray()))
                .build();
    }

}
