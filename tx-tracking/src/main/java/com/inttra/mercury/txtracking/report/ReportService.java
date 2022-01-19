package com.inttra.mercury.txtracking.report;

import com.google.inject.Inject;
import com.inttra.mercury.subscription.model.Action;
import com.inttra.mercury.subscription.model.ActionParameter;
import com.inttra.mercury.subscription.model.Subscription;
import com.inttra.mercury.txtracking.config.TxReportConfig;
import com.inttra.mercury.txtracking.service.S3SignatureService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
public class ReportService {
    private final S3QueryService s3QueryService;
    private final S3SignatureService s3SignatureService;
    private final SubscriptionService subscriptionService;
    private final EmailSender emailSender;
    private final TxReportConfig config;
    private final static String REPORTS_DATA_FOLDER = "reports/data/";
    private final static String REPORTS_QUERY_FOLDER = "reports/query/";
    private final static String REPORTS_FILE_COLUMNS_SUFFIX = "_columns.txt";
    private final TokensProcessor tokenProcessor;
    private final TxElasticSearchService txElasticSearchService;

    @Inject
    public ReportService(S3SignatureService s3SignatureService,
                         SubscriptionService subscriptionService,
                         EmailSender emailSender, TxReportConfig config,
                         TokensProcessor tokenProcessor,
                         S3QueryService s3QueryService,
                         TxElasticSearchService txElasticSearchService) {
        this.s3SignatureService = s3SignatureService;
        this.subscriptionService = subscriptionService;
        this.emailSender = emailSender;
        this.config = config;
        this.tokenProcessor = tokenProcessor;
        this.s3QueryService = s3QueryService;
        this.txElasticSearchService = txElasticSearchService;
    }

    public void executeSubscriptionReports() {
        List<Subscription> subscriptions = subscriptionService.getReports();
        for (Subscription subscription : subscriptions) {
            try {
                String report_name = getActionParamValue(subscription, SubscriptionService.REPORT_NAME_ACTION_PARAM);
                String index = getActionParamValue(subscription, SubscriptionService.INDEX_ACTION_PARAM);
                String type = getActionParamValue(subscription, SubscriptionService.TYPE_PARAM);

                MultivaluedMap<String, String> params = getParams(subscription);
                resolveParams(params);

                String content = executeReport(report_name, index, type, params, false);

                sendEmail(report_name, content, subscription, params);
                log.info("done sending mail");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    public String executeReport(String reportName, String index, String type,
                                MultivaluedMap<String, String> params, boolean fileResponseType) {
        String query = buildQuery(reportName, params);
        List<String> headings = getHeadings(reportName);

        try {
            String content = txElasticSearchService.execute(index, type, query, headings);
            if (fileResponseType) {
                String file = UUID.randomUUID() + ".csv";
                s3QueryService.writeReport(config.getReportBucket(), REPORTS_DATA_FOLDER + file, content);
                return s3SignatureService.getPresignedUrl(config.getReportBucket(), REPORTS_DATA_FOLDER + file, file);
            } else {
                return content;
            }
        } catch (Exception e) {
            throw new RuntimeException("Error while executing report", e);
        }
    }

    private void resolveParams(MultivaluedMap<String, String> params) {
        tokenProcessor.apply(params);
    }

    private void sendEmail(String reportName, String content, Subscription subscription,
                           MultivaluedMap<String, String> queryParams) {
        String fromDate = getParamValue(queryParams, "from_date");
        String toDate = getParamValue(queryParams, "to_date");
        String subject = reportName;
        if (fromDate != null && toDate != null) {
            subject = subject + " (" + fromDate + " to " + toDate + ")";
        }
        emailSender.sendReport(config.getSender(),
                subscription.getActions().get(0).getRefId(),
                subject, content);
    }

    private String getParamValue(MultivaluedMap<String, String> queryParams, String paramName) {
        List<String> list = queryParams.get(paramName);
        if (list != null && list.size() > 0) {
            return list.get(0);
        }
        return null;
    }

    private String getActionParamValue(Subscription subscription, String name) {
        Action action = subscription.getActions().get(0);
        if (action != null) {
            List<ActionParameter> actionParameters = action.getActionParameters();
            for (ActionParameter actionParameter : actionParameters) {
                if (name.equals(actionParameter.getName())) {
                    return actionParameter.getValue();
                }
            }
        }
        return null;
    }

    private MultivaluedMap<String, String> getParams(Subscription subscription) {
        MultivaluedMap<String, String> map = new MultivaluedHashMap<>();
        List<ActionParameter> actionParameters = subscription.getActions().get(0).getActionParameters();
        for (ActionParameter ap : actionParameters) {
            map.put(ap.getName(), Collections.singletonList(ap.getValue()));
        }
        return map;
    }

    private List<String> getHeadings(String reportName) {
        String columnsStr = s3QueryService.getHeadings(config.getReportBucket(), REPORTS_QUERY_FOLDER + reportName + "_columns.txt");
        return Arrays.asList(columnsStr.split(","));
    }

    private String buildQuery(String reportName, MultivaluedMap<String, String> params) {
        String query = s3QueryService.getQuery(config.getReportBucket(), REPORTS_QUERY_FOLDER + reportName + ".txt");

        //substitute the values
        Set<String> keys = params.keySet();
        for (String str : keys) {
            List<String> values = params.get(str);
            if (values != null && values.size() > 0) {
                query = query.replace("{" + str + "}", values.get(0));
            }
        }
        return query;
    }

    public void createOrUpdateQuery(String reportName, InputStream queryInputStream, InputStream columnsInputStream) throws IOException {
        try {
            if (queryInputStream != null) {
                String query = new String(queryInputStream.readAllBytes(), StandardCharsets.UTF_8);
                s3QueryService.writeReport(config.getReportBucket(), REPORTS_QUERY_FOLDER + reportName + ".txt", query);
            }
            if (columnsInputStream != null) {
                String columns = new String(columnsInputStream.readAllBytes(), StandardCharsets.UTF_8);
                s3QueryService.writeReport(config.getReportBucket(), REPORTS_QUERY_FOLDER + reportName +
                        REPORTS_FILE_COLUMNS_SUFFIX, columns);
            }
        } finally {
            if (queryInputStream != null)
                queryInputStream.close();
            if (columnsInputStream != null)
                columnsInputStream.close();
        }
    }
}
