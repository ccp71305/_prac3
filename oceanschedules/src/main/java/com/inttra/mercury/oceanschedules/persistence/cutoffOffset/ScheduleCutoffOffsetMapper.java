package com.inttra.mercury.oceanschedules.persistence.cutoffOffset;

import com.inttra.mercury.oceanschedules.persistence.cutoffOffset.model.ScheduleCutoffOffset;
import org.apache.ibatis.annotations.*;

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
    @ResultMap("CutoffOffsetResult")
    List<ScheduleCutoffOffset> selectByScac(
            @Param("scac") String scac
    );

    @Select(CUTOFF_SQL + " WHERE scac = #{scac} AND unloc = #{unloc} ")
    @ResultMap("CutoffOffsetResult")
    ScheduleCutoffOffset selectByScacAndLoc(
            @Param("scac") String scac,
            @Param("unloc") String unloc
    );
}
