package com.inttra.mercury.hscode.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.hscode.model.HSChapter;
import com.inttra.mercury.hscode.model.HSCode;
import com.inttra.mercury.hscode.model.HSSubChapter;
import com.inttra.mercury.hscode.persistence.HSCodeDao;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/hs")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class HSCodeResource {

    private HSCodeDao hsCodeDao;

    @Inject
    private HSCodeResource(HSCodeDao hsCodeDao) {
        this.hsCodeDao = hsCodeDao;
    }

    @GET
    @Timed
    @Path("/chapters")
    public List<HSChapter> getAllChapters(){
        return hsCodeDao.getAllChapters();
    }

    @GET
    @Timed
    @Path("/chapters/{chapterCode}")
    public List<HSChapter> getChapterByChapterCode(@PathParam("chapterCode") String chapterCode){
        return hsCodeDao.getChapterByCode(chapterCode);
    }

    @GET
    @Timed
    @Path("/chapters/{chapterCode}/subchapters")
    public List<HSSubChapter> getSubChaptersForChapter(@PathParam("chapterCode") String chapterCode){
        return hsCodeDao.getSubChapterByChapter(chapterCode);
    }

    @GET
    @Timed
    @Path("/chapters/{chapterCode}/subchapters/{subChapterCode}")
    public List<HSSubChapter> getSubChaptersForSubChapterCode(@PathParam("chapterCode") String chapterCode,
                                                       @PathParam("subChapterCode") String subChapterCode){
        return hsCodeDao.getSubChapterByCode(subChapterCode);
    }

    @GET
    @Timed
    @Path("/chapters/{chapterCode}/subchapters/{subChapterCode}/codes")
    public List<HSCode> getHSCodesForSubChapter(@PathParam("chapterCode") String chapterCode,
                                                @PathParam("subChapterCode") String subChapterCode){
        return hsCodeDao.getHSCodeByHSSubChapterCode(chapterCode, subChapterCode);
    }

    @GET
    @Timed
    @Path("/chapters/{chapterCode}/subchapters/{subChapterCode}/codes/{code}")
    public List<HSCode> getHSCode(@PathParam("chapterCode") String chapterCode,
                                  @PathParam("subChapterCode") String subChapterCode,
                                  @PathParam("hsCode") String hsCode){
        return hsCodeDao.getHSCodeByHSCode(hsCode);
    }

    @GET
    @Timed
    @Path("/search")
    public List<HSCode> getHSCode(@QueryParam("input") String input){
        return hsCodeDao.getHSCodeByHSCode(input);
    }

}
