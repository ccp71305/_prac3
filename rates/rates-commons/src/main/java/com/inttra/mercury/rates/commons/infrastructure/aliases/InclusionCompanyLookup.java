package com.inttra.mercury.rates.commons.infrastructure.aliases;

import com.inttra.mercury.rates.commons.infrastructure.CompanyToIdLookup;
import org.apache.commons.lang3.tuple.Pair;

import java.util.Map;
import java.util.Optional;

import static java.util.Comparator.comparingInt;
import static java.util.stream.Collectors.toMap;
import static org.apache.commons.lang3.StringUtils.isBlank;

public class InclusionCompanyLookup implements CompanyToIdLookup {
    private final Map<String, Integer> nameToIdConfig;

    InclusionCompanyLookup(CompanyNameToIdConfig companyNameToIdConfig) {
        nameToIdConfig = companyNameToIdConfig.getCompanyNameToId()
                .entrySet().stream()
                .map(entry -> Pair.of(entry.getKey().toLowerCase(), entry.getValue()))
                .collect(toMap(Pair::getKey, Pair::getValue));
    }

    @Override
    public Optional<Integer> lookupCompanyId(String companyName) {
        if (isBlank(companyName)) {
            return Optional.empty();
        }
        String lowerCaseCompanyName = companyName.toLowerCase();
        return nameToIdConfig.keySet().stream()
                .map(name -> Pair.of(name, lowerCaseCompanyName.indexOf(name)))
                .filter(pair -> pair.getRight() >= 0)
                .min(comparingInt(Pair::getRight))
                .map(pair -> nameToIdConfig.get(pair.getKey()));
    }
}
