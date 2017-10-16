package com.inttra.mercury.util;

import java.util.Arrays;
import java.util.List;

public class CollectionSupport {

	@SafeVarargs
	public static final <E> List<E> list(E... es) {
		return Arrays.asList(es);
	}

}
