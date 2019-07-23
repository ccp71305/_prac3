package com.inttra.mercury.sifeed.alias;

public class CAliasPageInfo {
	private Integer aliasId;
	private String  aliasName;
	private Integer  aliasTypeId;
	private String preferred;
	public Integer getAliasId() {
		return aliasId;
	}
	public void setAliasId(Integer aliasId) {
		this.aliasId = aliasId;
	}
	public String getAliasName() {
		return aliasName;
	}
	public void setAliasName(String aliasName) {
		this.aliasName = aliasName;
	}
	public Integer getAliasTypeId() {
		return aliasTypeId;
	}
	public void setAliasTypeId(Integer aliasTypeId) {
		this.aliasTypeId = aliasTypeId;
	}
	public String getPreferred() {
		return preferred;
	}
	public void setPreferred(String preferred) {
		this.preferred = preferred;
	}
}
