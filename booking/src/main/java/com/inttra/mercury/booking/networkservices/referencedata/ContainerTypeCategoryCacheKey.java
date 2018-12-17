package com.inttra.mercury.booking.networkservices.referencedata;

import java.util.HashSet;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContainerTypeCategoryCacheKey {

	private Set<String> typeCategories = new HashSet<String>();

	public String[] toArray() {
		return typeCategories.toArray(new String[typeCategories.size()]);
	}

}
