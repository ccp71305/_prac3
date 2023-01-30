package com.inttra.mercury.connections.persistence.mapper;

import com.google.common.base.Strings;
import lombok.Getter;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class CarrierConnectionsSQLBuilder {

    public final static String CARRIER_CONNECTION_REQUEST_COLUMNS = "ccr.id, ccr.status, ccr.customerNetworkParticipantId, " +
            " ccr.carrierNetworkParticipantId, ccr.loaId , ccr.sendNotification, ccr.notificationEmailAddresses, ccr.auditTrailId, " +
            " ccr.active, ccr.connectionRuleId, ccr.notifiedByInstanceId, ccr.timesCarrierNotified, ccr.createdDate, ccr.lastModifiedDate ";

    private static final DateTimeFormatter QUERY_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public String buildGetCarrierConnectionByCustomerQuery(@Param("customerNetworkParticipantIds") List<Integer> customerNetworkParticipantIds,
                                                           @Param("carrierNetworkParticipantIds") List<Integer> carrierNetworkParticipantIds,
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
                    .INNER_JOIN( "Network.NetworkParticipant carNp on ccr.carrierNetworkParticipantId = carNp.id" );

                    appendWhereClauseToConnectionQuery(this, carrierNetworkParticipantIds, customerNetworkParticipantIds,
                            status, null, null, null, loaStatus);

                    if(!Strings.isNullOrEmpty(carrierName)) {
                        WHERE("carNp.name like '%" + carrierName + "%'");
                    }

                    LIMIT(batchSize);
                    OFFSET(offset);

        }};
        return addSortFeatureAndGenerateSQLString(sqlQuery, sortByFieldNames, sortOrder);
    }


    public String buildGetCarrierConnectionByCustomerQueryForCount(@Param("customerNetworkParticipantIds") List<Integer> customerNetworkParticipantIds,
                                                                   @Param("carrierNetworkParticipantIds") List<Integer> carrierNetworkParticipantIds,
                                                                   @Param("carrierName") String carrierName,
                                                                   @Param("status") String status,
                                                                   @Param("loaStatus") String loaStatus) {
        return new SQL() {{
            SELECT("count(1) ")
                    .FROM("Network.CarrierConnection_Request ccr")
                    .INNER_JOIN( "Network.NetworkParticipant carNp on ccr.carrierNetworkParticipantId = carNp.id" );

            appendWhereClauseToConnectionQuery(this, carrierNetworkParticipantIds, customerNetworkParticipantIds,
                    status, null, null, null, loaStatus);
            if(!Strings.isNullOrEmpty(carrierName)) {
                WHERE("carNp.name like '%" + carrierName + "%'");
            }



        }}.toString();
    }

    public String buildGetCarrierConnectionByCarrierQueryForCount(@Param("carrierNetworkParticipantIds") List<Integer> carrierNetworkParticipantIds,
                                                                  @Param("customerNetworkParticipantIds") List<Integer> customerNetworkParticipantIds,
                                                                  @Param("status") String status,
                                                                  @Param("fromDate") LocalDate fromDate,
                                                                  @Param("toDate") LocalDate toDate,
                                                                  @Param("customerCountryName") String customerCountryName) {
        return new SQL() {{
            SELECT("COUNT(1) ")
                    .FROM("Network.CarrierConnection_Request ccr");
            appendWhereClauseToConnectionQuery(this, carrierNetworkParticipantIds, customerNetworkParticipantIds, status, fromDate, toDate, customerCountryName, null);
        }}.toString();
    }


    public String buildGetCarrierConnectionByCarrierQuery(@Param("carrierNetworkParticipantIds") List<Integer> carrierNetworkParticipantIds,
                                                                  @Param("customerNetworkParticipantIds") List<Integer> customerNetworkParticipantIds,
                                                                  @Param("status") String status,
                                                                  @Param("fromDate") LocalDate fromDate,
                                                                  @Param("toDate") LocalDate toDate,
                                                                  @Param("customerCountryName") String customerCountryName,
                                                                  @Param("sortByFieldNames") List<String> sortByFieldNames,
                                                                  @Param("sortOrder") String sortOrder,
                                                                  @Param("offset") int offset,
                                                                  @Param("batchSize") int batchSize) {
        SQL sqlStatement = new SQL() {
            {
                SELECT(CARRIER_CONNECTION_REQUEST_COLUMNS)
                        .FROM("Network.CarrierConnection_Request ccr")
                        .INNER_JOIN( "Network.NetworkParticipant custNp on ccr.customerNetworkParticipantId = custNp.id" );

                appendWhereClauseToConnectionQuery(this, carrierNetworkParticipantIds, customerNetworkParticipantIds, status, fromDate, toDate, customerCountryName, null);
                LIMIT(batchSize);
                OFFSET(offset);

            }};
        return addSortFeatureAndGenerateSQLString(sqlStatement, sortByFieldNames, sortOrder);
    }




    private void appendWhereClauseToConnectionQuery(SQL sqlStatement,
                                                    @Param("carrierNetworkParticipantIds") List<Integer> carrierNetworkParticipantIds,
                                                    @Param("customerNetworkParticipantIds") List<Integer> customerNetworkParticipantIds,
                                                    @Param("status") String status,
                                                    @Param("fromDate") LocalDate fromDate,
                                                    @Param("toDate") LocalDate toDate,
                                                    @Param("customerCountryName") String customerCountryName,
                                                    @Param("loaStatus") String loaStatus) {


        sqlStatement.WHERE("ccr.active = 1");

        // add Carrier Networkparticipant Filter
        if(carrierNetworkParticipantIds != null && !carrierNetworkParticipantIds.isEmpty()) {
            sqlStatement.WHERE(String.format(" ccr.carrierNetworkParticipantId IN (%S) ", carrierNetworkParticipantIds.stream().map(id -> String.valueOf(id)).collect(Collectors.joining(", "))));
        }

        if (customerNetworkParticipantIds != null && !customerNetworkParticipantIds.isEmpty()) {
            sqlStatement.WHERE(String.format(" ccr.customerNetworkParticipantId IN (%S) ", customerNetworkParticipantIds.stream().map(id -> String.valueOf(id)).collect(Collectors.joining(", "))));
        }

        if (!Strings.isNullOrEmpty(status)) {
            sqlStatement.WHERE(" ccr.status = #{status}");
        }

        if (fromDate != null && toDate != null) {
            String strFromDate =  QUERY_DATE_FORMAT.format(fromDate) + " 00:00:00";
            String strToDate = QUERY_DATE_FORMAT.format(toDate) + " 23:59:59";
            sqlStatement.WHERE(String.format( "ccr.createdDate between '%s' and '%s'", strFromDate, strToDate));
        }

        if (!Strings.isNullOrEmpty(customerCountryName)) {
            sqlStatement.WHERE( "EXISTS (SELECT 1 FROM Network.NetworkParticipant np INNER JOIN Network.Address a " +
                    "ON np.Id = a.NetworkParticipantId WHERE np.Id = ccr.customerNetworkParticipantId AND a.country = #{customerCountryName}) ");
        }

        if(!Strings.isNullOrEmpty(loaStatus)) {
            sqlStatement.WHERE("IF(ccr.loaId IS NULL, 'NOT REQUIRED', 'UPLOADED') = #{loaStatus} ");
        }
    }


    /**
     * Slight prep function required for queries with sort order.
     * Current SQL implementation does not support adding sort order, here 'asc' or 'desc' is added as sort column at the last
     * and then "," (comma) is removed.
     * @param sqlStatement
     * @return
     */
    private String addSortFeatureAndGenerateSQLString(SQL sqlStatement, @Param("sortByFieldNames") List<String> sortByFieldNames, @Param("sortOrder") String sortOrder) {
        if (sqlStatement == null) {
            throw new IllegalArgumentException("SQL Statement cannot be null");
        }

        if(sortByFieldNames != null && !sortByFieldNames.isEmpty()) {
            String sortOrd = "desc".equalsIgnoreCase(sortOrder) ? "desc" : "asc";

            sortByFieldNames.stream()
                    .filter(str -> !Strings.isNullOrEmpty(str))
                    .map(str -> CarrierConnectionSortFieldType.fromValue(str))
                    .forEach(fieldType -> {
                        sqlStatement.ORDER_BY(fieldType.getFieldName());
                    });

            sqlStatement.ORDER_BY(sortOrd); // adding sort order as column
        }

        return sqlStatement.toString().replace(", asc", " asc").replace(", desc", " desc");
    }

    private static enum CarrierConnectionSortFieldType {
        CONNECTION_STATUS("status", "ccr.status"),
        CARRIER_NAME("carrier", "carNp.name"),
        CUSTOMER_NAME("customer", "custNp.name"),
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
