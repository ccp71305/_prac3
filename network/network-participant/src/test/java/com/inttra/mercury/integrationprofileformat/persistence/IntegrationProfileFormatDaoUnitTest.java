package com.inttra.mercury.integrationprofileformat.persistence;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import com.inttra.mercury.integrationprofileformat.persistence.mapper.aurora.IntegrationProfileFormatMapper;
import com.inttra.mercury.integrationprofileformat.persistence.mapper.aurora.IntegrationProfileFormatReadOnlyMapper;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyBoolean;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("IntegrationProfileFormatDao - Unit Tests")
class IntegrationProfileFormatDaoUnitTest {

    @Mock
    private IntegrationProfileFormatMapper mapper;

    @Mock
    private IntegrationProfileFormatReadOnlyMapper readOnlyMapper;

    @InjectMocks
    private IntegrationProfileFormatDao dao;

    private IntegrationProfileFormat testFormat;
    private IntegrationProfileFormatAttribute testAttribute;
    private InttraPrincipal testPrincipal;

    @BeforeEach
    void setUp() {
        testAttribute = IntegrationProfileFormatAttribute.builder()
            .integrationProfileFormatAttributeId(1)
            .code("testCode")
            .value("testValue")
            .build();

        testFormat = IntegrationProfileFormat.builder()
            .integrationProfileFormatId(1)
            .integrationProfileId(100)
            .formatId(200)
            .transformer("TestTransformer")
            .active(true)
            .integrationProfileFormatAttributes(new ArrayList<>(List.of(testAttribute)))
            .build();

        testPrincipal = new InttraPrincipal();
        testPrincipal.setId("testUser");
    }

    @Test
    @DisplayName("getIntegrationProfileFormatById - with valid id - should return format")
    void getIntegrationProfileFormatById_withValidId_shouldReturnFormat() {
        when(readOnlyMapper.selectById(1)).thenReturn(testFormat);

        IntegrationProfileFormat result = dao.getIntegrationProfileFormatById(1);

        assertNotNull(result);
        assertEquals(1, result.getIntegrationProfileFormatId());
        verify(readOnlyMapper, times(1)).selectById(1);
    }

    @Test
    @DisplayName("getIntegrationProfileFormatById - with non-existing id - should return null")
    void getIntegrationProfileFormatById_withNonExistingId_shouldReturnNull() {
        when(readOnlyMapper.selectById(999)).thenReturn(null);

        IntegrationProfileFormat result = dao.getIntegrationProfileFormatById(999);

        assertEquals(null, result);
        verify(readOnlyMapper, times(1)).selectById(999);
    }

    @Test
    @DisplayName("getAllIntegrationProfileFormats - should return all formats")
    void getAllIntegrationProfileFormats_shouldReturnAllFormats() {
        List<IntegrationProfileFormat> formats = List.of(testFormat);
        when(readOnlyMapper.selectAll()).thenReturn(formats);

        List<IntegrationProfileFormat> result = dao.getAllIntegrationProfileFormats();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(readOnlyMapper, times(1)).selectAll();
    }

    @Test
    @DisplayName("getAllIntegrationProfileFormats - with empty list - should return empty list")
    void getAllIntegrationProfileFormats_withEmptyList_shouldReturnEmptyList() {
        when(readOnlyMapper.selectAll()).thenReturn(Collections.emptyList());

        List<IntegrationProfileFormat> result = dao.getAllIntegrationProfileFormats();

        assertNotNull(result);
        assertEquals(0, result.size());
        verify(readOnlyMapper, times(1)).selectAll();
    }

    @Test
    @DisplayName("getIntegrationProfileFormat - with criteria - should return matching formats")
    void getIntegrationProfileFormat_withCriteria_shouldReturnMatchingFormats() {
        List<IntegrationProfileFormat> formats = List.of(testFormat);
        when(readOnlyMapper.select(any(IntegrationProfileFormat.class))).thenReturn(formats);

        List<IntegrationProfileFormat> result = dao.getIntegrationProfileFormat(testFormat);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(readOnlyMapper, times(1)).select(testFormat);
    }

