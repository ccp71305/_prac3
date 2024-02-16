package com.inttra.mercury.bl.elasticsearch.query;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@JsonSerialize(using = RangeSerializer.class)
public class Range<E> implements QueryComponent<E> {

	private String name;
	
	private E gte;
	
	private E lte;
	
	public Range(String name, E gte, E lte) {
		this.name = name;
		this.gte = gte;
		this.lte = lte;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public E getGte() {
		return gte;
	}

	public void setGte(E gte) {
		this.gte = gte;
	}

	public E getLte() {
		return lte;
	}

	public void setLte(E lte) {
		this.lte = lte;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((gte == null) ? 0 : gte.hashCode());
		result = prime * result + ((lte == null) ? 0 : lte.hashCode());
		result = prime * result + ((name == null) ? 0 : name.hashCode());
		return result;
	}

	@SuppressWarnings("rawtypes")
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Range other = (Range) obj;
		if (gte == null) {
			if (other.gte != null)
				return false;
		} else if (!gte.equals(other.gte))
			return false;
		if (lte == null) {
			if (other.lte != null)
				return false;
		} else if (!lte.equals(other.lte))
			return false;
		if (name == null) {
			if (other.name != null)
				return false;
		} else if (!name.equals(other.name))
			return false;
		return true;
	}
	
}
