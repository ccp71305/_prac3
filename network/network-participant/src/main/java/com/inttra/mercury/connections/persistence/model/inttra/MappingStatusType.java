package com.inttra.mercury.connections.persistence.model.inttra;

import lombok.Getter;
import java.util.Arrays;

public enum MappingStatusType {
	Approved(1),
	Declined(2),
	PendingApproval(3),
	PendingDeclination(4),
	PendingAdditionalInformation(5);

	@Getter
	private int code = 0;

	
	private MappingStatusType(int code) {
		this.code =  code;
	}

	public static MappingStatusType resolve(Integer code) {
		if (code == null) {
			return null;
		}

		return Arrays.stream(MappingStatusType.values())
				.filter(mappingStatusType -> code.intValue() == mappingStatusType.getCode())
				.findFirst().orElse(null);
	}

}
