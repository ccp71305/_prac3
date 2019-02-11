package com.inttra.mercury.booking.flow;

import java.util.Set;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.reflections.Reflections;
import org.reflections.scanners.ResourcesScanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Factory;

public class FlowTests {

	private static final Logger logger = LoggerFactory.getLogger(FlowTests.class);

	@Factory
	public Object[] factory() throws Exception {
		Reflections reflections = new Reflections("flow", new ResourcesScanner());
		Set<String> configs = reflections.getResources(Pattern.compile("(.*)(config\\.yml)"));
		String filter = "flow/03_cancel_web";//System.getenv("flow");
		return configs.stream()
				.sorted()
				.filter(x -> StringUtils.isBlank(filter) ? true : x.indexOf(filter) != -1)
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
