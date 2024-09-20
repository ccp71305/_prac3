package com.inttra.mercury.booking.flow;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Factory;

import java.io.File;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class FlowTests {

	private static final Logger logger = LoggerFactory.getLogger(FlowTests.class);

	@Factory
	public Object[] factory() throws Exception {
		Set<String> configs = new HashSet<>();
		Arrays.stream(new File("src/test/resources/flow").listFiles())
				.flatMap(file -> Arrays.stream(file.listFiles()))
				.filter(internalName -> internalName.getPath().endsWith("config.yml"))
				.map(internalName -> internalName.getPath().replace("src//test//resources//", "").replace("src\\test\\resources\\",""))
				.forEach(configs::add);

		return configs.stream()
				.sorted()
				.map(x -> {
					try { 
						logger.info(String.format("Found test config %s", x));
						return new FlowTest(x); 
					} 
					catch (Exception e) { 
						logger.error(String.format("Error in test config %s: %s", x, e.getMessage()));
						throw new RuntimeException(e);
					} 
				})
				.filter(x -> x.isEnabled())
				.toArray(Object[]::new);
	}

}
