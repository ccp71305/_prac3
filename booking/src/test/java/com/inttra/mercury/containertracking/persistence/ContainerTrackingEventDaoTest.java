package com.inttra.mercury.containertracking.persistence;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.containertracking.model.ContainerTrackingEvent;
import com.inttra.mercury.containertracking.model.ContainerTrackingEventMessage;
import com.inttra.mercury.util.CollectionSupport;

public class ContainerTrackingEventDaoTest extends AbstractIntegrationTest {

	private ContainerTrackingEventMessage genRandomPayload(LocalDateTime now, long txSetHdrNumber, String carrierScac, String carrierReferenceNumber, String equipmentId) {
		return ContainerTrackingEventMessage.builder()
				.carrierReferenceNumber(carrierReferenceNumber)
				.carrierScac(carrierScac)
				.conveyanceNumber(TestSupport.genRandomString("CONVEYANCE_NUMBER_"))
				.equipmentId(equipmentId)
				.equipmentTypeId(TestSupport.genRandomString("EQUIPMENT_TYPE_ID_"))
				.fullEmptyIndicator(TestSupport.genRandomString("FULL_EMPTY_INDICATOR_"))
				.sealNumber(TestSupport.genRandomString("SEAL_NUMBER_"))
				.statusCode(TestSupport.genRandomString("STATUS_CODE_"))
				.statusDate(new Date(now))
				.statusLocationCode(TestSupport.genRandomString("STATUS_LOCATION_"))
				.txSetHdrNumber(txSetHdrNumber)
				.vesselName(TestSupport.genRandomString("VESSEL_"))
				.zip(TestSupport.genRandomString("ZIP_"))
				.build();
	}
	
	private ContainerTrackingEvent genRandomContainerTrackingEvent(OffsetDateTime now, long txSetHdrNumber, String carrierScac, String carrierReferenceNumber, String carrierId, String inttraReferenceNumber, String equipmentId) {
		ContainerTrackingEvent event0 = new ContainerTrackingEvent(
				genRandomPayload(now.toLocalDateTime(), txSetHdrNumber, carrierScac, carrierReferenceNumber, equipmentId), 
				java.util.Date.from(now.plusDays(400).toInstant()));
		return event0;
	}
	
