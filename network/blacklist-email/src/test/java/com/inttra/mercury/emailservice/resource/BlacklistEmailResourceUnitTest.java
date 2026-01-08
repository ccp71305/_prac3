package com.inttra.mercury.emailservice.resource;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.emailservice.model.BlacklistEmail;
import com.inttra.mercury.emailservice.service.BlacklistEmailService;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BlacklistEmailResourceUnitTest {

    @Mock
    private BlacklistEmailService blacklistEmailService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private InttraPrincipal inttraPrincipal;

    @InjectMocks
    private BlacklistEmailResource uut;

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void addToBlackListEmail_returnsOrDoesNotThrow() {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        BlacklistEmail blacklistEmail = new BlacklistEmail();
        blacklistEmail.setEmailAddress("test@example.com");
        when(blacklistEmailService.isValidRequest(any())).thenReturn(true);
        when(blacklistEmailService.addOrUpdateToBlackListEmails(any(), any())).thenReturn(blacklistEmail);
        
        assertDoesNotThrow(() -> {
            var result = uut.addToBlackListEmail(securityContext, blacklistEmail);
            assertNotNull(result);
        });
    }

    @Test
    void addToBlackListEmail_withInvalidRequest_throwsException() {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        BlacklistEmail blacklistEmail = new BlacklistEmail();
        when(blacklistEmailService.isValidRequest(any())).thenReturn(false);
        
        assertThrows(WebApplicationException.class, () -> {
            uut.addToBlackListEmail(securityContext, blacklistEmail);
        });
    }

    @Test
    void deleteFromBlackList_returnsOrDoesNotThrow() {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        doNothing().when(blacklistEmailService).deleteFromBlackListEmails(anyString());
        
        assertDoesNotThrow(() -> {
            var result = uut.deleteFromBlackList(securityContext, "test@example.com");
            assertTrue(result);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test@example.com", " ", "user@test.com"})
    void deleteFromBlackList_stringBranch(String val) {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        doNothing().when(blacklistEmailService).deleteFromBlackListEmails(anyString());
        
        assertDoesNotThrow(() -> {
            var r = uut.deleteFromBlackList(securityContext, val);
            assertTrue(r);
        });
    }

    @Test
    void filterBlacklistedEmails_returnsOrDoesNotThrow() {
        when(blacklistEmailService.filterBlacklistedEmails(anyList())).thenReturn(Collections.emptyList());
        
        assertDoesNotThrow(() -> {
            var result = uut.filterBlacklistedEmails(Collections.singletonList("test@example.com"));
            assertNotNull(result);
        });
    }

    @Test
    void fetchAll_returnsOrDoesNotThrow() {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(blacklistEmailService.fetchAll(anyInt(), any())).thenReturn(Collections.emptyList());
        
        assertDoesNotThrow(() -> {
            var result = uut.fetchAll(securityContext, 10, null);
            assertNotNull(result);
        });
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 10, 200})
    void fetchAll_intBranch(int val) {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(blacklistEmailService.fetchAll(anyInt(), any())).thenReturn(Collections.emptyList());
        
        assertDoesNotThrow(() -> {
            var r = uut.fetchAll(securityContext, val, null);
            assertNotNull(r);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test", " ", "key123"})
    void fetchAll_stringBranch(String val) {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(blacklistEmailService.fetchAll(anyInt(), any())).thenReturn(Collections.emptyList());
        
        assertDoesNotThrow(() -> {
            var r = uut.fetchAll(securityContext, 10, val);
            assertNotNull(r);
        });
    }

    @Test
    void find_returnsOrDoesNotThrow() {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        BlacklistEmail email = new BlacklistEmail();
        email.setEmailAddress("test@example.com");
        when(blacklistEmailService.find(anyString())).thenReturn(Optional.of(email));
        
        assertDoesNotThrow(() -> {
            var result = uut.find(securityContext, "test@example.com");
            assertNotNull(result);
        });
    }

    @Test
    void find_withExistingEmail_returnsEmail() {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        BlacklistEmail email = new BlacklistEmail();
        email.setEmailAddress("test@example.com");
        when(blacklistEmailService.find(anyString())).thenReturn(Optional.of(email));
        
        assertDoesNotThrow(() -> {
            var result = uut.find(securityContext, "test@example.com");
            assertNotNull(result);
            assertEquals("test@example.com", result.getEmailAddress());
        });
    }

    @Test
    void find_withNonExistingEmail_throwsNotFoundException() {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(blacklistEmailService.find(anyString())).thenReturn(Optional.empty());
        
        assertThrows(NotFoundException.class, () -> {
            uut.find(securityContext, "nonexistent@example.com");
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test@example.com", " ", "user@test.com"})
    void find_stringBranch(String val) {
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        BlacklistEmail email = new BlacklistEmail();
        email.setEmailAddress(val);
        when(blacklistEmailService.find(anyString())).thenReturn(Optional.of(email));
        
        assertDoesNotThrow(() -> {
            var result = uut.find(securityContext, val);
            assertNotNull(result);
        });
    }
}
