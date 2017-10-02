package com.inttra.mercury.oceanschedules;

import com.google.common.collect.Lists;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.database.MyBatisConfigModule;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.controller.RequestExceptionMapper;
import com.inttra.mercury.oceanschedules.controller.SecurityExceptionMapper;
import com.inttra.mercury.oceanschedules.controller.ServiceExceptionMapper;
import com.inttra.mercury.oceanschedules.controller.UnrecognizedPropertyExceptionMapper;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.ScheduleCutoffOffsetMapper;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.ScheduleVesselDetailsMapper;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.UserDataMapper;
import com.inttra.mercury.oceanschedules.resources.ProgressiveRenderTestResource;
import com.inttra.mercury.oceanschedules.resources.RecentSearchResource;
import com.inttra.mercury.oceanschedules.resources.ScheduleResource;
import com.inttra.mercury.oceanschedules.resources.SubscribedCarrierResource;
import com.inttra.mercury.oceanschedules.resources.TestCarrierResource;
import com.inttra.mercury.oceanschedules.resources.UserPreferenceResource;
import com.inttra.mercury.oceanschedules.resources.VesselDetailsResource;
import io.dropwizard.assets.AssetsBundle;
import io.dropwizard.setup.Environment;
import io.paradoxical.dropwizard.swagger.AppSwaggerConfiguration;
import io.paradoxical.dropwizard.swagger.bundles.SwaggerUIBundle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.ws.rs.ext.ExceptionMapper;

/**
 * Represents a DropWizard web service that operates on {@link OceanSchedulesApplication} resources.
 */
public class OceanSchedulesApplication {

    /**
     * Main entry point to the service application.
     *
     * @param args program argument, passed along as-is to the service.
     * @throws Exception if something goes wrong.
     */
    public static void main(final String[] args) throws Exception {

        List<Class<?>> resourceList = new ArrayList<>();
        resourceList.add(ScheduleResource.class);
        resourceList.add(RecentSearchResource.class);
        resourceList.add(VesselDetailsResource.class);
        resourceList.add(UserPreferenceResource.class);
        resourceList.add(TestCarrierResource.class);
        resourceList.add(SubscribedCarrierResource.class);
        resourceList.add(ProgressiveRenderTestResource.class);

        List<Class<?>> myBatisMapperClasses = new ArrayList<>(Arrays.asList(
                UserDataMapper.class,
                ScheduleVesselDetailsMapper.class,
                ScheduleCutoffOffsetMapper.class
        ));

        List<ExceptionMapper> exceptionMappers = Lists.newArrayList(new RequestExceptionMapper(),
                new ServiceExceptionMapper(),
                new SecurityExceptionMapper(),
                new UnrecognizedPropertyExceptionMapper());

        InttraServer<OceanSchedulesConfig> server = InttraServer.<OceanSchedulesConfig>builder()
                .configurationClass(OceanSchedulesConfig.class)
                .resources(resourceList)
                .moduleGenerator(
                        (c, e) -> (new MyBatisConfigModule<>(c, e,
                                myBatisMapperClasses))
                )
                .exceptionMappers(exceptionMappers)
                .bundle((AssetsBundle) buildSwagger2Bundle())
                .build();

        server.run(args);
    }

    private static SwaggerUIBundle buildSwagger2Bundle() {
        return new SwaggerUIBundle((Environment env) -> {
            return new AppSwaggerConfiguration(env) {
                {
                    setTitle("OceanSchedules API");
                    setDescription("OceanSchedules API");
                    setResourcePackage(
                            com.inttra.mercury.oceanschedules.resources.ScheduleResource.class.
                                    getPackage().getName());
                    setLicense("Apache 2.0");
                    setLicenseUrl("http://www.apache.org/licenses/LICENSE-2.0.html");
                    setContact("person@inttra.com");
                    setBasePath("/oceanschedules/apidocs");
                }
            };
        });
    }
}
