package com.inttra.mercury.containertracking.persistence;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.containertracking.model.ContainerTrackingEventMessage;
import com.inttra.mercury.containertracking.model.ContainerTrackingEventMessageConverter;

import org.testng.Assert;
import org.testng.annotations.Test;

public class ContainerTrackingEventMessageConverterTest {

	@Test
	public void testUnconvert() {

		String raw0 = "DAL_SCPTD9836^ce_CNIU2234938__2006732488^CNIU2234938^DAL^SCPTD9836^2006732488^D^20190213^102^GBLGP^45R1^^MOL PROFICIENCY^742/190B^E^production_on-going_source_tt_TT_153321_20190213.zip";

		ContainerTrackingEventMessageConverter converter = new ContainerTrackingEventMessageConverter();
		
		ContainerTrackingEventMessage message0 = converter.unconvert(raw0);

		Assert.assertEquals("CNIU2234938", message0.getEquipmentId());
		Assert.assertEquals("DAL", message0.getCarrierScac());
		Assert.assertEquals("SCPTD9836", message0.getCarrierReferenceNumber());
		Assert.assertEquals(2006732488L, message0.getTxSetHdrNumber());
		Assert.assertEquals("D", message0.getStatusCode());
		Assert.assertEquals(new Date("20190213", DateFormat.CCYYMMDD), message0.getStatusDate());
		Assert.assertEquals("GBLGP", message0.getStatusLocationCode());
		Assert.assertEquals("45R1", message0.getEquipmentTypeId());
		Assert.assertEquals("", message0.getSealNumber());
		Assert.assertEquals("MOL PROFICIENCY", message0.getVesselName());
		Assert.assertEquals("742/190B", message0.getConveyanceNumber());
		Assert.assertEquals("E", message0.getFullEmptyIndicatorCode());
		Assert.assertEquals("production_on-going_source_tt_TT_153321_20190213.zip", message0.getZip());
	}

}
