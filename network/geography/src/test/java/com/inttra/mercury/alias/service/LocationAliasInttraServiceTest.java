package com.inttra.mercury.alias.service;

import com.inttra.mercury.alias.model.*;
import com.inttra.mercury.alias.persistence.LocationAliasInttraRepository;
import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.persistence.GeographyDao;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.WebApplicationException;
import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class LocationAliasInttraServiceTest {

    private static final int COMPANY_ID = 119;
    private static final int LOCATION_ID = 265035;
    private static final int OWNER_ENTITY_ID = 1000;
    private static final BigDecimal ENTITY_ID = BigDecimal.valueOf(149861);
    private static final BigDecimal USER_ID = BigDecimal.valueOf(1000);

    private static final Long INTTRA_COMPANY_ID = 1000l;
    private static final Integer INTTRA_ENTITY_ID = 149861;
    private static final String CITY_UN_CODE = "INAMD";

    @Mock
    private GeographyDao geographyRepository;
    @Mock
    private LocationAliasInttraRepository aliasRepository;
    @InjectMocks
    private LocationAliasInttraService locationAliasInttraService;

    private InttraLocationAliasEntity newNonPrimeAliasEntity;
    private InttraLocationAliasEntity newPrimeAliasEntity;
    private InttraLocationAlias newNonPrimeAlias;
    private InttraLocationAlias newPrimeAlias;

    private InttraLocationAlias savedPrimeAlias;

    private LocationAlias nonPrimeAlias;
    private LocationAlias primeAlias;

    @Before
    public void setUp() throws Exception {
        this.nonPrimeAlias = new LocationAlias(OwnerEntityType.PARTICIPANT, COMPANY_ID, LOCATION_ID,
                                             "LocationAliasForAhmedabad1", false, true,
                                             true,
                                             "LocationAliasForAhmedabad1 description");

        this.primeAlias = new LocationAlias(OwnerEntityType.PARTICIPANT, COMPANY_ID, LOCATION_ID,
                                       "LocationAliasForAhmedabad1", true, true,
                                       true,
                                       "LocationAliasForAhmedabad1 description");

        this.newNonPrimeAliasEntity = InttraLocationAliasEntity.builder()
                .aliasEntityId(BigDecimal.valueOf(9999999))
                .aliasTypeId(BigDecimal.valueOf(LocationAliasType.GeographyUIAlias.getEntityTypeCode()))
                .ownerEntityId(BigDecimal.valueOf(OWNER_ENTITY_ID))
                .ownerEntityTypeId(new BigDecimal(InttraLocationOwnerEntityType.Organization.getCode()))
                .entityId(BigDecimal.valueOf(INTTRA_ENTITY_ID))
                .deleted(BigDecimal.valueOf(0))
                .createdByUserId(USER_ID)
                .modifiedByUserId(USER_ID)
                .build();

        this.newPrimeAliasEntity = InttraLocationAliasEntity.builder()
                .aliasEntityId(BigDecimal.valueOf(9999998))
                .aliasTypeId(BigDecimal.valueOf(LocationAliasType.Geography.getEntityTypeCode()))
                .ownerEntityId(BigDecimal.valueOf(OWNER_ENTITY_ID))
                .ownerEntityTypeId(new BigDecimal(InttraLocationOwnerEntityType.Organization.getCode()))
                .entityId(BigDecimal.valueOf(INTTRA_ENTITY_ID))
                .deleted(BigDecimal.valueOf(0))
                .createdByUserId(USER_ID)
                .modifiedByUserId(USER_ID)
                .build();

        this.newNonPrimeAlias = InttraLocationAlias.builder()
                .alias("LocationAliasForAhmedabad1")
                .aliasEntityId(BigDecimal.valueOf(9999999))
                .deleted(new BigDecimal(0))
                .modifiedByUserId(USER_ID)
                .build();

        this.newPrimeAlias = InttraLocationAlias.builder()
                .alias("LocationAliasForAhmedabad1")
                .aliasEntityId(BigDecimal.valueOf(9999998))
                .deleted(new BigDecimal(0))
                .modifiedByUserId(USER_ID)
                .build();

        this.savedPrimeAlias = InttraLocationAlias.builder()
                .aliasId(BigDecimal.valueOf(999998))
                .alias("LocationAliasForAhmedabad1")
                .aliasEntityId(BigDecimal.valueOf(9999998))
                .deleted(new BigDecimal(0))
                .modifiedByUserId(USER_ID)
                .build();

        when(aliasRepository.getInttraCompanyId(COMPANY_ID)).thenReturn(INTTRA_COMPANY_ID);
        when(geographyRepository.getById(LOCATION_ID)).thenReturn(Optional.of(Geography.builder().unLocode(CITY_UN_CODE).build()));
        when(aliasRepository.getEntityId(CITY_UN_CODE)).thenReturn(INTTRA_ENTITY_ID);

    }

    @Test(expected = WebApplicationException.class)
    public void shouldPropagateAliasAlreadyExistException() {

        when(aliasRepository.isAliasExists(BigDecimal.valueOf(OWNER_ENTITY_ID),
                                           BigDecimal.valueOf(InttraLocationOwnerEntityType.Organization.getCode()),
                                           ENTITY_ID,
                                           primeAlias.getAlias())).thenReturn(true);

        locationAliasInttraService.create(primeAlias, USER_ID);
    }

    @Test
    public void shouldCreateAliasAsNotPrime() {
        when(aliasRepository.isAliasExists(BigDecimal.valueOf(OWNER_ENTITY_ID),
                                           BigDecimal.valueOf(InttraLocationOwnerEntityType.Organization.getCode()),
                                           ENTITY_ID,
                                           primeAlias.getAlias())).thenReturn(false);

        initTaskForNonPrimeAlias();

        InttraLocationAlias alias = locationAliasInttraService.create(nonPrimeAlias, USER_ID);

        Assert.assertNotNull(alias);

        verify(geographyRepository, times(1)).getById(LOCATION_ID);
        verify(aliasRepository, times(1)).getInttraCompanyId(COMPANY_ID);
        verify(aliasRepository, times(1)).getEntityId(CITY_UN_CODE);
        verify(aliasRepository, times(1)).isAliasExists(any(), any(), any(), any());
        verify(aliasRepository, times(1)).getAliasEntity(LocationAliasType.GeographyUIAlias.getEntityTypeCode(),
                                            BigDecimal.valueOf(OWNER_ENTITY_ID),
                                            BigDecimal.valueOf(InttraLocationOwnerEntityType.Organization.getCode()),
                                            ENTITY_ID);
        verify(aliasRepository, times(1)).createAlias(newNonPrimeAlias);
        verifyNoMoreInteractions(geographyRepository, aliasRepository);
    }

    @Test
    public void shouldCreateAliasAsPrime() {
        when(aliasRepository.isAliasExists(BigDecimal.valueOf(OWNER_ENTITY_ID),
                                           BigDecimal.valueOf(InttraLocationOwnerEntityType.Organization.getCode()),
                                           ENTITY_ID,
                                           primeAlias.getAlias())).thenReturn(false);

        initTaskForPrimeAlias();

        InttraLocationAlias alias = locationAliasInttraService.create(primeAlias, USER_ID);

        Assert.assertNotNull(alias);

        verify(geographyRepository, times(1)).getById(LOCATION_ID);
        verify(aliasRepository, times(1)).getInttraCompanyId(COMPANY_ID);
        verify(aliasRepository, times(1)).getEntityId(CITY_UN_CODE);
        verify(aliasRepository, times(1)).isAliasExists(any(), any(), any(), any());
        verify(aliasRepository, times(1)).getAliasEntity(LocationAliasType.Geography.getEntityTypeCode(),BigDecimal.valueOf(OWNER_ENTITY_ID),
                                                         BigDecimal.valueOf(InttraLocationOwnerEntityType.Organization.getCode()),
                                                         ENTITY_ID);
        verify(aliasRepository, times(1)).updateAliasEntity(any());
        verify(aliasRepository, times(1)).createAlias(newPrimeAlias);
        verifyNoMoreInteractions(geographyRepository, aliasRepository);
    }

    @Test(expected = WebApplicationException.class)
    public void shouldPropagateAliasNotFoundExceptionWhileUpdateAlias() {
        LocationAlias oldAlias = new LocationAlias(OwnerEntityType.PARTICIPANT, OWNER_ENTITY_ID,
                                                   LOCATION_ID, "ExistingAlias", true, true,
                                                   true, "ExistingAlias description");
        LocationAlias changedAlias = new LocationAlias(OwnerEntityType.PARTICIPANT, OWNER_ENTITY_ID,
                                                       LOCATION_ID, "ChangedAlias", true, true,
                                                       true, "ChangedAlias description");

        when(aliasRepository.getAlias(any(), any(), any())).thenReturn(null);

        locationAliasInttraService.update(oldAlias, changedAlias, USER_ID);
    }

    @Test
    public void shouldUpdateAliasSuccessfully() {

        LocationAlias oldAlias = new LocationAlias(OwnerEntityType.PARTICIPANT, OWNER_ENTITY_ID,
                                                   LOCATION_ID, "ExistingAlias", true, true,
                                                   true, "ExistingAlias description");
        LocationAlias changedAlias = new LocationAlias(OwnerEntityType.PARTICIPANT, OWNER_ENTITY_ID,
                                                       LOCATION_ID, "ChangedAlias", true, true,
                                                       true, "ChangedAlias description");
        InttraLocationAlias existingAlias = InttraLocationAlias.builder()
                .alias("ExistingAlias")
                .aliasEntityId(BigDecimal.valueOf(9999999))
                .deleted(new BigDecimal(0))
                .modifiedByUserId(USER_ID)
                .build();
        InttraLocationAlias changedInttraAlias = InttraLocationAlias.builder()
                .alias("ChangedAlias")
                .aliasEntityId(BigDecimal.valueOf(9999999))
                .deleted(new BigDecimal(0))
                .modifiedByUserId(USER_ID)
                .build();

        when(aliasRepository.getAlias(any(), any(), any())).thenReturn(existingAlias);
        when(aliasRepository.updateAlias(existingAlias)).thenReturn(changedInttraAlias);

        InttraLocationAlias updatedAlias = locationAliasInttraService.update(oldAlias, changedAlias, USER_ID);

        verify(geographyRepository, times(1)).getById(LOCATION_ID);
        verify(aliasRepository, times(1)).getInttraCompanyId(OWNER_ENTITY_ID);
        verify(aliasRepository, times(1)).getEntityId(CITY_UN_CODE);
        verify(aliasRepository, times(1)).getAlias(any(), any(), any());
        verify(aliasRepository, times(1)).updateAlias(existingAlias);
        Assert.assertNotNull(updatedAlias);
        Assert.assertEquals(changedInttraAlias.getAlias(), updatedAlias.getAlias());
        verifyNoMoreInteractions(geographyRepository, aliasRepository);
    }


    @Test
    public void shouldUpdatePrimeAliasSuccessfully() {

        LocationAlias oldAlias = new LocationAlias(OwnerEntityType.PARTICIPANT, OWNER_ENTITY_ID,
                                                   LOCATION_ID, "ExistingAlias", false, true,
                                                   true, "ExistingAlias description");
        LocationAlias changedAlias = new LocationAlias(OwnerEntityType.PARTICIPANT, OWNER_ENTITY_ID,
                                                       LOCATION_ID, "ChangedAlias", true, true,
                                                       true, "ChangedAlias description");
        InttraLocationAlias existingAlias = InttraLocationAlias.builder()
                .alias("ExistingAlias")
                .aliasEntityId(BigDecimal.valueOf(9999998))
                .deleted(new BigDecimal(0))
                .modifiedByUserId(USER_ID)
                .build();
        InttraLocationAlias changedInttraAlias = InttraLocationAlias.builder()
                .alias("ChangedAlias")
                .aliasEntityId(BigDecimal.valueOf(9999999))
                .deleted(new BigDecimal(0))
                .modifiedByUserId(USER_ID)
                .build();

        when(aliasRepository.getAlias(any(), any(), any())).thenReturn(existingAlias);
        when(aliasRepository.updateAlias(existingAlias)).thenReturn(changedInttraAlias);

        when(aliasRepository.getAliasEntityById(existingAlias.getAliasEntityId())).thenReturn(newNonPrimeAliasEntity);
        when(aliasRepository.getAliasEntity(LocationAliasType.Geography.getEntityTypeCode(),BigDecimal.valueOf(OWNER_ENTITY_ID),
                                            BigDecimal.valueOf(InttraLocationOwnerEntityType.Organization.getCode()),
                                            ENTITY_ID)).thenReturn(null);
        when(aliasRepository.createAliasEntity(any())).thenReturn(this.newPrimeAliasEntity);

        InttraLocationAlias updatedAlias = locationAliasInttraService.update(oldAlias, changedAlias, USER_ID);

        verify(geographyRepository, times(1)).getById(LOCATION_ID);
        verify(aliasRepository, times(1)).getInttraCompanyId(OWNER_ENTITY_ID);
        verify(aliasRepository, times(1)).getEntityId(CITY_UN_CODE);
        verify(aliasRepository, times(1)).getAlias(any(), any(), any());
        verify(aliasRepository, times(1)).updateAlias(existingAlias);
        verify(aliasRepository, times(1)).getAliasEntityById(existingAlias.getAliasEntityId());
        verify(aliasRepository, times(1)).getAliasEntity(LocationAliasType.Geography.getEntityTypeCode(),BigDecimal.valueOf(OWNER_ENTITY_ID),
                                                         BigDecimal.valueOf(InttraLocationOwnerEntityType.Organization.getCode()),
                                                         ENTITY_ID);
        verify(aliasRepository, times(1)).createAliasEntity(any());
        Assert.assertNotNull(updatedAlias);
        Assert.assertEquals(changedInttraAlias.getAlias(), updatedAlias.getAlias());
        verifyNoMoreInteractions(geographyRepository, aliasRepository);
    }


    @Test(expected = WebApplicationException.class)
    public void shouldPropagateAliasNotFoundExceptionWhileDeleteAlias() {
        LocationAlias oldAlias = new LocationAlias(OwnerEntityType.PARTICIPANT, OWNER_ENTITY_ID,
                                                   LOCATION_ID, "ExistingAlias", true, true,
                                                   true, "ExistingAlias description");

        when(aliasRepository.getAlias(any(), any(), any())).thenReturn(null);

        locationAliasInttraService.delete(oldAlias, USER_ID);
    }

    @Test
    public void shouldDeleteAliasSuccessfully() {

        LocationAlias oldAlias = new LocationAlias(OwnerEntityType.PARTICIPANT, OWNER_ENTITY_ID,
                                                   LOCATION_ID, "ExistingAlias", true, true,
                                                   true, "ExistingAlias description");
        InttraLocationAlias existingAlias = InttraLocationAlias.builder()
                .alias("ExistingAlias")
                .aliasEntityId(BigDecimal.valueOf(9999999))
                .deleted(new BigDecimal(0))
                .modifiedByUserId(USER_ID)
                .build();
        InttraLocationAlias changedInttraAlias = InttraLocationAlias.builder()
                .alias("ChangedAlias")
                .aliasEntityId(BigDecimal.valueOf(9999999))
                .deleted(new BigDecimal(1))
                .modifiedByUserId(USER_ID)
                .build();

        InttraLocationAliasEntity existingAliasEntity = InttraLocationAliasEntity.builder()
                .aliasEntityId(BigDecimal.valueOf(9999999))
                .aliasTypeId(BigDecimal.valueOf(LocationAliasType.GeographyUIAlias.getEntityTypeCode()))
                .ownerEntityId(BigDecimal.valueOf(OWNER_ENTITY_ID))
                .ownerEntityTypeId(new BigDecimal(InttraLocationOwnerEntityType.Organization.getCode()))
                .entityId(BigDecimal.valueOf(1000))
                .deleted(BigDecimal.valueOf(0))
                .createdByUserId(USER_ID)
                .modifiedByUserId(USER_ID)
                .build();


        when(aliasRepository.getAlias(any(), any(), any())).thenReturn(existingAlias);
        when(aliasRepository.updateAlias(existingAlias)).thenReturn(changedInttraAlias);
        when(aliasRepository.getAliasEntityById(existingAlias.getAliasEntityId())).thenReturn(existingAliasEntity);

        locationAliasInttraService.delete(oldAlias, USER_ID);

        verify(geographyRepository, times(1)).getById(LOCATION_ID);
        verify(aliasRepository, times(1)).getInttraCompanyId(OWNER_ENTITY_ID);
        verify(aliasRepository, times(1)).getEntityId(CITY_UN_CODE);
        verify(aliasRepository, times(1)).getAlias(any(), any(), any());
        verify(aliasRepository, times(1)).updateAlias(existingAlias);
        verify(aliasRepository, times(1)).getAliasEntityById(existingAlias.getAliasEntityId());
        verify(aliasRepository, times(1)).updateAliasEntity(any());
        verifyNoMoreInteractions(geographyRepository, aliasRepository);
    }


    private void initTaskForNonPrimeAlias() {
        when(aliasRepository.getAliasEntity(LocationAliasType.GeographyUIAlias.getEntityTypeCode(),
                                            BigDecimal.valueOf(OWNER_ENTITY_ID),
                                            BigDecimal.valueOf(InttraLocationOwnerEntityType.Organization.getCode()),
                                            ENTITY_ID))
                .thenReturn(this.newNonPrimeAliasEntity);

        when(aliasRepository.createAlias(newNonPrimeAlias)).thenReturn(newNonPrimeAlias);
    }

    private void initTaskForPrimeAlias() {
        when(aliasRepository.getAliasEntity(LocationAliasType.Geography.getEntityTypeCode(),BigDecimal.valueOf(OWNER_ENTITY_ID),
                                            BigDecimal.valueOf(InttraLocationOwnerEntityType.Organization.getCode()),
                                            ENTITY_ID))
                .thenReturn(this.newPrimeAliasEntity);

        when(aliasRepository.createAlias(newPrimeAlias)).thenReturn(savedPrimeAlias);
    }

}
