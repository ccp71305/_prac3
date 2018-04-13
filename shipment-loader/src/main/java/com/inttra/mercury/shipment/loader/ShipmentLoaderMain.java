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

@Slf4j
public class ShipmentLoaderMain implements Serializable {

    private SparkConf sparkConf;
    private ShipmentLoaderConfig shipmentLoaderConfig;

    public ShipmentLoaderMain(ShipmentLoaderConfig shipmentLoaderConfig) {
        this.shipmentLoaderConfig = shipmentLoaderConfig;

        sparkConf = new SparkConf().setAppName("ShipmentLoader").setMaster("yarn");
        sparkConf.set("spark.executor.memory", "15g");
        sparkConf.set("spark.driver.memory", "15g");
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

        Dataset<Row> udlCompanyLocationDataFrame = spark.read().option("header", true).option("delimiter", "|").csv(udlCompanyLocation);
        udlCompanyLocationDataFrame.persist();
        udlCompanyLocationDataFrame.createOrReplaceTempView("udl_company_location");
        udlCompanyLocationDataFrame.show(1);

        Dataset<Row> bookingDataFrame = spark.sql(ShipmentLoaderSqlStatements.JOIN_BOOKING.getSql());
        Dataset<Row> modifiedBookingDataFrame = bookingDataFrame.na().fill("null");
        modifiedBookingDataFrame.persist();
        modifiedBookingDataFrame.show(1);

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


        createBookingObjectHashMap.keySet().forEach(key -> {
            bookingList.add(createBookingObjectHashMap.get(key));
        });


        JavaRDD<Booking> bookingJavaRDD = jsc.parallelize(bookingList);

        JavaPairRDD<Text, DynamoDBItemWritable> javaBookingPairRDD = bookingJavaRDD.mapToPair(booking -> {
            HashMap<String, AttributeValue> ddbMap = new HashMap<>();

            AttributeValue hashKey = new AttributeValue();
            hashKey.setS(booking.getCarrierId() + "|" + booking.getBlNumber() + "|" + booking.getOriginalBookingId());
            ddbMap.put("hashKey", hashKey);

            AttributeValue id = new AttributeValue();
            id.setS(booking.getId());
            ddbMap.put("Shipment ID", id);

            AttributeValue originalBookingId = new AttributeValue();
            originalBookingId.setS(booking.getOriginalBookingId());
            ddbMap.put("Original Booking ID", originalBookingId);

            AttributeValue blNumber = new AttributeValue();
            blNumber.setS(booking.getBlNumber());
            ddbMap.put("Bill of Lading Number", blNumber);

            AttributeValue source = new AttributeValue();
            source.setS(booking.getSource());
            ddbMap.put("Source", source);

            AttributeValue carrierId = new AttributeValue();
            carrierId.setS(booking.getCarrierId());
            ddbMap.put("Carrier ID", carrierId);

            AttributeValue carrierName = new AttributeValue();
            carrierName.setS(booking.getCarrierName());
            ddbMap.put("Carrier Name", carrierName);

            AttributeValue moveType = new AttributeValue();
            moveType.setS(booking.getMoveType());
            ddbMap.put("Move Type", moveType);

            AttributeValue ocbnNumber = new AttributeValue();
            ocbnNumber.setS(booking.getOcbnNumber());
            ddbMap.put("Ocbn Number", ocbnNumber);

            AttributeValue creationDate = new AttributeValue();
            creationDate.setS(booking.getCreationDate());
            ddbMap.put("Creation Date", creationDate);

            AttributeValue versionDate = new AttributeValue();
            versionDate.setS(booking.getVersionDate());
            ddbMap.put("Version Date", versionDate);

            AttributeValue currentStatus = new AttributeValue();
            currentStatus.setS(booking.getCurrentStatus());
            ddbMap.put("Current Status", currentStatus);

            AttributeValue legs = new AttributeValue();
            List<Leg> legList = booking.getLegs();
            List<AttributeValue> mapList = new ArrayList<>();
            legList.forEach(leg -> {
                AttributeValue mapAttribute = new AttributeValue();
                Map<String, AttributeValue> map = new HashMap<>();
                AttributeValue sequenceNumber = new AttributeValue();
                sequenceNumber.setS(leg.getSequenceNumber());
                map.put("Sequence Number", sequenceNumber);

                AttributeValue transportName = new AttributeValue();
                transportName.setS(leg.getTransportName());
                map.put("Transport Name", transportName);

                AttributeValue lloydsNumber = new AttributeValue();
                lloydsNumber.setS(leg.getLloydsNumber());
                map.put("Lloyds Number", lloydsNumber);

                AttributeValue conveyanceReferenceNumber = new AttributeValue();
                conveyanceReferenceNumber.setS(leg.getConveyanceReferenceNumber());
                map.put("Conveyance Reference Number", conveyanceReferenceNumber);

                AttributeValue stageType = new AttributeValue();
                stageType.setS(leg.getStageType());
                map.put("Stage Type", stageType);

                AttributeValue mode = new AttributeValue();
                mode.setS(leg.getMode());
                map.put("Mode", mode);

                AttributeValue means = new AttributeValue();
                means.setS(leg.getMeans());
                map.put("Means", means);

                AttributeValue departure = new AttributeValue();
                Map<String, AttributeValue> departureMap = new HashMap<>();
                AttributeValue departureUnlocCode = new AttributeValue();
                departureUnlocCode.setS(leg.getDeparture().getUnlocCode());
                departureMap.put("Unloc Code", departureUnlocCode);

                AttributeValue departureCityName = new AttributeValue();
                departureCityName.setS(leg.getDeparture().getCityName());
                departureMap.put("City Name", departureCityName);

                AttributeValue departureCountryName = new AttributeValue();
                departureCountryName.setS(leg.getDeparture().getCountryName());
                departureMap.put("Country Name", departureCountryName);

                AttributeValue departureEstimatedTime = new AttributeValue();
                departureEstimatedTime.setS(leg.getDeparture().getEstimatedTime());
                departureMap.put("Estimated Time", departureEstimatedTime);
                departure.setM(departureMap);
                map.put("Departure", departure);

                AttributeValue arrival = new AttributeValue();
                Map<String, AttributeValue> arrivalMap = new HashMap<>();
                AttributeValue arrivalUnlocCode = new AttributeValue();
                arrivalUnlocCode.setS(leg.getArrival().getUnlocCode());
                arrivalMap.put("Unloc Code", arrivalUnlocCode);

                AttributeValue arrivalCityName = new AttributeValue();
                arrivalCityName.setS(leg.getArrival().getCityName());
                arrivalMap.put("City Name", arrivalCityName);

                AttributeValue arrivalCountryName = new AttributeValue();
                arrivalCountryName.setS(leg.getArrival().getCountryName());
                arrivalMap.put("Country Name", arrivalCountryName);

                AttributeValue arrivalEstimatedTime = new AttributeValue();
                arrivalEstimatedTime.setS(leg.getArrival().getEstimatedTime());
                arrivalMap.put("Estimated Time", arrivalEstimatedTime);
                arrival.setM(arrivalMap);
                map.put("Arrival", arrival);
                mapAttribute.setM(map);
                mapList.add(mapAttribute);
            });
            legs.setL(mapList);
            ddbMap.put("Legs", legs);

            AttributeValue containers = new AttributeValue();
            List<Container> containerList = booking.getContainers();
            List<AttributeValue> containerMapList = new ArrayList<>();
            containerList.forEach(container -> {
                AttributeValue mapAttribute = new AttributeValue();
                Map<String, AttributeValue> map = new HashMap<>();
                AttributeValue containerNumber = new AttributeValue();
                containerNumber.setS(container.getContainerNumber());
                map.put("Container Number", containerNumber);

                AttributeValue containerProfileCode = new AttributeValue();
                containerProfileCode.setS(container.getContainerProfileCode());
                map.put("Container Profile Code", containerProfileCode);

                mapAttribute.setM(map);
                containerMapList.add(mapAttribute);
            });
            containers.setL(containerMapList);
            ddbMap.put("Containers", containers);

            AttributeValue cargos = new AttributeValue();
            List<Cargo> cargoList = booking.getCargos();
            List<AttributeValue> cargoMapList = new ArrayList<>();
            cargoList.forEach(cargo -> {
                AttributeValue mapAttribute = new AttributeValue();
                Map<String, AttributeValue> map = new HashMap<>();
                AttributeValue packageCount = new AttributeValue();
                packageCount.setS(cargo.getPackageCount());
                map.put("Package Count", packageCount);

                AttributeValue packageType = new AttributeValue();
                packageType.setS(cargo.getPackageType());
                map.put("Package Type", packageType);

                AttributeValue description = new AttributeValue();
                description.setS(cargo.getDescription());
                map.put("Description", description);

                mapAttribute.setM(map);
                cargoMapList.add(mapAttribute);
            });
            cargos.setL(cargoMapList);
            ddbMap.put("Cargos", cargos);

            DynamoDBItemWritable item = new DynamoDBItemWritable();
            item.setItem(ddbMap);

            return new Tuple2<>(new Text(""), item);
        });

        javaBookingPairRDD.saveAsHadoopDataset(jobConf);
    }
}
