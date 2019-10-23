package com.inttra.mercury.ums.services;

import com.inttra.mercury.networkparticipant.model.GLVParticipantModule;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.ums.model.Format;
import com.inttra.mercury.ums.model.Options.Option;
import com.inttra.mercury.ums.model.Options.Options;
import com.inttra.mercury.ums.model.attribute.AttributeIdValues;
import com.inttra.mercury.ums.services.client.UserClient;
import com.inttra.mercury.ums.services.options.OptionsBuilder;
import com.inttra.mercury.ums.services.options.OptionsBuilderFactory;
import com.inttra.mercury.ums.services.options.PrimaryCompanyOptionsBuilder;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class OptionsServiceTest {

    private final WorkflowService workflowService = new WorkflowService();
    NetworkParticipantService networkParticipantService = mock(NetworkParticipantService.class);
    OptionsBuilderFactory optionsBuilderFactory = mock(OptionsBuilderFactory.class);
    UserClient userClient = mock(UserClient.class);
    OptionsBuilder builder;
    private final String token = UUID.randomUUID().toString();

    private OptionsService optionsService;

    @Before
    public void setUp() {
        Option option1 = Option.builder().id(AttributeIdValues.PrimaryCompany.getIdValue()).name(AttributeIdValues.PrimaryCompany.getIdValue()).build();
        GLVParticipantModule glvParticipantModule1 = GLVParticipantModule.builder().inttraCompanyId("1000").name("TestCompanyOne").active(true).build();
        GLVParticipantModule glvParticipantModule2 = GLVParticipantModule.builder().inttraCompanyId("1001").name("TestCompanyTwo").active(true).build();
        when(networkParticipantService.getAllActiveGLVParticipants()).thenReturn(Arrays.asList(glvParticipantModule1, glvParticipantModule2));
        builder = new PrimaryCompanyOptionsBuilder(networkParticipantService);
        when(optionsBuilderFactory.getOptionsBuilder(AttributeIdValues.PrimaryCompany.getIdValue())).thenReturn(builder);
        optionsService = new OptionsService(workflowService, networkParticipantService, optionsBuilderFactory, userClient);
    }

    @Test
    public void getOptions() {
        Options resultOptions = optionsService.getOptions(token,"E2open-to-INTTRA-user-workflow", AttributeIdValues.PrimaryCompany.getIdValue(),
                null, null, null, null, null,
                null);
        assertNotNull(resultOptions);
        assertNotNull(resultOptions.getOptions());
        assertEquals(Format.SingleValued.getIdValue(), resultOptions.getFormat());
        assertEquals((Integer)2, resultOptions.getTotalSize());
        assertTrue(resultOptions.getOptions().stream().anyMatch(option -> option.getId().equals("1000")));
        assertTrue(resultOptions.getOptions().stream().anyMatch(option -> option.getId().equals("1001")));
    }

    @Test
    public void validateSelections() {
        Options resultOptions = optionsService.getOptions(token, "E2open-to-INTTRA-user-workflow", AttributeIdValues.PrimaryCompany.getIdValue(),
                null, null, null, null, null,
                null);
    }

    @Test(expected = RuntimeException.class)
    public void validateSelectionsException() {
        Options resultOptions = optionsService.getOptions("Test", AttributeIdValues.PrimaryCompany.getIdValue(),
                null, null, null, null, null,
                null, null);
    }
}
