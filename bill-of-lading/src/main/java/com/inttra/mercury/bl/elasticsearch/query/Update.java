package com.inttra.mercury.bl.elasticsearch.query;

public class Update<E> {

	private E doc;
	
	private Boolean doc_as_upsert = null;

	public Update() {
		super();
	}
	
	public Update(E doc) {
		this(doc, null);
	}
	
	public Update(E doc, Boolean doc_as_upsert) {
		this.doc = doc;
		this.doc_as_upsert = doc_as_upsert;
	}
	
	public E getDoc() {
		return doc;
	}

	public void setDoc(E doc) {
		this.doc = doc;
	}

	public Boolean getDoc_as_upsert() {
		return doc_as_upsert;
	}

	public void setDoc_as_upsert(Boolean doc_as_upsert) {
		this.doc_as_upsert = doc_as_upsert;
	}
	
}
