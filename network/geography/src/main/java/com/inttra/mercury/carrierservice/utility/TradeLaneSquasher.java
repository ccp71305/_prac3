package com.inttra.mercury.carrierservice.utility;

import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.Continent;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Singleton
public class TradeLaneSquasher {
    public List<Continent> squash(List<Continent> tradeLane) {
        List<Continent> squashedTradeLane = new ArrayList<>();
        for (Continent continent : tradeLane) {
            if (canAddContinent(squashedTradeLane, continent)) {
                squashedTradeLane.add(continent);
            }
        }
        return squashedTradeLane;
    }

    private boolean canAddContinent(List<Continent> continents, Continent continent) {
        if (continents.size() < 2) return true;
        int size = continents.size();
        return !(Objects.equals(continents.get(size - 1), continent) && Objects.equals(continents.get(size - 2), continent));
    }
}
