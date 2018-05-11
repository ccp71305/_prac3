package com.inttra.mercury.booking.util;

import com.amazonaws.services.ecs.AmazonECS;
import com.amazonaws.services.ecs.AmazonECSClientBuilder;
import com.amazonaws.services.ecs.model.ListServicesRequest;
import com.amazonaws.services.ecs.model.ListServicesResult;
import com.amazonaws.services.ecs.model.ListTasksRequest;
import com.amazonaws.services.ecs.model.ListTasksResult;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Singleton
public class TaskIdCheck {
    private UniqueIdDao uniqueIdDao;
    private String bookingClusterArn;
    private String bookingServiceName;
    private Long taskId;

    @Inject
    public TaskIdCheck(UniqueIdDao uniqueIdDao) {
        this.uniqueIdDao = uniqueIdDao;
    }

    public Long getTaskId() {
        AmazonECS client = AmazonECSClientBuilder.standard().build();

        List<String> clusterArns =
                client.listClusters()
                        .getClusterArns()
                        .stream()
                        .filter(arn -> arn.contains("WEBSVC"))
                        .collect(Collectors.toList());

        if (!clusterArns.isEmpty()) {
            bookingClusterArn = clusterArns.get(0);
        }

        ListServicesRequest listServicesRequest =
                new ListServicesRequest().withCluster(bookingClusterArn);

        ListServicesResult listServicesResult =
                client.listServices(listServicesRequest);

        List<String> serviceArns =
                listServicesResult.getServiceArns()
                        .stream()
                        .filter(arn -> arn.contains("Booking"))
                        .collect(Collectors.toList());

        if (!serviceArns.isEmpty()) {
            String[] desconstructArn = serviceArns.get(0).split("/");

            if (desconstructArn.length == 2) {
                bookingServiceName = desconstructArn[1];
            }
        }

        ListTasksRequest request =
                new ListTasksRequest()
                        .withCluster(bookingClusterArn)
                        .withServiceName(bookingServiceName);

        ListTasksResult bookingTaskArns = client.listTasks(request);

        for (String taskArn : bookingTaskArns.getTaskArns()) {
            DynamoHashKey<String> id = new UniqueId(taskArn);
            if (!uniqueIdDao.findOne(id).isPresent()) {
                Random random = new Random();
                taskId = random.nextInt(255) + 1L;
                uniqueIdDao.save(new UniqueId(taskArn, taskId));
            }
        }
        return taskId;
    }
}
