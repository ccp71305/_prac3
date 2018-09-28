package com.inttra.mercury.booking.template.service;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.template.model.Template;
import com.inttra.mercury.booking.template.model.TemplateSummary;
import com.inttra.mercury.booking.template.persistence.TemplateDao;
import com.inttra.mercury.booking.template.persistence.TemplateSummaryDao;

import java.time.OffsetDateTime;
import java.util.Optional;

import org.mockito.ArgumentMatcher;
import org.mockito.Mockito;
import org.testng.annotations.Test;

public class TemplateServiceTest {

	@Test
	public void testCreateOrReplaceTemplate() {
		
		User createdBy = TestSupport.genRandomUser(888999);
		String name = TestSupport.genRandomString("TEMPLATE_");
		String data = TestSupport.genRandomString("DATA_");
		OffsetDateTime now = OffsetDateTime.now();

		TemplateDao templateDao = Mockito.mock(TemplateDao.class);

		TemplateSummaryDao templateSummaryDao = Mockito.mock(TemplateSummaryDao.class);

		TemplateService templateService = new TemplateService(templateDao, templateSummaryDao);

		templateService.createOrReplaceTemplate(createdBy, name, data, Optional.empty(), Optional.empty(), now);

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

		Mockito.verifyNoMoreInteractions(templateDao, templateSummaryDao);

	}
	
	@Test
	public void testCreateOrReplaceTemplateExists() {
		
		User createdBy = TestSupport.genRandomUser(888999);
		OffsetDateTime createdDateUtc = OffsetDateTime.parse("2018-08-29T02:00:00Z");
		String name = TestSupport.genRandomString("TEMPLATE_");
		String oldData = TestSupport.genRandomString("DATA_");

		Template oldTemplate = new Template(createdBy, createdDateUtc, name, oldData);
		TemplateDao templateDao = Mockito.mock(TemplateDao.class);
		Mockito.when(templateDao.findByCompanyIdAndName(Mockito.eq(createdBy.getCompanyId()), Mockito.eq(name))).thenReturn(Optional.of(oldTemplate));

		TemplateSummary oldTemplateSummary = new TemplateSummary(createdBy, createdDateUtc, name);
		TemplateSummaryDao templateSummaryDao = Mockito.mock(TemplateSummaryDao.class);
		Mockito.when(templateSummaryDao.findByCompanyIdAndName(Mockito.eq(createdBy.getCompanyId()), Mockito.eq(name))).thenReturn(Optional.of(oldTemplateSummary));
		
		User lastModifiedBy = TestSupport.genRandomUser(888999);
		String newData = TestSupport.genRandomString("DATA_");
		OffsetDateTime now = OffsetDateTime.now();

		TemplateService templateService = new TemplateService(templateDao, templateSummaryDao);

		templateService.createOrReplaceTemplate(lastModifiedBy, name, newData, Optional.empty(), Optional.empty(), now);
		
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

		Mockito.verifyNoMoreInteractions(templateDao, templateSummaryDao);
	}
	
	@Test
	public void testDeleteTemplate() throws Exception {

		TemplateDao templateDao = Mockito.mock(TemplateDao.class);
		
		TemplateSummaryDao templateSummaryDao = Mockito.mock(TemplateSummaryDao.class);
		
		TemplateService templateService = new TemplateService(templateDao, templateSummaryDao);
		
		User user = TestSupport.genRandomUser(888999);
		
		String name = TestSupport.genRandomString("TEMPLATE_");
		
		templateService.deleteTemplate(user, name);
		
		Mockito.verify(templateDao).delete(Mockito.eq(user.getCompanyId()), Mockito.eq(name));

		Mockito.verify(templateSummaryDao).delete(Mockito.eq(user.getCompanyId()), Mockito.eq(name));

		Mockito.verifyNoMoreInteractions(templateDao, templateSummaryDao);


	}
}
