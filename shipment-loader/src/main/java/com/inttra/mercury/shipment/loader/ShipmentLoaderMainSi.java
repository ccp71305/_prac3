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

import java.time.LocalDate;
import java.util.*;

import org.apache.spark.sql.*;
import org.apache.spark.storage.StorageLevel;
import scala.Tuple2;

import java.io.Serializable;

import static org.apache.spark.sql.functions.col;

@Slf4j
public class ShipmentLoaderMainSi implements Serializable {

    private SparkConf sparkConf;
    private ShipmentLoaderConfig shipmentLoaderConfig;

    public ShipmentLoaderMainSi(ShipmentLoaderConfig shipmentLoaderConfig) {
        this.shipmentLoaderConfig = shipmentLoaderConfig;

        sparkConf = new SparkConf().setAppName("ShipmentLoader").setMaster("yarn");
        sparkConf.set("spark.executor.instances", shipmentLoaderConfig.getSparkConfig().getExecutorInstances());
        sparkConf.set("spark.executor.cores", shipmentLoaderConfig.getSparkConfig().getExecutorCores());
        sparkConf.set("spark.executor.memory", shipmentLoaderConfig.getSparkConfig().getExecutorMemory());
        sparkConf.set("spark.driver.memory", shipmentLoaderConfig.getSparkConfig().getDriverMemory());
        sparkConf.set("spark.driver.maxResultSize", shipmentLoaderConfig.getSparkConfig().getDriverMaxResultSize());
        sparkConf.set("spark.sql.autoBroadcastJoinThreshold", shipmentLoaderConfig.getSparkConfig().getAutoBroadcastJoinThreshold());
        sparkConf.set("spark.dynamicAllocation.enabled", shipmentLoaderConfig.getSparkConfig().getDynamicAllocation());
        sparkConf.set("yarn.nodemanager.resource.memory-mb", shipmentLoaderConfig.getSparkConfig().getYarnResourceMemory());
        sparkConf.set("yarn.nodemanager.resource.cpu-vcores", shipmentLoaderConfig.getSparkConfig().getYarnResourceCores());
    }

