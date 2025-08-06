package com.inttra.mercury.networkparticipant.service.provider.mercury;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.Entitlement;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.ParticipantHierarchy;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationRequest;
import com.inttra.mercury.networkparticipant.persistence.EntitlementsDao;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import com.inttra.mercury.util.ResourceHelper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class MercuryCompanyServiceTest {

  private SecurityContext securityContext;
  private NetworkParticipantDao networkParticipantDao;
  private EntitlementsDao entitlementsDao;
  private MercuryCompanyService mercuryCompanyService;
  private GeographyService geographyService;

  @Before
  public void setUp() throws Exception {
    this.networkParticipantDao = mock(NetworkParticipantDao.class);
    this.entitlementsDao = mock(EntitlementsDao.class);
    this.geographyService = mock(GeographyService.class);
    securityContext = mock(SecurityContext.class);
    when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(100320).companyId(1000).companyName("Inttra")
            .firstName("Test").surName("User")
            .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
            .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
            .build());

    Country country_india = Country.builder()
            .id(101)
            .standardName("India")
            .identifiers(Collections.singletonList(GeographyIdentifier.<CountryIdentifierType>builder()
                    .type(CountryIdentifierType.ISOAlpha2)
                    .value("IN")
                    .build()))
            .build();

    Country country_brazil = Country.builder()
            .id(102)
            .standardName("Brazil")
            .identifiers(Collections.singletonList(GeographyIdentifier.<CountryIdentifierType>builder()
                    .type(CountryIdentifierType.ISOAlpha2)
                    .value("BR")
                    .build()))
            .build();
    when(geographyService.getCountryByName(eq(country_india.getStandardName()))).thenReturn(Optional.of(country_india));
    when(geographyService.getCountryByName(eq(country_brazil.getStandardName()))).thenReturn(Optional.of(country_brazil));

    this.mercuryCompanyService = new MercuryCompanyService(networkParticipantDao, entitlementsDao, geographyService);
  }

  @Test
  public void createNetworkParticipant() throws IOException {
    CompanyCreationRequest ccRequest1 = ResourceHelper.getJsonResource("networkparticipant/companycreationrequest1.json", CompanyCreationRequest.class);
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    when(networkParticipantDao.addNetworkParticipant(any(NetworkParticipant.class))).thenReturn(NetworkParticipant.builder().id(1001).build());
    mercuryCompanyService.createNetworkParticipant(inttraPrincipal, ccRequest1);
    verify(networkParticipantDao, times(1)).addNetworkParticipant(any(NetworkParticipant.class));
    verify(entitlementsDao, times(4)).addEntitlement(any(Entitlement.class));
    verify(networkParticipantDao, times(1)).getLanguageName(anyString());
    verifyNoMoreInteractions(networkParticipantDao, entitlementsDao);
  }

  @Test
  public void createNetworkParticipantNORole() throws IOException {
    CompanyCreationRequest ccRequest1 = ResourceHelper.getJsonResource("networkparticipant/companycreationrequestNVORole.json", CompanyCreationRequest.class);
    ccRequest1.setScacCode("HC12");
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    when(networkParticipantDao.addNetworkParticipant(any(NetworkParticipant.class))).thenReturn(NetworkParticipant.builder().id(1001).build());
    mercuryCompanyService.createNetworkParticipant(inttraPrincipal, ccRequest1);
    verify(networkParticipantDao, times(1)).addNetworkParticipant(any(NetworkParticipant.class));
    verify(entitlementsDao, times(4)).addEntitlement(any(Entitlement.class));
    verify(networkParticipantDao, times(1)).getLanguageName(anyString());
  }

  @Test
  public void updateCompanyStatus() throws IOException {
    User user = (User) securityContext.getUserPrincipal();
    NetworkParticipant networkParticipant = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).build();
    when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(networkParticipant);
    mercuryCompanyService.updateCompanyStatus(1001,user,"Active");
    verify(networkParticipantDao, times(1)).upsertNetworkParticipant(networkParticipant);
  }

  @Test
  public void testUpdateCompanyAddress() throws IOException{
    Location location = Location.builder().build();
    when(geographyService.getLocationById(location.getId())).thenReturn(location);
    Address address = Address.builder().build();
    when(networkParticipantDao.updateCompanyAddress(address,1001)).thenReturn(address);
  }
  @Test
  public void testUpdateCompanyAddressEx1() throws IOException {
    when(geographyService.isValidGeolocationId("1")).thenReturn(Boolean.TRUE);
    Address address = Address.builder().geoLocationId("1").build();
    when(networkParticipantDao.updateCompanyAddress(address,12)).thenReturn(address);
    mercuryCompanyService.updateCompanyAddress(address, 123);
    verify(geographyService, times(1)).isValidGeolocationId("1");
    verify(networkParticipantDao, times(1)).updateCompanyAddress(any(Address.class),any(Integer.class));
  }
  @Test(expected = IllegalArgumentException.class)
  public void testGeolocationByIdExceptionCase(){
    Address address = Address.builder().geoLocationId("1").build();
    address.setGeoLocationId("abcd");
    mercuryCompanyService.updateCompanyAddress(address, 123);
  }

  @Test(expected = WebApplicationException.class)
  public void updateCompanyStatusWithException() throws IOException {
    User user = (User) securityContext.getUserPrincipal();
    NetworkParticipant networkParticipant = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).build();
    when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(networkParticipant);
    mercuryCompanyService.updateCompanyStatus(12345, user, "Active");
    verify(networkParticipantDao, times(1)).upsertNetworkParticipant(networkParticipant);
  }

  @Test
  public void testCompanyNameSplit() {
    NetworkParticipant networkParticipant = null;

    // Set name to name1
    networkParticipant = NetworkParticipant.builder().name("Test Company").build();
    mercuryCompanyService.prepNetworkParticipant(networkParticipant);
    Assert.assertEquals("Test Company", networkParticipant.getName());
    Assert.assertEquals("Test Company", networkParticipant.getName1());
    Assert.assertTrue(Strings.isNullOrEmpty(networkParticipant.getName2()));

    networkParticipant = NetworkParticipant.builder().name("Test Company Test Company Test Company Test Company").build();
    mercuryCompanyService.prepNetworkParticipant(networkParticipant);
    Assert.assertEquals("Test Company Test Company Test Company Test Company", networkParticipant.getName());
    Assert.assertEquals("Test Company Test Company Test", networkParticipant.getName1());
    Assert.assertEquals("Company Test Company", networkParticipant.getName2());

    networkParticipant = NetworkParticipant.builder().name("TestCompanyTestCompanyTestCompanyTestCompany").build();
    mercuryCompanyService.prepNetworkParticipant(networkParticipant);
    Assert.assertEquals("TestCompanyTestCompanyTestCompanyTestCompany", networkParticipant.getName());
    Assert.assertEquals("TestCompanyTestCompanyTestCompanyTe", networkParticipant.getName1());
    Assert.assertEquals("stCompany", networkParticipant.getName2());

    networkParticipant = NetworkParticipant.builder().name("Test CompanyTestCompanyTestCompanyTestCompany").build();
    mercuryCompanyService.prepNetworkParticipant(networkParticipant);
    Assert.assertEquals("Test CompanyTestCompanyTestCompanyTestCompany", networkParticipant.getName());
    Assert.assertEquals("Test", networkParticipant.getName1());
    Assert.assertEquals("CompanyTestCompanyTestCompanyTestCo", networkParticipant.getName2());
  }

  /**
   * Valid scenarios
   */
  @Test
  public void upsertNetworkIdentifier() {
    NetworkParticipant networkParticipant = getTestNetworkParticipantWithAddress("United States");
    NetworkFunction carrierVoFunction = NetworkFunction.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(true)
            .lastModifiedDateUtc(new Date())
            .lastModifiedBy("testUser")
            .build();
    List<NetworkFunction> functions = new ArrayList<>();
    functions.add(carrierVoFunction);
    NetworkParticipant networkParticipant1 = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).status("active").networkFunction(functions).build();
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    mercuryCompanyService.upsertNetworkIdentifier(inttraPrincipal, getTestNetworkIdentifier(NetworkParticipantIdentifierType.scacCode, "MSCU"), networkParticipant1);
    mercuryCompanyService.upsertNetworkIdentifier(inttraPrincipal, getTestNetworkIdentifier(NetworkParticipantIdentifierType.inttraCompanyId, "100102"), networkParticipant);
    mercuryCompanyService.upsertNetworkIdentifier(inttraPrincipal, getTestNetworkIdentifier(NetworkParticipantIdentifierType.externalCompanyId, "222222"), networkParticipant);
    mercuryCompanyService.upsertNetworkIdentifier(inttraPrincipal, getTestNetworkIdentifier(NetworkParticipantIdentifierType.carrierId, "MS91"), networkParticipant);
    mercuryCompanyService.upsertNetworkIdentifier(inttraPrincipal, getTestNetworkIdentifier(NetworkParticipantIdentifierType.governmentTaxId, "8299189282"), networkParticipant);
  }

  @Test(expected = IllegalArgumentException.class)
  public void upsertNetworkIdentifier_scac_nonCarrierRole() {
    NetworkParticipant networkParticipant1 = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).build();
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    mercuryCompanyService.upsertNetworkIdentifier(
            inttraPrincipal,
            getTestNetworkIdentifier(NetworkParticipantIdentifierType.scacCode, "MSCU"),
            networkParticipant1
    );
  }

  @Test(expected = IllegalArgumentException.class)
  public void upsertNetworkIdentifier_scac_tooLong() {
    NetworkFunction carrierVoFunction = NetworkFunction.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(true)
            .lastModifiedDateUtc(new Date())
            .lastModifiedBy("testUser")
            .build();
    List<NetworkFunction> functions = new ArrayList<>();
    functions.add(carrierVoFunction);
    NetworkParticipant np = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).networkFunction(functions).build();
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    String longScac = "A".repeat(36);
    mercuryCompanyService.upsertNetworkIdentifier(
            inttraPrincipal,
            getTestNetworkIdentifier(NetworkParticipantIdentifierType.scacCode, longScac),
            np
    );
  }

  @Test
  public void upsertNetworkIdentifier_scac_toUpperCase() {
    NetworkFunction carrierVoFunction = NetworkFunction.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(true)
            .lastModifiedDateUtc(new Date())
            .lastModifiedBy("testUser")
            .build();
    List<NetworkFunction> functions = new ArrayList<>();
    functions.add(carrierVoFunction);
    NetworkParticipant np = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).status("active").networkFunction(functions).build();
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    Identifier<NetworkParticipantIdentifierType> identifier = getTestNetworkIdentifier(NetworkParticipantIdentifierType.scacCode, "mscu");
    mercuryCompanyService.upsertNetworkIdentifier(inttraPrincipal, identifier, np);
    Assert.assertEquals("MSCU", identifier.getValue());
  }

  @Test(expected = IllegalArgumentException.class)
  public void upsertNetworkIdentifier_scac_duplicate() {
    NetworkFunction carrierVoFunction = NetworkFunction.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(true)
            .lastModifiedDateUtc(new Date())
            .lastModifiedBy("testUser")
            .build();
    List<NetworkFunction> functions = new ArrayList<>();
    functions.add(carrierVoFunction);
    NetworkParticipant np = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).networkFunction(functions).build();
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    // Mock duplicate check
    when(networkParticipantDao.getIdentifierCount("MSCU", NetworkParticipantIdentifierType.scacCode.name())).thenReturn(1);
    mercuryCompanyService.upsertNetworkIdentifier(
            inttraPrincipal,
            getTestNetworkIdentifier(NetworkParticipantIdentifierType.scacCode, "MSCU"),
            np
    );
  }

  /**
   * Prevent any empty value inserts
   */
  @Test(expected = IllegalArgumentException.class)
  public void upsertNetworkIdentifierEx0() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    mercuryCompanyService.upsertNetworkIdentifier(inttraPrincipal,
            getTestNetworkIdentifier(NetworkParticipantIdentifierType.scacCode, ""),
            getTestNetworkParticipantWithAddress("United States"));
  }

  /**
   * Prevent any null inserts
   */
  @Test(expected = IllegalArgumentException.class)
  public void upsertNetworkIdentifierEx1() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    mercuryCompanyService.upsertNetworkIdentifier(inttraPrincipal,
            getTestNetworkIdentifier(NetworkParticipantIdentifierType.scacCode, null),
            getTestNetworkParticipantWithAddress("United States"));
  }

  /**
   * Valid GST number scenarios for Np with registered address as India.
   */
  @Test()
  public void upsertNetworkIdentifier_government_Id_India() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    mercuryCompanyService.upsertNetworkIdentifier(inttraPrincipal,
            getTestNetworkIdentifier(NetworkParticipantIdentifierType.governmentTaxId, "29AABCU9603R1ZJ"),
            getTestNetworkParticipantWithAddress("India"));
  }


  /**
   * Mandatory Government Tax Id for Np with registered address as Brazil
   */
  @Test()
  public void upsertNetworkIdentifier_government_Id_Brazil() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    mercuryCompanyService.upsertNetworkIdentifier(inttraPrincipal,
            getTestNetworkIdentifier(NetworkParticipantIdentifierType.governmentTaxId, "ANC1223"),
            getTestNetworkParticipantWithAddress("Brazil"));
  }

  /**
   * Invalid GST number scenario
   */
  @Test(expected = IllegalArgumentException.class)
  public void upsertNetworkIdentifierEx3() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    mercuryCompanyService.upsertNetworkIdentifier(inttraPrincipal,
            getTestNetworkIdentifier(NetworkParticipantIdentifierType.governmentTaxId, "AB129293"),
            getTestNetworkParticipantWithAddress("India"));
  }

  /**
   * Government TaxId larger than 20 characters - scenario
   */
  @Test(expected = IllegalArgumentException.class)
  public void upsertNetworkIdentifierEx5() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    mercuryCompanyService.upsertNetworkIdentifier(inttraPrincipal,
            getTestNetworkIdentifier(NetworkParticipantIdentifierType.governmentTaxId, "18292819289282918293819283928355554444"),
            getTestNetworkParticipantWithAddress("United States"));
  }

  @Test
  public void testIdentifierValueExists() {
    Assert.assertFalse(mercuryCompanyService.checkIfIdentifierValueExists("29ABCDE1234F1Z5", NetworkParticipantIdentifierType.governmentTaxId));
  }
  @Test
  public void testIdentifierValueDoesNotExist() {
    Assert.assertFalse(mercuryCompanyService.checkIfIdentifierValueExists("29ABCDE1234F1Z4", NetworkParticipantIdentifierType.governmentTaxId));
  }
  @Test()
  public void testDuplicateIdentifierValue() {
    mercuryCompanyService.checkIfIdentifierValueExists("29ABCDE1234F1Z5", NetworkParticipantIdentifierType.governmentTaxId);
  }

  private Identifier<NetworkParticipantIdentifierType> getTestNetworkIdentifier(NetworkParticipantIdentifierType networkParticipantIdentifierType, String value) {
    return Identifier.<NetworkParticipantIdentifierType>builder()
            .type(networkParticipantIdentifierType)
            .value(value)
            .effectiveFromUtc(new Date())
            .build();
  }

  private NetworkParticipant getTestNetworkParticipantWithAddress(String countryName) {
    return NetworkParticipant.builder().id(101).name("Test Company").inttraCompanyId(100102)
            .address(Collections.singletonList(Address.builder()
                    .country(countryName)
                    .build()))
            .build();
  }
  @Test()
  public void testGetParent() {
    NetworkParticipant networkParticipant = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).build();
    NetworkParticipant testNp = NetworkParticipant.builder().id(101).inttraCompanyId(802441).build();
    when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(networkParticipant);
    when(networkParticipantDao.getNetworkParticipantById(101)).thenReturn(testNp);
    when(networkParticipantDao.getParentNetworkParticipant(1001)).thenReturn(Optional.of(testNp));
    mercuryCompanyService.getParentNetworkParticipant(1001);
  }
  @Test()
  public void testGetParticipantHierarchy() {
    NetworkParticipant networkParticipant = NetworkParticipant.builder().id(120).inttraCompanyId(834286).build();
    NetworkParticipant testNp = NetworkParticipant.builder().id(287).inttraCompanyId(834263).build();
    ParticipantHierarchy ph = ParticipantHierarchy.builder()
            .parentNetworkParticipantId(120)
            .parentInttraCompanyId(834286)
            .childInttraCompanyId(834263)
            .childNetworkParticipantId(287)
            .companyLevel(1).build();
    when(networkParticipantDao.getNetworkParticipantById(120)).thenReturn(networkParticipant);
    when(networkParticipantDao.getNetworkParticipantById(287)).thenReturn(testNp);
    when(networkParticipantDao.getParticipantHierarchy(834263, 1)).thenReturn(ph);
    mercuryCompanyService.getParticipantHierarchy(834263, 1);
  }
  @Test()
  public void testGetAllChildren() {
    NetworkParticipant networkParticipant = NetworkParticipant.builder().id(120).inttraCompanyId(834286).build();
    NetworkParticipant testNp = NetworkParticipant.builder().id(287).inttraCompanyId(834263).build();
    ParticipantHierarchy ph = ParticipantHierarchy.builder()
            .parentNetworkParticipantId(120)
            .parentInttraCompanyId(834286)
            .childInttraCompanyId(834263)
            .childNetworkParticipantId(287)
            .companyLevel(1).build();
    ParticipantHierarchy ph2 = ParticipantHierarchy.builder()
            .parentInttraCompanyId(802441)
            .childInttraCompanyId(802442)
            .companyLevel(1).build();
    ParticipantHierarchy ph1 = ParticipantHierarchy.builder()
            .parentInttraCompanyId(802441)
            .childInttraCompanyId(900395)
            .companyLevel(2).build();
    List<ParticipantHierarchy> participantHierarchyList = new ArrayList<>();
    participantHierarchyList.add(ph);
    participantHierarchyList.add(ph1);
    participantHierarchyList.add(ph2);
    when(networkParticipantDao.getNetworkParticipantById(120)).thenReturn(networkParticipant);
    when(networkParticipantDao.getNetworkParticipantById(287)).thenReturn(testNp);
    when(networkParticipantDao.getParticipantHierarchy(287, 1)).thenReturn(ph);
    when(networkParticipantDao.getAllChildrenByNetworkParticipantId(287)).thenReturn(participantHierarchyList);
    when(networkParticipantDao.getAllChildrenByNetworkParticipantId(120)).thenReturn(participantHierarchyList);
    mercuryCompanyService.getAllChildren(287);
    mercuryCompanyService.getAllParents(120);
  }
  @Test
  public void testRemoveParent(){
    NetworkParticipant testNp = NetworkParticipant.builder().id(287).inttraCompanyId(834263).build();
    when(networkParticipantDao.getNetworkParticipantById(287)).thenReturn(testNp);
    mercuryCompanyService.removeParent(834263,1);
    verify(networkParticipantDao).removeParent(834263, 1);
  }

  @Test
  public void testInsertParent(){
    NetworkParticipant networkParticipant = NetworkParticipant.builder().id(120).inttraCompanyId(834286).build();
    NetworkParticipant testNp = NetworkParticipant.builder().id(287).inttraCompanyId(834263).build();
    when(networkParticipantDao.getNetworkParticipantById(120)).thenReturn(networkParticipant);
    when(networkParticipantDao.getNetworkParticipantById(287)).thenReturn(testNp);
    mercuryCompanyService.insertParent(834286, 834263, 1);
    verify(networkParticipantDao).insertParent(834286, 834263,1);
  }

  @Test
  public void testGetParentNetworkParticipantId(){
    NetworkParticipant testNp = NetworkParticipant.builder().id(287).inttraCompanyId(834263).build();
    when(networkParticipantDao.getNetworkParticipantById(287)).thenReturn(testNp);
    mercuryCompanyService.getNetworkParticipantByInttraCompanyId(String.valueOf(834263));
    verify(networkParticipantDao).getNetworkParticipantByInttraCompanyId(String.valueOf(834263));
  }

  @Test
  public void testUpdateGlobalParent(){
    NetworkParticipant testNp = NetworkParticipant.builder().id(287).inttraCompanyId(834263).build();
    when(networkParticipantDao.getNetworkParticipantById(287)).thenReturn(testNp);
    mercuryCompanyService.updateGlobalParent(287, 834263);
    verify(networkParticipantDao).updateGlobalParent(287,834263);
  }

  @Test
  public void validateSCACCode_validAlphanumeric() {
    NetworkFunction carrierVoFunction = NetworkFunction.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(true)
            .lastModifiedDateUtc(new Date())
            .lastModifiedBy("testUser")
            .build();
    List<NetworkFunction> functions = new ArrayList<>();
    functions.add(carrierVoFunction);
    NetworkParticipant np = NetworkParticipant.builder()
            .id(1001)
            .inttraCompanyId(12345)
            .status("Active")
            .networkFunction(functions)
            .build();

    String[] validScacCodes = {"12ab", "ab12", "AB12", "Ab12", "a1B3", "123ABC", "abc123", "A1B2C3"};
    for (String scac : validScacCodes) {
      Identifier<NetworkParticipantIdentifierType> identifier = getTestNetworkIdentifier(NetworkParticipantIdentifierType.scacCode, scac);
      mercuryCompanyService.upsertNetworkIdentifier((InttraPrincipal) securityContext.getUserPrincipal(), identifier, np);
      Assert.assertEquals(scac.toUpperCase(), identifier.getValue());
    }
  }

  @Test(expected = IllegalArgumentException.class)
  public void validateSCACCode_invalidSpecialChars() {
    NetworkFunction carrierVoFunction = NetworkFunction.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(true)
            .lastModifiedDateUtc(new Date())
            .lastModifiedBy("testUser")
            .build();
    List<NetworkFunction> functions = new ArrayList<>();
    functions.add(carrierVoFunction);
    NetworkParticipant np = NetworkParticipant.builder()
            .id(1001)
            .inttraCompanyId(12345)
            .status("Active")
            .networkFunction(functions)
            .build();

    Identifier<NetworkParticipantIdentifierType> identifier = getTestNetworkIdentifier(NetworkParticipantIdentifierType.scacCode, "AB@12");
    mercuryCompanyService.upsertNetworkIdentifier((InttraPrincipal) securityContext.getUserPrincipal(), identifier, np);
  }

  @Test(expected = IllegalArgumentException.class)
  public void validateSCACCode_emptyValue() {
    NetworkFunction carrierVoFunction = NetworkFunction.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(true)
            .lastModifiedDateUtc(new Date())
            .lastModifiedBy("testUser")
            .build();
    List<NetworkFunction> functions = new ArrayList<>();
    functions.add(carrierVoFunction);
    NetworkParticipant np = NetworkParticipant.builder()
            .id(1001)
            .inttraCompanyId(12345)
            .status("Active")
            .networkFunction(functions)
            .build();

    Identifier<NetworkParticipantIdentifierType> identifier = getTestNetworkIdentifier(NetworkParticipantIdentifierType.scacCode, "");
    mercuryCompanyService.upsertNetworkIdentifier((InttraPrincipal) securityContext.getUserPrincipal(), identifier, np);
  }

  @Test(expected = IllegalArgumentException.class)
  public void validateSCACCode_tooLong() {
    NetworkFunction carrierVoFunction = NetworkFunction.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(true)
            .lastModifiedDateUtc(new Date())
            .lastModifiedBy("testUser")
            .build();
    List<NetworkFunction> functions = new ArrayList<>();
    functions.add(carrierVoFunction);
    NetworkParticipant np = NetworkParticipant.builder()
            .id(1001)
            .inttraCompanyId(12345)
            .status("Active")
            .networkFunction(functions)
            .build();

    String longScac = "A".repeat(36);
    Identifier<NetworkParticipantIdentifierType> identifier = getTestNetworkIdentifier(NetworkParticipantIdentifierType.scacCode, longScac);
    mercuryCompanyService.upsertNetworkIdentifier((InttraPrincipal) securityContext.getUserPrincipal(), identifier, np);
  }

  @Test(expected = IllegalArgumentException.class)
  public void validateSCACCode_nonCarrierRole() {
    NetworkParticipant np = NetworkParticipant.builder()
            .id(1001)
            .inttraCompanyId(12345)
            .status("Active")
            .build();

    Identifier<NetworkParticipantIdentifierType> identifier = getTestNetworkIdentifier(NetworkParticipantIdentifierType.scacCode, "AB12");
    mercuryCompanyService.upsertNetworkIdentifier((InttraPrincipal) securityContext.getUserPrincipal(), identifier, np);
  }

  @Test(expected = IllegalArgumentException.class)
  public void validateSCACCode_inactiveCompany() {
    NetworkFunction carrierVoFunction = NetworkFunction.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(true)
            .lastModifiedDateUtc(new Date())
            .lastModifiedBy("testUser")
            .build();
    List<NetworkFunction> functions = new ArrayList<>();
    functions.add(carrierVoFunction);
    NetworkParticipant np = NetworkParticipant.builder()
            .id(1001)
            .inttraCompanyId(12345)
            .status("Inactive")
            .networkFunction(functions)
            .build();

    Identifier<NetworkParticipantIdentifierType> identifier = getTestNetworkIdentifier(NetworkParticipantIdentifierType.scacCode, "AB12");
    mercuryCompanyService.upsertNetworkIdentifier((InttraPrincipal) securityContext.getUserPrincipal(), identifier, np);
  }

  @Test
  public void createNetworkParticipant_carrierRole_validScac() throws IOException {
    CompanyCreationRequest ccRequest = ResourceHelper.getJsonResource("networkparticipant/companycreationrequestNVORole.json", CompanyCreationRequest.class);
    ccRequest.setScacCode("AB12");
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    when(networkParticipantDao.addNetworkParticipant(any(NetworkParticipant.class))).thenReturn(NetworkParticipant.builder().id(1002).build());
    mercuryCompanyService.createNetworkParticipant(inttraPrincipal, ccRequest);
    verify(networkParticipantDao, times(1)).addNetworkParticipant(any(NetworkParticipant.class));
    verify(entitlementsDao, times(4)).addEntitlement(any(Entitlement.class));
    verify(networkParticipantDao, times(1)).getLanguageName(anyString());
  }

  @Test
  public void createNetworkParticipant_nonCarrierRole_noScac() throws IOException {
    CompanyCreationRequest ccRequest = ResourceHelper.getJsonResource("networkparticipant/companycreationrequest1.json", CompanyCreationRequest.class);
    ccRequest.setScacCode(null);
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    when(networkParticipantDao.addNetworkParticipant(any(NetworkParticipant.class))).thenReturn(NetworkParticipant.builder().id(1003).build());
    mercuryCompanyService.createNetworkParticipant(inttraPrincipal, ccRequest);
    verify(networkParticipantDao, times(1)).addNetworkParticipant(any(NetworkParticipant.class));
    verify(entitlementsDao, times(4)).addEntitlement(any(Entitlement.class));
    verify(networkParticipantDao, times(1)).getLanguageName(anyString());
  }

  @Test(expected = RuntimeException.class)
  public void createNetworkParticipant_carrierRole_duplicateScac() {
    CompanyCreationRequest ccRequest = ResourceHelper.getJsonResource("networkparticipant/companycreationrequestNVORole.json", CompanyCreationRequest.class);
    ccRequest.setScacCode("DUPL");
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    when(networkParticipantDao.getIdentifierCount("DUPL", "scacCode")).thenReturn(1);
    mercuryCompanyService.createNetworkParticipant(inttraPrincipal, ccRequest);
  }

  @Test(expected = RuntimeException.class)
  public void createNetworkParticipant_carrierRole_invalidScac() {
    CompanyCreationRequest ccRequest = ResourceHelper.getJsonResource("networkparticipant/companycreationrequestNVORole.json", CompanyCreationRequest.class);
    ccRequest.setScacCode("AB@12");
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    mercuryCompanyService.createNetworkParticipant(inttraPrincipal, ccRequest);
  }

  @Test(expected = RuntimeException.class)
  public void createNetworkParticipant_missingRequiredFields() {
    CompanyCreationRequest ccRequest = CompanyCreationRequest.builder()
            .companyName("")
            .inttraCompanyId("")
            .companyRole(null)
            .address1("")
            .city("")
            .country("")
            .emailAddress("")
            .firstName("")
            .lastName("")
            .telephoneNumber("")
            .build();
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    mercuryCompanyService.createNetworkParticipant(inttraPrincipal, ccRequest);
  }

  @Test(expected = RuntimeException.class)
  public void createNetworkParticipant_carrierRole_scacTooLong(){
    CompanyCreationRequest ccRequest = ResourceHelper.getJsonResource("networkparticipant/companycreationrequestNVORole.json", CompanyCreationRequest.class);
    ccRequest.setScacCode("A".repeat(36));
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    mercuryCompanyService.createNetworkParticipant(inttraPrincipal, ccRequest);
  }

  @Test(expected = RuntimeException.class)
  public void createNetworkParticipant_nullRequest() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    mercuryCompanyService.createNetworkParticipant(inttraPrincipal, null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void validateSCACCode_containsSpaces() {
    NetworkFunction carrierVoFunction = NetworkFunction.builder()
            .functionCode(NetworkFunctionCodeType.Carrier_VO)
            .active(true)
            .lastModifiedDateUtc(new Date())
            .lastModifiedBy("testUser")
            .build();
    List<NetworkFunction> functions = new ArrayList<>();
    functions.add(carrierVoFunction);
    NetworkParticipant np = NetworkParticipant.builder()
            .id(1001)
            .inttraCompanyId(12345)
            .status("Active")
            .networkFunction(functions)
            .build();

    // SCAC code with spaces should throw an exception
    Identifier<NetworkParticipantIdentifierType> identifier = getTestNetworkIdentifier(NetworkParticipantIdentifierType.scacCode, "MU ESH");
    mercuryCompanyService.upsertNetworkIdentifier((InttraPrincipal) securityContext.getUserPrincipal(), identifier, np);
  }
}
