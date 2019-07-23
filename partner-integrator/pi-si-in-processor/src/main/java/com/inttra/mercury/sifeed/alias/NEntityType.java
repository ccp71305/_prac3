package com.inttra.mercury.sifeed.alias;


public enum NEntityType {
	User(1),
	Organization(2),
	Geography(32),
	Carrier(48),
	Charge(60);
	

	private int code;

	NEntityType(int code) {
		this.code = code;
	}

	public static NEntityType resolve(Integer code) throws  RuntimeException{
		NEntityType[] alias=values();
		for( NEntityType entityType : alias ) {
			if( entityType.getCode()==code )
				return entityType;
		}
		throw new RuntimeException("NEntityType : Invalid Code:"+code);
	}
	
	
	public static NEntityType resolve(String name) throws RuntimeException {
		try {
			NEntityType f = valueOf(NEntityType.class,name);
			if( f == null )	
				throw new RuntimeException("Unable to resolve entity type " + name);
			return f;       
		}
		catch(IllegalArgumentException e) {
			throw new RuntimeException("Unable to resolve entity type " + name);
		}
	} 

	/**
	 * @return the _code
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

