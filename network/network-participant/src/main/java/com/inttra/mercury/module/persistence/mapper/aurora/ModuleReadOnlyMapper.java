package com.inttra.mercury.module.persistence.mapper.aurora;

import com.inttra.mercury.module.model.ContextCode;
import com.inttra.mercury.module.model.ModuleContext;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ModuleReadOnlyMapper {


    @Select("SELECT m.code module,  (CASE ma.attributeValue WHEN 'true' THEN 1 ELSE 0 END) multiselect " +
            "FROM Network.module m INNER JOIN Network.ModuleAttributes ma ON m.code = ma.moduleCode " +
            "AND ma.attributeName = 'contextMultiSelect' WHERE m.code = #{moduleType}")
    @Results(id = "ModuleContextResult", value = {
            @Result(column = "module", property = "moduleType", javaType = ModuleType.class),
            @Result(column = "multiselect", property = "multiSelect", javaType = Boolean.class),
            @Result(property = "contextCodes", column = "module", javaType = List.class,
                    many = @Many(select = "getContextCodes"))
    })
    public ModuleContext getModuleContext(@Param("moduleType") String moduleType);


    @Select("SELECT sc.code codeValue, sc.displayName " +
            "FROM Network.module m INNER JOIN Network.subscriptioncontext sc " +
            "ON m.code = sc.moduleCode WHERE sc.active = 1 AND m.code = #{moduleType}")
    public List<ContextCode> getContextCodes(@Param("moduleType") String moduleType);
}
