package com.inttra.mercury.shipment.loader;

import com.google.common.collect.Sets;
import com.inttra.mercury.shipment.loader.config.ShipmentLoaderConfig;
import com.inttra.mercury.shipment.loader.models.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.SparkConf;
import org.apache.spark.SparkContext;
import org.apache.spark.api.java.JavaPairRDD;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.dynamodb.DynamoDBItemWritable;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import org.apache.hadoop.mapred.JobConf;

import java.util.*;

import org.apache.spark.sql.*;
import org.apache.spark.storage.StorageLevel;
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
        sparkConf.set("spark.executor.instances", shipmentLoaderConfig.getSparkConfig().getExecutorInstances());
        sparkConf.set("spark.executor.cores", shipmentLoaderConfig.getSparkConfig().getExecutorCores());
        sparkConf.set("spark.executor.memory", shipmentLoaderConfig.getSparkConfig().getExecutorMemory());
        sparkConf.set("spark.driver.memory", shipmentLoaderConfig.getSparkConfig().getDriverMemory());
        sparkConf.set("spark.driver.maxResultSize", shipmentLoaderConfig.getSparkConfig().getDriverMaxResultSize());
        sparkConf.set("spark.sql.autoBroadcastJoinThreshold", shipmentLoaderConfig.getSparkConfig().getAutoBroadcastJoinThreshold());
        sparkConf.set("spark.dynamicAllocation.enabled", shipmentLoaderConfig.getSparkConfig().getDynamicAllocation());
        sparkConf.set("spark.network.timeout", shipmentLoaderConfig.getSparkConfig().getNetworkTimeout());
        sparkConf.set("spark.executor.heartbeatInterval", shipmentLoaderConfig.getSparkConfig().getHeartbeatInterval());
        sparkConf.set("yarn.nodemanager.resource.memory-mb", shipmentLoaderConfig.getSparkConfig().getYarnResourceMemory());
        sparkConf.set("yarn.nodemanager.resource.cpu-vcores", shipmentLoaderConfig.getSparkConfig().getYarnResourceCores());
        sparkConf.set("yarn.nodemanager.vmem-check-enabled", shipmentLoaderConfig.getSparkConfig().getYarnVmemCheck());
    }

    public void loadShipmentData(String date) {

        String udlBooking = shipmentLoaderConfig.getBookingConfig().getS3BucketPath() + "/" + shipmentLoaderConfig.getBookingConfig().getUdlBookingFileName() + "_" + date + "_*";
        String udlBookingTransportation = shipmentLoaderConfig.getBookingConfig().getS3BucketPath() + "/" + shipmentLoaderConfig.getBookingConfig().getUdlBookingTransportationFileName() + "_" + date + "_*";
        String udlBookingReference = shipmentLoaderConfig.getBookingConfig().getS3BucketPath() + "/" + shipmentLoaderConfig.getBookingConfig().getUdlBookingReferenceFileName() + "_" + date + "_*";
        String udlBookingContainerGroup = shipmentLoaderConfig.getBookingConfig().getS3BucketPath() + "/" + shipmentLoaderConfig.getBookingConfig().getUdlBookingContainerGroupFileName() + "_"+ date + "_*";
        String udlBookingLineItem = shipmentLoaderConfig.getBookingConfig().getS3BucketPath() + "/" + shipmentLoaderConfig.getBookingConfig().getUdlBookingLineItemFileName() + "_" + date + "_*";
        String geography = shipmentLoaderConfig.getMasterDataConfig().getS3BucketPathMasterData() + "/" + shipmentLoaderConfig.getMasterDataConfig().getGeographyFileName() + "_" + date + "_*";
        String udlCompanyLocation = shipmentLoaderConfig.getMasterDataConfig().getS3BucketPathMasterData() + "/" + shipmentLoaderConfig.getMasterDataConfig().getUdlCompanyLocationFileName() + "_" + date + "_*";

        JavaSparkContext jsc = JavaSparkContext.fromSparkContext(SparkContext.getOrCreate(sparkConf));
        SparkSession spark = SparkSession.builder().sparkContext(jsc.sc()).getOrCreate();
        log.info("Process Started");

        JobConf jobConf = new JobConf(jsc.hadoopConfiguration());
        jobConf.set("dynamodb.servicename", shipmentLoaderConfig.getDynamoConfig().getDynamoServiceName());
        jobConf.set("dynamodb.input.tableName", shipmentLoaderConfig.getDynamoConfig().getDynamoBookingTableName());
        jobConf.set("dynamodb.output.tableName", shipmentLoaderConfig.getDynamoConfig().getDynamoBookingTableName());
        jobConf.set("dynamodb.endpoint", shipmentLoaderConfig.getDynamoConfig().getDynamoEndpoint());
        jobConf.set("dynamodb.regionid", shipmentLoaderConfig.getDynamoConfig().getDynamoRegionId());
        jobConf.set("dynamodb.throughput.read", shipmentLoaderConfig.getDynamoConfig().getDynamoThroughputRead());
        jobConf.set("dynamodb.throughput.read.percent", shipmentLoaderConfig.getDynamoConfig().getDynamoThroughputReadPercent());
        jobConf.set("dynamodb.throughput.write", shipmentLoaderConfig.getDynamoConfig().getDynamoThroughputWrite());
        jobConf.set("dynamodb.throughput.write.percent", shipmentLoaderConfig.getDynamoConfig().getDynamoThroughputWritePercent());

        jobConf.set("mapred.output.format.class", shipmentLoaderConfig.getDynamoConfig().getMapredOutputFormat());
        jobConf.set("mapred.input.format.class", shipmentLoaderConfig.getDynamoConfig().getMapredInputFormat());
        /*Spark Code*/
        Dataset<Row> udlBookingDataFrame = spark.read().option("delimiter", "|").csv(udlBooking);
        Dataset<Row> truncatedUdlBookingDataFrame = udlBookingDataFrame.select(col("_c0"), col("_c1"), col("_c11"),
                col("_c13"), col("_c18"), col("_c27"),
                col("_c33"), col("_c41"), col("_c52"),
                col("_c59"), col("_c60"), col("_c67"),
                col("_c131"));
        Dataset<Row> finalUdlBookingDataFrame = truncatedUdlBookingDataFrame.toDF("udl_booking_id", "original_booking_id", "version_date",
                "source_created_date", "status_desc", "booking_type",
                "carrier_reference", "move_type_desc", "plor_geo",
                "plor_etd", "plod_geo", "plod_eta",
                "carrier_company_id");

        finalUdlBookingDataFrame.persist();
        finalUdlBookingDataFrame.createOrReplaceTempView("udl_booking");
        finalUdlBookingDataFrame.show(1);


        Dataset<Row> udlBookingTransportationDataFrame = spark.read().option("delimiter", "|").csv(udlBookingTransportation);
        Dataset<Row> truncatedUdlBookingTransportationDataFrame = udlBookingTransportationDataFrame.select(col("_c1"), col("_c4"), col("_c9"),
                col("_c11"), col("_c13"), col("_c14"),
                col("_c18"), col("_c21"), col("_c23"),
                col("_c25"), col("_c32"), col("_c34"));
        Dataset<Row> finalUdlBookingTransportationDataFrame = truncatedUdlBookingTransportationDataFrame.toDF("udl_booking_id", "stage_sequence", "transport_stage_type_desc",
                "transport_mode_desc", "transport_means_description", "conveyance_number",
                "transport_identifier", "transport_name", "start_geography_id",
                "start_etd_date", "end_geography_id", "end_eta_date");

        finalUdlBookingTransportationDataFrame.persist();
        finalUdlBookingTransportationDataFrame.createOrReplaceTempView("udl_booking_transportation");
        finalUdlBookingTransportationDataFrame.show(1);

        Dataset<Row> udlBookingReferenceDataFrame = spark.read().option("delimiter", "|").csv(udlBookingReference);
        Dataset<Row> truncatedUdlBookingReferenceDataFrame = udlBookingReferenceDataFrame.select(col("_c1"), col("_c6"), col("_c7"));
        Dataset<Row> finalUdlBookingReferenceDataFrame = truncatedUdlBookingReferenceDataFrame.toDF("udl_booking_id", "reference_type_desc", "reference_number");

        finalUdlBookingReferenceDataFrame.persist();
        finalUdlBookingReferenceDataFrame.createOrReplaceTempView("udl_booking_reference");
        finalUdlBookingReferenceDataFrame.show(1);

        Dataset<Row> udlBookingContainerGroupDataFrame = spark.read().option("delimiter", "|").csv(udlBookingContainerGroup);
        Dataset<Row> truncatedUdlBookingContainerGroupDataFrame = udlBookingContainerGroupDataFrame.select(col("_c1"), col("_c12"), col("_c81"));
        Dataset<Row> finalUdlBookingContainerGroupDataFrame = truncatedUdlBookingContainerGroupDataFrame.toDF("udl_booking_id", "container_number", "container_profile_code");

        finalUdlBookingContainerGroupDataFrame.persist();
        finalUdlBookingContainerGroupDataFrame.createOrReplaceTempView("udl_booking_container_group");
        finalUdlBookingContainerGroupDataFrame.show(1);

        Dataset<Row> udlBookingLineItemDataFrame = spark.read().option("delimiter", "|").csv(udlBookingLineItem);
        Dataset<Row> truncatedUdlBookingLineItemDataFrame = udlBookingLineItemDataFrame.select(col("_c1"), col("_c39"), col("_c41"),
                col("_c67"));
        Dataset<Row> finalUdlBookingLineItemDataFrame = truncatedUdlBookingLineItemDataFrame.toDF("udl_booking_id", "package_count", "package_type_description",
                "adjusted_cargo_description");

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


        Dataset<Row> booking1DataFrame = spark.sql(ShipmentLoaderSqlStatements.JOIN_BOOKING_1.getSql());
        booking1DataFrame.persist();
        booking1DataFrame.createOrReplaceTempView("booking_1");
        booking1DataFrame.show(1);

        Dataset<Row> booking2DataFrame = spark.sql(ShipmentLoaderSqlStatements.JOIN_BOOKING_2.getSql());
        booking2DataFrame.persist();
        booking2DataFrame.createOrReplaceTempView("booking_2");
        booking2DataFrame.show(1);

        Dataset<Row> booking3DataFrame = spark.sql(ShipmentLoaderSqlStatements.JOIN_BOOKING_3.getSql());


        Dataset<Row> modifiedBookingDataFrame = booking3DataFrame.na().fill("null");
        finalUdlBookingDataFrame.unpersist();
        finalUdlBookingContainerGroupDataFrame.unpersist();
        finalUdlBookingTransportationDataFrame.unpersist();
        finalUdlBookingReferenceDataFrame.unpersist();
        finalUdlBookingLineItemDataFrame.unpersist();
        finalGeographyDataFrame.unpersist();
        finalUdlCompanyLocationDataFrame.unpersist();
        booking1DataFrame.unpersist();
        booking2DataFrame.unpersist();
        modifiedBookingDataFrame.persist();
        modifiedBookingDataFrame.show(1);


        log.info("----------------------------JOIN COMPLETED------------------------------------");


        JavaRDD<Row> javaRDD = modifiedBookingDataFrame.javaRDD();


        JavaRDD<Row> repartitionedRDD = javaRDD.repartition(200);

        JavaPairRDD<String, Booking> javaPairRDD = repartitionedRDD.mapToPair(row -> {
            String key = row.getAs("original_booking_id");
            Booking booking = new Booking();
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
            Port placeOfReceipt = new Port();
            placeOfReceipt.setUnlocCode(row.getAs("plor_un_locode"));
            placeOfReceipt.setCityName(row.getAs("plor_city_name"));
            placeOfReceipt.setCountryName(row.getAs("plor_country_name"));
            placeOfReceipt.setEstimatedTime(row.getAs("plor_estimated_time"));
            booking.setPlaceOfReceipt(placeOfReceipt);
            Port placeOfDelivery = new Port();
            placeOfDelivery.setUnlocCode(row.getAs("plod_un_locode"));
            placeOfDelivery.setCityName(row.getAs("plod_city_name"));
            placeOfDelivery.setCountryName(row.getAs("plod_country_name"));
            placeOfDelivery.setEstimatedTime(row.getAs("plod_estimated_time"));
            booking.setPlaceOfDelivery(placeOfDelivery);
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
            booking.setLegs(Sets.newHashSet(leg));
            Container container = new Container();
            container.setContainerNumber(row.getAs("container_number"));
            container.setContainerProfileCode(row.getAs("container_profile_code"));
            booking.setContainers(Sets.newHashSet(container));
            Cargo cargo = new Cargo();
            cargo.setPackageCount(row.getAs("package_count"));
            cargo.setPackageType(row.getAs("package_type"));
            cargo.setDescription(row.getAs("description"));
            booking.setCargos(Sets.newHashSet(cargo));
            return new Tuple2<>(key, booking);
        });


        JavaPairRDD<String, Booking> finalJavaPairRDD = javaPairRDD.reduceByKey((booking1, booking2) -> {
            Leg leg = new Leg();
            leg.setSequenceNumber(booking2.getLegs().iterator().next().getSequenceNumber());
            leg.setTransportName(booking2.getLegs().iterator().next().getTransportName());
            leg.setLloydsNumber(booking2.getLegs().iterator().next().getLloydsNumber());
            leg.setConveyanceReferenceNumber(booking2.getLegs().iterator().next().getConveyanceReferenceNumber());
            leg.setStageType(booking2.getLegs().iterator().next().getStageType());
            leg.setMode(booking2.getLegs().iterator().next().getMode());
            leg.setMeans(booking2.getLegs().iterator().next().getMeans());
            Port departure = new Port();
            departure.setUnlocCode(booking2.getLegs().iterator().next().getDeparture().getUnlocCode());
            departure.setCityName(booking2.getLegs().iterator().next().getDeparture().getCityName());
            departure.setCountryName(booking2.getLegs().iterator().next().getDeparture().getCountryName());
            departure.setEstimatedTime(booking2.getLegs().iterator().next().getDeparture().getEstimatedTime());
            leg.setDeparture(departure);
            Port arrival = new Port();
            arrival.setUnlocCode(booking2.getLegs().iterator().next().getArrival().getUnlocCode());
            arrival.setCityName(booking2.getLegs().iterator().next().getArrival().getCityName());
            arrival.setCountryName(booking2.getLegs().iterator().next().getArrival().getCountryName());
            arrival.setEstimatedTime(booking2.getLegs().iterator().next().getArrival().getEstimatedTime());
            leg.setArrival(arrival);
            Set<Leg> legSet = booking1.getLegs();
            legSet.add(leg);
            booking1.setLegs(legSet);
            Container container = new Container();
            container.setContainerNumber(booking2.getContainers().iterator().next().getContainerNumber());
            container.setContainerProfileCode(booking2.getContainers().iterator().next().getContainerProfileCode());
            Set<Container> containerSet = booking1.getContainers();
            containerSet.add(container);
            booking1.setContainers(containerSet);
            Cargo cargo = new Cargo();
            cargo.setPackageCount(booking2.getCargos().iterator().next().getPackageCount());
            cargo.setPackageType(booking2.getCargos().iterator().next().getPackageType());
            cargo.setDescription(booking2.getCargos().iterator().next().getDescription());
            Set<Cargo> cargoSet = booking1.getCargos();
            cargoSet.add(cargo);
            booking1.setCargos(cargoSet);
            return booking1;
        });


        log.info("------------------------------------------------Booking RDD Created-------------------------");


        JavaPairRDD<Text, DynamoDBItemWritable> javaBookingPairRDD = finalJavaPairRDD.map(booking -> {
            HashMap<String, AttributeValue> ddbMap = new HashMap<>();

            AttributeValue hashKey = new AttributeValue();
            hashKey.setS(booking._2.getCarrierId() + "|" + booking._2.getBlNumber() + "|" + booking._2.getOriginalBookingId());
            ddbMap.put("hashKey", hashKey);

            AttributeValue inttraCompanyIdBillOfLading = new AttributeValue();
            inttraCompanyIdBillOfLading.setS(booking._2.getCarrierId() + "|" + booking._2.getBlNumber());
            if (!inttraCompanyIdBillOfLading.getS().equalsIgnoreCase("null"))
                ddbMap.put("inttraCompanyIdBillOfLading", inttraCompanyIdBillOfLading);


            AttributeValue originalBookingId = new AttributeValue();
            originalBookingId.setS(booking._2.getOriginalBookingId());
            if (!originalBookingId.getS().equalsIgnoreCase("null"))
                ddbMap.put("originalBookingId", originalBookingId);

            AttributeValue blNumber = new AttributeValue();
            blNumber.setS(booking._2.getBlNumber());
            if (!blNumber.getS().equalsIgnoreCase("null"))
                ddbMap.put("billOfLadingNumber", blNumber);

            AttributeValue source = new AttributeValue();
            source.setS(booking._2.getSource());
            if (!source.getS().equalsIgnoreCase("null"))
                ddbMap.put("source", source);

            AttributeValue carrierId = new AttributeValue();
            carrierId.setS(booking._2.getCarrierId());
            if (!carrierId.getS().equalsIgnoreCase("null"))
                ddbMap.put("inttraCompanyId", carrierId);

            AttributeValue carrierName = new AttributeValue();
            carrierName.setS(booking._2.getCarrierName());
            if (!carrierName.getS().equalsIgnoreCase("null"))
                ddbMap.put("carrierName", carrierName);

            AttributeValue moveType = new AttributeValue();
            moveType.setS(booking._2.getMoveType());
            if (!moveType.getS().equalsIgnoreCase("null"))
                ddbMap.put("moveType", moveType);

            AttributeValue ocbnNumber = new AttributeValue();
            ocbnNumber.setS(booking._2.getOcbnNumber());
            if (!ocbnNumber.getS().equalsIgnoreCase("null"))
                ddbMap.put("ocbnNumber", ocbnNumber);

            AttributeValue creationDate = new AttributeValue();
            creationDate.setS(booking._2.getCreationDate());
            if (!creationDate.getS().equalsIgnoreCase("null"))
                ddbMap.put("creationDate", creationDate);

            AttributeValue versionDate = new AttributeValue();
            versionDate.setS(booking._2.getVersionDate());
            if (!versionDate.getS().equalsIgnoreCase("null"))
                ddbMap.put("versionDate", versionDate);

            AttributeValue currentStatus = new AttributeValue();
            currentStatus.setS(booking._2.getCurrentStatus());
            if (!currentStatus.getS().equalsIgnoreCase("null"))
                ddbMap.put("currentStatus", currentStatus);

            AttributeValue placeOfReceipt = new AttributeValue();
            Map<String, AttributeValue> placeOfReceiptMap = new HashMap<>();
            AttributeValue placeOfReceiptUnlocCode = new AttributeValue();
            placeOfReceiptUnlocCode.setS(booking._2.getPlaceOfReceipt().getUnlocCode());
            if (!placeOfReceiptUnlocCode.getS().equalsIgnoreCase("null"))
                placeOfReceiptMap.put("unlocCode", placeOfReceiptUnlocCode);

            AttributeValue placeOfReceiptCityName = new AttributeValue();
            placeOfReceiptCityName.setS(booking._2.getPlaceOfReceipt().getCityName());
            if (!placeOfReceiptCityName.getS().equalsIgnoreCase("null"))
                placeOfReceiptMap.put("cityName", placeOfReceiptCityName);

            AttributeValue placeOfReceiptCountryName = new AttributeValue();
            placeOfReceiptCountryName.setS(booking._2.getPlaceOfReceipt().getCountryName());
            if (!placeOfReceiptCountryName.getS().equalsIgnoreCase("null"))
                placeOfReceiptMap.put("countryName", placeOfReceiptCountryName);

            AttributeValue plorEstimatedTime = new AttributeValue();
            plorEstimatedTime.setS(booking._2.getPlaceOfReceipt().getEstimatedTime());
            if (!plorEstimatedTime.getS().equalsIgnoreCase("null"))
                placeOfReceiptMap.put("estimatedTime", plorEstimatedTime);

            placeOfReceipt.setM(placeOfReceiptMap);
            ddbMap.put("placeOfReceipt", placeOfReceipt);

            AttributeValue placeOfDelivery = new AttributeValue();
            Map<String, AttributeValue> placeOfDeliveryMap = new HashMap<>();
            AttributeValue placeOfDeliveryUnlocCode = new AttributeValue();
            placeOfDeliveryUnlocCode.setS(booking._2.getPlaceOfDelivery().getUnlocCode());
            if (!placeOfDeliveryUnlocCode.getS().equalsIgnoreCase("null"))
                placeOfDeliveryMap.put("unlocCode", placeOfDeliveryUnlocCode);

            AttributeValue placeOfDeliveryCityName = new AttributeValue();
            placeOfDeliveryCityName.setS(booking._2.getPlaceOfDelivery().getCityName());
            if (!placeOfDeliveryCityName.getS().equalsIgnoreCase("null"))
                placeOfDeliveryMap.put("cityName", placeOfDeliveryCityName);

            AttributeValue placeOfDeliveryCountryName = new AttributeValue();
            placeOfDeliveryCountryName.setS(booking._2.getPlaceOfDelivery().getCountryName());
            if (!placeOfDeliveryCountryName.getS().equalsIgnoreCase("null"))
                placeOfDeliveryMap.put("countryName", placeOfDeliveryCountryName);

            AttributeValue plodEstimatedTime = new AttributeValue();
            plodEstimatedTime.setS(booking._2.getPlaceOfDelivery().getEstimatedTime());
            if (!plodEstimatedTime.getS().equalsIgnoreCase("null"))
                placeOfDeliveryMap.put("estimatedTime", plodEstimatedTime);

            placeOfDelivery.setM(placeOfDeliveryMap);
            ddbMap.put("placeOfDelivery", placeOfDelivery);

            AttributeValue legs = new AttributeValue();
            Set<Leg> legSet = booking._2.getLegs();
            List<AttributeValue> mapList = new ArrayList<>();
            legSet.forEach(leg -> {
                AttributeValue mapAttribute = new AttributeValue();
                Map<String, AttributeValue> map = new HashMap<>();
                AttributeValue sequenceNumber = new AttributeValue();
                sequenceNumber.setS(leg.getSequenceNumber());
                if (!sequenceNumber.getS().equalsIgnoreCase("null"))
                    map.put("sequenceNumber", sequenceNumber);

                AttributeValue transportName = new AttributeValue();
                transportName.setS(leg.getTransportName());
                if (!transportName.getS().equalsIgnoreCase("null"))
                    map.put("transportName", transportName);

                AttributeValue lloydsNumber = new AttributeValue();
                lloydsNumber.setS(leg.getLloydsNumber());
                if (!lloydsNumber.getS().equalsIgnoreCase("null"))
                    map.put("lloydsNumber", lloydsNumber);

                AttributeValue conveyanceReferenceNumber = new AttributeValue();
                conveyanceReferenceNumber.setS(leg.getConveyanceReferenceNumber());
                if (!conveyanceReferenceNumber.getS().equalsIgnoreCase("null"))
                    map.put("conveyanceReferenceNumber", conveyanceReferenceNumber);

                AttributeValue stageType = new AttributeValue();
                stageType.setS(leg.getStageType());
                if (!stageType.getS().equalsIgnoreCase("null"))
                    map.put("stageType", stageType);

                AttributeValue mode = new AttributeValue();
                mode.setS(leg.getMode());
                if (!mode.getS().equalsIgnoreCase("null"))
                    map.put("mode", mode);

                AttributeValue means = new AttributeValue();
                means.setS(leg.getMeans());
                if (!means.getS().equalsIgnoreCase("null"))
                    map.put("means", means);

                AttributeValue departure = new AttributeValue();
                Map<String, AttributeValue> departureMap = new HashMap<>();
                AttributeValue departureUnlocCode = new AttributeValue();
                departureUnlocCode.setS(leg.getDeparture().getUnlocCode());
                if (!departureUnlocCode.getS().equalsIgnoreCase("null"))
                    departureMap.put("unlocCode", departureUnlocCode);

                AttributeValue departureCityName = new AttributeValue();
                departureCityName.setS(leg.getDeparture().getCityName());
                if (!departureCityName.getS().equalsIgnoreCase("null"))
                    departureMap.put("cityName", departureCityName);

                AttributeValue departureCountryName = new AttributeValue();
                departureCountryName.setS(leg.getDeparture().getCountryName());
                if (!departureCountryName.getS().equalsIgnoreCase("null"))
                    departureMap.put("countryName", departureCountryName);

                AttributeValue departureEstimatedTime = new AttributeValue();
                departureEstimatedTime.setS(leg.getDeparture().getEstimatedTime());
                if (!departureEstimatedTime.getS().equalsIgnoreCase("null"))
                    departureMap.put("estimatedTime", departureEstimatedTime);
                departure.setM(departureMap);
                map.put("departure", departure);

                AttributeValue arrival = new AttributeValue();
                Map<String, AttributeValue> arrivalMap = new HashMap<>();
                AttributeValue arrivalUnlocCode = new AttributeValue();
                arrivalUnlocCode.setS(leg.getArrival().getUnlocCode());
                if (!arrivalUnlocCode.getS().equalsIgnoreCase("null"))
                    arrivalMap.put("unlocCode", arrivalUnlocCode);

                AttributeValue arrivalCityName = new AttributeValue();
                arrivalCityName.setS(leg.getArrival().getCityName());
                if (!arrivalCityName.getS().equalsIgnoreCase("null"))
                    arrivalMap.put("cityName", arrivalCityName);

                AttributeValue arrivalCountryName = new AttributeValue();
                arrivalCountryName.setS(leg.getArrival().getCountryName());
                if (!arrivalCountryName.getS().equalsIgnoreCase("null"))
                    arrivalMap.put("countryName", arrivalCountryName);

                AttributeValue arrivalEstimatedTime = new AttributeValue();
                arrivalEstimatedTime.setS(leg.getArrival().getEstimatedTime());
                if (!arrivalEstimatedTime.getS().equalsIgnoreCase("null"))
                    arrivalMap.put("estimatedTime", arrivalEstimatedTime);
                arrival.setM(arrivalMap);
                map.put("arrival", arrival);
                mapAttribute.setM(map);
                mapList.add(mapAttribute);
            });
            legs.setL(mapList);
            ddbMap.put("legs", legs);

            AttributeValue containers = new AttributeValue();
            Set<Container> containerSet = booking._2.getContainers();
            List<AttributeValue> containerMapList = new ArrayList<>();
            containerSet.forEach(container -> {
                AttributeValue mapAttribute = new AttributeValue();
                Map<String, AttributeValue> map = new HashMap<>();
                AttributeValue containerNumber = new AttributeValue();
                containerNumber.setS(container.getContainerNumber());
                if (!containerNumber.getS().equalsIgnoreCase("null"))
                    map.put("containerNumber", containerNumber);

                AttributeValue containerProfileCode = new AttributeValue();
                containerProfileCode.setS(container.getContainerProfileCode());
                if (!containerProfileCode.getS().equalsIgnoreCase("null"))
                    map.put("containerProfileCode", containerProfileCode);

                mapAttribute.setM(map);
                containerMapList.add(mapAttribute);
            });
            containers.setL(containerMapList);
            ddbMap.put("containers", containers);

            AttributeValue cargos = new AttributeValue();
            Set<Cargo> cargoSet = booking._2.getCargos();
            List<AttributeValue> cargoMapList = new ArrayList<>();
            cargoSet.forEach(cargo -> {
                AttributeValue mapAttribute = new AttributeValue();
                Map<String, AttributeValue> map = new HashMap<>();
                AttributeValue packageCount = new AttributeValue();
                packageCount.setS(cargo.getPackageCount());
                if (!packageCount.getS().equalsIgnoreCase("null"))
                    map.put("packageCount", packageCount);

                AttributeValue packageType = new AttributeValue();
                packageType.setS(cargo.getPackageType());
                if (!packageType.getS().equalsIgnoreCase("null"))
                    map.put("packageType", packageType);

                AttributeValue description = new AttributeValue();
                description.setS(cargo.getDescription());
                if (!description.getS().equalsIgnoreCase("null"))
                    map.put("description", description);

                mapAttribute.setM(map);
                cargoMapList.add(mapAttribute);
            });
            cargos.setL(cargoMapList);
            ddbMap.put("cargos", cargos);

            DynamoDBItemWritable item = new DynamoDBItemWritable();
            item.setItem(ddbMap);

            return item;
        }).mapToPair(item -> {
            return new Tuple2<>(new Text(""), item);
        });
        log.info("------------------------------------------------Write Started-------------------------");


        javaBookingPairRDD.saveAsHadoopDataset(jobConf);
    }
}
