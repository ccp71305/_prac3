package com.inttra.mercury.webbl.elasticsearch.model;


import org.testng.annotations.Test;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

public class BLSearchResultTest {

    @Test
    public void testSortOrder() throws ParseException {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
        BLSearchResult result1 = BLSearchResult.builder().id("1").lastModifiedDateUtc(formatter.parse("2022-10-04 18:06:18")).build();
        BLSearchResult result2 = BLSearchResult.builder().id("2").lastModifiedDateUtc(formatter.parse("2023-10-04 18:06:18")).build();
        BLSearchResult result3 = BLSearchResult.builder().id("3").lastModifiedDateUtc(formatter.parse("2022-10-05 18:06:18")).build();
        List<BLSearchResult> resultList = Arrays.asList(result1, result2, result3);
        List<BLSearchResult> sortedList = resultList.stream().sorted(Comparator.comparing(BLSearchResult::getLastModifiedDateUtc, Comparator.reverseOrder())).collect(Collectors.toList());
        assertThat(sortedList).isNotNull();
        assertThat(sortedList.get(0)).isNotNull().extracting("id").isEqualTo("2");
        assertThat(sortedList.get(1)).isNotNull().extracting("id").isEqualTo("3");
        assertThat(sortedList.get(2)).isNotNull().extracting("id").isEqualTo("1");
    }
}