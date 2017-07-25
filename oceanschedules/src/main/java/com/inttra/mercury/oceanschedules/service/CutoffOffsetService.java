package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.domain.ScheduleCutoffOffset;
import com.inttra.mercury.oceanschedules.persistence.ScheduleCutoffOffsetDao;
import com.inttra.mercury.oceanschedules.rto.CutoffOffset;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@Singleton
@Slf4j
public class CutoffOffsetService {
    private final ScheduleCutoffOffsetDao cutoffOffsetDao;

    @Inject
    public CutoffOffsetService(ScheduleCutoffOffsetDao cutoffOffsetDao) {
        this.cutoffOffsetDao = cutoffOffsetDao;
    }

    public Optional<List<CutoffOffset>> getAll() throws IOException {
        return convertToCutoffOffsetList(cutoffOffsetDao.getAll());
    }

    public Optional<List<CutoffOffset>> getByScac(String scac) throws IOException {
        return convertToCutoffOffsetList(cutoffOffsetDao.getByScac(scac));
    }

    public Optional<CutoffOffset> getByScacAndLocation(String scac, String unloc) throws IOException {
        return Optional.ofNullable(mapToCutoffOffset(cutoffOffsetDao.getByScacAndLocation(scac, unloc)));
    }

    private Optional<List<CutoffOffset>> convertToCutoffOffsetList(List<ScheduleCutoffOffset> scheduleCutoffOffsetList) {
        if (scheduleCutoffOffsetList == null || scheduleCutoffOffsetList.isEmpty()) {
            return Optional.empty();
        }
        List<CutoffOffset> list = new ArrayList<CutoffOffset>();
        for (ScheduleCutoffOffset cutoff: scheduleCutoffOffsetList) {
            list.add(mapToCutoffOffset(cutoff));
        }
        return Optional.of(list);
    }

    private CutoffOffset mapToCutoffOffset(ScheduleCutoffOffset scheduleCutoffOffset) {
        if (scheduleCutoffOffset == null) {
            return null;
        }
        CutoffOffset cutoffOffset = new CutoffOffset();
        cutoffOffset.setScac(scheduleCutoffOffset.getScac());
        cutoffOffset.setUnLocode(scheduleCutoffOffset.getUnLocode());
        cutoffOffset.setTerminalCutoff(scheduleCutoffOffset.getTerminalCutoff());
        return cutoffOffset;
    }
}
