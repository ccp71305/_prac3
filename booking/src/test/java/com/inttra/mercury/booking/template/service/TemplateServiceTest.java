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

import javax.ws.rs.NotFoundException;

import org.mockito.ArgumentMatcher;
import org.mockito.Mockito;
import org.testng.annotations.Test;

public class TemplateServiceTest {

	@Test(expectedExceptions = IllegalArgumentException.class, expectedExceptionsMessageRegExp = "No such carrier .*")
	public void testSaveTemplateInvalidCarrier() {

		Integer carrierId = 888999;
		String portOfDischargeLocationCode = TestSupport.genRandomString("POD_CODE_");
		User createdBy = TestSupport.genRandomUser(999997);
		String name = TestSupport.genRandomString("TEMPLATE_");
		String data = TestSupport.genRandomString("DATA_");
		OffsetDateTime now = OffsetDateTime.now();

		TemplateDao templateDao = Mockito.mock(TemplateDao.class);

		TemplateSummaryDao templateSummaryDao = Mockito.mock(TemplateSummaryDao.class);
		
		NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);

		GeographyService geographyService = Mockito.mock(GeographyService.class);

		TemplateService templateService = new TemplateService(templateDao, templateSummaryDao, networkParticipantService, geographyService);

		templateService.saveTemplate(createdBy, name, data, carrierId, portOfDischargeLocationCode, now);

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
		OffsetDateTime now = OffsetDateTime.now();

		TemplateDao templateDao = Mockito.mock(TemplateDao.class);

		TemplateSummaryDao templateSummaryDao = Mockito.mock(TemplateSummaryDao.class);
		
		NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
		Mockito.when(networkParticipantService.getByInttraCompanyId(Mockito.eq(String.valueOf(carrierId))))
		.thenReturn(Optional.of(NetworkParticipant.builder().name(carrierName).inttraCompanyId(String.valueOf(carrierId)).build()));

		GeographyService geographyService = Mockito.mock(GeographyService.class);

		TemplateService templateService = new TemplateService(templateDao, templateSummaryDao, networkParticipantService, geographyService);

		templateService.saveTemplate(createdBy, name, data, carrierId, portOfDischargeLocationCode, now);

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

		templateService.saveTemplate(createdBy, name, data, carrierId, portOfDischargeLocationCode, now);

		Mockito.verify(networkParticipantService).getByInttraCompanyId(Mockito.eq(String.valueOf(carrierId)));

		Mockito.verify(geographyService).getByLocationCode(portOfDischargeLocationCode);

		Mockito.verify(templateDao).findByCompanyIdAndName(Mockito.eq(createdBy.getCompanyId()), Mockito.eq(name));
		Mockito.verify(templateDao).save(Mockito.argThat(new ArgumentMatcher<Template>() {
			@Override
			public boolean matches(Template argument) {
				return argument.getName().equals(name) &&
						argument.getData().equals(data) &&
						argument.getAudit().getCreatedBy().equals(createdBy.getName()) &&
						argument.getAudit().getCreatedById().equals(createdBy.getId()) &&
						argument.getAudit().getCreatedDateUtc().equals(now) &&
						argument.getAudit().getCreatedByFullName().equals(createdBy.calcFullName()) &&
						argument.getAudit().getLastModifiedBy().equals(createdBy.getName()) &&
						argument.getAudit().getLastModifiedById().equals(createdBy.getId()) &&
						argument.getAudit().getLastModifiedDateUtc().equals(now) &&
						argument.getAudit().getLastModifiedByFullName().equals(createdBy.calcFullName());
			}
		}));

