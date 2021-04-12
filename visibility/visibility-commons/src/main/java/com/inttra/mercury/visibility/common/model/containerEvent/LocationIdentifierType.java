package com.inttra.mercury.visibility.common.model.containerEvent;

/**
 * Location Identifier Type
 * Web API channel should only accept UNLOC or Alias
 * EDI channel only accepts UnlocOrAlias (per inbound IGs)
 *
 * In the future, all channels should be made homogenous
 * - Either the EDI Inbound IG should distinguish between UNLOC and Alias values
 * - Or remove UNLOC and Alias values from Web API
 *
 * NOTE: UnlocOrAlias should be excluded from Web API documentation
 */
public enum LocationIdentifierType {
    UNLOC,
    Alias,
    UnlocOrAlias,
    SchedD,
    CityName
}
