package com.inttra.mercury.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class CollectionSupport {

	@SafeVarargs
	public static final <E> List<E> list(E... es) {
		return Arrays.stream(es).filter(e -> e != null).collect(Collectors.toList());
	}
	
	@SafeVarargs
	public static final <E> List<E> mutableList(E... es) {
		return new ArrayList<E>(list(es));
	}
	
	@SafeVarargs
	public static final <E> Set<E> set(E... es) {
		HashSet<E> s = new HashSet<E>();
		Arrays.stream(es).filter(e -> e != null).forEach(e -> s.add(e));
		return s;
	}
	
}
