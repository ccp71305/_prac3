package com.inttra.mercury.booking.flow;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.service.BookingResult;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;

import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
public class FlowTest extends AbstractIntegrationTest {
	
	private static final Logger logger = LoggerFactory.getLogger(FlowTest.class);
	
	private static final ObjectMapper objectMapper = new ObjectMapper(new YAMLFactory());
	
	@Getter
	private String name;
	
	private FlowConfig config;
	
	@Getter
	private String inttraReferenceNumber;
	
	public FlowTest(String config) throws JsonMappingException, IOException {
		Path path = Paths.get(config);
		this.name = String.valueOf(path.getName(path.getNameCount() - 2));
		this.config = objectMapper.readValue(TestSupport.getResource(config), FlowConfig.class);
	}
	
	@Override
	public String toString() {
		return name;
	}
	
	@Test(enabled = false, groups = { "integration" })
	public void doTest() throws Exception {

		List<FlowStep<?>> steps = config.getSteps()
				.stream()
				.map(x -> FlowStep.factory(this, x))
				.collect(Collectors.toList());
		
		for (FlowStep<?> step : steps) {
			step.doStep();
		}
		
	}
	
	FlowDefaults getDefaults() {
		return config.getDefaults();
	}
	
	public boolean isEnabled() {
		return config.isEnabled();
	}
	
	void updateInttraReferenceNumber(BookingResult result) {
		if (inttraReferenceNumber == null || !inttraReferenceNumber.equals(result.getBooking().getInttraReferenceNumber())) {
			inttraReferenceNumber = result.getBooking().getInttraReferenceNumber();
			logger.info(String.format("INTTRA reference for this booking is %s", inttraReferenceNumber));
		}
	}
	
	String getCarrierReferenceNumber() {
		return config.getDefaults().getCarrierReferenceNumber();
	}
	
	String getShipperReferenceNumber() {
		return config.getDefaults().getShipperReferenceNumber(); 
	}
	
	String getShipmentId() {
		return config.getDefaults().getShipmentId();
	}
	
}
