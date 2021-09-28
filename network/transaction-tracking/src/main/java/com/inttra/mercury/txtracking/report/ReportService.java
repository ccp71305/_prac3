package com.inttra.mercury.txtracking.report;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.util.IOUtils;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.inject.Inject;
import com.inttra.mercury.subscription.model.Action;
import com.inttra.mercury.subscription.model.ActionParameter;
import com.inttra.mercury.subscription.model.Subscription;
import com.inttra.mercury.txtracking.config.TxReportConfig;
import com.inttra.mercury.txtracking.service.S3SignatureService;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Search;
import io.searchbox.core.SearchScroll;
import io.searchbox.params.Parameters;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
public class ReportService {
    private final JestClient client;
    private final AmazonS3 s3Client;
    private final S3SignatureService s3SignatureService;
    private final SubscriptionService subscriptionService;
    private final ReportService reportService;
    private final List<Report> reports;
    private final EmailSender emailSender;
    private final TxReportConfig config;

    @Inject
    public ReportService(JestClient client, S3SignatureService s3SignatureService,
                         SubscriptionService subscriptionService, ReportService reportService,
                         List<Report> reports, EmailSender emailSender, TxReportConfig config) {
        this.client = client;
        this.s3Client = AmazonS3ClientBuilder.defaultClient();
        this.s3SignatureService = s3SignatureService;
        this.subscriptionService = subscriptionService;
        this.reportService =reportService;
        this.reports = reports;
        this.emailSender = emailSender;
        this.config = config;
    }

    public void executeReport() {
        List<Subscription> subscriptions = subscriptionService.getReports();

        for (Subscription subscription : subscriptions) {
            String report_name=getActionParamValue(subscription, "report_name");
            Report report = get(report_name);
            String index=getActionParamValue(subscription, "index");
            String type=getActionParamValue(subscription, "type");

            MultivaluedMap<String, String> params = getAllParams(subscription, report);

            String content = reportService.build(report_name, index, type, params, false);

            sendEmail(report_name, content, subscription, report);

        }
    }

    private void sendEmail(String reportName, String content, Subscription subscription, Report report ){
        String subject = report!= null && report.getSubject() != null ? report.getSubject(): reportName;
        emailSender.sendReport(config.getSender(),
                subscription.getActions().get(0).getRefId(),
                subject, content);
    }

    private Report get(String reportName){
        for(Report rh :reports){
            if(reportName.equalsIgnoreCase(rh.getName())){
                return rh;
            }
        }
        return null;
    }

    private String getActionParamValue(Subscription subscription, String name) {
        Action action = subscription.getActions().get(0);
        if (action != null) {
            List<ActionParameter> actionParameters = action.getActionParameters();
            for(ActionParameter actionParameter : actionParameters) {
                if(name.equals(actionParameter.getName())) {
                    return actionParameter.getValue();
                }
            }
        }
        return null;
    }

    private MultivaluedMap<String, String> getAllParams(Subscription subscription, Report report){
        MultivaluedMap<String, String>  map = getParams(subscription);
        if(report != null) {
            MultivaluedMap<String, String> map1 = report.getParams();
            if (map1 != null) {
                for (String theKey : map1.keySet()) {
                    map.put(theKey, Collections.singletonList(map1.getFirst(theKey)));
                }
            }
        }
        return map;
    }
    private MultivaluedMap<String, String> getParams(Subscription subscription) {
        MultivaluedMap<String, String> map = new MultivaluedHashMap<>();
        List<ActionParameter> actionParameters = subscription.getActions().get(0).getActionParameters();
        for(ActionParameter ap : actionParameters){
            map.put(ap.getName(), Collections.singletonList(ap.getValue()));
        }
        return map;
    }

