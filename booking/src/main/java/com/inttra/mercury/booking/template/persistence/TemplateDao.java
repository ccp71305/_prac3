package com.inttra.mercury.booking.template.persistence;

import com.inttra.mercury.booking.template.model.Template;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;

import java.util.Optional;

import jakarta.inject.Inject;

/**
 * Data Access Object for {@link Template} entities.
 * Migrated to cloud-sdk's DatabaseRepository using AWS SDK 2.x.
 */
public class TemplateDao {

	private final DatabaseRepository<Template, DefaultCompositeKey<String, String>> repository;

	@Inject
	public TemplateDao(DatabaseRepository<Template, DefaultCompositeKey<String, String>> repository) {
		this.repository = repository;
	}

	/**
	 * Saves a Template entity to DynamoDB.
	 *
	 * @param template the entity to save
	 * @return the saved entity
	 */
	public Template save(Template template) {
		return repository.save(template);
	}

	public Optional<Template> findByCompanyIdAndName(Integer companyId, String name) {
		return repository.findById(new DefaultCompositeKey<>(String.valueOf(companyId), Template.calcSortKey(name)));
	}
	
	public void delete(Integer companyId, String name) {
		repository.deleteById(new DefaultCompositeKey<>(String.valueOf(companyId), Template.calcSortKey(name)));
	}

}
