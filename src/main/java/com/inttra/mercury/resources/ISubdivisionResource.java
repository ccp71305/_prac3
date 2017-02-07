package com.inttra.mercury.resources;


import com.inttra.mercury.model.subdivision.Subdivision;

public interface ISubdivisionResource {
  public Subdivision addNewSubdivision(Subdivision subdivision);

  public Subdivision getSubdivisionById(String id);

  public Subdivision getSubdivision(String standardName);
}
