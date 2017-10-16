package com.inttra.mercury.booking.dao;

import org.slf4j.LoggerFactory;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;

import ch.qos.logback.classic.Level;
import net.sourceforge.argparse4j.ArgumentParsers;
import net.sourceforge.argparse4j.inf.ArgumentParser;
import net.sourceforge.argparse4j.inf.Namespace;
import net.sourceforge.argparse4j.internal.HelpScreenException;

public abstract class AbstractDynamoCommand {

	static final String getMainClassName() {
		// http://stackoverflow.com/questions/939932/how-to-determine-main-class-at-runtime-in-threaded-java-application
		StackTraceElement trace[] = Thread.currentThread().getStackTrace();
		if (trace.length > 0) {
			return trace[trace.length - 1].getClassName();
		}
		return "Unknown";
	} 

	public String getDescription() {
		return getClass().getSimpleName();
	}
	
	public ArgumentParser newArgumentParser() {
		ArgumentParser ap = ArgumentParsers.newArgumentParser(getMainClassName(), true).description(getDescription());
		ap.addArgument("-E", "--environment").help("Prefix to append to table names");
		ap.addArgument("-e", "--region-endpoint").help("Alternate region endpoint");
		ap.addArgument("-s", "--signing-region").help("Signing region, when using an alternate region endpoint");
		ap.addArgument("-v", "--verbose").help("Enable verbose logging").type(Boolean.class).setDefault(Boolean.FALSE);
		return ap;
	}
	
	public void doMain(String[] args) throws Exception {

		try {

			Namespace ns = newArgumentParser().parseArgs(args);

			// silence these noisy loggers when running from a main() entry point

			ch.qos.logback.classic.Logger apache = (ch.qos.logback.classic.Logger)LoggerFactory.getLogger("org.apache.http");
			ch.qos.logback.classic.Logger booking = (ch.qos.logback.classic.Logger)LoggerFactory.getLogger("com.inttra.mercury.booking");
			ch.qos.logback.classic.Logger aws = (ch.qos.logback.classic.Logger)LoggerFactory.getLogger("com.amazonaws");
			if (ns.getBoolean("verbose")) {
				apache.setLevel(Level.DEBUG);
				booking.setLevel(Level.DEBUG);
				aws.setLevel(Level.DEBUG);
			}
			else {
				booking.setLevel(Level.INFO);
				apache.setLevel(Level.ERROR);
				aws.setLevel(Level.ERROR);

			}

			AmazonDynamoDB client = null;
			try {
				client = DynamoSupport.newClient(ns);
				doCommand(client, ns);
			}
			finally {
				if (client != null) {
					client.shutdown();
				}
			}

		}
		catch (HelpScreenException e) {
			System.exit(-1);
		}

	}
	
	public abstract void doCommand(AmazonDynamoDB client, Namespace ns) throws Exception;

}
