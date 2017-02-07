package com.inttra.mercury.persistence;


import com.inttra.mercury.model.subdivision.Subdivision;
import java.io.IOException;

public interface ISubdivisionDao {

  Subdivision addNewSubdivision(Subdivision country) throws IOException;

  Subdivision getSubdivisionById(String id) throws IOException;

  Subdivision getSubdivision(String standardName) throws IOException;
}
