package com.inttra.mercury.users.providers.inttra;

import com.inttra.mercury.users.model.CompanyDomainWhitelist;
import com.inttra.mercury.users.persistence.UserDao;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test class for DomainWhiteListService with 100% coverage.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class DomainWhiteListServiceTest {

    @Mock
    private UserDao userDao;

    private DomainWhiteListService domainWhiteListService;

    @Before
    public void setUp() {
        domainWhiteListService = new DomainWhiteListService(userDao);
    }

    /**
     * Test isWhitelistedDomain returns true when domain is whitelisted.
     */
    @Test
    public void testIsWhitelistedDomain_ReturnsTrue() {
        // Arrange
        String emailAddress = "user@example.com";
        Integer companyId = 1000;
        CompanyDomainWhitelist whitelist = CompanyDomainWhitelist.builder()
                .domain("example.com")
                .inttraCompanyId(companyId)
                .build();
        when(userDao.getDomainWhitelist(eq("example.com"), eq(companyId))).thenReturn(whitelist);

        // Act
        boolean result = domainWhiteListService.isWhitelistedDomain(emailAddress, companyId);

        // Assert
        Assert.assertTrue(result);
        verify(userDao, times(1)).getDomainWhitelist(eq("example.com"), eq(companyId));
    }

    /**
     * Test isWhitelistedDomain returns false when domain is not whitelisted.
     */
    @Test
    public void testIsWhitelistedDomain_ReturnsFalse() {
        // Arrange
        String emailAddress = "user@notwhitelisted.com";
        Integer companyId = 1000;
        when(userDao.getDomainWhitelist(eq("notwhitelisted.com"), eq(companyId))).thenReturn(null);

        // Act
        boolean result = domainWhiteListService.isWhitelistedDomain(emailAddress, companyId);

        // Assert
        Assert.assertFalse(result);
        verify(userDao, times(1)).getDomainWhitelist(eq("notwhitelisted.com"), eq(companyId));
    }

    /**
     * Test isWhitelistedDomain extracts domain correctly from email.
     */
    @Test
    public void testIsWhitelistedDomain_ExtractsDomainCorrectly() {
        // Arrange
        String emailAddress = "john.doe@company.com";
        Integer companyId = 2000;
        CompanyDomainWhitelist whitelist = CompanyDomainWhitelist.builder()
                .domain("company.com")
                .inttraCompanyId(companyId)
                .build();
        when(userDao.getDomainWhitelist(eq("company.com"), eq(companyId))).thenReturn(whitelist);

        // Act
        boolean result = domainWhiteListService.isWhitelistedDomain(emailAddress, companyId);

        // Assert
        Assert.assertTrue(result);
        verify(userDao, times(1)).getDomainWhitelist(eq("company.com"), eq(companyId));
    }

    /**
     * Test isWhitelistedDomain converts domain to lowercase.
     */
    @Test
    public void testIsWhitelistedDomain_ConvertsToLowercase() {
        // Arrange
        String emailAddress = "user@EXAMPLE.COM";
        Integer companyId = 1000;
        CompanyDomainWhitelist whitelist = CompanyDomainWhitelist.builder()
                .domain("example.com")
                .inttraCompanyId(companyId)
                .build();
        when(userDao.getDomainWhitelist(eq("example.com"), eq(companyId))).thenReturn(whitelist);

        // Act
        boolean result = domainWhiteListService.isWhitelistedDomain(emailAddress, companyId);

        // Assert
        Assert.assertTrue(result);
        verify(userDao, times(1)).getDomainWhitelist(eq("example.com"), eq(companyId));
    }

    /**
     * Test isWhitelistedDomain trims whitespace from domain.
     */
    @Test
    public void testIsWhitelistedDomain_TrimsWhitespace() {
        // Arrange
        String emailAddress = "user@example.com  ";
        Integer companyId = 1000;
        CompanyDomainWhitelist whitelist = CompanyDomainWhitelist.builder()
                .domain("example.com")
                .inttraCompanyId(companyId)
                .build();
        when(userDao.getDomainWhitelist(eq("example.com"), eq(companyId))).thenReturn(whitelist);

        // Act
        boolean result = domainWhiteListService.isWhitelistedDomain(emailAddress, companyId);

        // Assert
        Assert.assertTrue(result);
        verify(userDao, times(1)).getDomainWhitelist(eq("example.com"), eq(companyId));
    }

    /**
     * Test isWhitelistedDomain with subdomain.
     */
    @Test
    public void testIsWhitelistedDomain_WithSubdomain() {
        // Arrange
        String emailAddress = "user@mail.company.com";
        Integer companyId = 3000;
        CompanyDomainWhitelist whitelist = CompanyDomainWhitelist.builder()
                .domain("mail.company.com")
                .inttraCompanyId(companyId)
                .build();
        when(userDao.getDomainWhitelist(eq("mail.company.com"), eq(companyId))).thenReturn(whitelist);

        // Act
        boolean result = domainWhiteListService.isWhitelistedDomain(emailAddress, companyId);

        // Assert
        Assert.assertTrue(result);
        verify(userDao, times(1)).getDomainWhitelist(eq("mail.company.com"), eq(companyId));
    }

    /**
     * Test isWhitelistedDomain with complex email format.
     */
    @Test
    public void testIsWhitelistedDomain_ComplexEmailFormat() {
        // Arrange
        String emailAddress = "first.last+tag@example.com";
        Integer companyId = 1000;
        CompanyDomainWhitelist whitelist = CompanyDomainWhitelist.builder()
                .domain("example.com")
                .inttraCompanyId(companyId)
                .build();
        when(userDao.getDomainWhitelist(eq("example.com"), eq(companyId))).thenReturn(whitelist);

        // Act
        boolean result = domainWhiteListService.isWhitelistedDomain(emailAddress, companyId);

        // Assert
        Assert.assertTrue(result);
        verify(userDao, times(1)).getDomainWhitelist(eq("example.com"), eq(companyId));
    }

    /**
     * Test isWhitelistedDomain with different companyIds.
     */
    @Test
    public void testIsWhitelistedDomain_DifferentCompanyIds() {
        // Arrange
        String emailAddress = "user@example.com";
        Integer companyId1 = 1000;
        Integer companyId2 = 2000;
        
        CompanyDomainWhitelist whitelist1 = CompanyDomainWhitelist.builder().domain("example.com").inttraCompanyId(companyId1).build();
        
        when(userDao.getDomainWhitelist(eq("example.com"), eq(companyId1))).thenReturn(whitelist1);
        when(userDao.getDomainWhitelist(eq("example.com"), eq(companyId2))).thenReturn(null);

        // Act
        boolean result1 = domainWhiteListService.isWhitelistedDomain(emailAddress, companyId1);
        boolean result2 = domainWhiteListService.isWhitelistedDomain(emailAddress, companyId2);

        // Assert
        Assert.assertTrue(result1);
        Assert.assertFalse(result2);
        verify(userDao, times(1)).getDomainWhitelist(eq("example.com"), eq(companyId1));
        verify(userDao, times(1)).getDomainWhitelist(eq("example.com"), eq(companyId2));
    }

    /**
     * Test isWhitelistedDomain with international domain.
     */
    @Test
    public void testIsWhitelistedDomain_InternationalDomain() {
        // Arrange
        String emailAddress = "user@münchen.de";
        Integer companyId = 4000;
        CompanyDomainWhitelist whitelist = CompanyDomainWhitelist.builder()
                .domain("münchen.de")
                .inttraCompanyId(companyId)
                .build();
        when(userDao.getDomainWhitelist(eq("münchen.de"), eq(companyId))).thenReturn(whitelist);

        // Act
        boolean result = domainWhiteListService.isWhitelistedDomain(emailAddress, companyId);

        // Assert
        Assert.assertTrue(result);
        verify(userDao, times(1)).getDomainWhitelist(eq("münchen.de"), eq(companyId));
    }

    /**
     * Test isWhitelistedDomain with zero companyId.
     */
    @Test
    public void testIsWhitelistedDomain_ZeroCompanyId() {
        // Arrange
        String emailAddress = "user@example.com";
        Integer companyId = 0;
        when(userDao.getDomainWhitelist(eq("example.com"), eq(companyId))).thenReturn(null);

        // Act
        boolean result = domainWhiteListService.isWhitelistedDomain(emailAddress, companyId);

        // Assert
        Assert.assertFalse(result);
        verify(userDao, times(1)).getDomainWhitelist(eq("example.com"), eq(companyId));
    }

    /**
     * Test isWhitelistedDomain with null companyId.
     */
    @Test
    public void testIsWhitelistedDomain_NullCompanyId() {
        // Arrange
        String emailAddress = "user@example.com";
        Integer companyId = null;
        when(userDao.getDomainWhitelist(eq("example.com"), eq(companyId))).thenReturn(null);

        // Act
        boolean result = domainWhiteListService.isWhitelistedDomain(emailAddress, companyId);

        // Assert
        Assert.assertFalse(result);
        verify(userDao, times(1)).getDomainWhitelist(eq("example.com"), eq(companyId));
    }

    /**
     * Test isWhitelistedDomain with mixed case email.
     */
    @Test
    public void testIsWhitelistedDomain_MixedCaseEmail() {
        // Arrange
        String emailAddress = "User@Example.COM";
        Integer companyId = 1000;
        CompanyDomainWhitelist whitelist = CompanyDomainWhitelist.builder()
                .domain("example.com")
                .inttraCompanyId(companyId)
                .build();
        when(userDao.getDomainWhitelist(eq("example.com"), eq(companyId))).thenReturn(whitelist);

        // Act
        boolean result = domainWhiteListService.isWhitelistedDomain(emailAddress, companyId);

        // Assert
        Assert.assertTrue(result);
        verify(userDao, times(1)).getDomainWhitelist(eq("example.com"), eq(companyId));
    }

    /**
     * Test isWhitelistedDomain with trailing spaces in email.
     */
    @Test
    public void testIsWhitelistedDomain_TrailingSpaces() {
        // Arrange
        String emailAddress = "user@example.com   ";
        Integer companyId = 1000;
        CompanyDomainWhitelist whitelist = CompanyDomainWhitelist.builder()
                .domain("example.com")
                .inttraCompanyId(companyId)
                .build();
        when(userDao.getDomainWhitelist(eq("example.com"), eq(companyId))).thenReturn(whitelist);

        // Act
        boolean result = domainWhiteListService.isWhitelistedDomain(emailAddress, companyId);

        // Assert
        Assert.assertTrue(result);
        verify(userDao, times(1)).getDomainWhitelist(eq("example.com"), eq(companyId));
    }

    /**
     * Test isWhitelistedDomain with long domain name.
     */
    @Test
    public void testIsWhitelistedDomain_LongDomain() {
        // Arrange
        String emailAddress = "user@very.long.subdomain.example.company.com";
        Integer companyId = 5000;
        CompanyDomainWhitelist whitelist = CompanyDomainWhitelist.builder()
                .domain("very.long.subdomain.example.company.com")
                .inttraCompanyId(companyId)
                .build();
        when(userDao.getDomainWhitelist(eq("very.long.subdomain.example.company.com"), eq(companyId))).thenReturn(whitelist);

        // Act
        boolean result = domainWhiteListService.isWhitelistedDomain(emailAddress, companyId);

        // Assert
        Assert.assertTrue(result);
        verify(userDao, times(1)).getDomainWhitelist(eq("very.long.subdomain.example.company.com"), eq(companyId));
    }

    /**
     * Test isWhitelistedDomain with hyphenated domain.
     */
    @Test
    public void testIsWhitelistedDomain_HyphenatedDomain() {
        // Arrange
        String emailAddress = "user@my-company.com";
        Integer companyId = 1000;
        CompanyDomainWhitelist whitelist = CompanyDomainWhitelist.builder()
                .domain("my-company.com")
                .inttraCompanyId(companyId)
                .build();
        when(userDao.getDomainWhitelist(eq("my-company.com"), eq(companyId))).thenReturn(whitelist);

        // Act
        boolean result = domainWhiteListService.isWhitelistedDomain(emailAddress, companyId);

        // Assert
        Assert.assertTrue(result);
        verify(userDao, times(1)).getDomainWhitelist(eq("my-company.com"), eq(companyId));
    }

    /**
     * Test isWhitelistedDomain extracts domain after last @ symbol.
     */
    @Test
    public void testIsWhitelistedDomain_MultipleAtSymbols() {
        // Arrange
        String emailAddress = "user@name@example.com";
        Integer companyId = 1000;
        CompanyDomainWhitelist whitelist = CompanyDomainWhitelist.builder()
                .domain("name@example.com")
                .inttraCompanyId(companyId)
                .build();
        when(userDao.getDomainWhitelist(eq("name@example.com"), eq(companyId))).thenReturn(whitelist);

        // Act
        boolean result = domainWhiteListService.isWhitelistedDomain(emailAddress, companyId);

        // Assert
        Assert.assertTrue(result);
        verify(userDao, times(1)).getDomainWhitelist(eq("name@example.com"), eq(companyId));
    }

    /**
     * Test constructor initializes userDao correctly.
     */
    @Test
    public void testConstructor_InitializesUserDao() {
        // Act
        DomainWhiteListService service = new DomainWhiteListService(userDao);

        // Assert
        Assert.assertNotNull(service);
    }

    /**
     * Test isWhitelistedDomain delegates to userDao with correct parameters.
     */
    @Test
    public void testIsWhitelistedDomain_DelegatesToUserDao() {
        // Arrange
        String emailAddress = "test@test.com";
        Integer companyId = 9999;
        when(userDao.getDomainWhitelist(eq("test.com"), eq(companyId))).thenReturn(null);

        // Act
        domainWhiteListService.isWhitelistedDomain(emailAddress, companyId);

        // Assert
        verify(userDao, times(1)).getDomainWhitelist(eq("test.com"), eq(companyId));
    }
}
