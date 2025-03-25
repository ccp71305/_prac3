package com.inttra.mercury.booking.elasticsearch;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Builder;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode
@JsonSerialize(using = TermSerializer.class)
@Builder
public class Term<E> implements QueryComponent<E> {

	private String name;

	private E value;

	public Term(String name, E value) {
		this.name = name;
		this.value = value;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public E getValue() {
		return value;
	}

	public void setValue(E value) {
		this.value = value;
	}
	
	public String toString() {
		return String.format("name=%s, value=%s", String.valueOf(name), String.valueOf(value));
	}

}
