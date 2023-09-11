package com.inttra.mercury.sifeed.alias;

import com.google.inject.Inject;
import com.inttra.mercury.common.exception.EPersistence;

import java.util.List;

public class CAliasService {
	private CAliasDao aliasDao;

	@Inject
	public CAliasService(CAliasDao aliasDao) {
		this.aliasDao = aliasDao;
	}

	public int getEntityId(String alias, List<NAliasType> aliasTypes,
			int ownerEntityId, NEntityType entityType) throws EPersistence,
			EAliasNoDataFound {
		int entityId = aliasDao.getEntityIdByAlias(alias,
				aliasTypes, ownerEntityId, entityType);
		return entityId;
	}
}
