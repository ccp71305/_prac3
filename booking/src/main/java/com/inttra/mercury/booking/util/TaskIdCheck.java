package com.inttra.mercury.booking.util;


import com.amazonaws.services.ecs.AmazonECS;
import com.amazonaws.services.ecs.AmazonECSClientBuilder;
import com.amazonaws.services.ecs.model.Cluster;
import com.amazonaws.services.ecs.model.DescribeServicesRequest;
import com.amazonaws.services.ecs.model.DescribeServicesResult;
import com.amazonaws.services.ecs.model.ListClustersRequest;
import com.amazonaws.services.ecs.model.ListClustersResult;
import com.amazonaws.services.ecs.model.ListServicesRequest;
import com.amazonaws.services.ecs.model.ListServicesResult;
import com.amazonaws.services.ecs.model.ListTaskDefinitionsResult;
import com.amazonaws.services.ecs.model.ListTasksRequest;
import com.amazonaws.services.ecs.model.ListTasksResult;
import com.amazonaws.services.ecs.model.Service;
import com.amazonaws.services.ecs.model.Task;
import com.amazonaws.services.ecs.model.TaskDefinition;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class TaskIdCheck {
    //private HashSet<String, String>
    private UniqueIdDao uniqueIdDao;
    private String bookingClusterArn;
    private String bookingServiceName;

    public void getTaskId() {
        AmazonECS client = AmazonECSClientBuilder.standard().build();
        List<String> clusterArns = client.listClusters()
                .getClusterArns()
                .stream()
                .filter(arn -> arn.contains("WEBSVC"))
                .collect(Collectors.toList());
        if (!clusterArns.isEmpty()) {
            bookingClusterArn = clusterArns.get(0);
        }
        ListServicesRequest listServicesRequest = new ListServicesRequest().withCluster(bookingClusterArn);
        ListServicesResult listServicesResult = client.listServices(listServicesRequest);
        List<String>  serviceArns =
                listServicesResult.getServiceArns().stream()
                        .filter(arn -> arn.contains("Booking"))
                        .collect(Collectors.toList());
        if (!serviceArns.isEmpty()) {
                String[] desconstructArn = serviceArns.get(0).split("/");
                if (desconstructArn.length == 2) {
                    bookingServiceName = desconstructArn[1];
                }
        }
        ListTasksRequest request = new ListTasksRequest().withServiceName(bookingServiceName);
        ListTasksResult bookingTaskArns = client.listTasks(request);
        for(String task : bookingTaskArns.getTaskArns()){

        }
    }
}
