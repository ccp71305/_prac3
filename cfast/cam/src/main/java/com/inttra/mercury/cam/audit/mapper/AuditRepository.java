package com.inttra.mercury.cam.audit.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AuditRepository {

    List<Integer> queryProcessIdList(@Param("startProcessId") Integer fromProcessId,
                                     @Param("loadType") String loadType,
                                     @Param("targetName") String targetName,
                                     @Param("batchLoadStatus") String batchLoadStatus,
                                     @Param("batchName") String batchName);
}