package com.inttra.mercury.shipment.loader;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.shipment.loader.config.ShipmentLoaderConfig;
import com.inttra.mercury.shipment.loader.models.Booking;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaPairRDD;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.dynamodb.DynamoDBItemWritable;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import org.apache.hadoop.dynamodb.read.DynamoDBInputFormat;
import org.apache.hadoop.dynamodb.write.DynamoDBOutputFormat;
import org.apache.hadoop.mapred.JobConf;
import org.apache.hadoop.io.LongWritable;

import java.util.HashMap;
import java.util.Set;

import static org.apache.spark.sql.functions.col;

import org.apache.spark.api.java.function.Function;
import org.apache.spark.sql.*;
import scala.Tuple2;

import java.io.Serializable;
import java.util.*;

@Slf4j
public class ShipmentLoaderMain implements Serializable {
    public static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";
    private SparkConf sparkConf;
    private ShipmentLoaderConfig shipmentLoaderConfig;
    private final ObjectMapper mapper = new ObjectMapper();

    public ShipmentLoaderMain(ShipmentLoaderConfig shipmentLoaderConfig) {
        this.shipmentLoaderConfig = shipmentLoaderConfig;

        sparkConf = new SparkConf().setAppName("ShipmentLoader").setMaster("yarn");
        sparkConf.set("spark.executor.memory", "15g");
        sparkConf.set("spark.driver.memory", "15g");
    }

    public void loadShipmentData() {
        Booking booking = new Booking();

        String udlBooking = shipmentLoaderConfig.getS3BucketPath() + "/" + shipmentLoaderConfig.getUdlBookingFileName();
        String udlBookingTransportation = shipmentLoaderConfig.getS3BucketPath() + "/" + shipmentLoaderConfig.getUdlBookingTransportationFileName();
        String udlBookingReference = shipmentLoaderConfig.getS3BucketPath() + "/" + shipmentLoaderConfig.getUdlBookingReferenceFileName();
        String udlBookingContainerGroup = shipmentLoaderConfig.getS3BucketPath() + "/" + shipmentLoaderConfig.getUdlBookingContainerGroupFileName();
        String udlBookingLineItem = shipmentLoaderConfig.getS3BucketPath() + "/" + shipmentLoaderConfig.getUdlBookingLineItemFileName();
        String geography = shipmentLoaderConfig.getS3BucketPath() + "/" + shipmentLoaderConfig.getGeographyFileName();

        JavaSparkContext jsc = new JavaSparkContext(sparkConf);
        SparkSession spark = SparkSession.builder().sparkContext(jsc.sc()).getOrCreate();
        log.info("Process Started");


        JobConf jobConf = new JobConf(jsc.hadoopConfiguration());
        jobConf.set("dynamodb.servicename", "dynamodb");
        jobConf.set("dynamodb.input.tableName", "inttra_int_shipment_service_booking");
        jobConf.set("dynamodb.output.tableName", "inttra_int_shipment_service_booking");
        jobConf.set("dynamodb.endpoint", "dynamodb.us-east-1.amazonaws.com");
        jobConf.set("dynamodb.regionid", "us-east-1");
        jobConf.set("dynamodb.throughput.read", "5");
        jobConf.set("dynamodb.throughput.read.percent", "1");
        jobConf.set("dynamodb.throughput.write", "5");
        jobConf.set("dynamodb.throughput.write.percent", "1");

        jobConf.set("mapred.output.format.class", "org.apache.hadoop.dynamodb.write.DynamoDBOutputFormat");
        jobConf.set("mapred.input.format.class", "org.apache.hadoop.dynamodb.read.DynamoDBInputFormat");
        /*Spark Code*/
        Dataset<Row> udlBookingDataFrame = spark.read().option("header", true).option("delimiter", "|").csv(udlBooking);
        udlBookingDataFrame.persist();
        udlBookingDataFrame.createOrReplaceTempView("udl_booking");
        udlBookingDataFrame.show(1);

        Dataset<Row> udlBookingTransportationDataFrame = spark.read().option("header", true).option("delimiter", "|").csv(udlBookingTransportation);
        udlBookingTransportationDataFrame.persist();
        udlBookingTransportationDataFrame.createOrReplaceTempView("udl_booking_transportation");
        udlBookingTransportationDataFrame.show(1);

        Dataset<Row> udlBookingReferenceDataFrame = spark.read().option("header", true).option("delimiter", "|").csv(udlBookingReference);
        udlBookingReferenceDataFrame.persist();
        udlBookingReferenceDataFrame.createOrReplaceTempView("udl_booking_reference");
        udlBookingReferenceDataFrame.show(1);

        Dataset<Row> udlBookingContainerGroupDataFrame = spark.read().option("header", true).option("delimiter", "|").csv(udlBookingContainerGroup);
        udlBookingContainerGroupDataFrame.persist();
        udlBookingContainerGroupDataFrame.createOrReplaceTempView("udl_booking_container_group");
        udlBookingContainerGroupDataFrame.show(1);

        Dataset<Row> udlBookingLineItemDataFrame = spark.read().option("header", true).option("delimiter", "|").csv(udlBookingLineItem);
        udlBookingLineItemDataFrame.persist();
        udlBookingLineItemDataFrame.createOrReplaceTempView("udl_booking_line_item");
        udlBookingLineItemDataFrame.show(1);

        Dataset<Row> geographyDataFrame = spark.read().option("header", true).option("delimiter", "|").csv(geography);
        geographyDataFrame.persist();
        geographyDataFrame.createOrReplaceTempView("geography");
        geographyDataFrame.show(1);

        Dataset<Row> bookingTransportationDataFrame = spark.sql(ShipmentLoaderSqlStatements.JOIN_BOOKING_TRANSPORTATION.getSql());
        Dataset<Row> modifiedBookingTransportationDataFrame = bookingTransportationDataFrame.na().fill("null");
        modifiedBookingTransportationDataFrame.persist();
        modifiedBookingTransportationDataFrame.createOrReplaceTempView("booking_booking_transportation");
        modifiedBookingTransportationDataFrame.show();

        Dataset<Row> distinctBookingTransportationDataFrame = spark.sql(ShipmentLoaderSqlStatements.DISTINCT_BOOKING_TRANSPORTATION.getSql());
        distinctBookingTransportationDataFrame.persist();
        distinctBookingTransportationDataFrame.show(1);

        JavaRDD<Row> javaRDD = distinctBookingTransportationDataFrame.javaRDD();

        JavaPairRDD<Text, DynamoDBItemWritable> javaPairRDD = javaRDD.mapToPair(row -> {
            HashMap<String, AttributeValue> ddbMap = new HashMap<>();

            AttributeValue id = new AttributeValue();
            id.setS(row.get(0).toString());
            ddbMap.put("hashKey", id);

            AttributeValue date = new AttributeValue();
            date.setS(row.get(1).toString());
            ddbMap.put("Version Date", date);

            AttributeValue transportName = new AttributeValue();
            transportName.setS(row.get(2).toString());
            ddbMap.put("Transport Name", transportName);

            DynamoDBItemWritable item = new DynamoDBItemWritable();
            item.setItem(ddbMap);

            return new Tuple2<>(new Text(""), item);
        });

        javaPairRDD.saveAsHadoopDataset(jobConf);
    }
}