    public void loadShipmentData(String date) {

        String udlSi = shipmentLoaderConfig.getSiConfig().getS3BucketPathSi() + "/" + shipmentLoaderConfig.getSiConfig().getUdlSiFileName() + "_" + date + "_*";
        String udlSiReference = shipmentLoaderConfig.getSiConfig().getS3BucketPathSi() + "/" + shipmentLoaderConfig.getSiConfig().getUdlSiReferenceFileName() + "_" + date + "_*";
        String udlSiContainer = shipmentLoaderConfig.getSiConfig().getS3BucketPathSi() + "/" + shipmentLoaderConfig.getSiConfig().getUdlSiContainerFileName() + "_" + date + "_*";
        String udlSiLineItem = shipmentLoaderConfig.getSiConfig().getS3BucketPathSi() + "/" + shipmentLoaderConfig.getSiConfig().getUdlSiLineItemFileName() + "_" + date + "_*";
        String udlSiContainerLineItem = shipmentLoaderConfig.getSiConfig().getS3BucketPathSi() + "/" + shipmentLoaderConfig.getSiConfig().getUdlSiContainerLineItemFileName() + "_" + date + "_*";
        String geography = shipmentLoaderConfig.getMasterDataConfig().getS3BucketPathMasterData() + "/" + shipmentLoaderConfig.getMasterDataConfig().getGeographyFileName() + "_" + date + "_*";
        String udlCompanyLocation = shipmentLoaderConfig.getMasterDataConfig().getS3BucketPathMasterData() + "/" + shipmentLoaderConfig.getMasterDataConfig().getUdlCompanyLocationFileName() + "_" + date + "_*";

        JavaSparkContext jsc = JavaSparkContext.fromSparkContext(SparkContext.getOrCreate(sparkConf));
        SparkSession spark = SparkSession.builder().sparkContext(jsc.sc()).getOrCreate();
        log.info("Process Started");


        JobConf jobConf = new JobConf(jsc.hadoopConfiguration());
        jobConf.set("dynamodb.servicename", shipmentLoaderConfig.getDynamoConfig().getDynamoServiceName());
        jobConf.set("dynamodb.input.tableName", shipmentLoaderConfig.getDynamoConfig().getDynamoSiTableName());
        jobConf.set("dynamodb.output.tableName", shipmentLoaderConfig.getDynamoConfig().getDynamoSiTableName());
        jobConf.set("dynamodb.endpoint", shipmentLoaderConfig.getDynamoConfig().getDynamoEndpoint());
        jobConf.set("dynamodb.regionid", shipmentLoaderConfig.getDynamoConfig().getDynamoRegionId());
        jobConf.set("dynamodb.throughput.read", shipmentLoaderConfig.getDynamoConfig().getDynamoThroughputRead());
        jobConf.set("dynamodb.throughput.read.percent", shipmentLoaderConfig.getDynamoConfig().getDynamoThroughputReadPercent());
        jobConf.set("dynamodb.throughput.write", shipmentLoaderConfig.getDynamoConfig().getDynamoThroughputWrite());
        jobConf.set("dynamodb.throughput.write.percent", shipmentLoaderConfig.getDynamoConfig().getDynamoThroughputWritePercent());

        jobConf.set("mapred.output.format.class", shipmentLoaderConfig.getDynamoConfig().getMapredOutputFormat());
        jobConf.set("mapred.input.format.class", shipmentLoaderConfig.getDynamoConfig().getMapredInputFormat());
        /*Spark Code*/
        Dataset<Row> udlSiDataFrame = spark.read().option("delimiter", "|").csv(udlSi);
        Dataset<Row> truncatedUdlSiDataFrame = udlSiDataFrame.select(col("_c0"), col("_c2"), col("_c6"),
                col("_c23"), col("_c34"), col("_c36"),
                col("_c72"), col("_c73"), col("_c74"),
                col("_c75"), col("_c77"), col("_c78"),
                col("_c80"));
        Dataset<Row> finalUdlSiDataFrame = truncatedUdlSiDataFrame.toDF("udl_si_id", "original_si_id", "status_desc",
                "carrier_company_id", "source_revision_date", "move_type_desc",
                "main_pol_geo_id", "main_pod_geo_id", "main_plor_geo_id",
                "main_plod_geo_id", "main_conveyance_number", "main_transport_name",
                "transport_code");


        finalUdlSiDataFrame.persist();
        finalUdlSiDataFrame.createOrReplaceTempView("udl_si");
        finalUdlSiDataFrame.show(1);


        Dataset<Row> udlSiReferenceDataFrame = spark.read().option("delimiter", "|").csv(udlSiReference);
        Dataset<Row> truncatedUdlSiReferenceDataFrame = udlSiReferenceDataFrame.select(col("_c1"), col("_c6"), col("_c7"));
        Dataset<Row> finalUdlSiReferenceDataFrame = truncatedUdlSiReferenceDataFrame.toDF("udl_si_id", "reference_type_desc", "value");


        finalUdlSiReferenceDataFrame.persist();
        finalUdlSiReferenceDataFrame.createOrReplaceTempView("udl_si_reference");
        finalUdlSiReferenceDataFrame.show(1);

        Dataset<Row> udlSiContainerDataFrame = spark.read().option("delimiter", "|").csv(udlSiContainer);
        Dataset<Row> truncatedUdlSiContainerDataFrame = udlSiContainerDataFrame.select(col("_c0"), col("_c1"), col("_c5"),
                col("_c7"));
        Dataset<Row> finalUdlSiContainerDataFrame = truncatedUdlSiContainerDataFrame.toDF("udl_si_container_id", "udl_si_id", "container_profile_code",
                "container_number");


        finalUdlSiContainerDataFrame.persist();
        finalUdlSiContainerDataFrame.createOrReplaceTempView("udl_si_container");
        finalUdlSiContainerDataFrame.show(1);

        Dataset<Row> udlSiLineItemDataFrame = spark.read().option("delimiter", "|").csv(udlSiLineItem);
        Dataset<Row> truncatedUdlSiLineItemDataFrame = udlSiLineItemDataFrame.select(col("_c0"), col("_c11"), col("_c30"));
        Dataset<Row> finalUdlSiLineItemDataFrame = truncatedUdlSiLineItemDataFrame.toDF("udl_si_line_item_id", "package_type_description", "adjusted_cargo_description");


        finalUdlSiLineItemDataFrame.persist();
        finalUdlSiLineItemDataFrame.createOrReplaceTempView("udl_si_line_item");
        finalUdlSiLineItemDataFrame.show(1);

        Dataset<Row> udlSiContainerLineItemDataFrame = spark.read().option("delimiter", "|").csv(udlSiContainerLineItem);
        Dataset<Row> truncatedUdlSiContainerLineItemDataFrame = udlSiContainerLineItemDataFrame.select(col("_c1"), col("_c2"), col("_c9"));
        Dataset<Row> finalUdlSiContainerLineItemDataFrame = truncatedUdlSiContainerLineItemDataFrame.toDF("udl_si_line_item_id", "udl_si_container_id", "package_count");


        finalUdlSiContainerLineItemDataFrame.persist();
        finalUdlSiContainerLineItemDataFrame.createOrReplaceTempView("udl_si_container_line_item");
        finalUdlSiContainerLineItemDataFrame.show(1);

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

        Dataset<Row> siDataFrame = spark.sql(ShipmentLoaderSqlStatements.JOIN_SI.getSql());
        Dataset<Row> modifiedSiDataFrame = siDataFrame.na().fill("null");
        finalUdlSiDataFrame.unpersist();
        finalUdlSiReferenceDataFrame.unpersist();
        finalUdlSiContainerDataFrame.unpersist();
        finalUdlSiLineItemDataFrame.unpersist();
        finalUdlSiContainerLineItemDataFrame.unpersist();
        finalGeographyDataFrame.unpersist();
        finalUdlCompanyLocationDataFrame.unpersist();
        modifiedSiDataFrame.persist();
        modifiedSiDataFrame.show(1);


        log.info("----------------------------JOIN COMPLETED------------------------------------");


        JavaRDD<Row> javaRDD = modifiedSiDataFrame.javaRDD();


        JavaRDD<Row> repartitionedRDD = javaRDD.repartition(200);

        JavaPairRDD<String, Si> javaPairRDD = repartitionedRDD.mapToPair(row -> {
            String key = row.getAs("original_si_id");
            Si si = new Si();
            si.setBlNumber(row.getAs("bl_number"));
            si.setOriginalSiId(row.getAs("original_si_id"));
            si.setSource("SI");
            si.setCarrierId(row.getAs("carrier_id"));
            si.setCarrierName(row.getAs("carrier_name"));
            si.setMoveType(row.getAs("move_type"));
            si.setOcbnNumber(row.getAs("ocbn_number"));
            si.setVersionDate(row.getAs("version_date"));
            si.setCurrentStatus(row.getAs("current_status"));
            SiPort placeOfReceipt = new SiPort();
            placeOfReceipt.setUnlocCode(row.getAs("plor_un_locode"));
            placeOfReceipt.setCityName(row.getAs("plor_city_name"));
            placeOfReceipt.setCountryName(row.getAs("plor_country_name"));
            si.setPlaceOfReceipt(placeOfReceipt);
            SiPort placeOfDelivery = new SiPort();
            placeOfDelivery.setUnlocCode(row.getAs("plod_un_locode"));
            placeOfDelivery.setCityName(row.getAs("plod_city_name"));
            placeOfDelivery.setCountryName(row.getAs("plod_country_name"));
            si.setPlaceOfDelivery(placeOfDelivery);
            SiLeg leg = new SiLeg();
            leg.setTransportName(row.getAs("transport_name"));
            leg.setLloydsNumber(row.getAs("lloyds_number"));
            leg.setConveyanceReferenceNumber(row.getAs("conveyance_reference_number"));
            SiPort departure = new SiPort();
            departure.setUnlocCode(row.getAs("departure_un_locode"));
            departure.setCityName(row.getAs("departure_city_name"));
            departure.setCountryName(row.getAs("departure_country_name"));
            leg.setDeparture(departure);
            SiPort arrival = new SiPort();
            arrival.setUnlocCode(row.getAs("arrival_un_locode"));
            arrival.setCityName(row.getAs("arrival_city_name"));
            arrival.setCountryName(row.getAs("arrival_country_name"));
            leg.setArrival(arrival);
            si.setLegs(Sets.newHashSet(leg));
            SiContainer container = new SiContainer();
            container.setContainerNumber(row.getAs("container_number"));
            container.setContainerProfileCode(row.getAs("container_profile_code"));
            Cargo cargo = new Cargo();
            cargo.setPackageCount(row.getAs("package_count"));
            cargo.setPackageType(row.getAs("package_type"));
            cargo.setDescription(row.getAs("description"));
            container.setCargos(Sets.newHashSet(cargo));
            si.setContainers(Sets.newHashSet(container));
            return new Tuple2<>(key, si);
        });


        JavaPairRDD<String, Si> finalJavaPairRDD = javaPairRDD.reduceByKey((si1, si2) -> {
            SiLeg leg = new SiLeg();
            leg.setTransportName(si2.getLegs().iterator().next().getTransportName());
            leg.setLloydsNumber(si2.getLegs().iterator().next().getLloydsNumber());
            leg.setConveyanceReferenceNumber(si2.getLegs().iterator().next().getConveyanceReferenceNumber());
            SiPort departure = new SiPort();
            departure.setUnlocCode(si2.getLegs().iterator().next().getDeparture().getUnlocCode());
            departure.setCityName(si2.getLegs().iterator().next().getDeparture().getCityName());
            departure.setCountryName(si2.getLegs().iterator().next().getDeparture().getCountryName());
            leg.setDeparture(departure);
            SiPort arrival = new SiPort();
            arrival.setUnlocCode(si2.getLegs().iterator().next().getArrival().getUnlocCode());
            arrival.setCityName(si2.getLegs().iterator().next().getArrival().getCityName());
            arrival.setCountryName(si2.getLegs().iterator().next().getArrival().getCountryName());
            leg.setArrival(arrival);
            Set<SiLeg> legSet = si1.getLegs();
            legSet.add(leg);
            si1.setLegs(legSet);
            SiContainer container = new SiContainer();
            container.setContainerNumber(si2.getContainers().iterator().next().getContainerNumber());
            container.setContainerProfileCode(si2.getContainers().iterator().next().getContainerProfileCode());
            Cargo cargo = new Cargo();
            cargo.setPackageCount(si2.getContainers().iterator().next().getCargos().iterator().next().getPackageCount());
            cargo.setPackageType(si2.getContainers().iterator().next().getCargos().iterator().next().getPackageType());
            cargo.setDescription(si2.getContainers().iterator().next().getCargos().iterator().next().getDescription());
            Set<SiContainer> containerSet = si1.getContainers();
            boolean flag = false;
            for (SiContainer container1 : containerSet) {
                if (container1.getContainerNumber().equalsIgnoreCase(container.getContainerNumber())) {
                    containerSet.remove(container1);
                    Set<Cargo> cargoSet = container1.getCargos();
                    cargoSet.add(cargo);
                    container1.setCargos(cargoSet);
                    containerSet.add(container1);
                    flag = true;
                    break;
                }
            }
            if (!flag) {
                container.setCargos(Sets.newHashSet(cargo));
                containerSet.add(container);
            }
            si1.setContainers(containerSet);
            return si1;
        });


        log.info("------------------------------------------------Si RDD Created-------------------------");


        JavaPairRDD<Text, DynamoDBItemWritable> javaSiPairRDD = finalJavaPairRDD.map(si -> {
            HashMap<String, AttributeValue> ddbMap = new HashMap<>();

            AttributeValue hashKey = new AttributeValue();
            hashKey.setS(si._2.getCarrierId() + "|" + si._2.getBlNumber() + "|" + si._2.getOriginalSiId());
            ddbMap.put("hashKey", hashKey);

            AttributeValue inttraCompanyIdBillOfLading = new AttributeValue();
            inttraCompanyIdBillOfLading.setS(si._2.getCarrierId() + "|" + si._2.getBlNumber());
            if (!inttraCompanyIdBillOfLading.getS().equalsIgnoreCase("null"))
                ddbMap.put("inttraCompanyIdBillOfLading", inttraCompanyIdBillOfLading);


            AttributeValue originalSiId = new AttributeValue();
            originalSiId.setS(si._2.getOriginalSiId());
            if (!originalSiId.getS().equalsIgnoreCase("null"))
                ddbMap.put("originalSiId", originalSiId);

            AttributeValue blNumber = new AttributeValue();
            blNumber.setS(si._2.getBlNumber());
            if (!blNumber.getS().equalsIgnoreCase("null"))
                ddbMap.put("billOfLadingNumber", blNumber);

            AttributeValue source = new AttributeValue();
            source.setS(si._2.getSource());
            if (!source.getS().equalsIgnoreCase("null"))
                ddbMap.put("source", source);

            AttributeValue carrierId = new AttributeValue();
            carrierId.setS(si._2.getCarrierId());
            if (!carrierId.getS().equalsIgnoreCase("null"))
                ddbMap.put("inttraCompanyId", carrierId);

            AttributeValue carrierName = new AttributeValue();
            carrierName.setS(si._2.getCarrierName());
            if (!carrierName.getS().equalsIgnoreCase("null"))
                ddbMap.put("carrierName", carrierName);

            AttributeValue moveType = new AttributeValue();
            moveType.setS(si._2.getMoveType());
            if (!moveType.getS().equalsIgnoreCase("null"))
                ddbMap.put("moveType", moveType);

            AttributeValue ocbnNumber = new AttributeValue();
            ocbnNumber.setS(si._2.getOcbnNumber());
            if (!ocbnNumber.getS().equalsIgnoreCase("null"))
                ddbMap.put("ocbnNumber", ocbnNumber);


            AttributeValue versionDate = new AttributeValue();
            versionDate.setS(si._2.getVersionDate());
            if (!versionDate.getS().equalsIgnoreCase("null"))
                ddbMap.put("versionDate", versionDate);

            AttributeValue currentStatus = new AttributeValue();
            currentStatus.setS(si._2.getCurrentStatus());
            if (!currentStatus.getS().equalsIgnoreCase("null"))
                ddbMap.put("currentStatus", currentStatus);

            AttributeValue placeOfReceipt = new AttributeValue();
            Map<String, AttributeValue> placeOfReceiptMap = new HashMap<>();
            AttributeValue placeOfReceiptUnlocCode = new AttributeValue();
            placeOfReceiptUnlocCode.setS(si._2.getPlaceOfReceipt().getUnlocCode());
            if (!placeOfReceiptUnlocCode.getS().equalsIgnoreCase("null"))
                placeOfReceiptMap.put("unlocCode", placeOfReceiptUnlocCode);

            AttributeValue placeOfReceiptCityName = new AttributeValue();
            placeOfReceiptCityName.setS(si._2.getPlaceOfReceipt().getCityName());
            if (!placeOfReceiptCityName.getS().equalsIgnoreCase("null"))
                placeOfReceiptMap.put("cityName", placeOfReceiptCityName);

            AttributeValue placeOfReceiptCountryName = new AttributeValue();
            placeOfReceiptCountryName.setS(si._2.getPlaceOfReceipt().getCountryName());
            if (!placeOfReceiptCountryName.getS().equalsIgnoreCase("null"))
                placeOfReceiptMap.put("countryName", placeOfReceiptCountryName);

            placeOfReceipt.setM(placeOfReceiptMap);
            ddbMap.put("placeOfReceipt", placeOfReceipt);

            AttributeValue placeOfDelivery = new AttributeValue();
            Map<String, AttributeValue> placeOfDeliveryMap = new HashMap<>();
            AttributeValue placeOfDeliveryUnlocCode = new AttributeValue();
            placeOfDeliveryUnlocCode.setS(si._2.getPlaceOfDelivery().getUnlocCode());
            if (!placeOfDeliveryUnlocCode.getS().equalsIgnoreCase("null"))
                placeOfDeliveryMap.put("unlocCode", placeOfDeliveryUnlocCode);

            AttributeValue placeOfDeliveryCityName = new AttributeValue();
            placeOfDeliveryCityName.setS(si._2.getPlaceOfDelivery().getCityName());
            if (!placeOfDeliveryCityName.getS().equalsIgnoreCase("null"))
                placeOfDeliveryMap.put("cityName", placeOfDeliveryCityName);

            AttributeValue placeOfDeliveryCountryName = new AttributeValue();
            placeOfDeliveryCountryName.setS(si._2.getPlaceOfDelivery().getCountryName());
            if (!placeOfDeliveryCountryName.getS().equalsIgnoreCase("null"))
                placeOfDeliveryMap.put("countryName", placeOfDeliveryCountryName);

            placeOfDelivery.setM(placeOfDeliveryMap);
            ddbMap.put("placeOfDelivery", placeOfDelivery);

            AttributeValue legs = new AttributeValue();
            Set<SiLeg> legSet = si._2.getLegs();
            List<AttributeValue> mapList = new ArrayList<>();
            legSet.forEach(leg -> {
                AttributeValue mapAttribute = new AttributeValue();
                Map<String, AttributeValue> map = new HashMap<>();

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

                arrival.setM(arrivalMap);
                map.put("arrival", arrival);
                mapAttribute.setM(map);
                mapList.add(mapAttribute);
            });
            legs.setL(mapList);
            ddbMap.put("legs", legs);

            AttributeValue containers = new AttributeValue();
            Set<SiContainer> containerSet = si._2.getContainers();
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

                AttributeValue cargos = new AttributeValue();
                Set<Cargo> cargoSet = container.getCargos();
                List<AttributeValue> cargoMapList = new ArrayList<>();
                cargoSet.forEach(cargo -> {
                    AttributeValue mapAttributeCargo = new AttributeValue();
                    Map<String, AttributeValue> mapCargo = new HashMap<>();
                    AttributeValue packageCount = new AttributeValue();
                    packageCount.setS(cargo.getPackageCount());
                    if (!packageCount.getS().equalsIgnoreCase("null"))
                        mapCargo.put("packageCount", packageCount);

                    AttributeValue packageType = new AttributeValue();
                    packageType.setS(cargo.getPackageType());
                    if (!packageType.getS().equalsIgnoreCase("null"))
                        mapCargo.put("packageType", packageType);

                    AttributeValue description = new AttributeValue();
                    description.setS(cargo.getDescription());
                    if (!description.getS().equalsIgnoreCase("null"))
                        mapCargo.put("description", description);

                    mapAttributeCargo.setM(mapCargo);
                    cargoMapList.add(mapAttributeCargo);
                });
                cargos.setL(cargoMapList);

                map.put("cargos", cargos);
                mapAttribute.setM(map);
                containerMapList.add(mapAttribute);
            });
            containers.setL(containerMapList);
            ddbMap.put("containers", containers);


            DynamoDBItemWritable item = new DynamoDBItemWritable();
            item.setItem(ddbMap);

            return item;
        }).mapToPair(item -> {
            return new Tuple2<>(new Text(""), item);
        });
        log.info("------------------------------------------------Write Started-------------------------");


        javaSiPairRDD.saveAsHadoopDataset(jobConf);

        JavaRDD emptyRDD = jsc.emptyRDD();
        emptyRDD.repartition(1).saveAsTextFile(shipmentLoaderConfig.getLogConfig().getS3BucketPathLog() + "/" + "Process_Completed_" + date + "_" + LocalDate.now());
    }
}
