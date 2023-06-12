package com.inttra.mercury.watermill.bookingaperak.config;

import com.e2open.watermill.proto.api.PublisherGrpc;
import io.grpc.ManagedChannel;
import io.grpc.netty.shaded.io.grpc.netty.NettyChannelBuilder;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.TimeUnit;


@Slf4j
public class PublisherInitializer {

    private static  ManagedChannel channel =null;
    private static  PublisherGrpc.PublisherStub asyncStub=null;
    private static  PublisherGrpc.PublisherBlockingStub blockingStub=null;
    private static PublisherInitializer publisherInit;


    private PublisherInitializer(){}





    public static PublisherInitializer getPublisherInitSingleton(){

        if(publisherInit==null){
            publisherInit=new PublisherInitializer();
        }
        return publisherInit;

    }
     public ManagedChannel initializeChannel(final WatermillBookingAperakConfig configuration) {

        if (channel != null) {
            try {
                log.info("Shutting down open channel");
                channel.shutdown();
                channel.awaitTermination(5, TimeUnit.SECONDS);
            } catch (Exception e) {
                log.error("Exception in getChannel", e);
            }
            log.info("Reopening Channel");
        }
        log.info("Opening a new managed channel");
         channel=  NettyChannelBuilder.forAddress(configuration.getWatermillServiceConfig().getHost(),
                         configuration.getWatermillServiceConfig().getPort()).build();
         return channel;
    }

    public ManagedChannel getChannel(){
        return channel;
    }

    public PublisherGrpc.PublisherStub initAsyncStub(ManagedChannel channel) {
        log.info("Creating new AsyncStub");
        asyncStub= PublisherGrpc.newStub(channel);
        return asyncStub;
    }


    public PublisherGrpc.PublisherBlockingStub initBlockingStub( ManagedChannel channel) {
        log.info("Creating new BlockingStub");
        blockingStub= PublisherGrpc.newBlockingStub(channel);
        return blockingStub;
    }

    public PublisherGrpc.PublisherStub getAsyncStub() {
        return asyncStub;
    }


    public PublisherGrpc.PublisherBlockingStub getBlockingStub() {
        return blockingStub;
    }
}