    public String build(String reportName, String index, String type,
                        MultivaluedMap<String, String> params, boolean fileResponseType) {
        String query = buildQuery(reportName, params);

        List<String> templateList = params.get("template");
        boolean isTemplate = false;
        if (templateList != null && templateList.size() ==1) {
            isTemplate = "true".equalsIgnoreCase(templateList.get(0))?true:false;
        }
        Search search;
        if(isTemplate) {
            search = new Search.TemplateBuilder(query)
                    .addIndex(index)
                    .setParameter(Parameters.SIZE, 1)
                    .setParameter(Parameters.SCROLL, "1m")
                    .build();

        } else {
            search = new Search.Builder(query)
                    .addIndex(index) //"txtrack-agg-*"
                    .addType(type)  //"aggregate"
                    .setParameter(Parameters.SIZE, 1) // TODO
                    .setParameter(Parameters.SCROLL, "1m")
                    .build();
        }

        try {
            //build content
            JestResult result = client.execute(search);
            String scrollId = result.getJsonObject().get("_scroll_id").getAsString();
            JsonObject hits = result.getJsonObject().getAsJsonObject("hits");

            StringBuilder content = new StringBuilder();
            for (String s : list) {
                content.append(s).append(",");
            }
            content.append("\n");

            JsonElement hitsElement = hits.get("hits");
            JsonArray array = hitsElement.getAsJsonArray();
            buildLine(content, array, list);
            while (array != null && array.size() > 0) {
                SearchScroll scroll = new SearchScroll.Builder(scrollId, "1m").build();
                result = client.execute(scroll);
                hits = result.getJsonObject().getAsJsonObject("hits");
                if (hits != null) {
                    hitsElement = hits.get("hits");
                    array = hitsElement.getAsJsonArray();
                    if (array != null && array.size() > 0) {
                        scrollId = result.getJsonObject().get("_scroll_id").getAsString();
                        buildLine(content, array, list);
                    }
                }
            }
            System.out.println("*******************" + content + "************************");

           if(fileResponseType) {
               String file = UUID.randomUUID() + ".csv";
               s3Client.putObject("inttra-int-workspace", "reports/" + file, content.toString());
               return s3SignatureService.getPresignedUrl("inttra-int-workspace", "reports/" + file, file);
           } else {
               return content.toString();
           }

        } catch (IOException e) {
            throw new RuntimeException("Error while invoking Elastic Search", e);
        }
    }

    private String buildQuery(String reportName, MultivaluedMap<String, String> params) {
        //Get Query
        S3Object obj = s3Client.getObject("inttra-int-workspace", "reports/query/" + reportName + ".txt");
        String query = read(obj.getObjectContent(), Charset.defaultCharset());

        //Get Columns
        obj = s3Client.getObject("inttra-int-workspace", "reports/query/" + reportName  + "_columns.txt");
        String columnsStr = read(obj.getObjectContent(), Charset.defaultCharset());
        List<String> list = Arrays.asList(columnsStr.split(","));
        //JSONObject json = new JSONObject(columnsStr);
        // List<Object> list1 = ((JSONArray)((JSONObject)json.get("_source")).get("includes")).toList();
        //List<String> list = list1.stream() .map(x -> x.toString())
        ///  .collect(Collectors.toList());

        //substitute the values
        Set<String> keys = params.keySet();
        for (String str : keys) {
            List<String> values = params.get(str);
            if(values != null && values.size() > 0){
                query = query.replace("{" + str + "}", values.get(0));
            }
        }
        return query;
    }

    private void buildLine(StringBuilder content, JsonArray lines, List<String> columnHeadings){
        for(int i=0; i < lines.size() ; i++){
            JsonObject object = ((JsonObject)lines.get(i)).get("_source").getAsJsonObject();
            for (String columnHeading : columnHeadings) {
                System.out.println(object.get(columnHeading));
                JsonElement value = object.get(columnHeading);
                if (value != null)
                    content.append(value.toString().replaceAll(",", "|")).append(",");
                else
                    content.append("-,");
            }
            content.append("\n");
        }
    }

    private String read(InputStream input, Charset charset) {
        try {
            byte[] byteArray = IOUtils.toByteArray(input);
            return new String(byteArray, charset);
        } catch (IOException e) {
            throw new RuntimeException("Unable to read S3 object due to unexpected I/O error", e);
        }
    }
}
