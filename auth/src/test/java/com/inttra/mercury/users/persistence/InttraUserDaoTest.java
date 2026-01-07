package com.inttra.mercury.users.persistence;

import com.inttra.mercury.users.model.ESUserContact;
import com.inttra.mercury.users.model.InttraCurrentUser;
import com.inttra.mercury.users.persistence.mapper.oracle.InttraUserMapper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test class for InttraUserDao with 100% coverage.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class InttraUserDaoTest {

    @Mock
    private InttraUserMapper mapper;

    private InttraUserDao inttraUserDao;

    @Before
    public void setUp() {
        inttraUserDao = new InttraUserDao();
        // Use reflection to set the private mapper field
        try {
            java.lang.reflect.Field mapperField = InttraUserDao.class.getDeclaredField("mapper");
            mapperField.setAccessible(true);
            mapperField.set(inttraUserDao, mapper);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Test createUser successfully creates and returns user.
     */
    @Test
    public void testCreateUser_Success() {
        // Arrange
        InttraCurrentUser inputUser = InttraCurrentUser.builder()
                .currentUserId(BigDecimal.valueOf(12345))
                .userId(12345)
                .loginName("johndoe")
                .build();
        
        InttraCurrentUser createdUser = InttraCurrentUser.builder()
                .currentUserId(BigDecimal.valueOf(12345))
                .userId(12345)
                .loginName("johndoe")
                .companyId(1000)
                .build();

        when(mapper.getInttraUser(eq(BigDecimal.valueOf(12345)))).thenReturn(createdUser);

        // Act
        InttraCurrentUser result = inttraUserDao.createUser(inputUser);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(BigDecimal.valueOf(12345), result.getCurrentUserId());
        Assert.assertEquals(Integer.valueOf(12345), result.getUserId());
        Assert.assertEquals("johndoe", result.getLoginName());
        Assert.assertEquals(1000, result.getCompanyId());
        
        verify(mapper, times(1)).createInttraUser(eq(inputUser));
        verify(mapper, times(1)).getInttraUser(eq(BigDecimal.valueOf(12345)));
    }

    /**
     * Test createUser with null currentUserId.
     */
    @Test
    public void testCreateUser_NullUserId() {
        // Arrange
        InttraCurrentUser inputUser = InttraCurrentUser.builder()
                .userId(1)
                .loginName("janesmith")
                .sessionKey("test-session")
                .companyId(2000)
                .build();

        when(mapper.getInttraUser(isNull())).thenReturn(null);

        // Act
        InttraCurrentUser result = inttraUserDao.createUser(inputUser);

        // Assert
        Assert.assertNull(result);
        verify(mapper, times(1)).createInttraUser(eq(inputUser));
        verify(mapper, times(1)).getInttraUser(isNull());
    }

    /**
     * Test createUser delegates to mapper correctly.
     */
    @Test
    public void testCreateUser_DelegatesToMapper() {
        // Arrange
        InttraCurrentUser user = InttraCurrentUser.builder()
                .currentUserId(BigDecimal.valueOf(99999))
                .userId(99999)
                .loginName("testuser")
                .sessionKey("test-key")
                .companyId(3000)
                .build();

        when(mapper.getInttraUser(eq(BigDecimal.valueOf(99999)))).thenReturn(user);

        // Act
        inttraUserDao.createUser(user);

        // Assert
        ArgumentCaptor<InttraCurrentUser> captor = ArgumentCaptor.forClass(InttraCurrentUser.class);
        verify(mapper, times(1)).createInttraUser(captor.capture());
        Assert.assertEquals(BigDecimal.valueOf(99999), captor.getValue().getCurrentUserId());
    }

    /**
     * Test getCurrentUserSequenceFromDB returns sequence value.
     */
    @Test
    public void testGetCurrentUserSequenceFromDB_Success() {
        // Arrange
        BigDecimal expectedSequence = BigDecimal.valueOf(54321);
        when(mapper.getCurrentUserSequenceFromDB()).thenReturn(expectedSequence);

        // Act
        BigDecimal result = inttraUserDao.getCurrentUserSequenceFromDB();

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(expectedSequence, result);
        verify(mapper, times(1)).getCurrentUserSequenceFromDB();
    }

    /**
     * Test getCurrentUserSequenceFromDB returns null.
     */
    @Test
    public void testGetCurrentUserSequenceFromDB_ReturnsNull() {
        // Arrange
        when(mapper.getCurrentUserSequenceFromDB()).thenReturn(null);

        // Act
        BigDecimal result = inttraUserDao.getCurrentUserSequenceFromDB();

        // Assert
        Assert.assertNull(result);
        verify(mapper, times(1)).getCurrentUserSequenceFromDB();
    }

    /**
     * Test getCurrentUserSequenceFromDB returns large sequence value.
     */
    @Test
    public void testGetCurrentUserSequenceFromDB_LargeValue() {
        // Arrange
        BigDecimal largeSequence = new BigDecimal("999999999999");
        when(mapper.getCurrentUserSequenceFromDB()).thenReturn(largeSequence);

        // Act
        BigDecimal result = inttraUserDao.getCurrentUserSequenceFromDB();

        // Assert
        Assert.assertEquals(largeSequence, result);
        verify(mapper, times(1)).getCurrentUserSequenceFromDB();
    }

    /**
     * Test getESContactDetails with valid legacyUserId returns contactId.
     */
    @Test
    public void testGetESContactDetails_ValidUserId() {
        // Arrange
        Integer legacyUserId = 12345;
        Integer expectedContactId = 67890;
        when(mapper.getESContactId(eq(legacyUserId))).thenReturn(expectedContactId);

        // Act
        int result = inttraUserDao.getESContactDetails(legacyUserId);

        // Assert
        Assert.assertEquals(expectedContactId.intValue(), result);
        verify(mapper, times(1)).getESContactId(eq(legacyUserId));
    }

    /**
     * Test getESContactDetails returns 0 when contactId is null.
     */
    @Test
    public void testGetESContactDetails_NullContactId() {
        // Arrange
        Integer legacyUserId = 11111;
        when(mapper.getESContactId(eq(legacyUserId))).thenReturn(null);

        // Act
        int result = inttraUserDao.getESContactDetails(legacyUserId);

        // Assert
        Assert.assertEquals(0, result);
        verify(mapper, times(1)).getESContactId(eq(legacyUserId));
    }

    /**
     * Test getESContactDetails with zero legacyUserId.
     */
    @Test
    public void testGetESContactDetails_ZeroUserId() {
        // Arrange
        Integer legacyUserId = 0;
        when(mapper.getESContactId(eq(legacyUserId))).thenReturn(null);

        // Act
        int result = inttraUserDao.getESContactDetails(legacyUserId);

        // Assert
        Assert.assertEquals(0, result);
        verify(mapper, times(1)).getESContactId(eq(legacyUserId));
    }

    /**
     * Test getESContactDetails with negative legacyUserId.
     */
    @Test
    public void testGetESContactDetails_NegativeUserId() {
        // Arrange
        Integer legacyUserId = -1;
        when(mapper.getESContactId(eq(legacyUserId))).thenReturn(null);

        // Act
        int result = inttraUserDao.getESContactDetails(legacyUserId);

        // Assert
        Assert.assertEquals(0, result);
    }

    /**
     * Test updateESContact updates successfully.
     */
    @Test
    public void testUpdateESContact_Success() {
        // Arrange
        ESUserContact esUserContact = ESUserContact.builder()
                .firstName("Alice")
                .surName("Johnson")
                .emailAddress("alice.johnson@example.com")
                .build();
        Integer contactId = 99999;

        // Act
        inttraUserDao.updateESContact(esUserContact, contactId);

        // Assert
        verify(mapper, times(1)).updateESContact(eq(esUserContact), eq(contactId));
    }

    /**
     * Test updateESContact with null contact.
     */
    @Test
    public void testUpdateESContact_NullContact() {
        // Arrange
        Integer contactId = 12345;

        // Act
        inttraUserDao.updateESContact(null, contactId);

        // Assert
        verify(mapper, times(1)).updateESContact(isNull(), eq(contactId));
    }

    /**
     * Test updateESContact with null contactId.
     */
    @Test
    public void testUpdateESContact_NullContactId() {
        // Arrange
        ESUserContact esUserContact = ESUserContact.builder()
                .firstName("Bob")
                .surName("Williams")
                .build();

        // Act
        inttraUserDao.updateESContact(esUserContact, null);

        // Assert
        verify(mapper, times(1)).updateESContact(eq(esUserContact), isNull());
    }

    /**
     * Test updateESContact with zero contactId.
     */
    @Test
    public void testUpdateESContact_ZeroContactId() {
        // Arrange
        ESUserContact esUserContact = ESUserContact.builder()
                .firstName("Charlie")
                .surName("Brown")
                .build();
        Integer contactId = 0;

        // Act
        inttraUserDao.updateESContact(esUserContact, contactId);

        // Assert
        verify(mapper, times(1)).updateESContact(eq(esUserContact), eq(contactId));
    }

    /**
     * Test updateESContact delegates correctly to mapper.
     */
    @Test
    public void testUpdateESContact_DelegatesToMapper() {
        // Arrange
        ESUserContact contact = ESUserContact.builder()
                .firstName("Diana")
                .surName("Prince")
                .emailAddress("diana.prince@example.com")
                .primaryPhone("+1-123-456-7890")
                .build();
        Integer contactId = 55555;

        // Act
        inttraUserDao.updateESContact(contact, contactId);

        // Assert
        ArgumentCaptor<ESUserContact> contactCaptor = ArgumentCaptor.forClass(ESUserContact.class);
        ArgumentCaptor<Integer> idCaptor = ArgumentCaptor.forClass(Integer.class);
        verify(mapper, times(1)).updateESContact(contactCaptor.capture(), idCaptor.capture());
        
        Assert.assertEquals("Diana", contactCaptor.getValue().getFirstName());
        Assert.assertEquals("Prince", contactCaptor.getValue().getSurName());
        Assert.assertEquals(Integer.valueOf(55555), idCaptor.getValue());
    }

    /**
     * Test createUser returns exact same object from mapper.
     */
    @Test
    public void testCreateUser_ReturnsSameObject() {
        // Arrange
        InttraCurrentUser inputUser = InttraCurrentUser.builder()
                .currentUserId(BigDecimal.valueOf(77777))
                .build();
        
        InttraCurrentUser mappedUser = InttraCurrentUser.builder()
                .currentUserId(BigDecimal.valueOf(77777))
                .loginName("Test")
                .build();

        when(mapper.getInttraUser(eq(BigDecimal.valueOf(77777)))).thenReturn(mappedUser);

        // Act
        InttraCurrentUser result = inttraUserDao.createUser(inputUser);

        // Assert
        Assert.assertSame(mappedUser, result);
    }

    /**
     * Test getESContactDetails with maximum integer value.
     */
    @Test
    public void testGetESContactDetails_MaxIntegerValue() {
        // Arrange
        Integer legacyUserId = Integer.MAX_VALUE;
        Integer contactId = Integer.MAX_VALUE;
        when(mapper.getESContactId(eq(legacyUserId))).thenReturn(contactId);

        // Act
        int result = inttraUserDao.getESContactDetails(legacyUserId);

        // Assert
        Assert.assertEquals(Integer.MAX_VALUE, result);
    }

    /**
     * Test getCurrentUserSequenceFromDB with zero value.
     */
    @Test
    public void testGetCurrentUserSequenceFromDB_ZeroValue() {
        // Arrange
        when(mapper.getCurrentUserSequenceFromDB()).thenReturn(BigDecimal.ZERO);

        // Act
        BigDecimal result = inttraUserDao.getCurrentUserSequenceFromDB();

        // Assert
        Assert.assertEquals(BigDecimal.ZERO, result);
    }
}
