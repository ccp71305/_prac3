package com.inttra.mercury.booking.template.service;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.template.model.Template;
import com.inttra.mercury.booking.template.model.TemplateSummary;
import com.inttra.mercury.booking.template.persistence.TemplateDao;
import com.inttra.mercury.booking.template.persistence.TemplateSummaryDao;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import javax.inject.Inject;

public class TemplateService {

	private TemplateDao templateDao;
	
	private TemplateSummaryDao templateSummaryDao;
	
	@Inject
	public TemplateService(TemplateDao templateDao, TemplateSummaryDao templateSummaryDao) {
		this.templateDao = templateDao;
		this.templateSummaryDao = templateSummaryDao;
	}
	
	public List<TemplateSummary> getTemplates(User actor, Optional<Integer> carrierId, Optional<String> portOfDischargeLocationCode) {
		if (carrierId.isPresent()) {
			return templateSummaryDao.findByCompanyIdAndCarrierId(actor.getCompanyId(), carrierId.get());
		}
		else if (portOfDischargeLocationCode.isPresent()) {
			return templateSummaryDao.findByCompanyIdAndPortOfDischargeLocationCode(actor.getCompanyId(), portOfDischargeLocationCode.get());
		}
		else {
			return templateSummaryDao.findByCompanyId(actor.getCompanyId());
		}
	}
	
	public TemplateSummary createOrReplaceTemplate(User actor, String name, String data,
			Optional<Integer> carrierId, Optional<String> portOfDischargeLocationCode) {
		return createOrReplaceTemplate(actor, name, data, carrierId, portOfDischargeLocationCode, OffsetDateTime.now());
	}

	TemplateSummary createOrReplaceTemplate(User actor, String name, String data, 
			Optional<Integer> carrierId, Optional<String> portOfDischargeLocationCode, 
			OffsetDateTime now) {
		
		Template template = templateDao.findByCompanyIdAndName(actor.getCompanyId(), name).orElse(new Template(actor, now, name, data));
		template.setData(data);
		template.getAudit().setLastModifiedBy(actor.getName());
		template.getAudit().setLastModifiedById(actor.getId());
		template.getAudit().setLastModifiedByFullName(actor.calcFullName());
		template.getAudit().setLastModifiedDateUtc(now);
		templateDao.save(template);

		TemplateSummary templateSummary = templateSummaryDao.findByCompanyIdAndName(actor.getCompanyId(), name).orElse(new TemplateSummary(actor, now, name));
		templateSummary.getAudit().setLastModifiedBy(actor.getName());
		templateSummary.getAudit().setLastModifiedById(actor.getId());
		templateSummary.getAudit().setLastModifiedByFullName(actor.calcFullName());
		templateSummary.getAudit().setLastModifiedDateUtc(now);
		templateSummaryDao.save(templateSummary);
		
		return templateSummary;
	}
	
	public void deleteTemplate(User actor, String name) throws DBRecordNotFoundException {
		try {
			templateDao.delete(actor.getCompanyId(), name);
		}
		finally {
			templateSummaryDao.delete(actor.getCompanyId(), name);
		}
	}
	
	public Optional<Template> getTemplate(User actor, String name) {
		return templateDao.findByCompanyIdAndName(actor.getCompanyId(), name);
	}

}
