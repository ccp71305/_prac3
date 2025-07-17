package com.inttra.mercury.oceanschedules.process.aggregator.util;

import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.RowFactory;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.api.java.UDF1;
import org.apache.spark.sql.types.DataTypes;
import org.apache.spark.sql.types.Metadata;
import org.apache.spark.sql.types.StructField;
import org.apache.spark.sql.types.StructType;
import scala.collection.Seq;
import scala.jdk.javaapi.CollectionConverters;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import static org.apache.spark.sql.functions.*;
import static org.apache.spark.sql.functions.col;

public class SparkMappingUtils {


    private static final String ELASTIC_DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";

    public static Dataset<Row> formatInttraScheduleDates(SparkSession sparkSession, Dataset<InttraSchedule> finalDataset) {

        StructType formattedLegSchema = new StructType(new StructField[]{
                new StructField("sequence", DataTypes.IntegerType, true, Metadata.empty()),
                new StructField("transportID", DataTypes.StringType, true, Metadata.empty()),
                new StructField("serviceName", DataTypes.StringType, true, Metadata.empty()),
                new StructField("transportType", DataTypes.StringType, true, Metadata.empty()),
                new StructField("transportName", DataTypes.StringType, true, Metadata.empty()),
                new StructField("conveyanceNumber", DataTypes.StringType, true, Metadata.empty()),
                new StructField("departureUnloc", DataTypes.StringType, true, Metadata.empty()),
                new StructField("departureLocationId", DataTypes.IntegerType, true, Metadata.empty()),
                new StructField("departurePortType", DataTypes.StringType, true, Metadata.empty()),
                new StructField("departureCityName", DataTypes.StringType, true, Metadata.empty()),
                new StructField("departureCountry", DataTypes.StringType, true, Metadata.empty()),
                new StructField("departureSubdivision", DataTypes.StringType, true, Metadata.empty()),
                new StructField("departureTerminal", DataTypes.StringType, true, Metadata.empty()),
                new StructField("departureDepartureDate", DataTypes.StringType, true, Metadata.empty()),
                new StructField("departureDepartureDateActual", DataTypes.BooleanType, true, Metadata.empty()),
                new StructField("departureArrivalDate", DataTypes.StringType, true, Metadata.empty()),
                new StructField("departureArrivalDateActual", DataTypes.BooleanType, true, Metadata.empty()),
                new StructField("arrivalUnloc", DataTypes.StringType, true, Metadata.empty()),
                new StructField("arrivalLocationId", DataTypes.IntegerType, true, Metadata.empty()),
                new StructField("arrivalPortType", DataTypes.StringType, true, Metadata.empty()),
                new StructField("arrivalCityName", DataTypes.StringType, true, Metadata.empty()),
                new StructField("arrivalCountry", DataTypes.StringType, true, Metadata.empty()),
                new StructField("arrivalSubdivision", DataTypes.StringType, true, Metadata.empty()),
                new StructField("arrivalTerminal", DataTypes.StringType, true, Metadata.empty()),
                new StructField("arrivalArrivalDate", DataTypes.StringType, true, Metadata.empty()),
                new StructField("arrivalArrivalDateActual", DataTypes.BooleanType, true, Metadata.empty()),
                new StructField("arrivalDepartureDate", DataTypes.StringType, true, Metadata.empty()),
                new StructField("arrivalDepartureDateActual", DataTypes.BooleanType, true, Metadata.empty()),
                new StructField("transshipmentIndicator", DataTypes.BooleanType, true, Metadata.empty()),
                new StructField("transitDuration", DataTypes.IntegerType, true, Metadata.empty())
        });


        UDF1<Object, List<Row>> formatLegDates = legsObj -> {
            if (legsObj == null) return null;
            List<Row> legs;
            if (legsObj instanceof Seq) {
                legs = CollectionConverters.asJava((Seq<Row>) legsObj);
            } else {
                legs = (List<Row>) legsObj;
            }
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(ELASTIC_DATE_FORMAT);
            return legs.stream().map(leg -> {
                Object[] values = new Object[30];
                values[0] = leg.getAs("sequence");
                values[1] = leg.getAs("transportID");
                values[2] = leg.getAs("serviceName");
                values[3] = leg.getAs("transportType");
                values[4] = leg.getAs("transportName");
                values[5] = leg.getAs("conveyanceNumber");
                values[6] = leg.getAs("departureUnloc");
                values[7] = leg.getAs("departureLocationId");
                values[8] = leg.getAs("departurePortType");
                values[9] = leg.getAs("departureCityName");
                values[10] = leg.getAs("departureCountry");
                values[11] = leg.getAs("departureSubdivision");
                values[12] = leg.getAs("departureTerminal");

                // Helper to format date fields
                java.util.function.Function<Object, String> formatDate = val -> {
                    if (val == null) return null;
                    if (val instanceof java.sql.Timestamp) {
                        return formatter.format(((java.sql.Timestamp) val).toLocalDateTime());
                    } else if (val instanceof LocalDateTime) {
                        return formatter.format((LocalDateTime) val);
                    } else if (val instanceof String) {
                        return (String) val;
                    } else {
                        return null;
                    }
                };

                values[13] = formatDate.apply(leg.getAs("departureDepartureDate"));
                values[14] = leg.getAs("departureDepartureDateActual");
                values[15] = formatDate.apply(leg.getAs("departureArrivalDate"));
                values[16] = leg.getAs("departureArrivalDateActual");
                values[17] = leg.getAs("arrivalUnloc");
                values[18] = leg.getAs("arrivalLocationId");
                values[19] = leg.getAs("arrivalPortType");
                values[20] = leg.getAs("arrivalCityName");
                values[21] = leg.getAs("arrivalCountry");
                values[22] = leg.getAs("arrivalSubdivision");
                values[23] = leg.getAs("arrivalTerminal");
                values[24] = formatDate.apply(leg.getAs("arrivalArrivalDate"));
                values[25] = leg.getAs("arrivalArrivalDateActual");
                values[26] = formatDate.apply(leg.getAs("arrivalDepartureDate"));
                values[27] = leg.getAs("arrivalDepartureDateActual");
                values[28] = leg.getAs("transshipmentIndicator");
                values[29] = leg.getAs("transitDuration");
                return RowFactory.create(values);
            }).collect(Collectors.toList());
        };

        sparkSession.udf().register("formatLegDates", formatLegDates, DataTypes.createArrayType(formattedLegSchema));

// Format top-level date fields
        Dataset<Row> formattedDataset = finalDataset.toDF()
                .withColumn("originDepartureDate", date_format(col("originDepartureDate"), ELASTIC_DATE_FORMAT))
                .withColumn("originArrivalDate", date_format(col("originArrivalDate"), ELASTIC_DATE_FORMAT))
                .withColumn("destinationArrivalDate", date_format(col("destinationArrivalDate"), ELASTIC_DATE_FORMAT))
                .withColumn("destinationDepartureDate", date_format(col("destinationDepartureDate"), ELASTIC_DATE_FORMAT))
                .withColumn("estimatedTerminalCutoff", date_format(col("estimatedTerminalCutoff"), ELASTIC_DATE_FORMAT))
                .withColumn("terminalCutoff", date_format(col("terminalCutoff"), ELASTIC_DATE_FORMAT))
                .withColumn("bkCutoff", date_format(col("bkCutoff"), ELASTIC_DATE_FORMAT))
                .withColumn("siCutoff", date_format(col("siCutoff"), ELASTIC_DATE_FORMAT))
                .withColumn("hazBkCutoff", date_format(col("hazBkCutoff"), ELASTIC_DATE_FORMAT))
                .withColumn("vgmCutoff", date_format(col("vgmCutoff"), ELASTIC_DATE_FORMAT))
                .withColumn("reeferCutoff", date_format(col("reeferCutoff"), ELASTIC_DATE_FORMAT))
                .withColumn("createdDate", date_format(col("createdDate"), ELASTIC_DATE_FORMAT))
                .withColumn("legs", callUDF("formatLegDates", col("legs")));
        return formattedDataset;

    }
}
