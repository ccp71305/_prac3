package com.inttra.mercury.persistence;


import com.inttra.mercury.model.subdivision.Subdivision;

import java.io.IOException;
import java.util.UUID;

public interface ISubdivisionDao {

  Subdivision addNewSubdivision(Subdivision country) throws IOException;

  Subdivision getSubdivisionByGuid(UUID guid) throws IOException;

  Subdivision getSubdivision(String standardName) throws IOException;
}
