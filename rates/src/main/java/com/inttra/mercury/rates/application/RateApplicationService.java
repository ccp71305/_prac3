package com.inttra.mercury.rates.application;

import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.infrastructure.GeographyClient;
import com.inttra.mercury.rates.infrastructure.RateRepository;
import com.inttra.mercury.rates.infrastructure.external.Geography;
import com.inttra.mercury.rates.infrastructure.utils.CanonicalRateGenerator;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;


@Singleton
@Slf4j
public class RateApplicationService {
    private final RateRepository rateRepository;
    private final GeographyClient geographyClient;

    @Inject
    public RateApplicationService(RateRepository rateRepository, GeographyClient geographyClient) {
        this.rateRepository = rateRepository;
        this.geographyClient = geographyClient;
    }

    public CanonicalRate saveRate(CanonicalRate rate) {
        return rateRepository.save(rate);
    }

    public List<CanonicalRate> saveRates(List<CanonicalRate> rates) {
        Set<String> cachedPorts = new HashSet<>();

        List<CanonicalRate> filteredRates = rates.stream().filter(rate -> checkAndLogLocation(cachedPorts, rate)).collect(Collectors.toList());

        return rateRepository.saveAll(filteredRates);
    }

    private boolean checkAndLogLocation(Set<String> cache, CanonicalRate rate) {
        boolean correctUnloCodes = checkAndCache(cache, rate.getPortOfDischarge().getUnloCode())
                && checkAndCache(cache, rate.getPortOfLoad().getUnloCode())
                && checkAndCache(cache, rate.getDestination().getUnloCode())
                && checkAndCache(cache, rate.getOrigin().getUnloCode());

        if (!correctUnloCodes) {
            log.error("Rate with contract number {} has non matched UNLOCODE and will be ignored", rate.getContractNumber());
        }

        return correctUnloCodes;
    }

    private boolean checkAndCache(Set<String> cache, String destinationCode) {
        if (cache.contains(destinationCode)) {
            return true;
        }

        Optional<Geography> geography = geographyClient.getByUnlocCode(destinationCode);
        if (geography.isPresent()) {
            cache.add(geography.get().getUnLocode());
            return true;
        }

        return false;
    }

    public List<CanonicalRate> getbyPOLandPOD(String POL, String POD) {
        return rateRepository.ratesByPortPair(POL, POD);
    }

    public List<CanonicalRate> getAllRates() {
        return CanonicalRateGenerator.generateListOfRates(3);
    }
}
