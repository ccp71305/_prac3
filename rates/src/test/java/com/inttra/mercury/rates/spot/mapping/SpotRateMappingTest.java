package com.inttra.mercury.rates.spot.mapping;

import com.inttra.mercury.rates.spot.clients.maersk.MaerskTermsAndConditionsClient;
import com.inttra.mercury.rates.spot.model.canonical.DetentionAndDemurrage;
import com.inttra.mercury.rates.spot.model.canonical.DndChargeType;
import com.inttra.mercury.rates.spot.model.canonical.Penalties;
import com.inttra.mercury.rates.spot.model.canonical.PenaltyCharge;
import com.inttra.mercury.rates.spot.model.canonical.PerDiemCharge;
import com.inttra.mercury.rates.spot.model.canonical.ScheduleRate;
import com.inttra.mercury.rates.spot.model.canonical.SpotRates;
import com.inttra.mercury.rates.spot.model.maersk.ChargePerDiem;
import com.inttra.mercury.rates.spot.model.maersk.Charges;
import com.inttra.mercury.rates.spot.model.maersk.ImportDnDConditions;
import com.inttra.mercury.rates.spot.model.maersk.Offer;
import com.inttra.mercury.rates.spot.model.maersk.Offers;
import com.inttra.mercury.rates.spot.model.maersk.PenaltyFees;
import com.inttra.mercury.rates.spot.model.maersk.RouteScheduleFull;
import com.inttra.mercury.rates.spot.model.maersk.RouteSchedulesWithPrice;
import com.inttra.mercury.rates.util.TestSupport;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Comparator.comparing;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class SpotRateMappingTest {
  
  // Complete Json from Maersk's API for the Offers payload
  private static final String OFFERS_JSON_PAYLOAD_MAERSK = "spotrates/offers.json";
  private MaerskTermsAndConditionsClient tncClientMock;
  
  @Before
  public void setUp() {
    tncClientMock = mock(MaerskTermsAndConditionsClient.class);
    when(tncClientMock.getLanguageSpecificUrl(any())).thenReturn("Spotrate TNL");
  }
  
  private Offers getoffersfromjson() {
    Offers offers = TestSupport.getJsonResource(OFFERS_JSON_PAYLOAD_MAERSK, Offers.class);
    assertThat(offers).isNotNull();
    return offers;
  }
  
  @Test
  public void test_DetentionAndDemurrageMapper() {
    // Maersk model
    ImportDnDConditions source = buildImportDndConditions();
    
    // Cannonical model after Mapping
    DetentionAndDemurrage target = DetentionAndDemurrageMapper.MAPPER
        .toDetentionAndDemurrage(source);
    
    assertThat(target).isNotNull();
    
    // assert all mapped attributes
    assert_DetentionAndDemurrage_ImportDnDConditions(target, source);
  }
  
  @Test
  public void test_PenaltyMapper() {
    // Maersk's model
    PenaltyFees source = buildPenaltyFees();
    
    // Cannonical model after mapping
    Penalties target = PenaltyMapper.MAPPER.mapToPenalties(source);
    
    assertThat(target).isNotNull();
    
    // assert all mapped attributes
    assert_Penalties_PenaltyFees(target, source);
  }
  
  @Test
  public void test_DetentionAndDemurrage_with_full_json_payload() {
    // Client Model
    Offers offers = getoffersfromjson(); // loads full json payload from Maersk
    
    MaerskRateMapper mapper = new MaerskRateMapper(tncClientMock);
    
    // Cannonical Model
    SpotRates spotRates = mapper.map(offers, "en");
    assertThat(spotRates).isNotNull();
    
    Offer offer = offers.getOffers().get(0);
    
    // Query the Client Model #Offer to get the Source DnD conditions
    List<ImportDnDConditions> importDnDConditionsList =
        getImportDnDConditionsFromClientModel(offer.getRouteSchedulesWithPrices());
    assertThat(importDnDConditionsList).isNotNull();
    assertThat(importDnDConditionsList.size()).isEqualTo(4);
    
    // Query the Cannonical Model #SpotRate to get the Target DnD conditions
    List<DetentionAndDemurrage> detentionAndDemurrageList =
        getDetentionAndDemurrageFromCannonicalModel(spotRates.getScheduleRates());
    assertThat(detentionAndDemurrageList).isNotNull();
    assertThat(detentionAndDemurrageList.size()).isEqualTo(3);
    
    // assert all attributes between Canonical and Maersk
    int index = 0;
    for(DetentionAndDemurrage dnd : detentionAndDemurrageList){
      assert_DetentionAndDemurrage_ImportDnDConditions(dnd, importDnDConditionsList.get(index++));
    }
  }
  
  @Test
  public void test_penalties_with_full_json_payload(){
    // Client Model
    Offers offers = getoffersfromjson(); // loads full json payload from Maersk
  
    MaerskRateMapper mapper = new MaerskRateMapper(tncClientMock);
  
    // Cannonical Model
    SpotRates spotRates = mapper.map(offers, "en");
    assertThat(spotRates).isNotNull();
  
    Offer offer = offers.getOffers().get(0);
  
    // Query the Client API Model #Offer to get the Source Penalty and Charges
    List<PenaltyFees> penaltyFeesList =
        getPenaltyFeesFromClientModel(offer.getRouteSchedulesWithPrices());
    assertThat(penaltyFeesList).isNotNull();
    assertThat(penaltyFeesList.size()).isEqualTo(4);
  
    // Query the Cannonical Model #SpotRate to get the Target Penalties and Charges
    List<Penalties> penaltiesList =
        getPenaltiesFromCannonicalModel(spotRates.getScheduleRates());
    assertThat(penaltiesList).isNotNull();
    assertThat(penaltiesList.size()).isEqualTo(3);
  
    // assert all attributes between Canonical and Maersk
    int index = 0;
    for(Penalties penalties : penaltiesList){
      assert_Penalties_PenaltyFees(penalties, penaltyFeesList.get(index++));
    }
  }
  
  @Test
  public void test_rollableFlag_with_full_json_payload(){
    // Client Model
    Offers offers = getoffersfromjson(); // loads full json payload from Maersk

    MaerskRateMapper mapper = new MaerskRateMapper(tncClientMock);
  
    // Cannonical Model
    SpotRates spotRates = mapper.map(offers, "en");
    assertThat(spotRates).isNotNull();
  
    Offer offer = offers.getOffers().get(0);
  
    // Query the Client Model #Offer to get the source Rollable flag
    List<Boolean> srcRollableOptionList = offer.getRouteSchedulesWithPrices().stream()
        .filter(x -> !x.getRouteScheduleFull().isFmcRegulationApplies())
        .map(m -> m.isRollableOptionEnabled())
        .collect(Collectors.toList());
    assertThat(srcRollableOptionList).isNotNull();
    assertThat(srcRollableOptionList.size()).isEqualTo(3);
  
    // Query the Cannonical Model #Offer to get the source Rollable flag
    List<Boolean> tgtRollableOptionList = spotRates.getScheduleRates().stream()
        .map(m -> m.isRollable())
        .collect(Collectors.toList());
    assertThat(tgtRollableOptionList).isNotNull();
    assertThat(tgtRollableOptionList.size()).isEqualTo(3);
    
    // assert the flag across client and canonical models
    assert_rollable_option_flag(tgtRollableOptionList, srcRollableOptionList);
  }


  @Test
  public void test_fmcRegulationApplies_with_full_json_payload(){
    // Client Model
    Offers offers = getoffersfromjson(); // loads full json payload from Maersk

    MaerskRateMapper mapper = new MaerskRateMapper(tncClientMock);

    // Cannonical Model
    SpotRates spotRates = mapper.map(offers, "en");
    assertThat(spotRates).isNotNull();

    Offer offer = offers.getOffers().get(0);

    // Query the Client Model #Offer to get all offers which have fmcRegulationApplies = false
    List<RouteSchedulesWithPrice> srcFMCRegulationAppliesFalseList = offer.getRouteSchedulesWithPrices().stream()
            .filter(m -> !m.getRouteScheduleFull().isFmcRegulationApplies())
            .collect(Collectors.toList());
    assertThat(srcFMCRegulationAppliesFalseList).isNotNull();
    assertThat(srcFMCRegulationAppliesFalseList.size()).isEqualTo(3);

    assertThat(spotRates.getScheduleRates().size()).isEqualTo(srcFMCRegulationAppliesFalseList.size());
  }

  private void assert_rollable_option_flag(List<Boolean> tgtRollableOptionList,
                                           List<Boolean> srcRollableOptionList){
    assertThat(tgtRollableOptionList.size()).isEqualTo(srcRollableOptionList.size());
    int index = 0;
    for(Boolean rollableFlag : tgtRollableOptionList){
      assertThat(rollableFlag).isNotNull();
      assertThat(rollableFlag).isEqualTo(srcRollableOptionList.get(index++));
    }
  }
  
  private void assert_DetentionAndDemurrage_ImportDnDConditions(DetentionAndDemurrage target,
                                                                ImportDnDConditions source) {
    
    assertThat(source.getDisplayName()).isNotBlank();
    assertThat(source.getChargeType()).isNotBlank();
    assertThat(source.getCommodity()).isNotBlank();
    assertThat(source.getContainerSizeType()).isNotBlank();
    assertThat(source.getFreetimeGrantInDays()).isNotNull();
    assertThat(source.getFreetimeStartEvent()).isNotBlank();
    
    assertThat(target.getDisplayName()).isEqualTo(source.getDisplayName());
    assertThat(target.getChargeType().toString()).isEqualTo(source.getChargeType());
    assertThat(target.getCommodity()).isEqualTo(source.getCommodity());
    assertThat(target.getContainerSizeType()).isEqualTo(source.getContainerSizeType());
    assertThat(target.getFreeTimeInDays()).isEqualTo(source.getFreetimeGrantInDays());
    assertThat(target.getFreeTimeStartEvent()).isEqualTo(source.getFreetimeStartEvent());
    
    // assert nested PerDiemCharge attribute mappings  below
    List<PerDiemCharge> targetList = target.getPerDiemChargeList();
    assertThat(targetList).isNotNull();
    
    List<ChargePerDiem> sourceList = source.getChargePerDiemAfterFreetime();
    
    //sort the lists to have same order before assertion
    targetList.sort(comparing(PerDiemCharge::getStartDay));
    sourceList.sort(comparing(ChargePerDiem::getStartDayOfCharge));
    
    // now assert the child lists
    assertThat(targetList.size()).isEqualTo(sourceList.size());
    int index = 0;
    for (PerDiemCharge targetElement : targetList) {
      assert_PerDiemCharge_ChargePerDiem(targetElement, sourceList.get(index++));
    }
  }
  
  private void assert_PerDiemCharge_ChargePerDiem(PerDiemCharge target, ChargePerDiem source) {
    
    assertThat(source.getStartDayOfCharge()).isNotNull();
    assertThat(source.getChargePerDiem()).isNotNull();
    assertThat(source.getCurrencyOfCharge()).isNotBlank();
    
    assertThat(target.getStartDay()).isEqualTo(source.getStartDayOfCharge());
    assertThat(target.getEndDay()).isEqualTo(source.getEndDayOfCharge()); // null allowed
    assertThat(target.getChargePerDay()).isEqualTo(source.getChargePerDiem());
    assertThat(target.getChargeCurrency()).isEqualTo(source.getCurrencyOfCharge());
  }
  
  
  private void assert_Penalties_PenaltyFees(Penalties target, PenaltyFees source) {
    assertThat(target.getContainerSizeType()).isEqualTo(source.getContainerSizeType());
    assertThat(target.getCurrency()).isEqualTo(source.getCurrency());
    
    List<PenaltyCharge> targetPenaltyChargeList = target.getPenaltyChargeList();
    assertThat(targetPenaltyChargeList).isNotNull();
    
    List<Charges> sourcePenaltyChargeList = source.getPenaltyCharges();
    
    targetPenaltyChargeList.sort(comparing(PenaltyCharge::getPenaltyType));
    sourcePenaltyChargeList.sort(comparing(Charges::getPenaltyType));
    
    // assert each nested lists
    assertThat(targetPenaltyChargeList.size()).isEqualTo(sourcePenaltyChargeList.size());
    
    int index = 0;
    for (PenaltyCharge targetElement : targetPenaltyChargeList) {
      assert_PenaltyCharge_Charges(targetElement, sourcePenaltyChargeList.get(index++));
    }
  }
  
  private void assert_PenaltyCharge_Charges(PenaltyCharge target, Charges source) {
    assertThat(target.getPenaltyType()).isEqualTo(source.getPenaltyType());
    assertThat(target.getChargeFee()).isEqualTo(source.getChargeFee());
    assertThat(target.getPenaltyDisplayName()).isEqualTo(source.getDisplayName());
  }
  
  private List<DetentionAndDemurrage> getDetentionAndDemurrageFromCannonicalModel(
      List<ScheduleRate> scheduleRateList){
    return scheduleRateList.stream()
        .map(m -> m.getDetentionAndDemurrageList())
        .flatMap(Collection::stream)
        .filter(p -> p.getDirection().toString().equalsIgnoreCase("Import")
            && p.getChargeType().toString().equalsIgnoreCase("Detention")
            && p.getContainerSizeType().equalsIgnoreCase("40DRY")
            && p.getCommodity().equalsIgnoreCase("GENERAL CARGO"))
        .collect(Collectors.toList());
  }
  
  private List<ImportDnDConditions> getImportDnDConditionsFromClientModel(
      List<RouteSchedulesWithPrice> routeSchedulesWithPrices) {
    return routeSchedulesWithPrices.stream()
        .map(m -> m.getImportDnDConditions())
        .flatMap(Collection::stream)
        .filter(p -> p.getDirection().equalsIgnoreCase("Import")
            && p.getChargeType().equalsIgnoreCase("Detention")
            && p.getContainerSizeType().equalsIgnoreCase("40DRY")
            && p.getCommodity().equalsIgnoreCase("GENERAL CARGO"))
        .collect(Collectors.toList());
  }
  
  private List<PenaltyFees> getPenaltyFeesFromClientModel(
      List<RouteSchedulesWithPrice> routeSchedulesWithPrices){
    return routeSchedulesWithPrices.stream()
        .map(m -> m.getPenaltyFees())
        .flatMap(Collection::stream)
        .filter(p -> p.getContainerSizeType().equalsIgnoreCase("40DRY")
        && p.getCurrency().equalsIgnoreCase("USD"))
        .collect(Collectors.toList());
  }
  
  private List<Penalties> getPenaltiesFromCannonicalModel(
      List<ScheduleRate> scheduleRateList){
    return scheduleRateList.stream()
        .map(m -> m.getPenaltiesList())
        .flatMap(Collection::stream)
        .filter(p -> p.getContainerSizeType().equalsIgnoreCase("40DRY")
            && p.getCurrency().equalsIgnoreCase("USD"))
        .collect(Collectors.toList());
  }
  
  private ImportDnDConditions buildImportDndConditions() {
    ChargePerDiem c1 = new ChargePerDiem()
        .builder()
        .chargePerDiem(30)
        .currencyOfCharge("EUR")
        .startDayOfCharge(7)
        .endDayOfCharge(14)
        .build();
    
    ChargePerDiem c2 = new ChargePerDiem()
        .builder()
        .chargePerDiem(90)
        .currencyOfCharge("EUR")
        .startDayOfCharge(15)
        .endDayOfCharge(null)
        .build();
    
    List<ChargePerDiem> charges = new ArrayList<>();
    addToList(charges, c1, c2);
    
    return new ImportDnDConditions().builder()
        .direction("Import")
        .chargeType(DndChargeType.Demurrage.toString())
        .containerSizeType("20DRY")
        .commodity("General Cargo")
        .freetimeStartEvent("DISCHARGE")
        .freetimeGrantInDays(7)
        .rkstCode("internal maersk")
        .chargePerDiemAfterFreetime(charges)
        .displayName("Import Demurrage")
        .build();
  }
  
  private PenaltyFees buildPenaltyFees() {
    Charges c1 = new Charges().builder()
        .chargeFee(30)
        .penaltyType("AmendmentFee")
        .displayName("Amendment Fee")
        .build();
    
    Charges c2 = new Charges().builder()
        .chargeFee(-30)
        .penaltyType("CompensationFee")
        .displayName("Compensation Fee")
        .build();
    
    Charges c3 = new Charges().builder()
        .chargeFee(50)
        .penaltyType("CancellationFee")
        .displayName("Cancellation Fee")
        .build();
    
    List<Charges> penaltyCharges = new ArrayList<>();
    addToList(penaltyCharges, c1, c2, c3);
    
    return new PenaltyFees().builder()
        .containerSizeType("40DRY")
        .currency("USD")
        .penaltyCharges(penaltyCharges)
        .build();
  }
  
  private static <T> List<T> addToList(List<T> list, T... elements) {
    for (T elem : elements) {
      list.add(elem);
    }
    return list;
  }
}
