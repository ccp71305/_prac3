package com.inttra.mercury.booking.elasticsearch;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.booking.elasticsearch.Bool;
import com.inttra.mercury.booking.elasticsearch.Exists;
import com.inttra.mercury.booking.elasticsearch.FieldSortSpec;
import com.inttra.mercury.booking.elasticsearch.Query;
import com.inttra.mercury.booking.elasticsearch.Sort;
import com.inttra.mercury.booking.elasticsearch.SortMode;
import com.inttra.mercury.booking.elasticsearch.SortOrder;
import com.inttra.mercury.booking.elasticsearch.Term;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.JsonSupport;

public class SerializationTest {

	@Test
	public void testSerializeSort() throws Exception {
		Sort s = new Sort(new FieldSortSpec("foo", null, null), new FieldSortSpec("bar", SortOrder.asc, null), new FieldSortSpec("baz", null, SortMode.avg),
				new FieldSortSpec("quux", SortOrder.desc, SortMode.sum));
		String asString = JsonSupport.OBJECT_MAPPER.writeValueAsString(s);
		Assert.assertEquals(asString, "[\"foo\",{\"bar\":{\"order\":\"asc\"}},{\"baz\":{\"mode\":\"avg\"}},{\"quux\":{\"order\":\"desc\",\"mode\":\"sum\"}}]");

	}
	
	@Test
	public void testSerializeQueryWithSort() throws Exception {
		Query q = new Query(0, 10);
		q.setBool(new Bool(CollectionSupport.list(new Term<String>("user", "kimchy")), null, null));
		q.setSort(new Sort(new FieldSortSpec("name", SortOrder.asc, null), new FieldSortSpec("age", null, SortMode.avg)));
		String asString = JsonSupport.OBJECT_MAPPER.writeValueAsString(q);
		Assert.assertTrue(asString.contains("\"from\":0,\"size\":10"));
		Assert.assertTrue(asString.contains("\"sort\":[{\"name\":{\"order\":\"asc\"}},{\"age\":{\"mode\":\"avg\"}}]"));
	}
	
	@Test
	public void testSerializeExists() throws Exception {
		Exists exists = new Exists("name");
		String asString = JsonSupport.OBJECT_MAPPER.writeValueAsString(exists);
		Assert.assertEquals(asString,"{\"exists\":{\"field\":\"name\"}}");
		
	}

}
