package com.inttra.mercury.oceanschedules.persistence.mapper.aurora;

import com.inttra.mercury.oceanschedules.domain.ScheduleCutoffOffset;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ScheduleCutoffOffsetMapper {

    String CUTOFF_SQL = "SELECT `Id`, `scac`, `unloc`, `terminalCutoff` " +
            "FROM `Network`.`ScheduleCutoffOffset` ";

    @Select(CUTOFF_SQL)
    @Results(id = "CutoffOffsetResult", value = {
            @Result(column = "Id", property = "Id", id = true),
            @Result(column = "scac", property = "scac"),
            @Result(column = "unloc", property = "unloc"),
            @Result(column = "terminalCutoff", property = "terminalCutoff")
    })
    List<ScheduleCutoffOffset> selectAll();

    @Select(CUTOFF_SQL + " WHERE scac = #{scac} ")
    @Results(id = "CutoffOffsetResult", value = {
            @Result(column = "Id", property = "Id", id = true),
            @Result(column = "scac", property = "scac"),
            @Result(column = "unloc", property = "unloc"),
            @Result(column = "terminalCutoff", property = "terminalCutoff")
    })
    List<ScheduleCutoffOffset> selectByScac(
            @Param("scac") String scac
    );

    @Select(CUTOFF_SQL + " WHERE scac = #{scac} AND unloc = #{unloc} ")
    @Results(id = "CutoffOffsetResult", value = {
            @Result(column = "Id", property = "Id", id = true),
            @Result(column = "scac", property = "scac"),
            @Result(column = "unloc", property = "unloc"),
            @Result(column = "terminalCutoff", property = "terminalCutoff")
    })
    ScheduleCutoffOffset selectByScacAndLoc(
            @Param("scac") String scac,
            @Param("unloc") String unloc
    );
}
