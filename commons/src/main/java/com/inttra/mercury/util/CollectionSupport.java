package com.inttra.mercury.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class CollectionSupport {

	@SafeVarargs
	public static final <E> List<E> list(E... es) {
		if (es != null) {
			return Arrays.stream(es).filter(e -> e != null).collect(Collectors.toList());
		}
		else {
			return Collections.emptyList();
		}
	}
	
	@SafeVarargs
	public static final <E> List<E> mutableList(E... es) {
		return new ArrayList<E>(list(es));
	}
	
	@SafeVarargs
	public static final <E> Set<E> set(E... es) {
		HashSet<E> s = new HashSet<E>();
		if (es != null) {
			Arrays.stream(es).filter(e -> e != null).forEach(e -> s.add(e));
		}
		return s;
	}
	
	public static final Map<String, Object> map(Object... kvs) {
		Map<String, Object> m = new HashMap<String, Object>();
		if (kvs != null) {
			if (kvs.length % 2 != 0) {
				throw new IllegalArgumentException("Uneven number of arguments!");
			}
			for (int i = 0, len = kvs.length; i < len; i += 2) {
				m.put(String.valueOf(kvs[i]), kvs[i+1]);
			}
		}
		return m;
	}
	
}
