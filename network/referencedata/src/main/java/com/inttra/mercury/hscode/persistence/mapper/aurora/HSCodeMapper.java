package com.inttra.mercury.hscode.persistence.mapper.aurora;

import com.inttra.mercury.hscode.model.HSChapter;
import com.inttra.mercury.hscode.model.HSCode;
import com.inttra.mercury.hscode.model.HSSubChapter;
import org.apache.ibatis.annotations.*;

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
    List<HSChapter> selectHSChapterByChapterCode(String hsChapterCode);

    @Select("SELECT `code`, `description` FROM `HSSubChapter` where active=true")
    @Results(id="HSSubChapterCodeResult", value = {
            @Result(column = "code", property = "subChapterCode", id = true),
            @Result(column = "description", property = "description")
    })
    List<HSSubChapter> selectAllHSSubChapter();

    @Select("SELECT `code`, `description` FROM `HSSubChapter` where active=true and code=#{hsSubChapterCode}")
    @ResultMap("HSSubChapterCodeResult")
    List<HSSubChapter> selectHSSubChapterBySubChapterCode(String hsSubChapterCode);

    @Select("SELECT `code`, `description` FROM `HSSubChapter` where active=true and chapter=#{hsChapterCode}")
    @ResultMap("HSSubChapterCodeResult")
    List<HSSubChapter> selectHSSubChapterByChapterCode(String hsChapterCode);

    @Select("SELECT `code`, `description` FROM `HSCode` where active=true")
    @Results(id="HSCodeResult", value = {
            @Result(column = "code", property = "hsCode", id = true),
            @Result(column = "description", property = "description")
    })
    List<HSCode> selectAllHSCode();

    @Select("SELECT `code`, `description` FROM `HSCode` where active=true and subChapter=#{hsSubChapterCode}")
    @ResultMap("HSCodeResult")
    List<HSCode> selectHSCodeBySubChapterCode(String hsSubChapterCode);

    @Select("SELECT `code`, `description` FROM `HSCode` where active=true and code=#{hsCode}")
    @ResultMap("HSCodeResult")
    List<HSCode> selectHSCodeByCode(String hsCode);

    @Select("SELECT c.code, c.description, hc.code chapterCode, hc.description as chapterCodeDescription, " +
            "hsc.code as subChapterCode, hsc.description as subChapterDescription " +
            "FROM HSCode c JOIN HSChapter hc on hc.code = c.chapter JOIN HSSubChapter hsc on hsc.code = c.subChapter " +
            "where active=true")
    @Results(id="HSCodeFullResult", value = {
            @Result(column = "code", property = "hsCode", id = true),
            @Result(column = "chapterCode", property = "chapterCode"),
            @Result(column = "chapterCodeDescription", property = "chapterCodeDescription"),
            @Result(column = "subChapterCode", property = "subChapterCode"),
            @Result(column = "subChapterDescription", property = "subChapterDescription"),
            @Result(column = "description", property = "description")
    })
    List<HSCode> selectCompleteHSCode();

    @Select("SELECT c.code, c.description, " +
            "hc.code chapterCode, hc.description as chapterCodeDescription, " +
            "hsc.code as subChapterCode, hsc.description as subChapterDescription " +
            "FROM HSCode c JOIN HSChapter hc on hc.code = c.chapter JOIN HSSubChapter hsc on hsc.code = c.subChapter " +
            "WHERE " +
            "((c.code like #{input})  OR (c.description like #{input})  OR (hc.code like #{input})  OR (hc.description like #{input})  " +
            "OR (hsc.code like #{input})  OR (hsc.description like #{input}))")
    @ResultMap("HSCodeFullResult")
    List<HSCode> searchHS(String input);
}
