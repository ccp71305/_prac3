package com.inttra.mercury.booking.flow;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.service.BookingResult;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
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
	
	@Getter
	private String carrierReferenceNumber;
	
	@Getter
	private String originalInttraReferenceNumber;
	
	@Getter
	private InttraPrincipal createdBy;
	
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
		Booking booking = result.getBooking();
		if (booking != null) {
			String resultInttraReferenceNumber = result.getBooking().getInttraReferenceNumber();
			if (inttraReferenceNumber == null || !inttraReferenceNumber.equals(resultInttraReferenceNumber)) {
				inttraReferenceNumber = resultInttraReferenceNumber;
				logger.info(String.format("INTTRA reference for this booking is %s", inttraReferenceNumber));
			}
			String resultOriginalInttraReferenceNumber = result.getBooking().getOriginalInttraReferenceNumber();
			if (originalInttraReferenceNumber == null || !originalInttraReferenceNumber.equals(resultOriginalInttraReferenceNumber)) {
				originalInttraReferenceNumber = resultOriginalInttraReferenceNumber;
				logger.info(String.format("Original INTTRA reference for this booking was %s", originalInttraReferenceNumber));
			}
		}
	}
	
	void updateCarrierReferenceNumber(BookingResult result) {
		Booking booking = result.getBooking();
		if (booking != null) {
			String resultCarrierReferenceNumber = booking.getCarrierReferenceNumber();
			if (!StringUtils.isBlank(resultCarrierReferenceNumber)) {
				carrierReferenceNumber = resultCarrierReferenceNumber;
				logger.info(String.format("Carrier reference for this booking is %s", resultCarrierReferenceNumber));
			}
		}
	}
	
	void updateCreatedBy(InttraPrincipal actor) {
		if (createdBy == null) {
			createdBy = actor;
			logger.info(String.format("createdBy for this booking is %s", actor.calcFullName()));
		}
	}
	
}
