package com.inttra.mercury.bl.elasticsearch.query;

import java.util.HashMap;
import java.util.Map;

public class Script {
	
	private String lang;
	
	private String inline;
	
	private Map<String, Object> params;
	
	public Script() {
		this("painless", null, new HashMap<String, Object>());
	}
	
	public Script(String inline) {
		this("painless", inline, new HashMap<String, Object>());
	}
	
	public Script(String inline, Map<String, Object> params) {
		this("painless", inline, params);
	}
	
	public Script(String lang, String inline, Map<String, Object> params) {
		super();
		this.lang = lang;
		this.inline = inline;
		this.params = params;
	}

	public String getLang() {
		return lang;
	}

	public void setLang(String lang) {
		this.lang = lang;
	}

	public String getInline() {
		return inline;
	}

	public void setInline(String inline) {
		this.inline = inline;
	}

	public Map<String, Object> getParams() {
		return params;
	}

	public void setParams(Map<String, Object> params) {
		this.params = params;
	}


}
