package com.inttra.mercury.search;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SearchIndex<T extends Searchable> {
    private final String[] searchStrings;
    private final Map<String, T> searchStringToObject;

    public SearchIndex(List<T> searchObjects) {
        searchStringToObject = searchObjects.stream()
                .collect(Collectors.toMap(Searchable::getSearchString, Function.identity()));
        searchStrings = searchStringToObject.keySet().toArray(new String[0]);
        Arrays.sort(searchStrings);
    }

    public List<T> search(String searchBy, int maxResults) {
        return Stream.of(searchStrings)
                .filter(searchStringKey -> searchStringKey.contains(searchBy))
                .sorted(new RelevancyComparator(searchBy))
                .limit(maxResults)
                .map(searchStringToObject::get)
                .collect(Collectors.toList());
    }


    /**
     * Relevancy calculated from position of searchBy in searchString of an object.
     * ABC|XYZ will be more relevant than XYZ|ABC if searchBy is ABC
     */
    static class RelevancyComparator implements Comparator<String> {
        private final String searchBy;

        RelevancyComparator(String searchBy) {
            this.searchBy = searchBy;
        }

        @Override
        public int compare(String searchString1, String searchString2) {
            int i1 = searchString1.indexOf(searchBy);
            int i2 = searchString2.indexOf(searchBy);

            if (i1 == i2) {
                return searchString1.compareTo(searchString2);
            } else if (i1 < i2) {
                return -1;
            } else {
                return 1;
            }
        }
    }
}
