package com.inttra.mercury.shipment.loader;

import com.google.common.collect.Lists;
import com.inttra.mercury.shipment.loader.config.ShipmentLoaderConfig;
import com.inttra.mercury.shipment.loader.models.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaPairRDD;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.dynamodb.DynamoDBItemWritable;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import org.apache.hadoop.mapred.JobConf;

import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;

import org.apache.spark.sql.*;
import scala.Tuple2;

import java.io.Serializable;

import static org.apache.spark.sql.functions.col;

@Slf4j
public class ShipmentLoaderMain implements Serializable {

    private SparkConf sparkConf;
    private ShipmentLoaderConfig shipmentLoaderConfig;

    public ShipmentLoaderMain(ShipmentLoaderConfig shipmentLoaderConfig) {
        this.shipmentLoaderConfig = shipmentLoaderConfig;

        sparkConf = new SparkConf().setAppName("ShipmentLoader").setMaster("yarn");
        sparkConf.set("spark.executor.instances", "15");
        sparkConf.set("spark.executor.cores", "5");
        sparkConf.set("spark.executor.memory", "38g");
        sparkConf.set("spark.driver.memory", "50g");
        sparkConf.set("spark.driver.maxResultSize", "10g");
        sparkConf.set("spark.sql.autoBroadcastJoinThreshold", "-1");
    }