		Mockito.verify(templateSummaryDao).findByCompanyIdAndName(Mockito.eq(createdBy.getCompanyId()), Mockito.eq(name));
		Mockito.verify(templateSummaryDao).save(Mockito.argThat(new ArgumentMatcher<TemplateSummary>() {
			@Override
			public boolean matches(TemplateSummary argument) {
				return argument.getName().equals(name) &&
						argument.getAudit().getCreatedBy().equals(createdBy.getName()) &&
						argument.getAudit().getCreatedById().equals(createdBy.getId()) &&
						argument.getAudit().getCreatedDateUtc().equals(now) &&
						argument.getAudit().getCreatedByFullName().equals(createdBy.calcFullName()) &&
						argument.getAudit().getLastModifiedBy().equals(createdBy.getName()) &&
						argument.getAudit().getLastModifiedById().equals(createdBy.getId()) &&
						argument.getAudit().getLastModifiedDateUtc().equals(now) &&
						argument.getAudit().getLastModifiedByFullName().equals(createdBy.calcFullName());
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

		Template oldTemplate = new Template(createdBy, createdDateUtc, name, oldData);
		TemplateDao templateDao = Mockito.mock(TemplateDao.class);
		Mockito.when(templateDao.findByCompanyIdAndName(Mockito.eq(createdBy.getCompanyId()), Mockito.eq(name))).thenReturn(Optional.of(oldTemplate));

		TemplateSummary oldTemplateSummary = new TemplateSummary(createdBy, createdDateUtc, name);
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
		OffsetDateTime now = OffsetDateTime.now();

		TemplateService templateService = new TemplateService(templateDao, templateSummaryDao, networkParticipantService, geographyService);

		templateService.saveTemplate(lastModifiedBy, name, newData, carrierId, portOfDischargeLocationCode, now);
		
		Mockito.verify(networkParticipantService).getByInttraCompanyId(Mockito.eq(String.valueOf(carrierId)));

		Mockito.verify(geographyService).getByLocationCode(portOfDischargeLocationCode);

		Mockito.verify(templateDao).findByCompanyIdAndName(Mockito.eq(createdBy.getCompanyId()), Mockito.eq(name));
		Mockito.verify(templateDao).save(Mockito.argThat(new ArgumentMatcher<Template>() {
			@Override
			public boolean matches(Template argument) {
				return argument.getName().equals(name) &&
						argument.getData().equals(newData) &&
						argument.getAudit().getCreatedBy().equals(createdBy.getName()) &&
						argument.getAudit().getCreatedById().equals(createdBy.getId()) &&
						argument.getAudit().getCreatedDateUtc().equals(createdDateUtc) &&
						argument.getAudit().getCreatedByFullName().equals(createdBy.calcFullName()) &&
						argument.getAudit().getLastModifiedBy().equals(lastModifiedBy.getName()) &&
						argument.getAudit().getLastModifiedById().equals(lastModifiedBy.getId()) &&
						argument.getAudit().getLastModifiedDateUtc().equals(now) &&
						argument.getAudit().getLastModifiedByFullName().equals(lastModifiedBy.calcFullName());
			}
		}));

		Mockito.verify(templateSummaryDao).findByCompanyIdAndName(Mockito.eq(createdBy.getCompanyId()), Mockito.eq(name));
		Mockito.verify(templateSummaryDao).save(Mockito.argThat(new ArgumentMatcher<TemplateSummary>() {
			@Override
			public boolean matches(TemplateSummary argument) {
				return argument.getName().equals(name) &&
				argument.getAudit().getCreatedBy().equals(createdBy.getName()) &&
				argument.getAudit().getCreatedById().equals(createdBy.getId()) &&
				argument.getAudit().getCreatedDateUtc().equals(createdDateUtc) &&
				argument.getAudit().getCreatedByFullName().equals(createdBy.calcFullName()) &&
				argument.getAudit().getLastModifiedBy().equals(lastModifiedBy.getName()) &&
				argument.getAudit().getLastModifiedById().equals(lastModifiedBy.getId()) &&
				argument.getAudit().getLastModifiedDateUtc().equals(now) &&
				argument.getAudit().getLastModifiedByFullName().equals(lastModifiedBy.calcFullName());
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
		OffsetDateTime now = OffsetDateTime.now();

		TemplateDao templateDao = Mockito.mock(TemplateDao.class);
		Mockito.when(templateDao.findByCompanyIdAndName(Mockito.eq(user.getCompanyId()), Mockito.eq(name)))
		.thenReturn(Optional.of(new Template(user, now, name, TestSupport.genRandomString("DATA_"))));
		
		TemplateSummaryDao templateSummaryDao = Mockito.mock(TemplateSummaryDao.class);
		Mockito.when(templateSummaryDao.findByCompanyIdAndName(Mockito.eq(user.getCompanyId()), Mockito.eq(name)))
		.thenReturn(Optional.of(new TemplateSummary(user, now, name)));

		NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
		
		GeographyService geographyService = Mockito.mock(GeographyService.class);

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
						argument.getLastUsedDateUtc().equals(now);
			}
		}));
		
		Mockito.verifyNoMoreInteractions(templateDao, templateSummaryDao, networkParticipantService, geographyService);

	}
	
}
