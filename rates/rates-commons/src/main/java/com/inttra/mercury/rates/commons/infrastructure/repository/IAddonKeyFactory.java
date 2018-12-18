package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;

public interface IAddonKeyFactory {
    String createHashKey(CanonicalAddon canonicalAddon);

    String createSearchHashKey(CanonicalAddon canonicalAddon);

    String createSearchHashKey(String addonUnloCode, String portUnloCode);

    String createSearchRangeKey(CanonicalAddon canonicalAddon);

    String createHashAddonKey(CanonicalAddon canonicalAddon);

    String createHashAddonKey(String addonUnloc);

    String createSearchAddonKey(CanonicalAddon canonicalAddon);

    String createHashPortKey(CanonicalAddon canonicalAddon);

    String createHashPortKey(String portUnloc);

    String createSearchPortKey(CanonicalAddon canonicalAddon);
}
