package com.inttra.mercury.hscode.persistence.mapper.aurora;

import com.inttra.mercury.hscode.model.HSChapter;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface HSCodeMapper {

    @Select("SELECT `code`, `description` FROM `HSChapter` where active=true")
    @Results(id="HSChapterCodeResult", value = {
            @Result(column = "code", property = "chapterCode", id = true),
            @Result(column = "description", property = "description")
    })
    List<HSChapter> selectAllHSChapter();

    @Select("SELECT `code`, `description` FROM `HSChapter` where active=true and code=#{hsChapterCode}")
    @ResultMap("HSChapterCodeResult")
    List<HSChapter> selectHSChapterById(String hsChapterCode);

    @Select("SELECT `code`, `description` FROM `HSSubChapter` where active=true")
    @Results(id="HSSubChapterCodeResult", value = {
            @Result(column = "code", property = "subChapterCode", id = true),
            @Result(column = "description", property = "description")
    })
    List<HSChapter> selectAllHSSubChapter();

    @Select("SELECT `code`, `description` FROM `HSSubChapter` where active=true and chapter=#{hsChapterCode}")
    @ResultMap("HSSubChapterCodeResult")
    List<HSChapter> selectHSSubChapterByChapter(String hsChapterCode);

    @Select("SELECT `code`, `description` FROM `HSSubChapter` where active=true and code=#{hsSubChapterCode}")
    @ResultMap("HSSubChapterCodeResult")
    List<HSChapter> selectHSSubChapterBySubChapter(String hsSubChapterCode);

    @Select("SELECT c.code, c.description, hc.code chapterCode, hc.description as chapterCodeDescription, " +
            "hsc.code as subChapterCode, hsc.description as subChapterDescription " +
            "FROM HSCode c JOIN HSChapter hc on hc.code = c.chapter JOIN HSSubChapter hsc on hsc.code = c.subChapter " +
            "where active=true")
    @Results(id="HSCodeResult", value = {
            @Result(column = "code", property = "hsCode", id = true),
            @Result(column = "chapterCode", property = "chapterCode"),
            @Result(column = "chapterCodeDescription", property = "chapterCodeDescription"),
            @Result(column = "subChapterCode", property = "subChapterCode"),
            @Result(column = "subChapterDescription", property = "subChapterDescription"),
            @Result(column = "description", property = "description")
    })
    List<HSChapter> selectAllHSCode();

}
