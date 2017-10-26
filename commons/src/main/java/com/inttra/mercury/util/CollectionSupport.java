package com.inttra.mercury.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CollectionSupport {

	@SafeVarargs
	public static final <E> List<E> list(E... es) {
		return Arrays.asList(es);
	}
	
	@SafeVarargs
	public static final <E> List<E> mutableList(E... es) {
		return new ArrayList<E>(Arrays.asList(es));
	}
	
	@SafeVarargs
	public static final <E> Set<E> set(E... es) {
		HashSet<E> s = new HashSet<E>();
		Arrays.stream(es).forEach(e -> s.add(e));
		return s;
	}
	
}
