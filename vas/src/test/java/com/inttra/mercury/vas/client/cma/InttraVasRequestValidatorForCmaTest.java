package com.inttra.mercury.vas.client.cma;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.vas.model.inttra.Container;
import com.inttra.mercury.vas.model.inttra.VasRequest;
import com.inttra.mercury.vas.model.inttra.constants.Locale;
import com.inttra.mercury.vas.networkservices.container.ContainerTypeClient;
import com.inttra.mercury.vas.networkservices.container.model.ContainerType;
import com.inttra.mercury.vas.networkservices.geography.GeographyClient;
import com.inttra.mercury.vas.networkservices.geography.model.Geography;
import com.inttra.mercury.vas.networkservices.hscode.HSCodeClient;
import com.inttra.mercury.vas.networkservices.hscode.model.HSCode;
import com.inttra.mercury.vas.networkservices.participant.NetworkParticipantClient;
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

    private InttraVasRequestValidatorForCma inttraVasRequestValidatorForCma;
    @Before
    public void setUp() throws Exception {
        inttraVasRequestValidatorForCma = new InttraVasRequestValidatorForCma(
                networkParticipantClient,
                geographyClient,
                containerTypeClient,
                hsCodeClient);
    }

    @Test
    public void validateNullRequest() {
        VasRequest inttraVasRequest = null;
        InttraPrincipal actor = new InttraPrincipal();
        try {
            inttraVasRequestValidatorForCma.validate(inttraVasRequest, actor);
        } catch(WebApplicationException e) {
            assertEquals("INTTRA VAS Request cannot be null", e.getMessage());
        }
    }

    @Test
    public void validateNullScac() {
        VasRequest inttraVasRequest = createInttraVasRequest();
        inttraVasRequest.setScacCode(null);
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraVasRequest.getContainers().get(0);
        try {
            new Expectations() {{
                geographyClient.getLocationByUncode(inttraVasRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraVasRequest, actor);
        } catch(WebApplicationException e) {
            assertEquals("SCAC was not provided", e.getMessage());
        }
    }

    @Test
    public void validateInvalidScac() {
        VasRequest inttraVasRequest = createInttraVasRequest();
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraVasRequest.getContainers().get(0);
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraVasRequest.getScacCode());
                result = false;

                geographyClient.getLocationByUncode(inttraVasRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraVasRequest, actor);
        } catch(WebApplicationException e) {
            assertEquals(String.format("SCAC value '%s' is invalid", inttraVasRequest.getScacCode()), e.getMessage());
        }
    }

    @Test
    public void validateInvalidPlaceOfReceipt() {
        VasRequest inttraVasRequest = createInttraVasRequest();
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraVasRequest.getContainers().get(0);
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraVasRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraVasRequest.getPlaceOfReceipt());
                result = null;

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraVasRequest, actor);
        } catch(WebApplicationException e) {
            assertEquals(String.format("%s has an invalid value '%s'", "Place Of Receipt", inttraVasRequest.getPlaceOfReceipt()), e.getMessage());
        }
    }

    @Test
    public void validateInvalidMoveType() {
        VasRequest inttraVasRequest = createInttraVasRequest();
        InttraPrincipal actor = new InttraPrincipal();
        inttraVasRequest.setMovementType("bad");
        Container container = inttraVasRequest.getContainers().get(0);
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraVasRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraVasRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraVasRequest, actor);
        } catch(WebApplicationException e) {
            assertEquals(String.format("Movement Type value '%s' is invalid", inttraVasRequest.getMovementType()), e.getMessage());
        }
    }

    @Test
    public void validateInvalidHaulageType() {
        VasRequest inttraVasRequest = createInttraVasRequest();
        InttraPrincipal actor = new InttraPrincipal();
        inttraVasRequest.setHaulage("bad");
        Container container = inttraVasRequest.getContainers().get(0);
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraVasRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraVasRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraVasRequest, actor);
        } catch(WebApplicationException e) {
            assertEquals(String.format("Haulage value '%s' is invalid", inttraVasRequest.getHaulage()), e.getMessage());
        }
    }

    @Test
    public void validateNullDepartureDate() {
        VasRequest inttraVasRequest = createInttraVasRequest();
        InttraPrincipal actor = new InttraPrincipal();
        inttraVasRequest.setDepartureDate(null);
        Container container = inttraVasRequest.getContainers().get(0);
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraVasRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraVasRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraVasRequest, actor);
        } catch(WebApplicationException e) {
            assertEquals("Departure Date is required", e.getMessage());
        }
    }

    @Test
    public void validateInvalidDepartureDate() {
        VasRequest inttraVasRequest = createInttraVasRequest();
        InttraPrincipal actor = new InttraPrincipal();
        inttraVasRequest.setDepartureDate("2020-50-50");
        Container container = inttraVasRequest.getContainers().get(0);
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraVasRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraVasRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraVasRequest, actor);
        } catch(WebApplicationException e) {
            assertTrue(e.getMessage().contains(String.format("Departure Date value '%s' is invalid due to", inttraVasRequest.getDepartureDate())));
        }
    }

    @Test
    public void validateValidLocale() {
        VasRequest inttraVasRequest = createInttraVasRequest();
        User actor = new User();
        actor.setPreferredLanguage("pt");
        inttraVasRequest.setLocale(null);
        Container container = inttraVasRequest.getContainers().get(0);
        new Expectations() {{
            networkParticipantClient.isScacCodeValid(inttraVasRequest.getScacCode());
            result = true;

            geographyClient.getLocationByUncode(inttraVasRequest.getPlaceOfReceipt());
            result = new Geography();

            containerTypeClient.getContainerType(container.getIsoCode());
            result = new ContainerType();

            hsCodeClient.getHSCode(container.getHsCode());
            result = new HSCode();
        }};
        inttraVasRequestValidatorForCma.validate(inttraVasRequest, actor);
        assertEquals(inttraVasRequest.getLocale(), Locale.PT.name());
    }

    @Test
    public void validateInvalidLocale() {
        VasRequest inttraVasRequest = createInttraVasRequest();
        User actor = new User();
        actor.setPreferredLanguage("xxpt");
        inttraVasRequest.setLocale(null);
        Container container = inttraVasRequest.getContainers().get(0);
        new Expectations() {{
            networkParticipantClient.isScacCodeValid(inttraVasRequest.getScacCode());
            result = true;

            geographyClient.getLocationByUncode(inttraVasRequest.getPlaceOfReceipt());
            result = new Geography();

            containerTypeClient.getContainerType(container.getIsoCode());
            result = new ContainerType();

            hsCodeClient.getHSCode(container.getHsCode());
            result = new HSCode();
        }};
        inttraVasRequestValidatorForCma.validate(inttraVasRequest, actor);
        assertEquals(inttraVasRequest.getLocale(), Locale.EN.name());
    }

    @Test
    public void validateNullListContainers() {
        VasRequest inttraVasRequest = createInttraVasRequest();
        InttraPrincipal actor = new InttraPrincipal();
        inttraVasRequest.setContainers(null);
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraVasRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraVasRequest.getPlaceOfReceipt());
                result = new Geography();
            }};
            inttraVasRequestValidatorForCma.validate(inttraVasRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals("At least one container is required", e.getMessage());
        }
    }

    @Test
    public void validateListWithNullContainers() {
        VasRequest inttraVasRequest = createInttraVasRequest();
        InttraPrincipal actor = new InttraPrincipal();
        List<Container> containers = new ArrayList<>();
        containers.add(null);
        inttraVasRequest.setContainers(containers);
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraVasRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraVasRequest.getPlaceOfReceipt());
                result = new Geography();
            }};
            inttraVasRequestValidatorForCma.validate(inttraVasRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals("At least one container is required", e.getMessage());
        }
    }

    @Test
    public void validateEmptyContainerType() {
        VasRequest inttraVasRequest = createInttraVasRequest();
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraVasRequest.getContainers().get(0);
        container.setIsoCode("");
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraVasRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraVasRequest.getPlaceOfReceipt());
                result = new Geography();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraVasRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(String.format("Container %d: Missing ISO Container Code", 1), e.getMessage());
        }
    }

    @Test
    public void validateInvalidContainerType() {
        VasRequest inttraVasRequest = createInttraVasRequest();
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraVasRequest.getContainers().get(0);
        container.setIsoCode("bad");
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraVasRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraVasRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = null;

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraVasRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(String.format("Container %d: Has invalid Container Type '%s'", 1, container.getIsoCode()), e.getMessage());
        }
    }

    @Test
    public void validateNullContainerQuantity() {
        VasRequest inttraVasRequest = createInttraVasRequest();
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraVasRequest.getContainers().get(0);
        container.setQuantity(null);
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraVasRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraVasRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraVasRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(String.format("Container %d: A quantity is required", 1), e.getMessage());
        }
    }

    @Test
    public void validateZeroContainerQuantity() {
        VasRequest inttraVasRequest = createInttraVasRequest();
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraVasRequest.getContainers().get(0);
        container.setQuantity(0);
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraVasRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraVasRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraVasRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(String.format("Container %d: Has invalid quantity '%s'", 1, container.getQuantity()), e.getMessage());
        }
    }

    @Test
    public void validateInvalidHsCode() {
        VasRequest inttraVasRequest = createInttraVasRequest();
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraVasRequest.getContainers().get(0);
        container.setHsCode("bad");
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraVasRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraVasRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = null;
            }};
            inttraVasRequestValidatorForCma.validate(inttraVasRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(String.format("Container %d: Has invalid HS Code '%s'", 1, container.getHsCode()), e.getMessage());
        }
    }

    @Test
    public void validateInvalidWeight() {
        VasRequest inttraVasRequest = createInttraVasRequest();
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraVasRequest.getContainers().get(0);
        container.setTotalNetWeight(0.0);
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraVasRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraVasRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraVasRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(String.format("Container %d: Has an invalid Total Net Weight '%s'", 1, container.getTotalNetWeight()), e.getMessage());
        }
    }

    @Test
    public void validateInvalidWeightUom() {
        VasRequest inttraVasRequest = createInttraVasRequest();
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraVasRequest.getContainers().get(0);
        container.setTotalNetWeightUom("bad");
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraVasRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraVasRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraVasRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(String.format("Container %d: Has invalid Total Net Weight UOM '%s'", 1, container.getTotalNetWeightUom()), e.getMessage());
        }
    }

    @Test
    public void validateInvalidVolume() {
        VasRequest inttraVasRequest = createInttraVasRequest();
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraVasRequest.getContainers().get(0);
        container.setTotalVolume(0.0);
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraVasRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraVasRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraVasRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(String.format("Container %d: Has an invalid Total Volume '%s'", 1, container.getTotalVolume()), e.getMessage());
        }
    }

    @Test
    public void validateInvalidVolumeUom() {
        VasRequest inttraVasRequest = createInttraVasRequest();
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraVasRequest.getContainers().get(0);
        container.setTotalVolumeUom("bad");
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraVasRequest.getScacCode());
                result = true;

                geographyClient.getLocationByUncode(inttraVasRequest.getPlaceOfReceipt());
                result = new Geography();

                containerTypeClient.getContainerType(container.getIsoCode());
                result = new ContainerType();

                hsCodeClient.getHSCode(container.getHsCode());
                result = new HSCode();
            }};
            inttraVasRequestValidatorForCma.validate(inttraVasRequest, actor);
        } catch (WebApplicationException e) {
            assertEquals(String.format("Container %d: Has invalid Total Volume UOM '%s'", 1, container.getTotalVolumeUom()), e.getMessage());
        }
    }

    @Test
    public void multipleFailures() {
        VasRequest inttraVasRequest = createInttraVasRequest();
        inttraVasRequest.setDepartureDate("bad");
        inttraVasRequest.setHaulage("bad");
        inttraVasRequest.setMovementType("bad");
        InttraPrincipal actor = new InttraPrincipal();
        Container container = inttraVasRequest.getContainers().get(0);
        container.setQuantity(-1);
        container.setTotalNetWeight(0.0);
        container.setTotalNetWeightUom("bad");
        container.setTotalVolume(0.0);
        container.setTotalVolumeUom("bad");
        try {
            new Expectations() {{
                networkParticipantClient.isScacCodeValid(inttraVasRequest.getScacCode());
                result = false;

                geographyClient.getLocationByUncode(inttraVasRequest.getPlaceOfReceipt());
                result = null;

                containerTypeClient.getContainerType(container.getIsoCode());
                result = null;

                hsCodeClient.getHSCode(container.getHsCode());
                result = null;
            }};
            inttraVasRequestValidatorForCma.validate(inttraVasRequest, actor);
        } catch (WebApplicationException e) {
            List<String> errors = List.of(e.getMessage().split("\n"));
            assertEquals(12, errors.size());
        }
    }
}

