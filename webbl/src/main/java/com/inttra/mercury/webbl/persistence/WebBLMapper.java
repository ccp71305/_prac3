package com.inttra.mercury.webbl.persistence;

import com.inttra.mercury.webbl.model.WebBLProcessRequest;
import jakarta.validation.constraints.NotNull;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface WebBLMapper {

    @Select("SELECT WEBBL_FEED_ID as webBLFeedId, BL_ID as blId " +
            "FROM inttra.WEBBL_FEED WHERE CREATED_DATE < SYSDATE AND PROCESSING_STATUS = 'SUBMITTED'")
    List<WebBLProcessRequest> getWebBLProcessRequests();

    @Update({
            "<script>",
                "UPDATE inttra.WEBBL_FEED",
                "SET PROCESSING_STATUS = #{status}",
                "WHERE WEBBL_FEED_ID IN",
                    "<foreach item='request' collection='webBLProcessRequests' open='(' separator=',' close=')'>",
                    "  #{request.webBLFeedId}",
                    "</foreach>",
            "</script>"
    })
    void updateWebBLProcessRequests(@NotNull @Param("webBLProcessRequests") List<WebBLProcessRequest> webBLProcessRequests,@NotNull @Param("status") String status);

    @Delete("DELETE FROM inttra.WEBBL_FEED WHERE PROCESSING_STATUS = 'COMPLETED' AND UPDATED_DATE < SYSDATE - 30")
    Integer purgeWebBLProcessRequests();

    @Select("SELECT XREF_DATA " +
            "FROM inttra.BL_DOCUMENT WHERE BL_DOCUMENT_ID = " +
            "           (SELECT BL_DOCUMENT_ID FROM inttra.BL_CURRENT_DOCUMENT WHERE BL_ID= #{blId})")
    String getBlCrossReferenceType(@NotNull @Param("blId") Integer blId);
}
