package com.inttra.mercury.shippinginstruction.dao;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface EDIReconcileMapper {
    // For consistency, convert an integer to a string so that a List<String> can be returned
    @Select("<script>" +
            "SELECT in_ack_status AS carrier_acknowledgement_status, " +
            "   in_ack_date_time AS carrier_acknowledgement_date, " +
            "   internal_reference " +
            "FROM inttra.EDI_RECONCILE  " +
            "WHERE edi_reconcile_id in " +
            "   (SELECT MAX(edi_reconcile_id) " +
            "    FROM inttra.EDI_RECONCILE  " +
            "    WHERE internal_reference IN " +
            "<foreach item='item' index='index' collection='INTTRA_REF_IDS' open='(' separator=',' close=')'>" +
            " #{item}" +
            "</foreach>" +
            "    GROUP BY by internal_reference )" +
            "</script>")
    @Results(id="EDIReconcileResults", value = {
            @Result(column = "carrier_acknowledgement_status", property = "ackStatus"),
            @Result(column = "carrier_acknowledgement_date", property = "ackDate"),
            @Result(column = "internal_reference", property = "siId")
    })
    public List<EDIReconcile> findEDIReconciles(@Param("INTTRA_REF_IDS") List<String> inttraRefIds);

    @Update("UPDATE inttra.edi_reconcile " +
            "SET in_ack_status = #{status}, " +
            "    OUT_ACK_FLAG = 'X' " +
            "    modified_date_time = SYSDATE, " +
            "    in_ack_date_time = SYSDATE, " +
            "    in_ack_message = 'Carrier confirmed thru INTTRA' " +
            " WHERE in_ack_status = 'PENDING' " +
            " AND internal_reference =  #{internal_reference}")
    public Integer updateEdiReconcile(@Param("internal_reference")  String internalReference,
                                      @Param("status")  String status);
}