    @Test
    @DisplayName("addIntegrationProfileFormat - with valid format - should insert and return format")
    void addIntegrationProfileFormat_withValidFormat_shouldInsertAndReturnFormat() {
        IntegrationProfileFormat formatToAdd = IntegrationProfileFormat.builder()
            .integrationProfileFormatId(0)
            .integrationProfileId(100)
            .formatId(200)
            .integrationProfileFormatAttributes(new ArrayList<>(List.of(testAttribute)))
            .build();

        when(mapper.selectById(anyInt())).thenReturn(testFormat);

        IntegrationProfileFormat result = dao.addIntegrationProfileFormat(formatToAdd);

        assertNotNull(result);
        verify(mapper, times(1)).insert(formatToAdd);
        verify(mapper, times(1)).insertIntegrationProfileFormatAttribute(any(IntegrationProfileFormatAttribute.class));
        verify(mapper, times(1)).selectById(anyInt());
    }

    @Test
    @DisplayName("addIntegrationProfileFormat - with null attributes - should insert without attributes")
    void addIntegrationProfileFormat_withNullAttributes_shouldInsertWithoutAttributes() {
        IntegrationProfileFormat formatToAdd = IntegrationProfileFormat.builder()
            .integrationProfileFormatId(0)
            .integrationProfileId(100)
            .formatId(200)
            .integrationProfileFormatAttributes(null)
            .build();

        when(mapper.selectById(anyInt())).thenReturn(testFormat);

        IntegrationProfileFormat result = dao.addIntegrationProfileFormat(formatToAdd);

        assertNotNull(result);
        verify(mapper, times(1)).insert(formatToAdd);
        verify(mapper, never()).insertIntegrationProfileFormatAttribute(any(IntegrationProfileFormatAttribute.class));
        verify(mapper, times(1)).selectById(anyInt());
    }

    @Test
    @DisplayName("addIntegrationProfileFormat - with empty attributes - should insert without attributes")
    void addIntegrationProfileFormat_withEmptyAttributes_shouldInsertWithoutAttributes() {
        IntegrationProfileFormat formatToAdd = IntegrationProfileFormat.builder()
            .integrationProfileFormatId(0)
            .integrationProfileId(100)
            .formatId(200)
            .integrationProfileFormatAttributes(Collections.emptyList())
            .build();

        when(mapper.selectById(anyInt())).thenReturn(testFormat);

        IntegrationProfileFormat result = dao.addIntegrationProfileFormat(formatToAdd);

        assertNotNull(result);
        verify(mapper, times(1)).insert(formatToAdd);
        verify(mapper, never()).insertIntegrationProfileFormatAttribute(any(IntegrationProfileFormatAttribute.class));
        verify(mapper, times(1)).selectById(anyInt());
    }

    @Test
    @DisplayName("addIntegrationProfileFormat - with duplicate attribute codes - should throw IllegalArgumentException")
    void addIntegrationProfileFormat_withDuplicateAttributeCodes_shouldThrowIllegalArgumentException() {
        IntegrationProfileFormatAttribute attr1 = IntegrationProfileFormatAttribute.builder()
            .code("duplicateCode")
            .value("value1")
            .build();

        IntegrationProfileFormatAttribute attr2 = IntegrationProfileFormatAttribute.builder()
            .code("duplicateCode")
            .value("value2")
            .build();

        IntegrationProfileFormat formatToAdd = IntegrationProfileFormat.builder()
            .integrationProfileFormatId(0)
            .integrationProfileId(100)
            .formatId(200)
            .integrationProfileFormatAttributes(new ArrayList<>(List.of(attr1, attr2)))
            .build();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            dao.addIntegrationProfileFormat(formatToAdd)
        );

