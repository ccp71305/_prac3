package com.inttra.mercury.containertracking.athena;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.containertracking.config.ContainerTrackingConfig;

import io.dropwizard.cli.ConfiguredCommand;
import io.dropwizard.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;

public class DeleteTables extends ConfiguredCommand<BookingConfig> {

	public static final Logger logger = LoggerFactory.getLogger(DeleteTables.class);
	
	public DeleteTables() {
		super("delete-athena-tables", "Delete Athena tables");
	}

	@Override
    protected void run(Bootstrap<BookingConfig> bootstrap, Namespace namespace,
                       BookingConfig bookingConfig) throws Exception {
		
		ContainerTrackingConfig containerEventsConfig = bookingConfig.getContainerEventsConfig();

		Class.forName("com.simba.athena.jdbc.Driver");
		
		Properties info = new Properties();
		info.put("AwsCredentialsProviderClass", "com.simba.athena.amazonaws.auth.DefaultAWSCredentialsProviderChain");
		
		try (Connection c = DriverManager.getConnection(String.format("jdbc:awsathena://AwsRegion=%s;S3OutputLocation=s3://%s", AthenaSupport.calcRegion(containerEventsConfig), containerEventsConfig.getTablesBucket()), info); Statement s = c.createStatement()) {
			String statement = String.format("drop database %s cascade", containerEventsConfig.getEnvironment());
			s.execute(statement);
			logger.info(statement);
		}
	}
}
