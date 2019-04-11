package com.inttra.common.transaction;

import com.inttra.common.ERuntime;

public class ETransaction extends ERuntime {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1418590590605772685L;

	public ETransaction(String message) {
		super(message);
	}

	public ETransaction(String s, Throwable t) {
		super(s, t);
	}
	
}
