package com.inttra.mercury.rates.networkservices.referencedata.containertype.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContainerTypeCategoryCacheKey {

    private Set<String> typeCategories = new HashSet<String>();

    public String[] toArray() {
        return typeCategories.toArray(new String[typeCategories.size()]);
    }

}

