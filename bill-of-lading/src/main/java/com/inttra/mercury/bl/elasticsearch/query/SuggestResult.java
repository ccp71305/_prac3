package com.inttra.mercury.bl.elasticsearch.query;

import java.util.List;

public class SuggestResult<E extends Record> {

	private String text;
	
	private int offset;
	
	private int length;
	
	private List<SuggestOption<E>> options;

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	public int getOffset() {
		return offset;
	}

	public void setOffset(int offset) {
		this.offset = offset;
	}

	public int getLength() {
		return length;
	}

	public void setLength(int length) {
		this.length = length;
	}

	public List<SuggestOption<E>> getOptions() {
		return options;
	}

	public void setOptions(List<SuggestOption<E>> options) {
		this.options = options;
	}

}