        assertNotNull(exception.getMessage());
        verify(mapper, never()).insert(any(IntegrationProfileFormat.class));
    }

    @Test
    @DisplayName("updateIntegrationProfileFormat - with valid format - should update and return format")
    void updateIntegrationProfileFormat_withValidFormat_shouldUpdateAndReturnFormat() {
        when(mapper.selectById(1)).thenReturn(testFormat);

        IntegrationProfileFormat result = dao.updateIntegrationProfileFormat(testFormat);

        assertNotNull(result);
        verify(mapper, times(1)).update(any(IntegrationProfileFormat.class));
        verify(mapper, times(1)).updateIntegrationProfileFormatAttribute(any(IntegrationProfileFormatAttribute.class));
    }

    @Test
    @DisplayName("updateIntegrationProfileFormat - with new attribute - should insert new attribute")
    void updateIntegrationProfileFormat_withNewAttribute_shouldInsertNewAttribute() {
        IntegrationProfileFormatAttribute newAttribute = IntegrationProfileFormatAttribute.builder()
            .integrationProfileFormatAttributeId(0)
            .code("newCode")
            .value("newValue")
            .build();

        IntegrationProfileFormat formatToUpdate = IntegrationProfileFormat.builder()
            .integrationProfileFormatId(1)
            .integrationProfileId(100)
            .formatId(200)
            .integrationProfileFormatAttributes(new ArrayList<>(List.of(testAttribute, newAttribute)))
            .build();

        when(mapper.selectById(1)).thenReturn(testFormat);

        IntegrationProfileFormat result = dao.updateIntegrationProfileFormat(formatToUpdate);

        assertNotNull(result);
        verify(mapper, times(1)).update(any(IntegrationProfileFormat.class));
        verify(mapper, times(1)).insertIntegrationProfileFormatAttribute(newAttribute);
        verify(mapper, times(1)).updateIntegrationProfileFormatAttribute(testAttribute);
    }

    @Test
    @DisplayName("updateIntegrationProfileFormat - with null attributes - should update without attributes")
    void updateIntegrationProfileFormat_withNullAttributes_shouldUpdateWithoutAttributes() {
        IntegrationProfileFormat formatToUpdate = IntegrationProfileFormat.builder()
            .integrationProfileFormatId(1)
            .integrationProfileId(100)
            .formatId(200)
            .integrationProfileFormatAttributes(null)
            .build();

        when(mapper.selectById(1)).thenReturn(testFormat);

        IntegrationProfileFormat result = dao.updateIntegrationProfileFormat(formatToUpdate);

        assertNotNull(result);
        verify(mapper, times(1)).update(any(IntegrationProfileFormat.class));
        verify(mapper, never()).insertIntegrationProfileFormatAttribute(any(IntegrationProfileFormatAttribute.class));
        verify(mapper, never()).updateIntegrationProfileFormatAttribute(any(IntegrationProfileFormatAttribute.class));
    }

    @Test
    @DisplayName("updateIntegrationProfileFormat - with code change - should throw ForbiddenException")
    void updateIntegrationProfileFormat_withCodeChange_shouldThrowForbiddenException() {
        IntegrationProfileFormatAttribute changedAttribute = IntegrationProfileFormatAttribute.builder()
            .integrationProfileFormatAttributeId(1)
            .code("changedCode")
            .value("testValue")
            .build();

        IntegrationProfileFormat formatToUpdate = IntegrationProfileFormat.builder()
            .integrationProfileFormatId(1)
            .integrationProfileId(100)
            .formatId(200)
            .integrationProfileFormatAttributes(new ArrayList<>(List.of(changedAttribute)))
            .build();

        when(mapper.selectById(1)).thenReturn(testFormat);

        ForbiddenException exception = assertThrows(ForbiddenException.class, () ->
            dao.updateIntegrationProfileFormat(formatToUpdate)
        );

        assertNotNull(exception.getMessage());
        verify(mapper, never()).update(any(IntegrationProfileFormat.class));
    }

    @Test
    @DisplayName("updateIntegrationProfileFormat - with duplicate codes - should throw IllegalArgumentException")
    void updateIntegrationProfileFormat_withDuplicateCodes_shouldThrowIllegalArgumentException() {
        IntegrationProfileFormatAttribute attr2 = IntegrationProfileFormatAttribute.builder()
            .integrationProfileFormatAttributeId(2)
            .code("testCode")
            .value("duplicateValue")
            .build();

        IntegrationProfileFormat formatToUpdate = IntegrationProfileFormat.builder()
            .integrationProfileFormatId(1)
            .integrationProfileId(100)
            .formatId(200)
            .integrationProfileFormatAttributes(new ArrayList<>(List.of(testAttribute, attr2)))
            .build();

        when(mapper.selectById(1)).thenReturn(testFormat);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            dao.updateIntegrationProfileFormat(formatToUpdate)
        );

        assertNotNull(exception.getMessage());
        verify(mapper, never()).update(any(IntegrationProfileFormat.class));
    }

    @Test
    @DisplayName("deleteIntegrationProfileFormat - with valid id - should delete format and attributes")
    void deleteIntegrationProfileFormat_withValidId_shouldDeleteFormatAndAttributes() {

        assertDoesNotThrow(() -> dao.deleteIntegrationProfileFormat(1));

        verify(mapper, times(1)).deleteIntegrationProfileFormatAttribute(1);
        verify(mapper, times(1)).delete(1);
    }

    @Test
    @DisplayName("updateIntegrationProfileFormatStatus - with valid id - should update status")
    void updateIntegrationProfileFormatStatus_withValidId_shouldUpdateStatus() {
        when(mapper.selectById(1)).thenReturn(testFormat);

        IntegrationProfileFormat result = dao.updateIntegrationProfileFormatStatus(testPrincipal, 1, false);

        assertNotNull(result);
        verify(mapper, times(2)).selectById(1);
        verify(mapper, times(1)).updateIntegrationProfileFormatStatus(1, false, testPrincipal.getName());
    }

    @Test
    @DisplayName("updateIntegrationProfileFormatStatus - with non-existing id - should throw NotFoundException")
    void updateIntegrationProfileFormatStatus_withNonExistingId_shouldThrowNotFoundException() {
        when(mapper.selectById(999)).thenReturn(null);

        NotFoundException exception = assertThrows(NotFoundException.class, () ->
            dao.updateIntegrationProfileFormatStatus(testPrincipal, 999, true)
        );

        assertNotNull(exception.getMessage());
        verify(mapper, times(1)).selectById(999);
        verify(mapper, never()).updateIntegrationProfileFormatStatus(anyInt(), anyBoolean(), anyString());
    }

    @Test
    @DisplayName("updateIntegrationProfileFormatStatus - with active true - should update to active")
    void updateIntegrationProfileFormatStatus_withActiveTrue_shouldUpdateToActive() {
        when(mapper.selectById(1)).thenReturn(testFormat);

        IntegrationProfileFormat result = dao.updateIntegrationProfileFormatStatus(testPrincipal, 1, true);

        assertNotNull(result);
        verify(mapper, times(1)).updateIntegrationProfileFormatStatus(1, true, testPrincipal.getName());
    }

    @Test
    @DisplayName("getAllIntegrationProfileFormatsByModuleType - with valid module type - should return formats")
    void getAllIntegrationProfileFormatsByModuleType_withValidModuleType_shouldReturnFormats() {
        SubscriptionIPF subscriptionIPF = new SubscriptionIPF();
        List<SubscriptionIPF> formats = List.of(subscriptionIPF);
        when(readOnlyMapper.selectAllByModuleCode("Booking")).thenReturn(formats);

        List<SubscriptionIPF> result = dao.getAllIntegrationProfileFormatsByModuleType(ModuleType.Booking);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(readOnlyMapper, times(1)).selectAllByModuleCode("Booking");
    }

    @Test
    @DisplayName("getAllIntegrationProfileFormatsByModuleType - with different module types - should call with correct names")
    void getAllIntegrationProfileFormatsByModuleType_withDifferentModuleTypes_shouldCallWithCorrectNames() {
        when(readOnlyMapper.selectAllByModuleCode(anyString())).thenReturn(Collections.emptyList());

        dao.getAllIntegrationProfileFormatsByModuleType(ModuleType.Booking);
        dao.getAllIntegrationProfileFormatsByModuleType(ModuleType.ShippingInstruction);

        verify(readOnlyMapper, times(1)).selectAllByModuleCode("Booking");
        verify(readOnlyMapper, times(1)).selectAllByModuleCode("ShippingInstruction");
    }

    @Test
    @DisplayName("addIntegrationProfileFormat - with multiple attributes - should insert all attributes")
    void addIntegrationProfileFormat_withMultipleAttributes_shouldInsertAllAttributes() {
        IntegrationProfileFormatAttribute attr1 = IntegrationProfileFormatAttribute.builder()
            .code("code1")
            .value("value1")
            .build();

        IntegrationProfileFormatAttribute attr2 = IntegrationProfileFormatAttribute.builder()
            .code("code2")
            .value("value2")
            .build();

        IntegrationProfileFormat formatToAdd = IntegrationProfileFormat.builder()
            .integrationProfileFormatId(0)
            .integrationProfileId(100)
            .formatId(200)
            .integrationProfileFormatAttributes(new ArrayList<>(List.of(attr1, attr2)))
            .build();

        when(mapper.selectById(anyInt())).thenReturn(testFormat);

        IntegrationProfileFormat result = dao.addIntegrationProfileFormat(formatToAdd);

        assertNotNull(result);
        verify(mapper, times(1)).insert(formatToAdd);
        verify(mapper, times(2)).insertIntegrationProfileFormatAttribute(any(IntegrationProfileFormatAttribute.class));
    }

    @Test
    @DisplayName("updateIntegrationProfileFormat - with attributes having same code as DB but different attribute id - should throw IllegalArgumentException")
    void updateIntegrationProfileFormat_withAttributesHavingSameCodeAsDBButDifferentAttributeId_shouldThrowIllegalArgumentException() {
        IntegrationProfileFormatAttribute dbAttribute = IntegrationProfileFormatAttribute.builder()
            .integrationProfileFormatAttributeId(5)
            .code("existingCode")
            .value("existingValue")
            .build();

        IntegrationProfileFormat dbFormat = IntegrationProfileFormat.builder()
            .integrationProfileFormatId(1)
            .integrationProfileId(100)
            .formatId(200)
            .integrationProfileFormatAttributes(new ArrayList<>(List.of(dbAttribute)))
            .build();

        IntegrationProfileFormatAttribute requestAttribute = IntegrationProfileFormatAttribute.builder()
            .integrationProfileFormatAttributeId(10)
            .code("existingCode")
            .value("newValue")
            .build();

        IntegrationProfileFormat formatToUpdate = IntegrationProfileFormat.builder()
            .integrationProfileFormatId(1)
            .integrationProfileId(100)
            .formatId(200)
            .integrationProfileFormatAttributes(new ArrayList<>(List.of(requestAttribute)))
            .build();

        when(mapper.selectById(1)).thenReturn(dbFormat);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            dao.updateIntegrationProfileFormat(formatToUpdate)
        );

        assertNotNull(exception.getMessage());
        verify(mapper, never()).update(any(IntegrationProfileFormat.class));
    }

    @Test
    @DisplayName("validateIntegrationProfileFormat - with null format - should not throw")
    void validateIntegrationProfileFormat_withNullFormat_shouldNotThrow() {
        when(mapper.selectById(anyInt())).thenReturn(testFormat);

        // This tests the private method indirectly through addIntegrationProfileFormat
        IntegrationProfileFormat formatToAdd = IntegrationProfileFormat.builder()
            .integrationProfileFormatId(0)
            .integrationProfileId(100)
            .formatId(200)
            .integrationProfileFormatAttributes(null)
            .build();

        assertDoesNotThrow(() -> dao.addIntegrationProfileFormat(formatToAdd));
    }

    @Test
    @DisplayName("updateIntegrationProfileFormat - updates lastModifiedByDateUtc - should set date")
    void updateIntegrationProfileFormat_updatesLastModifiedByDateUtc_shouldSetDate() {
        when(mapper.selectById(1)).thenReturn(testFormat);

        IntegrationProfileFormat formatToUpdate = IntegrationProfileFormat.builder()
            .integrationProfileFormatId(1)
            .integrationProfileId(100)
            .formatId(200)
            .integrationProfileFormatAttributes(null)
            .build();

        dao.updateIntegrationProfileFormat(formatToUpdate);

        assertNotNull(formatToUpdate.getLastModifiedByDateUtc());
        verify(mapper, times(1)).update(formatToUpdate);
    }

    @Test
    @DisplayName("updateIntegrationProfileFormat - with existing attribute - should update lastModifiedByDateUtc on attribute")
    void updateIntegrationProfileFormat_withExistingAttribute_shouldUpdateLastModifiedByDateUtcOnAttribute() {
        IntegrationProfileFormatAttribute existingAttribute = IntegrationProfileFormatAttribute.builder()
            .integrationProfileFormatAttributeId(1)
            .code("testCode")
            .value("updatedValue")
            .build();

        IntegrationProfileFormat formatToUpdate = IntegrationProfileFormat.builder()
            .integrationProfileFormatId(1)
            .integrationProfileId(100)
            .formatId(200)
            .integrationProfileFormatAttributes(new ArrayList<>(List.of(existingAttribute)))
            .build();

        when(mapper.selectById(1)).thenReturn(testFormat);

        dao.updateIntegrationProfileFormat(formatToUpdate);

        assertNotNull(existingAttribute.getLastModifiedByDateUtc());
        verify(mapper, times(1)).updateIntegrationProfileFormatAttribute(existingAttribute);
    }

    @Test
    @DisplayName("addIntegrationProfileFormat - sets integrationProfileFormatId on attributes - should set id")
    void addIntegrationProfileFormat_setsIntegrationProfileFormatIdOnAttributes_shouldSetId() {
        IntegrationProfileFormatAttribute attribute = IntegrationProfileFormatAttribute.builder()
            .code("testCode")
            .value("testValue")
            .integrationProfileFormatId(0)
            .build();

        IntegrationProfileFormat formatToAdd = IntegrationProfileFormat.builder()
            .integrationProfileFormatId(0)
            .integrationProfileId(100)
            .formatId(200)
            .integrationProfileFormatAttributes(new ArrayList<>(List.of(attribute)))
            .build();

        when(mapper.selectById(anyInt())).thenReturn(testFormat);

        dao.addIntegrationProfileFormat(formatToAdd);

        verify(mapper, times(1)).insertIntegrationProfileFormatAttribute(attribute);
    }

    @Test
    @DisplayName("updateIntegrationProfileFormat - sets integrationProfileFormatId on new attributes - should set id")
    void updateIntegrationProfileFormat_setsIntegrationProfileFormatIdOnNewAttributes_shouldSetId() {
        IntegrationProfileFormatAttribute newAttribute = IntegrationProfileFormatAttribute.builder()
            .integrationProfileFormatAttributeId(0)
            .code("newCode")
            .value("newValue")
            .integrationProfileFormatId(0)
            .build();

        IntegrationProfileFormat formatToUpdate = IntegrationProfileFormat.builder()
            .integrationProfileFormatId(1)
            .integrationProfileId(100)
            .formatId(200)
            .integrationProfileFormatAttributes(new ArrayList<>(List.of(newAttribute)))
            .build();

        when(mapper.selectById(1)).thenReturn(testFormat);

        dao.updateIntegrationProfileFormat(formatToUpdate);

        assertEquals(1, newAttribute.getIntegrationProfileFormatId());
        verify(mapper, times(1)).insertIntegrationProfileFormatAttribute(newAttribute);
    }
}
