package com.inttra.mercury.module.service;

import com.inttra.mercury.module.model.ContextCode;
import com.inttra.mercury.module.model.ModuleContext;
import com.inttra.mercury.module.persistence.ModuleDao;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class ModuleServiceTest {

    private ModuleService moduleService;
    private ModuleDao moduleDao;

    @Before
    public void setUp() throws Exception {
        moduleDao = mock(ModuleDao.class);
        moduleService = new ModuleService(moduleDao);

        ModuleContext bookingModuleContext = ModuleContext.builder()
                .moduleType(ModuleType.Booking)
                .multiSelect(true)
                .contextCodes(Arrays.asList(ContextCode.builder().codeValue("requestBooking").displayName("Request Booking").build()))
                .build();
        when(moduleDao.getModuleContext(eq(ModuleType.Booking))).thenReturn(bookingModuleContext);
    }

    @Test
    public void getModuleContext() {
        ModuleContext result = moduleService.getModuleContext(ModuleType.Booking);
        Assert.assertNotNull(result);
        Assert.assertEquals(ModuleType.Booking, result.getModuleType());
        Assert.assertEquals(true, result.isMultiSelect());
        Assert.assertEquals("requestBooking", result.getContextCodes().get(0).getCodeValue());

        verify(moduleDao, times(1)).getModuleContext(eq(ModuleType.Booking));
        verifyNoMoreInteractions(moduleDao);
    }
}