	@Test(groups = {"integration"})
	public void testFindByCarrierIdAndCarrierReferenceNumber() throws Exception {
	
        OffsetDateTime now = OffsetDateTime.now();

        String carrierScac = TestSupport.genRandomString("SCAC_");
        String carrierId = TestSupport.genRandomString("CARRIER_");
		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
		String equipmentId = TestSupport.genRandomString("EQUIPMENT_ID_");
		
		ContainerTrackingEvent event0 = genRandomContainerTrackingEvent(now, 123L, carrierScac, carrierReferenceNumber, carrierId, null, equipmentId);
		ContainerTrackingEvent event1 = genRandomContainerTrackingEvent(now, 456L, carrierScac, carrierReferenceNumber, carrierId, null, equipmentId);
		ContainerTrackingEvent event2 = genRandomContainerTrackingEvent(now, 789L, carrierScac, carrierReferenceNumber, carrierId, null, equipmentId);
		
		ContainerTrackingEventDao dao = getInstance(ContainerTrackingEventDao.class);
		dao.save(event0);
		dao.save(event1);
		dao.save(event2);
		
		List<ContainerTrackingEvent> result = dao.findByCarrierScacAndCarrierReferenceNumber(carrierScac, carrierReferenceNumber);
		
		Assert.assertNotNull(result);
		Assert.assertEquals(result.size(), 3);
		Assert.assertTrue(result.contains(event0));
		Assert.assertTrue(result.contains(event1));
		Assert.assertTrue(result.contains(event2));
		
	}
	
//	@Test(groups = {"integration"})
//	public void testFindByInttraReferenceNumber() throws Exception {
//		
//        OffsetDateTime now = OffsetDateTime.now();
//
//        String carrierScac = TestSupport.genRandomString("SCAC_");
//        String carrierId = TestSupport.genRandomString("CARRIER_");
//		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
//		String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REFERENCE_");
//		String equipmentId = TestSupport.genRandomString("EQUIPMENT_ID_");
//		
//		ContainerTrackingEvent event0 = genRandomContainerTrackingEvent(now, 123L, carrierScac, carrierReferenceNumber, carrierId, inttraReferenceNumber, equipmentId);
//		ContainerTrackingEvent event1 = genRandomContainerTrackingEvent(now, 456L, carrierScac, carrierReferenceNumber, carrierId, inttraReferenceNumber, equipmentId);
//		ContainerTrackingEvent event2 = genRandomContainerTrackingEvent(now, 789L, carrierScac, carrierReferenceNumber, carrierId, inttraReferenceNumber, equipmentId);
//		
//		ContainerTrackingEventDao dao = getInstance(ContainerTrackingEventDao.class);
//		dao.save(event0);
//		dao.save(event1);
//		dao.save(event2);
//		
//		List<ContainerTrackingEvent> result = dao.findByInttraReferenceNumber(inttraReferenceNumber);
//		
//		Assert.assertNotNull(result);
//		Assert.assertEquals(result.size(), 3);
//		Assert.assertTrue(result.contains(event0));
//		Assert.assertTrue(result.contains(event1));
//		Assert.assertTrue(result.contains(event2));
//
//	}
	
//	@Test(groups = {"integration"})
//	public void testFindByInttraReferenceNumberAndEquipmentId() throws Exception {
//	
//        OffsetDateTime now = OffsetDateTime.now();
//
//        String carrierScac = TestSupport.genRandomString("SCAC_");
//        String carrierId = TestSupport.genRandomString("CARRIER_");
//		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
//		String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REFERENCE_");
//		String equipmentId0 = TestSupport.genRandomString("EQUIPMENT_ID_");
//		String equipmentId1 = TestSupport.genRandomString("EQUIPMENT_ID_");
//
//		ContainerTrackingEvent event0 = genRandomContainerTrackingEvent(now, 123L, carrierScac, carrierReferenceNumber, carrierId, inttraReferenceNumber, equipmentId0);
//		ContainerTrackingEvent event1 = genRandomContainerTrackingEvent(now, 456L, carrierScac, carrierReferenceNumber, carrierId, inttraReferenceNumber, equipmentId0);
//		ContainerTrackingEvent event2 = genRandomContainerTrackingEvent(now, 789L, carrierScac, carrierReferenceNumber, carrierId, inttraReferenceNumber, equipmentId0);
//		ContainerTrackingEvent event4 = genRandomContainerTrackingEvent(now, 123L, carrierScac, carrierReferenceNumber, carrierId, inttraReferenceNumber, equipmentId1);
//		ContainerTrackingEvent event5 = genRandomContainerTrackingEvent(now, 456L, carrierScac, carrierReferenceNumber, carrierId, inttraReferenceNumber, equipmentId1);
//		ContainerTrackingEvent event6 = genRandomContainerTrackingEvent(now, 789L, carrierScac, carrierReferenceNumber, carrierId, inttraReferenceNumber, equipmentId1);
//		
//		ContainerTrackingEventDao dao = getInstance(ContainerTrackingEventDao.class);
//		dao.save(CollectionSupport.list(event0, event1, event2, event4, event5, event6));
//		
//		List<ContainerTrackingEvent> result0 = dao.findByInttraReferenceNumberAndEquipmentId(inttraReferenceNumber, equipmentId0);
//		
//		Assert.assertNotNull(result0);
//		Assert.assertEquals(result0.size(), 3);
//		Assert.assertTrue(result0.contains(event0));
//		Assert.assertTrue(result0.contains(event1));
//		Assert.assertTrue(result0.contains(event2));
//
//		List<ContainerTrackingEvent> result1 = dao.findByInttraReferenceNumberAndEquipmentId(inttraReferenceNumber, equipmentId1);
//		
//		Assert.assertNotNull(result1);
//		Assert.assertEquals(result1.size(), 3);
//		Assert.assertTrue(result1.contains(event4));
//		Assert.assertTrue(result1.contains(event5));
//		Assert.assertTrue(result1.contains(event6));
//
//	}
	
}
