package com.inttra.mercury.oceanschedulesloader.utility;

import com.sun.javafx.collections.MappingChange;
import org.apache.http.Header;
import org.apache.http.HttpHost;
import org.apache.http.message.BasicHeader;
import org.apache.http.util.EntityUtils;
import org.elasticsearch.client.Response;
import org.elasticsearch.client.ResponseException;
import org.elasticsearch.client.RestClient;

import java.io.IOException;
import java.net.URISyntaxException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.*;

/**
 *
 */
public class TestAWSAuthHeader {
    public String getIndex() throws IOException {
        RestClient client = getElasticRestClient();
        String indexName = "/" + "oceanschedulesdata";

        ElasticSearchAuthorizationFilter elasticSearchAuthorizationFilter = new ElasticSearchAuthorizationFilter();
        try {
            Header[] signedHeaders = elasticSearchAuthorizationFilter.getHeaders("http://search-inttra-int-es-osng-hexrya7ovva6z5prjhy5e5cp6e.us-east-1.es.amazonaws.com/oceanschedulesdata", "GET", "".getBytes());
            Response response = client.performRequest("GET", indexName, signedHeaders);
            System.out.println(EntityUtils.toString(response.getEntity()));
        } catch (ResponseException re) {
            System.out.println(re.getMessage());
            System.exit(1);
        } catch (URISyntaxException e) {
            e.printStackTrace();
        } catch (InvalidKeyException e) {
            e.printStackTrace();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        } finally {
            client.close();
        }

        return indexName;
    }

    private RestClient getElasticRestClient() {
        return RestClient
              .builder(new HttpHost("search-inttra-int-es-osng-hexrya7ovva6z5prjhy5e5cp6e.us-east-1.es.amazonaws.com",
                    Integer.parseInt("80")))
              .build();
    }

    public static void main(String args[]) throws IOException {
        Properties props = System.getProperties();
        props.setProperty("aws.accessKeyId", "AKIAIAJKGWHZSRGFKZ7A");
        props.setProperty("aws.secretKey", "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");

        TestAWSAuthHeader testAWSAuthHeader = new TestAWSAuthHeader();
        testAWSAuthHeader.getIndex();
    }
}