    public void loadShipmentData() {

        String udlBooking = shipmentLoaderConfig.getS3BucketPath() + "/" + shipmentLoaderConfig.getUdlBookingFileName();
        String udlBookingTransportation = shipmentLoaderConfig.getS3BucketPath() + "/" + shipmentLoaderConfig.getUdlBookingTransportationFileName();
        String udlBookingReference = shipmentLoaderConfig.getS3BucketPath() + "/" + shipmentLoaderConfig.getUdlBookingReferenceFileName();
        String udlBookingContainerGroup = shipmentLoaderConfig.getS3BucketPath() + "/" + shipmentLoaderConfig.getUdlBookingContainerGroupFileName();
        String udlBookingLineItem = shipmentLoaderConfig.getS3BucketPath() + "/" + shipmentLoaderConfig.getUdlBookingLineItemFileName();
        String geography = shipmentLoaderConfig.getS3BucketPath() + "/" + shipmentLoaderConfig.getGeographyFileName();
        String udlCompanyLocation = shipmentLoaderConfig.getS3BucketPath() + "/" + shipmentLoaderConfig.getUdlCompanyLocationFileName();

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
        Dataset<Row> udlBookingDataFrame1 = spark.read().option("delimiter", "|").csv("s3://inttra-int-api/dev/booking/udl_booking_20170327_20180326_lastrev000");
        Dataset<Row> truncatedUdlBookingDataFrame1 = udlBookingDataFrame1.select(col("_c0"), col("_c1"), col("_c11"),
                                                                               col("_c13"), col("_c18"), col("_c27"),
                                                                               col("_c33"), col("_c41"), col("_c131"));
        Dataset<Row> finalUdlBookingDataFrame1 = truncatedUdlBookingDataFrame1.toDF("udl_booking_id", "original_booking_id", "version_date",
                                                                                  "source_created_date", "status_desc", "booking_type",
                                                                                  "carrier_reference", "move_type_desc", "carrier_company_id");

        Dataset<Row> udlBookingDataFrame2 = spark.read().option("delimiter", "|").csv("s3://inttra-int-api/dev/booking/udl_booking_20170327_20180326_lastrev001");
        Dataset<Row> truncatedUdlBookingDataFrame2 = udlBookingDataFrame2.select(col("_c0"), col("_c1"), col("_c11"),
                col("_c13"), col("_c18"), col("_c27"),
                col("_c33"), col("_c41"), col("_c131"));
        Dataset<Row> finalUdlBookingDataFrame2 = truncatedUdlBookingDataFrame2.toDF("udl_booking_id", "original_booking_id", "version_date",
                "source_created_date", "status_desc", "booking_type",
                "carrier_reference", "move_type_desc", "carrier_company_id");

        Dataset<Row> udlBookingDataFrame3 = spark.read().option("delimiter", "|").csv("s3://inttra-int-api/dev/booking/udl_booking_20170327_20180326_lastrev002");
        Dataset<Row> truncatedUdlBookingDataFrame3 = udlBookingDataFrame3.select(col("_c0"), col("_c1"), col("_c11"),
                col("_c13"), col("_c18"), col("_c27"),
                col("_c33"), col("_c41"), col("_c131"));
        Dataset<Row> finalUdlBookingDataFrame3 = truncatedUdlBookingDataFrame3.toDF("udl_booking_id", "original_booking_id", "version_date",
                "source_created_date", "status_desc", "booking_type",
                "carrier_reference", "move_type_desc", "carrier_company_id");

        Dataset<Row> udlBookingDataFrame4 = spark.read().option("delimiter", "|").csv("s3://inttra-int-api/dev/booking/udl_booking_20170327_20180326_lastrev003");
        Dataset<Row> truncatedUdlBookingDataFrame4 = udlBookingDataFrame4.select(col("_c0"), col("_c1"), col("_c11"),
                col("_c13"), col("_c18"), col("_c27"),
                col("_c33"), col("_c41"), col("_c131"));
        Dataset<Row> finalUdlBookingDataFrame4 = truncatedUdlBookingDataFrame4.toDF("udl_booking_id", "original_booking_id", "version_date",
                "source_created_date", "status_desc", "booking_type",
                "carrier_reference", "move_type_desc", "carrier_company_id");

        Dataset<Row> udlBookingDataFrame5 = spark.read().option("delimiter", "|").csv("s3://inttra-int-api/dev/booking/udl_booking_20170327_20180326_lastrev004");
        Dataset<Row> truncatedUdlBookingDataFrame5 = udlBookingDataFrame5.select(col("_c0"), col("_c1"), col("_c11"),
                col("_c13"), col("_c18"), col("_c27"),
                col("_c33"), col("_c41"), col("_c131"));
        Dataset<Row> finalUdlBookingDataFrame5 = truncatedUdlBookingDataFrame5.toDF("udl_booking_id", "original_booking_id", "version_date",
                "source_created_date", "status_desc", "booking_type",
                "carrier_reference", "move_type_desc", "carrier_company_id");

        Dataset<Row> finalUdlBookingDataFrame = finalUdlBookingDataFrame1.union(finalUdlBookingDataFrame2).union(finalUdlBookingDataFrame3).union(finalUdlBookingDataFrame4).union(finalUdlBookingDataFrame5);

        finalUdlBookingDataFrame.persist();
        finalUdlBookingDataFrame.createOrReplaceTempView("udl_booking");
        finalUdlBookingDataFrame.show(1);

        Dataset<Row> udlBookingTransportationDataFrame1 = spark.read().option("delimiter", "|").csv("s3://inttra-int-api/dev/booking/udl_booking_transportation_20170327_20180326_lastrev000");
        Dataset<Row> truncatedUdlBookingTransportationDataFrame1 = udlBookingTransportationDataFrame1.select(col("_c1"), col("_c4"), col("_c10"),
                                                                                                           col("_c12"), col("_c14"), col("_c15"),
                                                                                                           col("_c19"), col("_c22"), col("_c24"),
                                                                                                           col("_c26"), col("_c33"), col("_c35"));
        Dataset<Row> finalUdlBookingTransportationDataFrame1 = truncatedUdlBookingTransportationDataFrame1.toDF("udl_booking_id", "stage_sequence", "transport_stage_type_desc",
                                                                                                              "transport_mode_desc", "transport_means_description", "conveyance_number",
                                                                                                              "transport_identifier", "transport_name", "start_geography_id",
                                                                                                              "start_etd_date", "end_geography_id", "end_eta_date");

        Dataset<Row> udlBookingTransportationDataFrame2 = spark.read().option("delimiter", "|").csv("s3://inttra-int-api/dev/booking/udl_booking_transportation_20170327_20180326_lastrev001");
        Dataset<Row> truncatedUdlBookingTransportationDataFrame2 = udlBookingTransportationDataFrame2.select(col("_c1"), col("_c4"), col("_c10"),
                col("_c12"), col("_c14"), col("_c15"),
                col("_c19"), col("_c22"), col("_c24"),
                col("_c26"), col("_c33"), col("_c35"));
        Dataset<Row> finalUdlBookingTransportationDataFrame2 = truncatedUdlBookingTransportationDataFrame2.toDF("udl_booking_id", "stage_sequence", "transport_stage_type_desc",
                "transport_mode_desc", "transport_means_description", "conveyance_number",
                "transport_identifier", "transport_name", "start_geography_id",
                "start_etd_date", "end_geography_id", "end_eta_date");

        Dataset<Row> finalUdlBookingTransportationDataFrame = finalUdlBookingTransportationDataFrame1.union(finalUdlBookingTransportationDataFrame2);

        finalUdlBookingTransportationDataFrame.persist();
        finalUdlBookingTransportationDataFrame.createOrReplaceTempView("udl_booking_transportation");
        finalUdlBookingTransportationDataFrame.show(1);

        Dataset<Row> udlBookingReferenceDataFrame1 = spark.read().option("delimiter", "|").csv("s3://inttra-int-api/dev/booking/udl_booking_reference_20170327_20180326_lastrev000");
        Dataset<Row> truncatedUdlBookingReferenceDataFrame1 = udlBookingReferenceDataFrame1.select(col("_c1"), col("_c6"), col("_c7"));
        Dataset<Row> finalUdlBookingReferenceDataFrame1 = truncatedUdlBookingReferenceDataFrame1.toDF("udl_booking_id", "reference_type_desc", "reference_number");

        Dataset<Row> udlBookingReferenceDataFrame2 = spark.read().option("delimiter", "|").csv("s3://inttra-int-api/dev/booking/udl_booking_reference_20170327_20180326_lastrev001");
        Dataset<Row> truncatedUdlBookingReferenceDataFrame2 = udlBookingReferenceDataFrame2.select(col("_c1"), col("_c6"), col("_c7"));
        Dataset<Row> finalUdlBookingReferenceDataFrame2 = truncatedUdlBookingReferenceDataFrame2.toDF("udl_booking_id", "reference_type_desc", "reference_number");

        Dataset<Row> udlBookingReferenceDataFrame3 = spark.read().option("delimiter", "|").csv("s3://inttra-int-api/dev/booking/udl_booking_reference_20170327_20180326_lastrev002");
        Dataset<Row> truncatedUdlBookingReferenceDataFrame3 = udlBookingReferenceDataFrame3.select(col("_c1"), col("_c6"), col("_c7"));
        Dataset<Row> finalUdlBookingReferenceDataFrame3 = truncatedUdlBookingReferenceDataFrame3.toDF("udl_booking_id", "reference_type_desc", "reference_number");

        Dataset<Row> finalUdlBookingReferenceDataFrame = finalUdlBookingReferenceDataFrame1.union(finalUdlBookingReferenceDataFrame2).union(finalUdlBookingReferenceDataFrame3);

        finalUdlBookingReferenceDataFrame.persist();
        finalUdlBookingReferenceDataFrame.createOrReplaceTempView("udl_booking_reference");
        finalUdlBookingReferenceDataFrame.show(1);

        Dataset<Row> udlBookingContainerGroupDataFrame1 = spark.read().option("delimiter", "|").csv("s3://inttra-int-api/dev/booking/udl_booking_container_group_20170327_20180326_lastrev000");
        Dataset<Row> truncatedUdlBookingContainerGroupDataFrame1 = udlBookingContainerGroupDataFrame1.select(col("_c1"), col("_c12"), col("_c81"));
        Dataset<Row> finalUdlBookingContainerGroupDataFrame1 = truncatedUdlBookingContainerGroupDataFrame1.toDF("udl_booking_id", "container_number", "container_profile_code");

        Dataset<Row> udlBookingContainerGroupDataFrame2 = spark.read().option("delimiter", "|").csv("s3://inttra-int-api/dev/booking/udl_booking_container_group_20170327_20180326_lastrev001");
        Dataset<Row> truncatedUdlBookingContainerGroupDataFrame2 = udlBookingContainerGroupDataFrame2.select(col("_c1"), col("_c12"), col("_c81"));
        Dataset<Row> finalUdlBookingContainerGroupDataFrame2 = truncatedUdlBookingContainerGroupDataFrame2.toDF("udl_booking_id", "container_number", "container_profile_code");

        Dataset<Row> udlBookingContainerGroupDataFrame3 = spark.read().option("delimiter", "|").csv("s3://inttra-int-api/dev/booking/udl_booking_container_group_20170327_20180326_lastrev002");
        Dataset<Row> truncatedUdlBookingContainerGroupDataFrame3 = udlBookingContainerGroupDataFrame3.select(col("_c1"), col("_c12"), col("_c81"));
        Dataset<Row> finalUdlBookingContainerGroupDataFrame3 = truncatedUdlBookingContainerGroupDataFrame3.toDF("udl_booking_id", "container_number", "container_profile_code");

        Dataset<Row> finalUdlBookingContainerGroupDataFrame = finalUdlBookingContainerGroupDataFrame1.union(finalUdlBookingContainerGroupDataFrame2).union(finalUdlBookingContainerGroupDataFrame3);

        finalUdlBookingContainerGroupDataFrame.persist();
        finalUdlBookingContainerGroupDataFrame.createOrReplaceTempView("udl_booking_container_group");
        finalUdlBookingContainerGroupDataFrame.show(1);

        Dataset<Row> udlBookingLineItemDataFrame1 = spark.read().option("delimiter", "|").csv("s3://inttra-int-api/dev/booking/udl_booking_line_item_20170327_20180326_lastrev000");
        Dataset<Row> truncatedUdlBookingLineItemDataFrame1 = udlBookingLineItemDataFrame1.select(col("_c1"), col("_c39"), col("_c41"),
                                                                                               col("_c67"));
        Dataset<Row> finalUdlBookingLineItemDataFrame1 = truncatedUdlBookingLineItemDataFrame1.toDF("udl_booking_id", "package_count", "package_type_description",
                                                                                                  "adjusted_cargo_description");

        Dataset<Row> udlBookingLineItemDataFrame2 = spark.read().option("delimiter", "|").csv("s3://inttra-int-api/dev/booking/udl_booking_line_item_20170327_20180326_lastrev001");
        Dataset<Row> truncatedUdlBookingLineItemDataFrame2 = udlBookingLineItemDataFrame2.select(col("_c1"), col("_c39"), col("_c41"),
                col("_c67"));
        Dataset<Row> finalUdlBookingLineItemDataFrame2 = truncatedUdlBookingLineItemDataFrame2.toDF("udl_booking_id", "package_count", "package_type_description",
                "adjusted_cargo_description");

        Dataset<Row> udlBookingLineItemDataFrame3 = spark.read().option("delimiter", "|").csv("s3://inttra-int-api/dev/booking/udl_booking_line_item_20170327_20180326_lastrev002");
        Dataset<Row> truncatedUdlBookingLineItemDataFrame3 = udlBookingLineItemDataFrame3.select(col("_c1"), col("_c39"), col("_c41"),
                col("_c67"));
        Dataset<Row> finalUdlBookingLineItemDataFrame3 = truncatedUdlBookingLineItemDataFrame3.toDF("udl_booking_id", "package_count", "package_type_description",
                "adjusted_cargo_description");

        Dataset<Row> finalUdlBookingLineItemDataFrame = finalUdlBookingLineItemDataFrame1.union(finalUdlBookingLineItemDataFrame2).union(finalUdlBookingLineItemDataFrame3);

        finalUdlBookingLineItemDataFrame.persist();
        finalUdlBookingLineItemDataFrame.createOrReplaceTempView("udl_booking_line_item");
        finalUdlBookingLineItemDataFrame.show(1);

        Dataset<Row> geographyDataFrame = spark.read().option("delimiter", "|").csv(geography);
        Dataset<Row> truncatedGeographyDataFrame = geographyDataFrame.select(col("_c0"), col("_c2"), col("_c5"),
                                                                             col("_c15"));
        Dataset<Row> finalGeographyDataFrame = truncatedGeographyDataFrame.toDF("geography_area_id", "city_name", "city_un_code",
                                                                                "country_name");
        finalGeographyDataFrame.persist();
        finalGeographyDataFrame.createOrReplaceTempView("geography");
        finalGeographyDataFrame.show(1);

        Dataset<Row> udlCompanyLocationDataFrame = spark.read().option("delimiter", "|").csv(udlCompanyLocation);
        Dataset<Row> truncatedUdlCompanyLocationDataFrame = udlCompanyLocationDataFrame.select(col("_c6"), col("_c7"));
        Dataset<Row> finalUdlCompanyLocationDataFrame = truncatedUdlCompanyLocationDataFrame.toDF("source_company_location_id", "company_location_name");
        finalUdlCompanyLocationDataFrame.persist();
        finalUdlCompanyLocationDataFrame.createOrReplaceTempView("udl_company_location");
        finalUdlCompanyLocationDataFrame.show(1);

        Dataset<Row> bookingDataFrame = spark.sql(ShipmentLoaderSqlStatements.JOIN_BOOKING.getSql());
        Dataset<Row> modifiedBookingDataFrame = bookingDataFrame.na().fill("null");
        modifiedBookingDataFrame.persist();
        modifiedBookingDataFrame.show(1);

        log.info("----------------------------JOIN COMPLETED------------------------------------");

        JavaRDD<Row> javaRDD = modifiedBookingDataFrame.javaRDD();

        Map<String, Booking> createBookingObjectHashMap = new HashMap<>();

        List<Booking> bookingList = new ArrayList<>();


        javaRDD.collect().forEach(row -> {
            String key = row.getAs("original_booking_id");
            if (!createBookingObjectHashMap.containsKey(key)) {
                Booking booking = new Booking();
                String id = "SHIP" + row.getAs("carrier_id") + row.getAs("bl_number") + row.getAs("original_booking_id");
                booking.setId(id);
                booking.setBlNumber(row.getAs("bl_number"));
                booking.setOriginalBookingId(row.getAs("original_booking_id"));
                booking.setSource(row.getAs("source"));
                booking.setCarrierId(row.getAs("carrier_id"));
                booking.setCarrierName(row.getAs("carrier_name"));
                booking.setMoveType(row.getAs("move_type"));
                booking.setOcbnNumber(row.getAs("ocbn_number"));
                booking.setCreationDate(row.getAs("creation_date"));
                booking.setVersionDate(row.getAs("version_date"));
                booking.setCurrentStatus(row.getAs("current_status"));
                Leg leg = new Leg();
                leg.setSequenceNumber(row.getAs("sequence_number"));
                leg.setTransportName(row.getAs("transport_name"));
                leg.setLloydsNumber(row.getAs("lloyds_number"));
                leg.setConveyanceReferenceNumber(row.getAs("conveyance_reference_number"));
                leg.setStageType(row.getAs("stage_type"));
                leg.setMode(row.getAs("mode"));
                leg.setMeans(row.getAs("means"));
                Port departure = new Port();
                departure.setUnlocCode(row.getAs("departure_un_locode"));
                departure.setCityName(row.getAs("departure_city_name"));
                departure.setCountryName(row.getAs("departure_country_name"));
                departure.setEstimatedTime(row.getAs("departure_estimated_time"));
                leg.setDeparture(departure);
                Port arrival = new Port();
                arrival.setUnlocCode(row.getAs("arrival_un_locode"));
                arrival.setCityName(row.getAs("arrival_city_name"));
                arrival.setCountryName(row.getAs("arrival_country_name"));
                arrival.setEstimatedTime(row.getAs("arrival_estimated_time"));
                leg.setArrival(arrival);
                booking.setLegs(Lists.newArrayList(leg));
                Container container = new Container();
                container.setContainerNumber(row.getAs("container_number"));
                container.setContainerProfileCode(row.getAs("container_profile_code"));
                booking.setContainers(Lists.newArrayList(container));
                Cargo cargo = new Cargo();
                cargo.setPackageCount(row.getAs("package_count"));
                cargo.setPackageType(row.getAs("package_type"));
                cargo.setDescription(row.getAs("description"));
                booking.setCargos(Lists.newArrayList(cargo));
                createBookingObjectHashMap.put(key, booking);
            } else {
                Booking booking = createBookingObjectHashMap.get(key);
                Leg leg = new Leg();
                leg.setSequenceNumber(row.getAs("sequence_number"));
                leg.setTransportName(row.getAs("transport_name"));
                leg.setLloydsNumber(row.getAs("lloyds_number"));
                leg.setConveyanceReferenceNumber(row.getAs("conveyance_reference_number"));
                leg.setStageType(row.getAs("stage_type"));
                leg.setMode(row.getAs("mode"));
                leg.setMeans(row.getAs("means"));
                Port departure = new Port();
                departure.setUnlocCode(row.getAs("departure_un_locode"));
                departure.setCityName(row.getAs("departure_city_name"));
                departure.setCountryName(row.getAs("departure_country_name"));
                departure.setEstimatedTime(row.getAs("departure_estimated_time"));
                leg.setDeparture(departure);
                Port arrival = new Port();
                arrival.setUnlocCode(row.getAs("arrival_un_locode"));
                arrival.setCityName(row.getAs("arrival_city_name"));
                arrival.setCountryName(row.getAs("arrival_country_name"));
                arrival.setEstimatedTime(row.getAs("arrival_estimated_time"));
                leg.setArrival(arrival);
                List<Leg> legList = booking.getLegs();
                legList.add(leg);
                booking.setLegs(legList);
                Container container = new Container();
                container.setContainerNumber(row.getAs("container_number"));
                container.setContainerProfileCode(row.getAs("container_profile_code"));
                List<Container> containerList = booking.getContainers();
                containerList.add(container);
                booking.setContainers(containerList);
                Cargo cargo = new Cargo();
                cargo.setPackageCount(row.getAs("package_count"));
                cargo.setPackageType(row.getAs("package_type"));
                cargo.setDescription(row.getAs("description"));
                List<Cargo> cargoList = booking.getCargos();
                cargoList.add(cargo);
                booking.setCargos(cargoList);
                createBookingObjectHashMap.put(key, booking);
            }
        });

        log.info("---------------------------------MAP CREATED--------------------------");

        createBookingObjectHashMap.keySet().forEach(key -> {
            bookingList.add(createBookingObjectHashMap.get(key));
        });


        JavaRDD<Booking> bookingJavaRDD = jsc.parallelize(bookingList);

        log.info("-------------------------------RDD PARALLELIZED----------------------------");

        JavaPairRDD<Text, DynamoDBItemWritable> javaBookingPairRDD = bookingJavaRDD.mapToPair(booking -> {
            HashMap<String, AttributeValue> ddbMap = new HashMap<>();

            AttributeValue hashKey = new AttributeValue();
            hashKey.setS(booking.getCarrierId() + "|" + booking.getBlNumber() + "|" + booking.getOriginalBookingId());
            ddbMap.put("hashKey", hashKey);

            AttributeValue id = new AttributeValue();
            id.setS(booking.getId());
            ddbMap.put("shipmentId", id);

            AttributeValue originalBookingId = new AttributeValue();
            originalBookingId.setS(booking.getOriginalBookingId());
            ddbMap.put("originalBookingId", originalBookingId);

            AttributeValue blNumber = new AttributeValue();
            blNumber.setS(booking.getBlNumber());
            ddbMap.put("billOfLadingNumber", blNumber);

            AttributeValue source = new AttributeValue();
            source.setS(booking.getSource());
            ddbMap.put("source", source);

            AttributeValue carrierId = new AttributeValue();
            carrierId.setS(booking.getCarrierId());
            ddbMap.put("carrierId", carrierId);

            AttributeValue carrierName = new AttributeValue();
            carrierName.setS(booking.getCarrierName());
            ddbMap.put("carrierName", carrierName);

            AttributeValue moveType = new AttributeValue();
            moveType.setS(booking.getMoveType());
            ddbMap.put("moveType", moveType);

            AttributeValue ocbnNumber = new AttributeValue();
            ocbnNumber.setS(booking.getOcbnNumber());
            ddbMap.put("ocbnNumber", ocbnNumber);

            AttributeValue creationDate = new AttributeValue();
            creationDate.setS(booking.getCreationDate());
            ddbMap.put("creationDate", creationDate);

            AttributeValue versionDate = new AttributeValue();
            versionDate.setS(booking.getVersionDate());
            ddbMap.put("versionDate", versionDate);

            AttributeValue currentStatus = new AttributeValue();
            currentStatus.setS(booking.getCurrentStatus());
            ddbMap.put("currentStatus", currentStatus);

            AttributeValue legs = new AttributeValue();
            List<Leg> legList = booking.getLegs();
            List<AttributeValue> mapList = new ArrayList<>();
            legList.forEach(leg -> {
                AttributeValue mapAttribute = new AttributeValue();
                Map<String, AttributeValue> map = new HashMap<>();
                AttributeValue sequenceNumber = new AttributeValue();
                sequenceNumber.setS(leg.getSequenceNumber());
                map.put("sequenceNumber", sequenceNumber);

                AttributeValue transportName = new AttributeValue();
                transportName.setS(leg.getTransportName());
                map.put("transportName", transportName);

                AttributeValue lloydsNumber = new AttributeValue();
                lloydsNumber.setS(leg.getLloydsNumber());
                map.put("lloydsNumber", lloydsNumber);

                AttributeValue conveyanceReferenceNumber = new AttributeValue();
                conveyanceReferenceNumber.setS(leg.getConveyanceReferenceNumber());
                map.put("conveyanceReferenceNumber", conveyanceReferenceNumber);

                AttributeValue stageType = new AttributeValue();
                stageType.setS(leg.getStageType());
                map.put("stageType", stageType);

                AttributeValue mode = new AttributeValue();
                mode.setS(leg.getMode());
                map.put("mode", mode);

                AttributeValue means = new AttributeValue();
                means.setS(leg.getMeans());
                map.put("means", means);

                AttributeValue departure = new AttributeValue();
                Map<String, AttributeValue> departureMap = new HashMap<>();
                AttributeValue departureUnlocCode = new AttributeValue();
                departureUnlocCode.setS(leg.getDeparture().getUnlocCode());
                departureMap.put("unlocCode", departureUnlocCode);

                AttributeValue departureCityName = new AttributeValue();
                departureCityName.setS(leg.getDeparture().getCityName());
                departureMap.put("cityName", departureCityName);

                AttributeValue departureCountryName = new AttributeValue();
                departureCountryName.setS(leg.getDeparture().getCountryName());
                departureMap.put("countryName", departureCountryName);

                AttributeValue departureEstimatedTime = new AttributeValue();
                departureEstimatedTime.setS(leg.getDeparture().getEstimatedTime());
                departureMap.put("estimatedTime", departureEstimatedTime);
                departure.setM(departureMap);
                map.put("departure", departure);

                AttributeValue arrival = new AttributeValue();
                Map<String, AttributeValue> arrivalMap = new HashMap<>();
                AttributeValue arrivalUnlocCode = new AttributeValue();
                arrivalUnlocCode.setS(leg.getArrival().getUnlocCode());
                arrivalMap.put("unlocCode", arrivalUnlocCode);

                AttributeValue arrivalCityName = new AttributeValue();
                arrivalCityName.setS(leg.getArrival().getCityName());
                arrivalMap.put("cityName", arrivalCityName);

                AttributeValue arrivalCountryName = new AttributeValue();
                arrivalCountryName.setS(leg.getArrival().getCountryName());
                arrivalMap.put("countryName", arrivalCountryName);

                AttributeValue arrivalEstimatedTime = new AttributeValue();
                arrivalEstimatedTime.setS(leg.getArrival().getEstimatedTime());
                arrivalMap.put("estimatedTime", arrivalEstimatedTime);
                arrival.setM(arrivalMap);
                map.put("arrival", arrival);
                mapAttribute.setM(map);
                mapList.add(mapAttribute);
            });
            legs.setL(mapList);
            ddbMap.put("legs", legs);

            AttributeValue containers = new AttributeValue();
            List<Container> containerList = booking.getContainers();
            List<AttributeValue> containerMapList = new ArrayList<>();
            containerList.forEach(container -> {
                AttributeValue mapAttribute = new AttributeValue();
                Map<String, AttributeValue> map = new HashMap<>();
                AttributeValue containerNumber = new AttributeValue();
                containerNumber.setS(container.getContainerNumber());
                map.put("containerNumber", containerNumber);

                AttributeValue containerProfileCode = new AttributeValue();
                containerProfileCode.setS(container.getContainerProfileCode());
                map.put("containerProfileCode", containerProfileCode);

                mapAttribute.setM(map);
                containerMapList.add(mapAttribute);
            });
            containers.setL(containerMapList);
            ddbMap.put("containers", containers);

            AttributeValue cargos = new AttributeValue();
            List<Cargo> cargoList = booking.getCargos();
            List<AttributeValue> cargoMapList = new ArrayList<>();
            cargoList.forEach(cargo -> {
                AttributeValue mapAttribute = new AttributeValue();
                Map<String, AttributeValue> map = new HashMap<>();
                AttributeValue packageCount = new AttributeValue();
                packageCount.setS(cargo.getPackageCount());
                map.put("packageCount", packageCount);

                AttributeValue packageType = new AttributeValue();
                packageType.setS(cargo.getPackageType());
                map.put("packageType", packageType);

                AttributeValue description = new AttributeValue();
                description.setS(cargo.getDescription());
                map.put("description", description);

                mapAttribute.setM(map);
                cargoMapList.add(mapAttribute);
            });
            cargos.setL(cargoMapList);
            ddbMap.put("cargos", cargos);

            DynamoDBItemWritable item = new DynamoDBItemWritable();
            item.setItem(ddbMap);

            return new Tuple2<>(new Text(""), item);
        });

        javaBookingPairRDD.saveAsHadoopDataset(jobConf);
    }
}
