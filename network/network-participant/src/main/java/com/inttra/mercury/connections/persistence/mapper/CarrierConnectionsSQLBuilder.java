package com.inttra.mercury.connections.persistence.mapper;

import com.google.common.base.Strings;
import lombok.Getter;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

import java.util.Arrays;
import java.util.List;

public class CarrierConnectionsSQLBuilder {

    public final static String CARRIER_CONNECTION_REQUEST_COLUMNS = "ccr.id, ccr.status, ccr.customerNetworkParticipantId, " +
            " ccr.carrierNetworkParticipantId, ccr.loaId , ccr.sendNotification, ccr.notificationEmailAddresses, ccr.auditTrailId, " +
            " ccr.active, ccr.connectionRuleId, ccr.notifiedByInstanceId, ccr.timesCarrierNotified, ccr.createdDate, ccr.lastModifiedDate ";

    public String buildGetCarrierConnectionByCustomerQuery(@Param("customerNetworkParticipantId") int customerNetworkParticipantId,
                                                           @Param("sortByFieldNames") List<String> sortByFieldNames,
                                                           @Param("carrierName") String carrierName,
                                                           @Param("status") String status,
                                                           @Param("loaStatus") String loaStatus,
                                                           @Param("sortOrder") String sortOrder,
                                                           @Param("offset") int offset,
                                                           @Param("batchSize") int batchSize) {

        SQL sqlQuery = new SQL() {{
            SELECT(CARRIER_CONNECTION_REQUEST_COLUMNS)
                    .FROM("Network.CarrierConnection_Request ccr")
                    .INNER_JOIN( "Network.NetworkParticipant carNp on ccr.carrierNetworkParticipantId = carNp.id" )
                    .WHERE(" customerNetworkParticipantId = #{customerNetworkParticipantId} and active = 1 ");

                    if(!Strings.isNullOrEmpty(carrierName)) {
                        WHERE("carNp.name like '%" + carrierName + "%'");
                    }

                    if(!Strings.isNullOrEmpty(status)) {
                        WHERE("ccr.status like #{status} ");
                    }

                    if(!Strings.isNullOrEmpty(loaStatus)) {
                        WHERE("IF(ccr.loaId IS NULL, 'NOT REQUIRED', 'UPLOADED') = #{loaStatus} ");
                    }

                    if(sortByFieldNames != null && !sortByFieldNames.isEmpty()) {
                        String sortOrd = "desc".equalsIgnoreCase(sortOrder) ? "desc" : "asc";

                        sortByFieldNames.stream()
                                .filter(str -> !Strings.isNullOrEmpty(str))
                                .map(str -> CarrierConnectionSortFieldType.fromValue(str))
                                .forEach(fieldType -> {
                                    ORDER_BY(fieldType.getFieldName());
                                });

                        ORDER_BY(sortOrd); // adding sort order
                    }

                    LIMIT(batchSize);
                    OFFSET(offset);

        }};
        // necessary as the current implementation does not support sorting sequence.(asc/desc)
        // will be replaced by Dynamic SQL in future
        return sqlQuery.toString().replace(", asc", " asc").replace(", desc", " desc");
    }

    public String buildGetCarrierConnectionByCustomerQueryForCount(@Param("customerNetworkParticipantId") int customerNetworkParticipantId,
                                                                   @Param("carrierName") String carrierName,
                                                                   @Param("status") String status,
                                                                   @Param("loaStatus") String loaStatus) {
        return new SQL() {{
            SELECT("count(1) ")
                    .FROM("Network.CarrierConnection_Request ccr")
                    .INNER_JOIN( "Network.NetworkParticipant carNp on ccr.carrierNetworkParticipantId = carNp.id" )
                    .WHERE(" customerNetworkParticipantId = #{customerNetworkParticipantId} and active = 1 ");

            if(!Strings.isNullOrEmpty(carrierName)) {
                WHERE("carNp.name like '%" + carrierName + "%'");
            }

            if(!Strings.isNullOrEmpty(status)) {
                WHERE("ccr.status like #{status} ");
            }

            if(!Strings.isNullOrEmpty(loaStatus)) {
                WHERE("IF(ccr.loaId IS NULL, 'NOT REQUIRED', 'UPLOADED') = #{loaStatus} ");
            }

        }}.toString();
    }

    private static enum CarrierConnectionSortFieldType {
        CONNECTION_STATUS("status", "ccr.status"),
        CARRIER_NAME("carrier", "carNp.name"),
        LOA_STATUS("loaStatus", "(IF(ccr.loaId IS NULL, 'NOT REQUIRED', 'UPLOADED'))"),
        REQUESTED_DATE("requestedDate", "ccr.createdDate"),
        LAST_MODIFIED("lastModifiedDate", "ccr.lastModifiedDate");


        @Getter
        private String status;

        @Getter
        private String fieldName;

        private CarrierConnectionSortFieldType(String status, String fieldName) {
            this.status = status;
            this.fieldName = fieldName;
        }

        public static CarrierConnectionSortFieldType fromValue(String value) {
            if(Strings.isNullOrEmpty(value)) {
                throw new IllegalArgumentException("Invalid parameter");
            }
            return Arrays.stream(CarrierConnectionSortFieldType.values()).filter(typ -> value.equalsIgnoreCase(typ.getStatus()))
                    .findFirst().orElseThrow(() -> new IllegalArgumentException("Invalid parameter"));
        }
    }
}
