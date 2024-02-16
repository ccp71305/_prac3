package com.inttra.mercury.bl.elasticsearch.query;

/**
 * Serialization of Elasticsearch responses to GET requests. Record will come
 * wrapped in a structure like:
 * 
 *	{ 
 *	  "_index" : "obol",
 *	  "_type" : "fee",
 *	  "_id" : "APL:apl_fees_00001.csv:APLF0001:FCC",
 *	  "_version" : 2,
 *	  "found" : true,
 *	  "_source" : { ... }
 * }
 * 
 * The value of the "_source" field will be the record itself.
 */
public class GetResult<E extends Record> {
	private String _index;
	private String _type;
	private String _id;
	private int _version;
	private boolean found;
	private E _source;
	private String _routing;
	private String _parent;
	public String get_index() {
		return _index;
	}
	public void set_index(String _index) {
		this._index = _index;
	}
	public String get_type() {
		return _type;
	}
	public void set_type(String _type) {
		this._type = _type;
	}
	public String get_id() {
		return _id;
	}
	public void set_id(String _id) {
		this._id = _id;
	}
	public int get_version() {
		return _version;
	}
	public void set_version(int _version) {
		this._version = _version;
	}
	public boolean isFound() {
		return found;
	}
	public void setFound(boolean found) {
		this.found = found;
	}
	public E get_source() {
		return _source;
	}
	public void set_source(E source) {
		this._source = source;
	}
	public String get_routing() {
		return _routing;
	}
	public void set_routing(String _routing) {
		this._routing = _routing;
	}
	public String get_parent() {
		return _parent;
	}
	public void set_parent(String _parent) {
		this._parent = _parent;
	}

}
