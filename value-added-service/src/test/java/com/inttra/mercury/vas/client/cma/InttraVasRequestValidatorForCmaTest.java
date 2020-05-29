package com.inttra.mercury.vas.client.cma;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.vas.model.inttra.Container;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.model.inttra.constants.Locale;
import com.inttra.mercury.vas.networkservices.container.ContainerTypeClient;
import com.inttra.mercury.vas.networkservices.container.model.ContainerType;
import com.inttra.mercury.vas.networkservices.geography.GeographyClient;
import com.inttra.mercury.vas.networkservices.geography.model.Geography;
import com.inttra.mercury.vas.networkservices.hscode.HSCodeClient;
import com.inttra.mercury.vas.networkservices.hscode.model.HSCode;
import com.inttra.mercury.vas.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.vas.validators.InttraValueAddedServiceRequestValidatorForCma;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import java.util.ArrayList;
import java.util.List;

import static com.inttra.mercury.vas.TestUtil.createInttraVasRequest;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class InttraVasRequestValidatorForCmaTest {
    @Mocked
    private NetworkParticipantClient networkParticipantClient;

    @Mocked
    private GeographyClient geographyClient;

    @Mocked
    private ContainerTypeClient containerTypeClient;

    @Mocked
    private HSCodeClient hsCodeClient;

    private InttraValueAddedServiceRequestValidatorForCma inttraVasRequestValidatorForCma;
    @Before
    public void setUp() throws Exception {
        inttraVasRequestValidatorForCma = new InttraValueAddedServiceRequestValidatorForCma(
                networkParticipantClient,
                geographyClient,
                containerTypeClient,
                hsCodeClient);
    }

    @Test
    public void validateNullRequest() {
        ValueAddedServiceRequest inttraValueAddedServiceRequest = null;
        InttraPrincipal actor = new InttraPrincipal();
        try {
            inttraVasRequestValidatorForCma.validate(inttraValueAddedServiceRequest, actor);
        } catch(WebApplicationException e) {
            assertEquals("INTTRA VAS Request cannot be null", e.getMessage());
        }
    }

    @Test
    public void validateNullScac() {
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest(null);
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraValueAddedServiceRequest.getContainers().get(0);
        try {
            new Expectations() {{
                geographyClient.getLocationByUncode(inttraValueAddedServiceRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraValueAddedServiceRequest, actor);
        } catch(WebApplicationException e) {
            assertEquals("SCAC was not provided", e.getMessage());
        }
    }

    @Test
    public void validateInvalidScac() {
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("scac");
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraValueAddedServiceRequest.getContainers().get(0);
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraValueAddedServiceRequest.getScacCode());
                result = false;

                geographyClient.getLocationByUncode(inttraValueAddedServiceRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraValueAddedServiceRequest, actor);
        } catch(WebApplicationException e) {
            assertEquals(String.format("SCAC value '%s' is invalid", inttraValueAddedServiceRequest.getScacCode()), e.getMessage());
        }
    }

    @Test
    public void validateInvalidPlaceOfReceipt() {
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("scac");
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraValueAddedServiceRequest.getContainers().get(0);
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraValueAddedServiceRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraValueAddedServiceRequest.getPlaceOfReceipt());
                result = null;

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraValueAddedServiceRequest, actor);
        } catch(WebApplicationException e) {
            assertEquals(String.format("%s has an invalid value '%s'", "Place Of Receipt", inttraValueAddedServiceRequest.getPlaceOfReceipt()), e.getMessage());
        }
    }

    @Test
    public void validateInvalidMoveType() {
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("scac");
        InttraPrincipal actor = new InttraPrincipal();
        inttraValueAddedServiceRequest.setMovementType("bad");
        Container container = inttraValueAddedServiceRequest.getContainers().get(0);
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraValueAddedServiceRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraValueAddedServiceRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraValueAddedServiceRequest, actor);
        } catch(WebApplicationException e) {
            assertEquals(String.format("Movement Type value '%s' is invalid or missing", inttraValueAddedServiceRequest.getMovementType()), e.getMessage());
        }
    }

    @Test
    public void validateInvalidHaulageType() {
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("scac");
        InttraPrincipal actor = new InttraPrincipal();
        inttraValueAddedServiceRequest.setHaulage("bad");
        Container container = inttraValueAddedServiceRequest.getContainers().get(0);
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraValueAddedServiceRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraValueAddedServiceRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraValueAddedServiceRequest, actor);
        } catch(WebApplicationException e) {
            assertEquals(String.format("Haulage value '%s' is invalid or missing", inttraValueAddedServiceRequest.getHaulage()), e.getMessage());
        }
    }

    @Test
    public void validateNullDepartureDate() {
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("scac");
        InttraPrincipal actor = new InttraPrincipal();
        inttraValueAddedServiceRequest.setDepartureDate(null);
        Container container = inttraValueAddedServiceRequest.getContainers().get(0);
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraValueAddedServiceRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraValueAddedServiceRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraValueAddedServiceRequest, actor);
        } catch(WebApplicationException e) {
            assertEquals("Departure Date is required", e.getMessage());
        }
    }

    @Test
    public void validateInvalidDepartureDate() {
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("scac");
        InttraPrincipal actor = new InttraPrincipal();
        inttraValueAddedServiceRequest.setDepartureDate("2020-50-50");
        Container container = inttraValueAddedServiceRequest.getContainers().get(0);
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraValueAddedServiceRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraValueAddedServiceRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraValueAddedServiceRequest, actor);
        } catch(WebApplicationException e) {
            assertTrue(e.getMessage().contains(String.format("Departure Date value '%s' is invalid due to", inttraValueAddedServiceRequest.getDepartureDate())));
        }
    }

    @Test
    public void validateValidLocale() {
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("scac");
        User actor = new User();
        actor.setPreferredLanguage("pt");
        inttraValueAddedServiceRequest.setLocale(null);
        Container container = inttraValueAddedServiceRequest.getContainers().get(0);
        new Expectations() {{
            networkParticipantClient.isScacCodeValid(inttraValueAddedServiceRequest.getScacCode());
            result = true;

            geographyClient.getLocationByUncode(inttraValueAddedServiceRequest.getPlaceOfReceipt());
            result = new Geography();

            containerTypeClient.getContainerType(container.getIsoCode());
            result = new ContainerType();

            hsCodeClient.getHSCode(container.getHsCode());
            result = new HSCode();
        }};
        inttraVasRequestValidatorForCma.validate(inttraValueAddedServiceRequest, actor);
        assertEquals(inttraValueAddedServiceRequest.getLocale(), Locale.PT.name());
    }

    @Test
    public void validateInvalidLocale() {
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("scac");
        User actor = new User();
        actor.setPreferredLanguage("xxpt");
        inttraValueAddedServiceRequest.setLocale(null);
        Container container = inttraValueAddedServiceRequest.getContainers().get(0);
        new Expectations() {{
            networkParticipantClient.isScacCodeValid(inttraValueAddedServiceRequest.getScacCode());
            result = true;

            geographyClient.getLocationByUncode(inttraValueAddedServiceRequest.getPlaceOfReceipt());
            result = new Geography();

            containerTypeClient.getContainerType(container.getIsoCode());
            result = new ContainerType();

            hsCodeClient.getHSCode(container.getHsCode());
            result = new HSCode();
        }};
        inttraVasRequestValidatorForCma.validate(inttraValueAddedServiceRequest, actor);
        assertEquals(inttraValueAddedServiceRequest.getLocale(), Locale.EN.name());
    }

    @Test
    public void validateNullListContainers() {
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("scac");
        InttraPrincipal actor = new InttraPrincipal();
        inttraValueAddedServiceRequest.setContainers(null);
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraValueAddedServiceRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraValueAddedServiceRequest.getPlaceOfReceipt());
                result = new Geography();
            }};
            inttraVasRequestValidatorForCma.validate(inttraValueAddedServiceRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals("At least one container is required", e.getMessage());
        }
    }

    @Test
    public void validateListWithNullContainers() {
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("scac");
        InttraPrincipal actor = new InttraPrincipal();
        List<Container> containers = new ArrayList<>();
        containers.add(null);
        inttraValueAddedServiceRequest.setContainers(containers);
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraValueAddedServiceRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraValueAddedServiceRequest.getPlaceOfReceipt());
                result = new Geography();
            }};
            inttraVasRequestValidatorForCma.validate(inttraValueAddedServiceRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals("At least one container is required", e.getMessage());
        }
    }

    @Test
    public void validateEmptyContainerType() {
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("scac");
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraValueAddedServiceRequest.getContainers().get(0);
        container.setIsoCode("");
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraValueAddedServiceRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraValueAddedServiceRequest.getPlaceOfReceipt());
                result = new Geography();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraValueAddedServiceRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(String.format("Container %d: Missing ISO Container Code", 1), e.getMessage());
        }
    }

    @Test
    public void validateInvalidContainerType() {
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("scac");
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraValueAddedServiceRequest.getContainers().get(0);
        container.setIsoCode("bad");
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraValueAddedServiceRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraValueAddedServiceRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = null;

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraValueAddedServiceRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(String.format("Container %d: Container Type '%s' is invalid or missing", 1, container.getIsoCode()), e.getMessage());
        }
    }

    @Test
    public void validateNullContainerQuantity() {
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("scac");
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraValueAddedServiceRequest.getContainers().get(0);
        container.setQuantity(null);
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraValueAddedServiceRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraValueAddedServiceRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraValueAddedServiceRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(String.format("Container %d: A quantity is required", 1), e.getMessage());
        }
    }

    @Test
    public void validateZeroContainerQuantity() {
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("scac");
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraValueAddedServiceRequest.getContainers().get(0);
        container.setQuantity(0);
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraValueAddedServiceRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraValueAddedServiceRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraValueAddedServiceRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(String.format("Container %d: Has invalid quantity '%s'", 1, container.getQuantity()), e.getMessage());
        }
    }

    @Test
    public void validateInvalidHsCode() {
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("scac");
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraValueAddedServiceRequest.getContainers().get(0);
        container.setHsCode("bad");
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraValueAddedServiceRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraValueAddedServiceRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = null;
            }};
            inttraVasRequestValidatorForCma.validate(inttraValueAddedServiceRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(String.format("Container %d: HS Code '%s' is invalid or missing", 1, container.getHsCode()), e.getMessage());
        }
    }

    @Test
    public void validateInvalidWeight() {
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("scac");
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraValueAddedServiceRequest.getContainers().get(0);
        container.setTotalNetWeight(0.0);
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraValueAddedServiceRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraValueAddedServiceRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraValueAddedServiceRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(String.format("Container %d: Total Net Weight '%s' is invalid or missing", 1, container.getTotalNetWeight()), e.getMessage());
        }
    }

    @Test
    public void validateInvalidWeightUom() {
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("scac");
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraValueAddedServiceRequest.getContainers().get(0);
        container.setTotalNetWeightUom("bad");
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraValueAddedServiceRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraValueAddedServiceRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraValueAddedServiceRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(String.format("Container %d: Has invalid Total Net Weight UOM '%s'", 1, container.getTotalNetWeightUom()), e.getMessage());
        }
    }

    @Test
    public void validateInvalidVolume() {
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("scac");
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraValueAddedServiceRequest.getContainers().get(0);
        container.setTotalVolume(0.0);
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraValueAddedServiceRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraValueAddedServiceRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraValueAddedServiceRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(String.format("Container %d: Has an invalid Total Volume '%s'", 1, container.getTotalVolume()), e.getMessage());
        }
    }

    @Test
    public void validateInvalidVolumeUom() {
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("scac");
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraValueAddedServiceRequest.getContainers().get(0);
        container.setTotalVolumeUom("bad");
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraValueAddedServiceRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraValueAddedServiceRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraValueAddedServiceRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(String.format("Container %d: Has invalid Total Volume UOM '%s'", 1, container.getTotalVolumeUom()), e.getMessage());
        }
    }

    @Test
    public void multipleFailures() {
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("scac");
        inttraValueAddedServiceRequest.setDepartureDate("bad");
        inttraValueAddedServiceRequest.setHaulage("bad");
        inttraValueAddedServiceRequest.setMovementType("bad");
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraValueAddedServiceRequest.getContainers().get(0);
        container.setQuantity(-1);
        container.setTotalNetWeight(0.0);
        container.setTotalNetWeightUom("bad");
        container.setTotalVolume(0.0);
        container.setTotalVolumeUom("bad");
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraValueAddedServiceRequest.getScacCode());
                result = false;

                geographyClient.getLocationByUncode(inttraValueAddedServiceRequest.getPlaceOfReceipt());
                result = null;

                containerTypeClient.getContainerType(container.getIsoCode());
                result = null;

                hsCodeClient.getHSCode(container.getHsCode());
                result = null;
            }};
            inttraVasRequestValidatorForCma.validate(inttraValueAddedServiceRequest, actor);
        } catch (WebApplicationException e) {
            List<String> errors = List.of(e.getMessage().split(","));
            assertEquals(12, errors.size());
        }
    }
}

