package com.inttra.mercury.oceanschedules.process.commons.networkservices.alias;

import com.inttra.mercury.oceanschedules.process.commons.networkservices.alias.model.Alias;
import com.inttra.mercury.oceanschedules.process.commons.networkservices.alias.model.OwnerEntityType;
import com.inttra.mercury.oceanschedules.process.commons.networkservices.alias.model.ReferencedEntityType;

public interface AliasService {
    String PATH_KEY = "aliasServicePath";

    /**
     * Which exactly {refType} is called {alias} by {ownerType} with {ownerId}?
     * E.g. Which exactly Location is called "Jurong" by Participant #1?
     *
     * @param ownerType - type of owner entity (Participant, Partnership, etc.)
     * @param ownerId   - id of owner entity
     * @param refType   - type of referenced entity (Location, Participant, etc.)
     * @param alias     - owner-specific name for exact referenced entity
     * @return referenced entity id with full alias info.
     * @throws 404 if no result found, 400 if params are invalid
     */
    Alias getReferencedEntityId(OwnerEntityType ownerType, int ownerId, ReferencedEntityType refType, String alias);


    /**
     * What is primary alias between owner entity and referenced entity?
     * E.g. How does Participant #1 primarily call Location #3?
     *
     * @param ownerType - type of owner entity (Participant, Partnership, etc.)
     * @param ownerId   - id of owner entity
     * @param refType   - type of referenced entity (Location, Participant, etc.)
     * @param refId     - id of referenced entity
     * @return referenced entity id with full alias info.
     * @throws 404 if no result found, 400 if params are invalid
     */
    Alias getAliasBetween(OwnerEntityType ownerType, int ownerId, ReferencedEntityType refType, int refId);
}