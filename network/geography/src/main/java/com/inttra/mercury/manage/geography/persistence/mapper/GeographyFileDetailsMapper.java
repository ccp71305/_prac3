package com.inttra.mercury.manage.geography.persistence.mapper;

import com.inttra.mercury.manage.geography.model.GeographyFileDetails;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface GeographyFileDetailsMapper {

    @Select("SELECT * FROM  Network.GeographyFileDetails")
    List<GeographyFileDetails> getAllGeographyFiles();
}
