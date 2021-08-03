package com.inttra.mercury.shippinginstruction;

import com.inttra.mercury.InttraServer;
import com.inttra.mercury.database.MyCustomBatisModule;
import com.inttra.mercury.shippinginstruction.config.CloudFormationCommand;
import com.inttra.mercury.shippinginstruction.config.DynamoSIDraftTableCommand;
import com.inttra.mercury.shippinginstruction.config.SIApplicationConfig;
import com.inttra.mercury.shippinginstruction.config.SIApplicationInjector;
import com.inttra.mercury.shippinginstruction.elasticsearch.CreateIndex;
import com.inttra.mercury.shippinginstruction.elasticsearch.ReIndexSI;
import com.inttra.mercury.shippinginstruction.persistence.InttraSIMapper;
import com.inttra.mercury.shippinginstruction.resources.SIAcknowledgementResource;
import com.inttra.mercury.shippinginstruction.resources.SIResource;
import com.inttra.mercury.shippinginstruction.service.SIService;
import com.inttra.mercury.util.CollectionSupport;
import org.mybatis.guice.datasource.helper.JdbcHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.List;

public class SIApplication {

    private static final Logger logger = LoggerFactory.getLogger(SIApplication.class);

    public static InttraServer<SIApplicationConfig> newServer() {

        // Add mapper classes to inttraDB
        List<Class<?>> inttraDBMapperClasses = Arrays.asList(
                InttraSIMapper.class);

        List<Class<?>> transactionalServiceForInttraDB = Arrays.asList(
                SIService.class);

        return InttraServer.<SIApplicationConfig>builder()
                .configurationClass(SIApplicationConfig.class)
                .command(new CreateIndex())
                .command(new ReIndexSI())
                .command(new CloudFormationCommand())
                .command(new DynamoSIDraftTableCommand())
                .moduleGenerator(SIApplicationInjector::generator)
                .moduleGenerator((c, e) -> MyCustomBatisModule.builder()
                        .name("oracle-inttradb")
                        .jdbcHelper(JdbcHelper.Oracle_Service)
                        .dataSourceFactory(c.getInttraDatabase())
                        .environment(e)
                        .mybatisMapperClasses(inttraDBMapperClasses)
                        .transactionalServiceClasses(transactionalServiceForInttraDB)
                        .build())
                .resources(CollectionSupport.list(
                        SIResource.class, SIAcknowledgementResource.class))
                .build();
    }

    public static void main(final String[] args) throws Exception {
        logger.info("starting shipping-instruction application...");
        InttraServer<SIApplicationConfig> server = newServer();
        server.run(args);
    }
}
