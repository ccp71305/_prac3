package com.inttra.mercury.bl;

import com.inttra.mercury.InttraServer;
import com.inttra.mercury.bl.config.BillOfLadingConfig;
import com.inttra.mercury.bl.config.BillOfLadingInjector;
import com.inttra.mercury.bl.dynamodb.DynamoDBCommand;
import com.inttra.mercury.bl.resources.EblDocumentCommonResource;
import com.inttra.mercury.bl.resources.EblDocumentWaveblResource;
import com.inttra.mercury.cache.local.LocalCacheModule;
import com.inttra.mercury.dynamo.respository.module.DynamoDBModule;
import com.inttra.mercury.module.JestModule;

import java.util.ArrayList;
import java.util.List;

public class BillOfLadingApplication {

    public static void main(final String[] args) throws Exception {

        List<Class<?>> resourceList = new ArrayList<>();
        resourceList.add(EblDocumentWaveblResource.class);
        resourceList.add(EblDocumentCommonResource.class);

        InttraServer<BillOfLadingConfig> server = InttraServer.<BillOfLadingConfig>builder()
                .moduleGenerator(BillOfLadingInjector::generator)
                .moduleGenerator((c, e) -> new LocalCacheModule(e))
                .configurationClass(BillOfLadingConfig.class)
                .command(new DynamoDBCommand())
                .resources(resourceList)
                .moduleGenerator((c, e) -> new DynamoDBModule(c.getDynamoDbConfig(), e))
                .moduleGenerator((c, e) -> new JestModule(c.getElasticsearchConfig()))
                .build();

        server.run(args);
    }
}
