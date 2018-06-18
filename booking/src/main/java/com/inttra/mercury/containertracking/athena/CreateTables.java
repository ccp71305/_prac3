package com.inttra.mercury.containertracking.athena;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Properties;
import java.util.Scanner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.containertracking.config.ContainerTrackingConfig;

import io.dropwizard.cli.ConfiguredCommand;
import io.dropwizard.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;

public class CreateTables extends ConfiguredCommand<BookingConfig> {
	
	private static final Logger logger = LoggerFactory.getLogger(CreateTables.class);

	public CreateTables() {
		super("create-athena-tables", "Create Athena tables");
	}
	
	@Override
    protected void run(Bootstrap<BookingConfig> bootstrap, Namespace namespace,
                       BookingConfig bookingConfig) throws Exception {
		
		ContainerTrackingConfig containerEventsConfig = bookingConfig.getContainerEventsConfig();
		
		String ddl = String.format(getResourceAsString("athena/container_events.sql"),
				containerEventsConfig.getS3Bucket(),
				containerEventsConfig.getEnvironment());
		
		Class.forName("com.simba.athena.jdbc.Driver");
		
		Properties info = new Properties();
		info.put("AwsCredentialsProviderClass", "com.simba.athena.amazonaws.auth.DefaultAWSCredentialsProviderChain");
		
		try (Connection c = DriverManager.getConnection(String.format("jdbc:awsathena://AwsRegion=%s;S3OutputLocation=s3://%s", AthenaSupport.calcRegion(containerEventsConfig), containerEventsConfig.getS3Bucket()), info)) {
			String[] statements = ddl.split(";");
			for (String statement : statements) {
				if (!"".equals(statement.trim())) {
					try (Statement s = c.createStatement()){
						s.execute(statement);
						logger.info(statement);
					}
				}
			}
		}

	}
	
	@SuppressWarnings("resource")
	private String getResourceAsString(String resource) throws IOException {
		try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(resource); 
				Scanner scanner = new Scanner(inputStream).useDelimiter("\\A")) {
			return scanner.hasNext() ? scanner.next() : "";
		}
	}

}
