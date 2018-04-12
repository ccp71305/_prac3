package com.inttra.mercury.hscode.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.hscode.model.HSChapter;
import com.inttra.mercury.hscode.model.HSCode;
import com.inttra.mercury.hscode.model.HSSubChapter;
import com.inttra.mercury.hscode.persistence.mapper.aurora.HSCodeMapper;

import java.util.List;

public class HSCodeDao {

    @Inject
    private HSCodeMapper mapper;

    public List<HSChapter> getAllChapters(){
        return mapper.selectAllHSChapter();
    }

    public List<HSChapter> getChapterByCode(String chapterCode){
        return mapper.selectHSChapterByChapterCode(chapterCode);
    }

    public List<HSSubChapter> getAllSubChapters(){
        return mapper.selectAllHSSubChapter();
    }

    public List<HSSubChapter> getSubChapterByCode(String subChapterCode){
        return mapper.selectHSSubChapterBySubChapterCode(subChapterCode);
    }

    public List<HSSubChapter> getSubChapterByChapter(String chapterCode){
        return mapper.selectHSSubChapterByChapterCode(chapterCode);
    }

    public List<HSCode> getAllHSCodes(){
        return mapper.selectAllHSCode();
    }

    public List<HSCode> getHSCodeByHSCode(String hsCode){
        return mapper.selectHSCodeByCode(hsCode);
    }

    public List<HSCode> getHSCodeByHSSubChapterCode(String chapterCode, String hsSubChapterCode){
        return mapper.selectHSCodeBySubChapterCode(hsSubChapterCode);
    }

    public List<HSCode> searchHS(String input) {
        return mapper.searchHS("%" + input + "%");
    }
}
