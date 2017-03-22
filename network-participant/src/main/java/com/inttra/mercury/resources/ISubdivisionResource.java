package com.inttra.mercury.resources;


import com.inttra.mercury.model.subdivision.Subdivision;

import java.util.List;

/**
 * Represents a web service resource that operates on Geography resource {@link Subdivision} entity.
 */
public interface ISubdivisionResource {

    /**
     * Adds a new {@link Subdivision} entity
     * @param country
     * @return {@link Subdivision}
     */
    Subdivision addNewSubdivision(Subdivision country);

    /**
     * Ger a {@link Subdivision} entity by id
     * @param id
     * @return {@link Subdivision}
     */
    Subdivision getSubdivisionById(String id);

    /**
     * Get a {@link Subdivision} entityby Name
     * @param standardName
     * @return {@link Subdivision}
     */
    List<Subdivision> getSubdivision(String standardName);
}
