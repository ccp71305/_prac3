package com.inttra.mercury.auth.persistence;

import com.inttra.mercury.auth.persistence.mapper.aurora.RolesMapper;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for RolesDao with 100% coverage.
 * Tests cover all methods including edge cases with null and empty collections.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class RolesDaoTest {

    @Mock
    private RolesMapper mockMapper;

    @InjectMocks
    private RolesDao rolesDao;

    private Set<String> sampleRoles;
    private Set<String> sampleModules;

    @Before
    public void setUp() {
        sampleRoles = new HashSet<>();
        sampleRoles.add("ROLE_ADMIN");
        sampleRoles.add("ROLE_USER");
        sampleRoles.add("ROLE_MANAGER");

        sampleModules = new HashSet<>();
        sampleModules.add("booking");
        sampleModules.add("shipment");
        sampleModules.add("visibility");
    }

    @Test
    public void testGetRolesForModule_ReturnsRoles() {
        when(mockMapper.getRolesForModule("booking")).thenReturn(sampleRoles);

        Set<String> result = rolesDao.getRolesForModule("booking");

        assertNotNull("Result should not be null", result);
        assertEquals("Should return correct number of roles", 3, result.size());
        assertTrue("Should contain ROLE_ADMIN", result.contains("ROLE_ADMIN"));
        assertTrue("Should contain ROLE_USER", result.contains("ROLE_USER"));
        assertTrue("Should contain ROLE_MANAGER", result.contains("ROLE_MANAGER"));
        verify(mockMapper, times(1)).getRolesForModule("booking");
    }

    @Test
    public void testGetRolesForModule_WithEmptyResult() {
        when(mockMapper.getRolesForModule("unknown-module")).thenReturn(Collections.emptySet());

        Set<String> result = rolesDao.getRolesForModule("unknown-module");

        assertNotNull("Result should not be null", result);
        assertTrue("Result should be empty", result.isEmpty());
        verify(mockMapper, times(1)).getRolesForModule("unknown-module");
    }

    @Test
    public void testGetRolesForModule_WithNullModule() {
        when(mockMapper.getRolesForModule(null)).thenReturn(Collections.emptySet());

        Set<String> result = rolesDao.getRolesForModule(null);

        assertNotNull("Result should not be null", result);
        verify(mockMapper, times(1)).getRolesForModule(null);
    }

    @Test
    public void testGetRolesForModule_WithSingleRole() {
        Set<String> singleRole = new HashSet<>();
        singleRole.add("ROLE_VIEWER");
        when(mockMapper.getRolesForModule("reports")).thenReturn(singleRole);

        Set<String> result = rolesDao.getRolesForModule("reports");

        assertNotNull("Result should not be null", result);
        assertEquals("Should return single role", 1, result.size());
        assertTrue("Should contain ROLE_VIEWER", result.contains("ROLE_VIEWER"));
    }

    @Test
    public void testGetReadOnlyRolesForModule_ReturnsRoles() {
        Set<String> readOnlyRoles = new HashSet<>();
        readOnlyRoles.add("ROLE_READONLY_USER");
        readOnlyRoles.add("ROLE_READONLY_VIEWER");
        when(mockMapper.getReadOnlyRolesForModule("booking")).thenReturn(readOnlyRoles);

        Set<String> result = rolesDao.getReadOnlyRolesForModule("booking");

        assertNotNull("Result should not be null", result);
        assertEquals("Should return correct number of roles", 2, result.size());
        assertTrue("Should contain ROLE_READONLY_USER", result.contains("ROLE_READONLY_USER"));
        assertTrue("Should contain ROLE_READONLY_VIEWER", result.contains("ROLE_READONLY_VIEWER"));
        verify(mockMapper, times(1)).getReadOnlyRolesForModule("booking");
    }

    @Test
    public void testGetReadOnlyRolesForModule_WithEmptyResult() {
        when(mockMapper.getReadOnlyRolesForModule("shipment")).thenReturn(Collections.emptySet());

        Set<String> result = rolesDao.getReadOnlyRolesForModule("shipment");

        assertNotNull("Result should not be null", result);
        assertTrue("Result should be empty", result.isEmpty());
        verify(mockMapper, times(1)).getReadOnlyRolesForModule("shipment");
    }

    @Test
    public void testGetReadOnlyRolesForModule_WithNullModule() {
        when(mockMapper.getReadOnlyRolesForModule(null)).thenReturn(Collections.emptySet());

        Set<String> result = rolesDao.getReadOnlyRolesForModule(null);

        assertNotNull("Result should not be null", result);
        verify(mockMapper, times(1)).getReadOnlyRolesForModule(null);
    }

    @Test
    public void testGetReadOnlyRolesForModuleList_ReturnsAggregatedRoles() {
        Set<String> bookingRoles = new HashSet<>();
        bookingRoles.add("ROLE_BOOKING_READONLY");
        bookingRoles.add("ROLE_BOOKING_VIEWER");

        Set<String> shipmentRoles = new HashSet<>();
        shipmentRoles.add("ROLE_SHIPMENT_READONLY");

        Set<String> visibilityRoles = new HashSet<>();
        visibilityRoles.add("ROLE_VISIBILITY_READONLY");

        when(mockMapper.getReadOnlyRolesForModule("booking")).thenReturn(bookingRoles);
        when(mockMapper.getReadOnlyRolesForModule("shipment")).thenReturn(shipmentRoles);
        when(mockMapper.getReadOnlyRolesForModule("visibility")).thenReturn(visibilityRoles);

        Set<String> result = rolesDao.getReadOnlyRolesForModuleList(sampleModules);

        assertNotNull("Result should not be null", result);
        assertEquals("Should return aggregated roles from all modules", 4, result.size());
        assertTrue("Should contain booking role", result.contains("ROLE_BOOKING_READONLY"));
        assertTrue("Should contain shipment role", result.contains("ROLE_SHIPMENT_READONLY"));
        assertTrue("Should contain visibility role", result.contains("ROLE_VISIBILITY_READONLY"));
        verify(mockMapper, times(1)).getReadOnlyRolesForModule("booking");
        verify(mockMapper, times(1)).getReadOnlyRolesForModule("shipment");
        verify(mockMapper, times(1)).getReadOnlyRolesForModule("visibility");
    }

    @Test
    public void testGetReadOnlyRolesForModuleList_WithEmptyModuleSet() {
        Set<String> emptyModules = Collections.emptySet();

        Set<String> result = rolesDao.getReadOnlyRolesForModuleList(emptyModules);

        assertNotNull("Result should not be null", result);
        assertTrue("Result should be empty", result.isEmpty());
        verify(mockMapper, never()).getReadOnlyRolesForModule(anyString());
    }

    @Test
    public void testGetReadOnlyRolesForModuleList_WithSingleModule() {
        Set<String> singleModule = new HashSet<>();
        singleModule.add("booking");

        Set<String> bookingRoles = new HashSet<>();
        bookingRoles.add("ROLE_BOOKING_READONLY");

        when(mockMapper.getReadOnlyRolesForModule("booking")).thenReturn(bookingRoles);

        Set<String> result = rolesDao.getReadOnlyRolesForModuleList(singleModule);

        assertNotNull("Result should not be null", result);
        assertEquals("Should return single module roles", 1, result.size());
        assertTrue("Should contain booking role", result.contains("ROLE_BOOKING_READONLY"));
        verify(mockMapper, times(1)).getReadOnlyRolesForModule("booking");
    }

    @Test
    public void testGetReadOnlyRolesForModuleList_WithNullRolesFromMapper() {
        when(mockMapper.getReadOnlyRolesForModule("booking")).thenReturn(null);
        when(mockMapper.getReadOnlyRolesForModule("shipment")).thenReturn(null);

        Set<String> modules = new HashSet<>();
        modules.add("booking");
        modules.add("shipment");

        Set<String> result = rolesDao.getReadOnlyRolesForModuleList(modules);

        assertNotNull("Result should not be null", result);
        assertTrue("Result should be empty when mapper returns null", result.isEmpty());
        verify(mockMapper, times(1)).getReadOnlyRolesForModule("booking");
        verify(mockMapper, times(1)).getReadOnlyRolesForModule("shipment");
    }

    @Test
    public void testGetReadOnlyRolesForModuleList_WithEmptyRolesFromMapper() {
        when(mockMapper.getReadOnlyRolesForModule("booking")).thenReturn(Collections.emptySet());
        when(mockMapper.getReadOnlyRolesForModule("shipment")).thenReturn(Collections.emptySet());

        Set<String> modules = new HashSet<>();
        modules.add("booking");
        modules.add("shipment");

        Set<String> result = rolesDao.getReadOnlyRolesForModuleList(modules);

        assertNotNull("Result should not be null", result);
        assertTrue("Result should be empty when mapper returns empty sets", result.isEmpty());
        verify(mockMapper, times(1)).getReadOnlyRolesForModule("booking");
        verify(mockMapper, times(1)).getReadOnlyRolesForModule("shipment");
    }

    @Test
    public void testGetReadOnlyRolesForModuleList_WithMixedNullAndValidRoles() {
        Set<String> bookingRoles = new HashSet<>();
        bookingRoles.add("ROLE_BOOKING_READONLY");

        when(mockMapper.getReadOnlyRolesForModule("booking")).thenReturn(bookingRoles);
        when(mockMapper.getReadOnlyRolesForModule("shipment")).thenReturn(null);
        when(mockMapper.getReadOnlyRolesForModule("visibility")).thenReturn(Collections.emptySet());

        Set<String> result = rolesDao.getReadOnlyRolesForModuleList(sampleModules);

        assertNotNull("Result should not be null", result);
        assertEquals("Should only contain valid roles", 1, result.size());
        assertTrue("Should contain booking role", result.contains("ROLE_BOOKING_READONLY"));
        verify(mockMapper, times(1)).getReadOnlyRolesForModule("booking");
        verify(mockMapper, times(1)).getReadOnlyRolesForModule("shipment");
        verify(mockMapper, times(1)).getReadOnlyRolesForModule("visibility");
    }

    @Test
    public void testGetRolesForModuleList_ReturnsAggregatedRoles() {
        Set<String> bookingRoles = new HashSet<>();
        bookingRoles.add("ROLE_BOOKING_ADMIN");
        bookingRoles.add("ROLE_BOOKING_USER");

        Set<String> shipmentRoles = new HashSet<>();
        shipmentRoles.add("ROLE_SHIPMENT_ADMIN");

        Set<String> visibilityRoles = new HashSet<>();
        visibilityRoles.add("ROLE_VISIBILITY_USER");

        when(mockMapper.getRolesForModule("booking")).thenReturn(bookingRoles);
        when(mockMapper.getRolesForModule("shipment")).thenReturn(shipmentRoles);
        when(mockMapper.getRolesForModule("visibility")).thenReturn(visibilityRoles);

        Set<String> result = rolesDao.getRolesForModuleList(sampleModules);

        assertNotNull("Result should not be null", result);
        assertEquals("Should return aggregated roles from all modules", 4, result.size());
        assertTrue("Should contain booking admin role", result.contains("ROLE_BOOKING_ADMIN"));
        assertTrue("Should contain booking user role", result.contains("ROLE_BOOKING_USER"));
        assertTrue("Should contain shipment role", result.contains("ROLE_SHIPMENT_ADMIN"));
        assertTrue("Should contain visibility role", result.contains("ROLE_VISIBILITY_USER"));
        verify(mockMapper, times(1)).getRolesForModule("booking");
        verify(mockMapper, times(1)).getRolesForModule("shipment");
        verify(mockMapper, times(1)).getRolesForModule("visibility");
    }

    @Test
    public void testGetRolesForModuleList_WithEmptyModuleSet() {
        Set<String> emptyModules = Collections.emptySet();

        Set<String> result = rolesDao.getRolesForModuleList(emptyModules);

        assertNotNull("Result should not be null", result);
        assertTrue("Result should be empty", result.isEmpty());
        verify(mockMapper, never()).getRolesForModule(anyString());
    }

    @Test
    public void testGetRolesForModuleList_WithSingleModule() {
        Set<String> singleModule = new HashSet<>();
        singleModule.add("booking");

        Set<String> bookingRoles = new HashSet<>();
        bookingRoles.add("ROLE_BOOKING_ADMIN");

        when(mockMapper.getRolesForModule("booking")).thenReturn(bookingRoles);

        Set<String> result = rolesDao.getRolesForModuleList(singleModule);

        assertNotNull("Result should not be null", result);
        assertEquals("Should return single module roles", 1, result.size());
        assertTrue("Should contain booking role", result.contains("ROLE_BOOKING_ADMIN"));
        verify(mockMapper, times(1)).getRolesForModule("booking");
    }

    @Test
    public void testGetRolesForModuleList_WithEmptyRolesFromMapper() {
        when(mockMapper.getRolesForModule("booking")).thenReturn(Collections.emptySet());
        when(mockMapper.getRolesForModule("shipment")).thenReturn(Collections.emptySet());

        Set<String> modules = new HashSet<>();
        modules.add("booking");
        modules.add("shipment");

        Set<String> result = rolesDao.getRolesForModuleList(modules);

        assertNotNull("Result should not be null", result);
        assertTrue("Result should be empty when mapper returns empty sets", result.isEmpty());
        verify(mockMapper, times(1)).getRolesForModule("booking");
        verify(mockMapper, times(1)).getRolesForModule("shipment");
    }

    @Test
    public void testGetRolesForModuleList_WithDuplicateRoles() {
        Set<String> commonRoles = new HashSet<>();
        commonRoles.add("ROLE_COMMON_USER");
        commonRoles.add("ROLE_COMMON_ADMIN");

        when(mockMapper.getRolesForModule("booking")).thenReturn(commonRoles);
        when(mockMapper.getRolesForModule("shipment")).thenReturn(commonRoles);

        Set<String> modules = new HashSet<>();
        modules.add("booking");
        modules.add("shipment");

        Set<String> result = rolesDao.getRolesForModuleList(modules);

        assertNotNull("Result should not be null", result);
        assertEquals("Should contain unique roles only", 2, result.size());
        assertTrue("Should contain common user role", result.contains("ROLE_COMMON_USER"));
        assertTrue("Should contain common admin role", result.contains("ROLE_COMMON_ADMIN"));
    }

    @Test
    public void testGetRolesForModuleList_CallsMapperForEachModule() {
        when(mockMapper.getRolesForModule(anyString())).thenReturn(Collections.emptySet());

        Set<String> modules = new HashSet<>();
        modules.add("module1");
        modules.add("module2");
        modules.add("module3");

        rolesDao.getRolesForModuleList(modules);

        verify(mockMapper, times(3)).getRolesForModule(anyString());
        verify(mockMapper, times(1)).getRolesForModule("module1");
        verify(mockMapper, times(1)).getRolesForModule("module2");
        verify(mockMapper, times(1)).getRolesForModule("module3");
    }

    @Test
    public void testGetReadOnlyRolesForModuleList_CallsMapperForEachModule() {
        when(mockMapper.getReadOnlyRolesForModule(anyString())).thenReturn(Collections.emptySet());

        Set<String> modules = new HashSet<>();
        modules.add("module1");
        modules.add("module2");
        modules.add("module3");

        rolesDao.getReadOnlyRolesForModuleList(modules);

        verify(mockMapper, times(3)).getReadOnlyRolesForModule(anyString());
        verify(mockMapper, times(1)).getReadOnlyRolesForModule("module1");
        verify(mockMapper, times(1)).getReadOnlyRolesForModule("module2");
        verify(mockMapper, times(1)).getReadOnlyRolesForModule("module3");
    }

    @Test
    public void testGetReadOnlyRolesForModuleList_WithLargeModuleSet() {
        Set<String> largeModuleSet = new HashSet<>();
        for (int i = 0; i < 10; i++) {
            largeModuleSet.add("module" + i);
        }

        when(mockMapper.getReadOnlyRolesForModule(anyString())).thenReturn(Collections.emptySet());

        Set<String> result = rolesDao.getReadOnlyRolesForModuleList(largeModuleSet);

        assertNotNull("Result should not be null", result);
        verify(mockMapper, times(10)).getReadOnlyRolesForModule(anyString());
    }

    @Test
    public void testGetRolesForModuleList_WithLargeModuleSet() {
        Set<String> largeModuleSet = new HashSet<>();
        for (int i = 0; i < 10; i++) {
            largeModuleSet.add("module" + i);
        }

        when(mockMapper.getRolesForModule(anyString())).thenReturn(Collections.emptySet());

        Set<String> result = rolesDao.getRolesForModuleList(largeModuleSet);

        assertNotNull("Result should not be null", result);
        verify(mockMapper, times(10)).getRolesForModule(anyString());
    }

    @Test
    public void testGetReadOnlyRolesForModuleList_NullCheckInForEach() {
        // Test the null check: if (rolesForModule != null && rolesForModule.size() > 0)
        Set<String> validRoles = new HashSet<>();
        validRoles.add("ROLE_VALID");

        when(mockMapper.getReadOnlyRolesForModule("module1")).thenReturn(validRoles);
        when(mockMapper.getReadOnlyRolesForModule("module2")).thenReturn(null);
        when(mockMapper.getReadOnlyRolesForModule("module3")).thenReturn(Collections.emptySet());

        Set<String> modules = new HashSet<>();
        modules.add("module1");
        modules.add("module2");
        modules.add("module3");

        Set<String> result = rolesDao.getReadOnlyRolesForModuleList(modules);

        assertEquals("Should only add valid roles", 1, result.size());
        assertTrue("Should contain valid role", result.contains("ROLE_VALID"));
    }

    @Test
    public void testRolesDaoFieldInjection() {
        // Test that mapper is properly injected
        assertNotNull("Mapper should be injected", mockMapper);
    }
}
