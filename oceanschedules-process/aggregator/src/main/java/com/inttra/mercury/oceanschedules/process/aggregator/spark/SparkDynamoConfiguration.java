package com.inttra.mercury.oceanschedules.process.aggregator.spark;

import com.amazonaws.auth.AWSSessionCredentials;
import com.amazonaws.auth.profile.ProfileCredentialsProvider;
import org.apache.hadoop.mapred.JobConf;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaSparkContext;

public class SparkDynamoConfiguration {

    public static JobConf buildJobConf(JavaSparkContext javaSparkContext, final boolean useDefaultAWSCredentials) {

        final JobConf jobConf = new JobConf(javaSparkContext.hadoopConfiguration());
        jobConf.set("dynamodb.servicename", "dynamodb");
        jobConf.set("dynamodb.input.tableName", "inttra_int_api_schedules");
        jobConf.set("dynamodb.output.tableName", "inttra_int_api_schedules");
        jobConf.set("dynamodb.endpoint", "https://dynamodb.us-east-1.amazonaws.com");
        jobConf.set("dynamodb.regionid", "us-east-1");
        jobConf.set("mapred.output.format.class", "org.apache.hadoop.dynamodb.write.DynamoDBOutputFormat");
        jobConf.set("mapred.input.format.class", "org.apache.hadoop.dynamodb.read.DynamoDBInputFormat");
        jobConf.set("mapreduce.map.memory.mb","1024");
        jobConf.set("dynamodb.numberOfSplits", "10");

        if (useDefaultAWSCredentials) {
            ProfileCredentialsProvider profileCredentialsProvider  = new ProfileCredentialsProvider("default");
            AWSSessionCredentials sessionCredentials = (AWSSessionCredentials) profileCredentialsProvider.getCredentials();
            jobConf.set("dynamodb.awsAccessKeyId", sessionCredentials.getAWSAccessKeyId());
            jobConf.set("dynamodb.awsSecretAccessKey", sessionCredentials.getAWSSecretKey());
            jobConf.set("dynamodb.awsSessionToken",sessionCredentials.getSessionToken() );


        }
        return jobConf;
    }

    public static JavaSparkContext buildSparkContext(String application) throws ClassNotFoundException {
        SparkConf conf = new SparkConf()
                .setAppName(application)
                .registerKryoClasses(new Class<?>[]{
                        Class.forName("org.apache.hadoop.io.Text"),
                        Class.forName("org.apache.hadoop.dynamodb.DynamoDBItemWritable")
                });
        return new JavaSparkContext(conf);
    }

    public static JavaSparkContext buildLocalSparkContext(String application) throws ClassNotFoundException {
        SparkConf conf = new SparkConf()
                .setMaster("local[2]")
                .setAppName(application)
                .registerKryoClasses(new Class<?>[]{
                        Class.forName("org.apache.hadoop.io.Text"),
                        Class.forName("org.apache.hadoop.dynamodb.DynamoDBItemWritable")
                });
        return new JavaSparkContext(conf);
    }
}