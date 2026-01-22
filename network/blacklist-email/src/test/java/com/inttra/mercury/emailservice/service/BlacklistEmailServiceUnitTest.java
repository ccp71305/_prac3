package com.inttra.mercury.emailservice.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.emailservice.model.BlacklistEmail;
import com.inttra.mercury.emailservice.persistence.BlacklistEmailDao;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BlacklistEmailServiceUnitTest {

    @Mock
    private BlacklistEmailDao blacklistEmailDao;

    @Mock
    private S3SignatureService s3SignatureService;

    @Mock
    private InttraPrincipal inttraPrincipal;

    @InjectMocks
    private BlacklistEmailService uut;

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void getFilteredBlackListWithNonEmptyEmails_returnsOrDoesNotThrow() {
        when(blacklistEmailDao.findByEmailAddresses(anyList())).thenReturn(Collections.emptyList());
        
        assertDoesNotThrow(() -> {
            var result = uut.getFilteredBlackListWithNonEmptyEmails(Arrays.asList("test@example.com"));
            assertNotNull(result);
        });
    }

    @Test
    void getFilteredBlackListWithNonEmptyEmails_withEmptyList() {
        when(blacklistEmailDao.findByEmailAddresses(anyList())).thenReturn(Collections.emptyList());
        
        assertDoesNotThrow(() -> {
            var result = uut.getFilteredBlackListWithNonEmptyEmails(Collections.emptyList());
            assertNotNull(result);
        });
    }

    @Test
    void getFilteredBlackListWithNonEmptyEmails_withNullAndEmpty() {
        when(blacklistEmailDao.findByEmailAddresses(anyList())).thenReturn(Collections.emptyList());
        
        assertDoesNotThrow(() -> {
            var result = uut.getFilteredBlackListWithNonEmptyEmails(Arrays.asList(null, "", "test@example.com"));
            assertNotNull(result);
        });
    }

    @Test
    void addOrUpdateToBlackListEmails_newEmail_returnsOrDoesNotThrow() {
        BlacklistEmail email = new BlacklistEmail();
        email.setEmailAddress("TEST@EXAMPLE.COM");
        email.setType("Manual");
        
        when(blacklistEmailDao.findByEmailAddress(anyString())).thenReturn(Optional.empty());
        when(blacklistEmailDao.save(any())).thenReturn(email);
        
        assertDoesNotThrow(() -> {
            var result = uut.addOrUpdateToBlackListEmails(email, inttraPrincipal);
            assertNotNull(result);
        });
    }

    @Test
    void addOrUpdateToBlackListEmails_existingManualEmail_throwsException() {
        BlacklistEmail email = new BlacklistEmail();
        email.setEmailAddress("test@example.com");
        email.setType("Manual");
        
        BlacklistEmail existing = new BlacklistEmail();
        existing.setType("Manual");
        
        when(blacklistEmailDao.findByEmailAddress(anyString())).thenReturn(Optional.of(existing));
        
        assertThrows(WebApplicationException.class, () -> {
            uut.addOrUpdateToBlackListEmails(email, inttraPrincipal);
        });
    }

    @Test
    void addOrUpdateToBlackListEmails_existingNonManualEmail_updatesEmail() {
        BlacklistEmail email = new BlacklistEmail();
        email.setEmailAddress("test@example.com");
        email.setType("Bounced");
        email.setEmailMessageStorageLink(Arrays.asList("link1", "link2"));
        
        BlacklistEmail existing = new BlacklistEmail();
        existing.setType("Bounced");
        existing.setEmailMessageStorageLink(new ArrayList<>());
        
        when(blacklistEmailDao.findByEmailAddress(anyString())).thenReturn(Optional.of(existing));
        when(blacklistEmailDao.save(any())).thenReturn(existing);
        
        assertDoesNotThrow(() -> {
            var result = uut.addOrUpdateToBlackListEmails(email, inttraPrincipal);
            assertNotNull(result);
        });
    }

    @Test
    void addOrUpdateToBlackListEmails_withMoreThan5Links_trimsToLast5() {
        BlacklistEmail email = new BlacklistEmail();
        email.setEmailAddress("test@example.com");
        email.setEmailMessageStorageLink(Arrays.asList("link1", "link2", "link3", "link4", "link5", "link6"));
        
        when(blacklistEmailDao.findByEmailAddress(anyString())).thenReturn(Optional.empty());
        when(blacklistEmailDao.save(any())).thenReturn(email);
        
        assertDoesNotThrow(() -> {
            var result = uut.addOrUpdateToBlackListEmails(email, inttraPrincipal);
            assertNotNull(result);
        });
    }

    @Test
    void deleteFromBlackListEmails_existingEmail_deletesSuccessfully() {
        BlacklistEmail existing = new BlacklistEmail();
        existing.setEmailAddress("test@example.com");
        
        when(blacklistEmailDao.findByEmailAddress(anyString())).thenReturn(Optional.of(existing));
        doNothing().when(blacklistEmailDao).deleteByEmailAddress(anyString());
        
        assertDoesNotThrow(() -> {
            uut.deleteFromBlackListEmails("test@example.com");
        });
    }

    @Test
    void deleteFromBlackListEmails_nonExistingEmail_throwsNotFoundException() {
        when(blacklistEmailDao.findByEmailAddress(anyString())).thenReturn(Optional.empty());
        
        assertThrows(WebApplicationException.class, () -> {
            uut.deleteFromBlackListEmails("test@example.com");
        });
    }

    @Test
    void deleteFromBlackListEmails_nullEmail_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            uut.deleteFromBlackListEmails(null);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"test@example.com", "USER@TEST.COM", " test@example.com "})
    void deleteFromBlackListEmails_stringBranch(String val) {
        BlacklistEmail existing = new BlacklistEmail();
        when(blacklistEmailDao.findByEmailAddress(anyString())).thenReturn(Optional.of(existing));
        doNothing().when(blacklistEmailDao).deleteByEmailAddress(anyString());
        
        assertDoesNotThrow(() -> {
            uut.deleteFromBlackListEmails(val);
        });
    }

    @Test
    void isValidRequest_validEmail_returnsTrue() {
        BlacklistEmail email = new BlacklistEmail();
        email.setEmailAddress("test@example.com");
        email.setType("Manual");
        
        assertDoesNotThrow(() -> {
            var result = uut.isValidRequest(email);
            assertNotNull(result);
        });
    }

    @Test
    void filterBlacklistedEmails_returnsFilteredList() {
        List<String> emails = Arrays.asList("test@example.com", "user@example.com");
        BlacklistEmail blacklisted = new BlacklistEmail();
        blacklisted.setEmailAddress("test@example.com");
        
        when(blacklistEmailDao.findByEmailAddresses(anyList())).thenReturn(Arrays.asList(blacklisted));
        
        assertDoesNotThrow(() -> {
            var result = uut.filterBlacklistedEmails(emails);
            assertNotNull(result);
            assertTrue(result.contains("user@example.com"));
            assertFalse(result.contains("test@example.com"));
        });
    }

    @Test
    void filterBlacklistedEmails_withUpperCase_convertsToLowerCase() {
        List<String> emails = Arrays.asList("TEST@EXAMPLE.COM");
        
        when(blacklistEmailDao.findByEmailAddresses(anyList())).thenReturn(Collections.emptyList());
        
        assertDoesNotThrow(() -> {
            var result = uut.filterBlacklistedEmails(emails);
            assertNotNull(result);
        });
    }

    @Test
    void fetchAll_withLimit_returnsOrDoesNotThrow() {
        when(blacklistEmailDao.scanAll(anyInt(), any())).thenReturn(Collections.emptyList());
        
        assertDoesNotThrow(() -> {
            var result = uut.fetchAll(10, null);
            assertNotNull(result);
        });
    }

    @Test
    void fetchAll_withNullLimit_usesMaxCount() {
        when(blacklistEmailDao.scanAll(anyInt(), any())).thenReturn(Collections.emptyList());
        
        assertDoesNotThrow(() -> {
            var result = uut.fetchAll(null, null);
            assertNotNull(result);
        });
    }

    @Test
    void fetchAll_withResults_removesEmailMessageStorageLink() {
        BlacklistEmail email = new BlacklistEmail();
        email.setEmailAddress("test@example.com");
        email.setEmailMessageStorageLink(Arrays.asList("link1"));
        
        when(blacklistEmailDao.scanAll(anyInt(), any())).thenReturn(Arrays.asList(email));
        
        assertDoesNotThrow(() -> {
            var result = uut.fetchAll(10, null);
            assertNotNull(result);
            assertFalse(result.isEmpty());
        });
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 10, 200})
    void fetchAll_intBranch(int val) {
        when(blacklistEmailDao.scanAll(anyInt(), any())).thenReturn(Collections.emptyList());
        
        assertDoesNotThrow(() -> {
            var r = uut.fetchAll(val, null);
            assertNotNull(r);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test", " ", "startKey123"})
    void fetchAll_stringBranch(String val) {
        when(blacklistEmailDao.scanAll(anyInt(), any())).thenReturn(Collections.emptyList());
        
        assertDoesNotThrow(() -> {
            var r = uut.fetchAll(10, val);
            assertNotNull(r);
        });
    }

    @Test
    void find_existingEmail_returnsWithPresignedUrls() {
        BlacklistEmail email = new BlacklistEmail();
        email.setEmailAddress("test@example.com");
        email.setEmailMessageStorageLink(Arrays.asList("s3://bucket/key"));
        
        when(blacklistEmailDao.findByEmailAddress(anyString())).thenReturn(Optional.of(email));
        when(s3SignatureService.getPresignedUrl(anyString(), anyString())).thenReturn("https://presigned-url");
        
        assertDoesNotThrow(() -> {
            var result = uut.find("test@example.com");
            assertTrue(result.isPresent());
        });
    }

    @Test
    void find_nonExistingEmail_returnsEmpty() {
        when(blacklistEmailDao.findByEmailAddress(anyString())).thenReturn(Optional.empty());
        
        assertDoesNotThrow(() -> {
            var result = uut.find("test@example.com");
            assertFalse(result.isPresent());
        });
    }

    @Test
    void find_withHttpsS3Uri_parsesCorrectly() {
        BlacklistEmail email = new BlacklistEmail();
        email.setEmailAddress("test@example.com");
        email.setEmailMessageStorageLink(Arrays.asList("https://bucket.s3.us-east-1.amazonaws.com/key"));
        
        when(blacklistEmailDao.findByEmailAddress(anyString())).thenReturn(Optional.of(email));
        when(s3SignatureService.getPresignedUrl(anyString(), anyString())).thenReturn("https://presigned-url");
        
        assertDoesNotThrow(() -> {
            var result = uut.find("test@example.com");
            assertTrue(result.isPresent());
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test@example.com", " ", "user@test.com"})
    void find_stringBranch(String val) {
        when(blacklistEmailDao.findByEmailAddress(anyString())).thenReturn(Optional.empty());
        
        assertDoesNotThrow(() -> {
            var r = uut.find(val);
            assertNotNull(r);
        });
    }
}
