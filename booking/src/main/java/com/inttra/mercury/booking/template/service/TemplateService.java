package com.inttra.mercury.booking.template.service;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.template.model.Template;
import com.inttra.mercury.booking.template.model.TemplateSummary;
import com.inttra.mercury.booking.template.persistence.TemplateDao;
import com.inttra.mercury.booking.template.persistence.TemplateSummaryDao;
import com.inttra.mercury.booking.util.BackwardCompatibilityUtil;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;

import jakarta.inject.Inject;
import jakarta.ws.rs.NotFoundException;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class TemplateService {

	private TemplateDao templateDao;
	
	private TemplateSummaryDao templateSummaryDao;
	
	private NetworkParticipantService networkParticipantService;
	
	private GeographyService geographyService;
	
	@Inject
	public TemplateService(TemplateDao templateDao, TemplateSummaryDao templateSummaryDao,
			NetworkParticipantService networkParticipantService,
			GeographyService geographyService) {
		this.templateDao = templateDao;
		this.templateSummaryDao = templateSummaryDao;
		this.networkParticipantService = networkParticipantService;
		this.geographyService = geographyService;
	}
	
	public List<TemplateSummary> listTemplates(User actor) {
		return templateSummaryDao.findByCompanyId(actor.getCompanyId());
	}
	
	public TemplateSummary saveTemplate(User actor, String name, String data,
			Integer carrierId, String portOfDischargeLocationCode, String formatVersion) {
		return saveTemplate(actor, name, data, carrierId, portOfDischargeLocationCode, formatVersion, OffsetDateTime.now());
	}

	TemplateSummary saveTemplate(User actor, String name, String data, 
			Integer carrierId, String portOfDischargeLocationCode, String formatVersion,
			OffsetDateTime now) {
		
		Template template = templateDao.findByCompanyIdAndName(actor.getCompanyId(), name).orElse(new Template(actor, now, name, data, formatVersion));
		template.setData(data);
		template.setFormatVersion(formatVersion);
		template.setExpiresOn(Template.calcExpiresOn(now));
		templateDao.save(template);

		TemplateSummary templateSummary = templateSummaryDao.findByCompanyIdAndName(actor.getCompanyId(), name).orElse(new TemplateSummary(actor, now, name, formatVersion));
		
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
		templateSummary.setLastModifiedByFullName(actor.calcFullName());
		templateSummary.setLastModifiedDateUtc(now);
		templateSummary.setExpiresOn(template.getExpiresOn());
		templateSummary.setLastUsedDateUtc(now);
		templateSummary.setFormatVersion(formatVersion);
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

		Template template = templateDao.findByCompanyIdAndName(actor.getCompanyId(), name).orElseThrow(() -> new NotFoundException(String.format("No such template %s for company %d", name, actor.getCompanyId())));
		BackwardCompatibilityUtil.mergeSegregationGroups(template);
		TemplateSummary templateSummary = templateSummaryDao.findByCompanyIdAndName(actor.getCompanyId(), name).orElseThrow(() -> new NotFoundException(String.format("No such template %s for company %d", name, actor.getCompanyId())));

		// update the expiry/last used of the template whenever it is fetched
		Date expiresOn = Template.calcExpiresOn(now);

		// and also the port of discharge location name
		String portOfDischargeLocationName = null;
		if (templateSummary.getPortOfDischargeLocationCode() != null) {
			Optional<Geography> portOfDischarge = geographyService.getByLocationCode(templateSummary.getPortOfDischargeLocationCode());
			// With GeoMaster updates, PLOD location saved in the template could get deleted. Previously this block was 
			// throwing IllegalArgumentException when the location was not found
			// User should be able to open the template and re-save with the new PLOD 
			portOfDischargeLocationName = portOfDischarge.map(Geography::getLocationName).orElse(null);
		}

		template.setExpiresOn(expiresOn);
		templateDao.save(template);

		templateSummary.setExpiresOn(expiresOn);
		templateSummary.setLastUsedDateUtc(now);
		templateSummary.setPortOfDischargeLocationName(portOfDischargeLocationName);
		templateSummaryDao.save(templateSummary);

		return template;
	}

}
