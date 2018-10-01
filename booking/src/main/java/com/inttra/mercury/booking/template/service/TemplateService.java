package com.inttra.mercury.booking.template.service;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.template.model.Template;
import com.inttra.mercury.booking.template.model.TemplateSummary;
import com.inttra.mercury.booking.template.persistence.TemplateDao;
import com.inttra.mercury.booking.template.persistence.TemplateSummaryDao;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;

import java.time.OffsetDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import javax.inject.Inject;
import javax.ws.rs.NotFoundException;

public class TemplateService {

	private TemplateDao templateDao;
	
	private TemplateSummaryDao templateSummaryDao;
	
	private NetworkParticipantServiceImpl networkParticipantService;
	
	private GeographyService geographyService;
	
	@Inject
	public TemplateService(TemplateDao templateDao, TemplateSummaryDao templateSummaryDao,
			NetworkParticipantServiceImpl networkParticipantService,
			GeographyService geographyService) {
		this.templateDao = templateDao;
		this.templateSummaryDao = templateSummaryDao;
		this.networkParticipantService = networkParticipantService;
		this.geographyService = geographyService;
	}
	
	public List<TemplateSummary> listTemplates(User actor, Optional<Integer> carrierId, Optional<String> portOfDischargeLocationCode) {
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
	
	public TemplateSummary saveTemplate(User actor, String name, String data,
			Integer carrierId, String portOfDischargeLocationCode) {
		return saveTemplate(actor, name, data, carrierId, portOfDischargeLocationCode, OffsetDateTime.now());
	}

	TemplateSummary saveTemplate(User actor, String name, String data, 
			Integer carrierId, String portOfDischargeLocationCode, 
			OffsetDateTime now) {
		
		Template template = templateDao.findByCompanyIdAndName(actor.getCompanyId(), name).orElse(new Template(actor, now, name, data));
		template.setData(data);
		template.getAudit().setLastModifiedBy(actor.getName());
		template.getAudit().setLastModifiedById(actor.getId());
		template.getAudit().setLastModifiedByFullName(actor.calcFullName());
		template.getAudit().setLastModifiedDateUtc(now);
		template.setExpiresOn(Template.calcExpiresOn(now));
		templateDao.save(template);

		TemplateSummary templateSummary = templateSummaryDao.findByCompanyIdAndName(actor.getCompanyId(), name).orElse(new TemplateSummary(actor, now, name));
		
		Optional<NetworkParticipant> carrier = Optional.empty();
		if (carrierId != null) {
			carrier = networkParticipantService.getByInttraCompanyId(String.valueOf(carrierId));
			if (!carrier.isPresent()) {
				throw new IllegalArgumentException(String.format("No such carrier %s", carrierId));
			}
		}

		Optional<Geography> portOfDischarge = Optional.empty();
		if (portOfDischargeLocationCode != null) {
			portOfDischarge = geographyService.getByLocationCode(portOfDischargeLocationCode);
			if (!portOfDischarge.isPresent()) {
				throw new IllegalArgumentException(String.format("No such location %s", portOfDischargeLocationCode));
			}
		}
		
		templateSummary.setCarrierId(carrierId);
		templateSummary.setCarrierName(carrier.map(x -> x.getName()).orElse(null));
		templateSummary.setPortOfDischargeLocationCode(portOfDischargeLocationCode);
		templateSummary.setPortOfDischargeLocationName(portOfDischarge.map(x -> x.getLocationName()).orElse(null));
		templateSummary.getAudit().setLastModifiedBy(actor.getName());
		templateSummary.getAudit().setLastModifiedById(actor.getId());
		templateSummary.getAudit().setLastModifiedByFullName(actor.calcFullName());
		templateSummary.getAudit().setLastModifiedDateUtc(now);
		templateSummary.setExpiresOn(template.getExpiresOn());
		templateSummary.setLastUsedDateUtc(now);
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
	
	public Template getTemplate(User actor, String name) {
		return getTemplate(actor, name, OffsetDateTime.now());
	}

	Template getTemplate(User actor, String name, OffsetDateTime now) {

		Optional<Template> template = templateDao.findByCompanyIdAndName(actor.getCompanyId(), name);
		Optional<TemplateSummary> templateSummary = templateSummaryDao.findByCompanyIdAndName(actor.getCompanyId(), name);

		// update the expiry/last used of the template whenever it is fetched
		if (template.isPresent() && templateSummary.isPresent()) {
			Date expiresOn = Template.calcExpiresOn(now);
			template.get().setExpiresOn(expiresOn);
			templateDao.save(template.get());
			templateSummary.get().setExpiresOn(expiresOn);
			templateSummary.get().setLastUsedDateUtc(now);
			templateSummaryDao.save(templateSummary.get());
			return template.get();
		}
		else {
			throw new NotFoundException(String.format("No such template %s for company %d", name, actor.getCompanyId()));
		}
	}

}
