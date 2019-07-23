package com.inttra.mercury.sifeed.alias;

public enum NAliasType {
	Company(1),
	Geography(2),
	CompanyUIAlias(3),
	GeographyUIAlias(4),
	CountryISOCode(5),
	PayAdjReasonCode(9),
	ChargeCodeAlias(10),
	ContainerType(11),
	DisputeCode(12),
	SharedAlias(13)
	;

	private int code;

	NAliasType(int code) {
		this.code = code;
	}

	public static NAliasType resolve(Integer code) throws  RuntimeException {
		NAliasType[] alias=values();
		for( NAliasType aliasType : alias ) {
			if( aliasType.getCode()==code )
				return aliasType;
		}
		throw new RuntimeException("NAliasType : Invalid Code:"+code);
	}
	
	public static NAliasType resolve(String name) throws RuntimeException {
		try {
			NAliasType f = valueOf(NAliasType.class,name);
			if( f == null )	
				throw new RuntimeException("Unable to resolve alias type " + name);
			return f;       
		}
		catch(IllegalArgumentException e) {
			throw new RuntimeException("Unable to resolve alias type " + name);
		}
	} 

	
	/**
	 * @return the code
	 */
	public int getCode() {
		return code;
	}

	/**
	 * @param code the code to set
	 */
	public void setCode(int code) {
		this.code = code;
	}

}

