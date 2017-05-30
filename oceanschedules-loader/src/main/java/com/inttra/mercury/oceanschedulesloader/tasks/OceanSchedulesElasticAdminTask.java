package com.inttra.mercury.oceanschedulesloader.tasks;


import org.elasticsearch.client.Client;
import org.elasticsearch.client.transport.TransportClient;
import org.elasticsearch.cluster.ClusterName;
import org.elasticsearch.common.settings.Settings;
import org.elasticsearch.common.transport.InetSocketTransportAddress;
import org.elasticsearch.transport.client.PreBuiltTransportClient;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 *
 */
public class OceanSchedulesElasticAdminTask {

    public static void main(String[] args) throws UnknownHostException {
        Client client = transportClient();
    }

    private static TransportClient transportClient() throws UnknownHostException {
        Settings settings = Settings.builder()
              .put(ClusterName.CLUSTER_NAME_SETTING.getKey(), "oceanschedulessparkload")
              .put("client.transport.nodes_sampler_interval", "15s")
              .put("client.transport.ping_timeout", "15s")
              .put("client.transport.sniff", true)
              .put("client.transport.ignore_cluster_name", false)
              .build();


        InetSocketTransportAddress inetSocketTransportAddress = new InetSocketTransportAddress(
              InetAddress.getByName("search-elasticspike-wk5vxztfobd5pn73wgeku6ptom.us-east-1.es.amazonaws.com"), 80);

        return new PreBuiltTransportClient(settings).addTransportAddress(inetSocketTransportAddress);
    }

}
