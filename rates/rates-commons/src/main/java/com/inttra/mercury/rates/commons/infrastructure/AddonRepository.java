package com.inttra.mercury.rates.commons.infrastructure;

import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AddonRepository {
    CanonicalAddon save(CanonicalAddon addon);

    void saveThrottled(CanonicalAddon addon);

    List<CanonicalAddon> saveBatch(List<CanonicalAddon> addons);

    Optional<CanonicalAddon> loadOne(String hashKey);

    List<CanonicalAddon> findUnexpired(String addonUnloc, String portUnloc, LocalDate sinceDate);

    List<CanonicalAddon> findLandUnexpired(String addonUnlgoc, LocalDate sinceDate);

    List<CanonicalAddon> findPortUnexpired(String portUnloc, LocalDate sinceDate);
}
