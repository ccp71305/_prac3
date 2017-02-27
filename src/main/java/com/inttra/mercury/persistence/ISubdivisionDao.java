package com.inttra.mercury.persistence;


import com.inttra.mercury.model.subdivision.Subdivision;

import java.io.IOException;
import java.text.ParseException;

/**
 * Interface for persisting Subdivision
 */
public interface ISubdivisionDao {

    /**
     * Adding new sub division
     * @param country
     * @return Subdivision
     * @throws IOException
     * @throws ParseException
     */
    Subdivision addNewSubdivision(Subdivision country) throws IOException, ParseException;

    /**
     * Getting Subdivision by ID
     * @param id
     * @return Subdivision
     * @throws IOException
     * @throws ParseException
     */
    Subdivision getSubdivisionById(String id) throws IOException, ParseException;

    /**
     * Getting Subdivision by Name
     * @param standardName
     * @return Subdivision
     * @throws IOException
     * @throws ParseException
     */
    Subdivision getSubdivision(String standardName) throws IOException, ParseException;
}
