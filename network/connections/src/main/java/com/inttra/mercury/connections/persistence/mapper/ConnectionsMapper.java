package com.inttra.mercury.connections.persistence.mapper;

import com.inttra.mercury.connections.model.Connection;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ConnectionsMapper {

    @Select({"SELECT * ",
            "FROM connections"})
    List<Connection> search();

}
