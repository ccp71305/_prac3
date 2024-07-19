package com.inttra.mercury.booking.template.service;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.template.model.Template;
import com.inttra.mercury.booking.template.model.TemplateSummary;
import com.inttra.mercury.booking.template.persistence.TemplateDao;
import com.inttra.mercury.booking.template.persistence.TemplateSummaryDao;

import java.time.OffsetDateTime;
import java.util.Optional;

import jakarta.ws.rs.NotFoundException;

import org.apache.poi.ss.formula.functions.T;
import org.mockito.ArgumentMatcher;
import org.mockito.Mockito;
import org.testng.annotations.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class TemplateServiceTest {

	@Test(expectedExceptions = IllegalArgumentException.class, expectedExceptionsMessageRegExp = "No such carrier .*")
	public void testSaveTemplateInvalidCarrier() {

		Integer carrierId = 888999;
		String portOfDischargeLocationCode = TestSupport.genRandomString("POD_CODE_");
		User createdBy = TestSupport.genRandomUser(999997);
		String name = TestSupport.genRandomString("TEMPLATE_");
		String data = TestSupport.genRandomString("DATA_");
		String formatVersion = TestSupport.genRandomString("FORMAT_VERSION_");
		OffsetDateTime now = OffsetDateTime.now();

		TemplateDao templateDao = Mockito.mock(TemplateDao.class);

		TemplateSummaryDao templateSummaryDao = Mockito.mock(TemplateSummaryDao.class);
		
		NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);

		GeographyService geographyService = Mockito.mock(GeographyService.class);

		TemplateService templateService = new TemplateService(templateDao, templateSummaryDao, networkParticipantService, geographyService);

		templateService.saveTemplate(createdBy, name, data, carrierId, portOfDischargeLocationCode, formatVersion, now);

		Mockito.verifyNoMoreInteractions(templateDao, templateSummaryDao, networkParticipantService, geographyService);
		
	}
	
	@Test(expectedExceptions = IllegalArgumentException.class, expectedExceptionsMessageRegExp = "No such location .*")
	public void testSaveTemplateInvalidPortOfDischarge() {

		Integer carrierId = 888999;
		String carrierName = TestSupport.genRandomString("CARRIER_");
		String portOfDischargeLocationCode = TestSupport.genRandomString("POD_CODE_");
		User createdBy = TestSupport.genRandomUser(999997);
		String name = TestSupport.genRandomString("TEMPLATE_");
		String data = TestSupport.genRandomString("DATA_");
		String formatVersion = TestSupport.genRandomString("FORMAT_VERSION_");
		OffsetDateTime now = OffsetDateTime.now();

		TemplateDao templateDao = Mockito.mock(TemplateDao.class);

		TemplateSummaryDao templateSummaryDao = Mockito.mock(TemplateSummaryDao.class);
		
		NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
		Mockito.when(networkParticipantService.getByInttraCompanyId(Mockito.eq(String.valueOf(carrierId))))
		.thenReturn(Optional.of(NetworkParticipant.builder().name(carrierName).inttraCompanyId(String.valueOf(carrierId)).build()));

		GeographyService geographyService = Mockito.mock(GeographyService.class);

		TemplateService templateService = new TemplateService(templateDao, templateSummaryDao, networkParticipantService, geographyService);

		templateService.saveTemplate(createdBy, name, data, carrierId, portOfDischargeLocationCode, formatVersion, now);

		Mockito.verifyNoMoreInteractions(templateDao, templateSummaryDao, networkParticipantService, geographyService);

	}
	
	@Test(expectedExceptions = NotFoundException.class, expectedExceptionsMessageRegExp = "No such template .*")
	public void testGetTemplateNotFound() {

		User user = TestSupport.genRandomUser(999997);
		String name = TestSupport.genRandomString("TEMPLATE_");

		TemplateDao templateDao = Mockito.mock(TemplateDao.class);

		TemplateSummaryDao templateSummaryDao = Mockito.mock(TemplateSummaryDao.class);

		NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);

		GeographyService geographyService = Mockito.mock(GeographyService.class);

		TemplateService templateService = new TemplateService(templateDao, templateSummaryDao, networkParticipantService, geographyService);

		templateService.getTemplate(user, name);
		
		Mockito.verifyNoMoreInteractions(templateDao, templateSummaryDao, networkParticipantService, geographyService);

	}
	
	@Test
	public void testSaveTemplate() {
		
		Integer carrierId = 888999;
		String carrierName = TestSupport.genRandomString("CARRIER_");
		String portOfDischargeLocationCode = TestSupport.genRandomString("POD_CODE_");
		String portOfDischargeLocation = TestSupport.genRandomString("POD_");
		User createdBy = TestSupport.genRandomUser(999997);
		String name = TestSupport.genRandomString("TEMPLATE_");
		String data = TestSupport.genRandomString("DATA_");
		String formatVersion = TestSupport.genRandomString("FORMAT_VERSION_");
		OffsetDateTime now = OffsetDateTime.now();

		TemplateDao templateDao = Mockito.mock(TemplateDao.class);

		TemplateSummaryDao templateSummaryDao = Mockito.mock(TemplateSummaryDao.class);
		
		NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
		Mockito.when(networkParticipantService.getByInttraCompanyId(Mockito.eq(String.valueOf(carrierId))))
				.thenReturn(Optional.of(NetworkParticipant.builder().name(carrierName).inttraCompanyId(String.valueOf(carrierId)).build()));
		
		GeographyService geographyService = Mockito.mock(GeographyService.class);
		Mockito.when(geographyService.getByLocationCode(portOfDischargeLocationCode))
				.thenReturn(Optional.of(new Geography(0, portOfDischargeLocation, null, 0, null, portOfDischargeLocationCode, null)));

		TemplateService templateService = new TemplateService(templateDao, templateSummaryDao, networkParticipantService, geographyService);

		templateService.saveTemplate(createdBy, name, data, carrierId, portOfDischargeLocationCode, formatVersion, now);

		Mockito.verify(networkParticipantService).getByInttraCompanyId(Mockito.eq(String.valueOf(carrierId)));

		Mockito.verify(geographyService).getByLocationCode(portOfDischargeLocationCode);

		Mockito.verify(templateDao).findByCompanyIdAndName(Mockito.eq(createdBy.getCompanyId()), Mockito.eq(name));
		Mockito.verify(templateDao).save(Mockito.argThat(new ArgumentMatcher<Template>() {
			@Override
			public boolean matches(Template argument) {
				return argument.getName().equals(name) &&
						argument.getData().equals(data) &&
						argument.getExpiresOn().equals(Template.calcExpiresOn(now));
			}
		}));

		Mockito.verify(templateSummaryDao).findByCompanyIdAndName(Mockito.eq(createdBy.getCompanyId()), Mockito.eq(name));
		Mockito.verify(templateSummaryDao).save(Mockito.argThat(new ArgumentMatcher<TemplateSummary>() {
			@Override
			public boolean matches(TemplateSummary argument) {
				return argument.getName().equals(name) &&
						argument.getLastModifiedDateUtc().equals(now) &&
						argument.getLastModifiedByFullName().equals(createdBy.calcFullName()) &&
						argument.getExpiresOn().equals(Template.calcExpiresOn(now));
			}
		}));

		Mockito.verifyNoMoreInteractions(templateDao, templateSummaryDao, networkParticipantService, geographyService);

	}
	
	@Test
	public void testSaveTemplateExists() {
		
		Integer carrierId = 888999;
		String carrierName = TestSupport.genRandomString("CARRIER_");
		String portOfDischargeLocationCode = TestSupport.genRandomString("POD_CODE_");
		String portOfDischargeLocation = TestSupport.genRandomString("POD_");
		User createdBy = TestSupport.genRandomUser(999997);
		OffsetDateTime createdDateUtc = OffsetDateTime.parse("2018-08-29T02:00:00Z");
		String name = TestSupport.genRandomString("TEMPLATE_");
		String oldData = TestSupport.genRandomString("DATA_");
		String oldFormatVersion = "0";

		Template oldTemplate = new Template(createdBy, createdDateUtc, name, oldData, oldFormatVersion);
		TemplateDao templateDao = Mockito.mock(TemplateDao.class);
		Mockito.when(templateDao.findByCompanyIdAndName(Mockito.eq(createdBy.getCompanyId()), Mockito.eq(name))).thenReturn(Optional.of(oldTemplate));

		TemplateSummary oldTemplateSummary = new TemplateSummary(createdBy, createdDateUtc, name, oldFormatVersion);
		TemplateSummaryDao templateSummaryDao = Mockito.mock(TemplateSummaryDao.class);
		Mockito.when(templateSummaryDao.findByCompanyIdAndName(Mockito.eq(createdBy.getCompanyId()), Mockito.eq(name))).thenReturn(Optional.of(oldTemplateSummary));
		
		NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
		Mockito.when(networkParticipantService.getByInttraCompanyId(Mockito.eq(String.valueOf(carrierId))))
				.thenReturn(Optional.of(NetworkParticipant.builder().name(carrierName).inttraCompanyId(String.valueOf(carrierId)).build()));
		
		GeographyService geographyService = Mockito.mock(GeographyService.class);
		Mockito.when(geographyService.getByLocationCode(portOfDischargeLocationCode))
				.thenReturn(Optional.of(new Geography(0, portOfDischargeLocation, null, 0, null, portOfDischargeLocationCode, null)));

		User lastModifiedBy = TestSupport.genRandomUser(999997);
		String newData = TestSupport.genRandomString("DATA_");
		String newFormatVersion = "1";
		OffsetDateTime now = OffsetDateTime.now();

		TemplateService templateService = new TemplateService(templateDao, templateSummaryDao, networkParticipantService, geographyService);

		templateService.saveTemplate(lastModifiedBy, name, newData, carrierId, portOfDischargeLocationCode, newFormatVersion, now);
		
		Mockito.verify(networkParticipantService).getByInttraCompanyId(Mockito.eq(String.valueOf(carrierId)));

		Mockito.verify(geographyService).getByLocationCode(portOfDischargeLocationCode);

		Mockito.verify(templateDao).findByCompanyIdAndName(Mockito.eq(createdBy.getCompanyId()), Mockito.eq(name));
		Mockito.verify(templateDao).save(Mockito.argThat(new ArgumentMatcher<Template>() {
			@Override
			public boolean matches(Template argument) {
				return argument.getName().equals(name) &&
						argument.getData().equals(newData) &&
						argument.getFormatVersion().equals(newFormatVersion) &&
						argument.getExpiresOn().equals(Template.calcExpiresOn(now));
			}
		}));

		Mockito.verify(templateSummaryDao).findByCompanyIdAndName(Mockito.eq(createdBy.getCompanyId()), Mockito.eq(name));
		Mockito.verify(templateSummaryDao).save(Mockito.argThat(new ArgumentMatcher<TemplateSummary>() {
			@Override
			public boolean matches(TemplateSummary argument) {
				return argument.getName().equals(name) &&
				argument.getLastModifiedDateUtc().equals(now) &&
				argument.getLastModifiedByFullName().equals(lastModifiedBy.calcFullName()) &&
				argument.getExpiresOn().equals(Template.calcExpiresOn(now)) &&
				argument.getFormatVersion().equals(newFormatVersion);
			}
		}));

		Mockito.verifyNoMoreInteractions(templateDao, templateSummaryDao, networkParticipantService, geographyService);
	}
	
	@Test
	public void testDeleteTemplate() throws Exception {

		TemplateDao templateDao = Mockito.mock(TemplateDao.class);
		
		TemplateSummaryDao templateSummaryDao = Mockito.mock(TemplateSummaryDao.class);

		NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
		
		GeographyService geographyService = Mockito.mock(GeographyService.class);

		TemplateService templateService = new TemplateService(templateDao, templateSummaryDao, networkParticipantService, geographyService);
		
		User user = TestSupport.genRandomUser(888999);
		
		String name = TestSupport.genRandomString("TEMPLATE_");
		
		templateService.deleteTemplate(user, name);
		
		Mockito.verify(templateDao).delete(Mockito.eq(user.getCompanyId()), Mockito.eq(name));

		Mockito.verify(templateSummaryDao).delete(Mockito.eq(user.getCompanyId()), Mockito.eq(name));

		Mockito.verifyNoMoreInteractions(templateDao, templateSummaryDao, networkParticipantService, geographyService);


	}
	
	@Test
	public void testGetTemplate() {
		
		User user = TestSupport.genRandomUser(888999);
		String name = TestSupport.genRandomString("TEMPLATE_");
		String portOfDischargeLocationCode = TestSupport.genRandomString("POD_");
		String portOfDischargeLocationName = TestSupport.genRandomString("POD_NAME_");
		String data = TestSupport.genRandomString("DATA_");
		String formatVersion = TestSupport.genRandomString("FORMAT_VERSION_");
		OffsetDateTime now = OffsetDateTime.now();

		TemplateDao templateDao = Mockito.mock(TemplateDao.class);
		Mockito.when(templateDao.findByCompanyIdAndName(Mockito.eq(user.getCompanyId()), Mockito.eq(name)))
		.thenReturn(Optional.of(new Template(user, now, name, data, formatVersion)));
		
		TemplateSummary templateSummary = new TemplateSummary(user, now, name, formatVersion);
		templateSummary.setPortOfDischargeLocationCode(portOfDischargeLocationCode);
		TemplateSummaryDao templateSummaryDao = Mockito.mock(TemplateSummaryDao.class);
		Mockito.when(templateSummaryDao.findByCompanyIdAndName(Mockito.eq(user.getCompanyId()), Mockito.eq(name)))
		.thenReturn(Optional.of(templateSummary));

		NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
		
		GeographyService geographyService = Mockito.mock(GeographyService.class);
		Mockito.when(geographyService.getByLocationCode(Mockito.eq(portOfDischargeLocationCode))).thenReturn(Optional.of(new Geography(0, portOfDischargeLocationName, null, null, null, portOfDischargeLocationCode, null)));

		TemplateService templateService = new TemplateService(templateDao, templateSummaryDao, networkParticipantService, geographyService);

		templateService.getTemplate(user, name, now);
		
		Mockito.verify(templateDao).findByCompanyIdAndName(Mockito.eq(user.getCompanyId()), Mockito.eq(name));
		Mockito.verify(templateDao).save(Mockito.argThat(new ArgumentMatcher<Template>() {
			@Override
			public boolean matches(Template argument) {
				return argument.getExpiresOn().equals(Template.calcExpiresOn(now));
			}
		}));
		
		Mockito.verify(templateSummaryDao).findByCompanyIdAndName(Mockito.eq(user.getCompanyId()), Mockito.eq(name));
		Mockito.verify(templateSummaryDao).save(Mockito.argThat(new ArgumentMatcher<TemplateSummary>() {
			@Override
			public boolean matches(TemplateSummary argument) {
				return argument.getExpiresOn().equals(Template.calcExpiresOn(now)) &&
						argument.getLastUsedDateUtc().equals(now) &&
						argument.getPortOfDischargeLocationName().equals(portOfDischargeLocationName);
			}
		}));
		
		Mockito.verify(geographyService).getByLocationCode(Mockito.eq(portOfDischargeLocationCode));
		
		Mockito.verifyNoMoreInteractions(templateDao, templateSummaryDao, networkParticipantService, geographyService);

	}

	@Test
	public void testGetTemplateWithDeletedPLOD() {
		// Querying for a saved template having a PLOD which has been deleted post template creation
		
		// Stub for Template 
		TemplateDao templateDao = Mockito.mock(TemplateDao.class);
		// Template attributes 
		User user = TestSupport.genRandomUser(812402);
		String name = TestSupport.genRandomString("TEMPLATE_");
		String portOfDischargeLocationCode = TestSupport.genRandomString("PLOD_LOC_CODE_");
		String portOfDischargeLocationName = TestSupport.genRandomString("PLOD_LOC_NAME_");
		String data = TestSupport.genRandomString("DATA_");
		String formatVersion = TestSupport.genRandomString("FORMAT_VERSION_");
		OffsetDateTime now = OffsetDateTime.now();
		
		Mockito.when(templateDao.findByCompanyIdAndName(
				Mockito.eq(user.getCompanyId()), 
						Mockito.eq(name)))
				.thenReturn(Optional.of(new Template(user, now, name, data, formatVersion)));
		
		// Stub for TemplateSummary 
		TemplateSummaryDao templateSummaryDao = Mockito.mock(TemplateSummaryDao.class);
		TemplateSummary templateSummary = new TemplateSummary(user, now, name, formatVersion);
		templateSummary.setPortOfDischargeLocationCode(portOfDischargeLocationCode);
		templateSummary.setPortOfDischargeLocationName(portOfDischargeLocationName);
		
		Mockito.when(templateSummaryDao.findByCompanyIdAndName(Mockito.eq(user.getCompanyId()), Mockito.eq(name)))
				.thenReturn(Optional.of(templateSummary));
		
		// Stub for Geography Service 
		GeographyService geographyService = Mockito.mock(GeographyService.class);
		Mockito.when(geographyService.getByLocationCode(Mockito.eq(portOfDischargeLocationCode))).thenReturn(Optional.empty());
		
		// Stub for Network Services and TemplateService
		NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
		TemplateService templateService = new TemplateService(templateDao, templateSummaryDao, networkParticipantService, geographyService);

		templateService.getTemplate(user, name, now);
		
		// Verify calls to mocked object happened 
		Mockito.verify(templateDao).findByCompanyIdAndName(Mockito.eq(user.getCompanyId()), Mockito.eq(name));
		Mockito.verify(templateSummaryDao).findByCompanyIdAndName(Mockito.eq(user.getCompanyId()), Mockito.eq(name));
		Mockito.verify(geographyService).getByLocationCode(Mockito.eq(portOfDischargeLocationCode));
		
		// verify calls for persistence 
		Mockito.verify(templateDao).save(Mockito.argThat(new ArgumentMatcher<Template>() {
			@Override
			public boolean matches(Template argument) {
				
				return argument.getExpiresOn().equals(Template.calcExpiresOn(now));
			}
		}));
		
		Mockito.verify(templateSummaryDao).save(Mockito.argThat(new ArgumentMatcher<TemplateSummary>() {
			@Override
			public boolean matches(TemplateSummary argument) {
				return argument.getExpiresOn().equals(Template.calcExpiresOn(now)) &&
						argument.getLastUsedDateUtc().equals(now) &&
						argument.getPortOfDischargeLocationName() == null;
			}
	}));		

		// No more calls happened
		Mockito.verifyNoMoreInteractions(templateDao, templateSummaryDao, networkParticipantService, geographyService);
	}
}
