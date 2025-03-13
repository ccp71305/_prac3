-- SELECT
--     si.ORIGINAL_SI_ID,
--     (SELECT REVISION_DATE
--      FROM (SELECT si.REVISION_DATE
--            FROM SI
--            ORDER BY si.REVISION_DATE ASC)
--      WHERE ROWNUM = 1
--     ) AS FIRST_REVISION_DATE,
--     si.REVISION_DATE,
--     si.STATUS,
--     si.ACKNOWLEDGEMENT_STATUS,
--     si.ACKNOWLEDGEMENT_DATE,
--     sic.SHIPMENT_ID,
--     sr_carrier_booking_reference.VALUE AS carrier_booking_reference,
--     sr_bill_of_lading_reference.VALUE AS bill_of_lading_reference,
--     sr_shipper_reference.VALUE AS shipper_reference,
--
--
--     si.CARRIER_COMPANY_NAME,
--     si.CARRIER_COMPANY_ID,
--     si.REQUESTOR_COMPANY_NAME,
--     si.REQUESTOR_COMPANY_ID,
--     si.SHIPPER_COMPANY_NAME,
--     si.SHIPPER_COMPANY_ID,
--     si.FORWARDER_COMPANY_NAME,
--     si.FORWARDER_COMPANY_ID,
--     si.CONSIGNEE_COMPANY_NAME,
--     si.CONSIGNEE_COMPANY_ID,
--     si.NOTIFY_COMPANY_NAME,
--     si.NOTIFY_COMPANY_ID,
--     si.NOTIFY1_COMPANY_NAME,
--     si.NOTIFY1_COMPANY_ID,
--     si.NOTIFY2_COMPANY_NAME,
--     si.NOTIFY2_COMPANY_ID,
--     sco_contract_party.company_name AS contract_party,
--     sco_contract_party.company_id AS contract_party_id,
--     sco_notify_party.company_name AS freight_payer,
--     sco_notify_party.company_id AS freight_payer_id,
--     si.MOVE_TYPE,
--     si.SERVICE_TYPE,
--     si.MAIN_TRANSPORT_NAME,
--     si.MAIN_CONVEYANCE_NUMBER,
--     st.TRANSPORT_CODE,
--     si.MAIN_PLOR_GEO.COUNTRY_NAME AS MAIN_PLOR_GEO,
--     si.MAIN_POL_GEO.COUNTRY_NAME AS MAIN_POL_GEO,
--     si.MAIN_POD_GEO.COUNTRY_NAME AS MAIN_POD_GEO,
--     si.MAIN_PLOD_GEO.COUNTRY_NAME AS MAIN_PLOD_GEO,
--
--     si.SUMMARY_CONTAINER_COUNT,
--     SI.SI_NAME,
--     SI.CHANNEL,
--     SI.OUTBOUND_DATE
-- FROM si
--          LEFT OUTER JOIN
--      si_current sic ON si.REVISION_SI_ID = sic.REVISION_SI_ID
--          LEFT OUTER JOIN SI_REFERENCE sr_carrier_booking_reference
--                          ON sr_carrier_booking_reference.REVISION_ID = si.REVISION_ID
--                              AND sr_carrier_booking_reference.REFERENCE_TYPE = 'Carrier Booking Reference'
--          LEFT OUTER JOIN SI_REFERENCE sr_bill_of_lading_reference
--                          ON sr_bill_of_lading_reference.REVISION_ID = si.REVISION_ID
--                              AND sr_bill_of_lading_reference.REFERENCE_TYPE = 'Bill Of Lading Reference'
--          LEFT OUTER JOIN SI_REFERENCE sr_shipper_reference
--                          ON sr_shipper_reference.REVISION_ID = si.REVISION_ID
--                              AND sr_shipper_reference.REFERENCE_TYPE = 'Shipper Reference'
--          LEFT OUTER JOIN
--      SI_COMPANY sco_contract_party ON si.REVISION_ID = sco_contract_party.REVISION_ID
--                              AND sco_contract_party.COMPANY_TYPE = 'Contract Party'
--          LEFT OUTER JOIN
--      SI_COMPANY sco_notify_party ON si.REVISION_ID = sco_notify_party.REVISION_ID
--                              AND sco_notify_party.COMPANY_TYPE = 'Notify Party'
--          LEFT OUTER JOIN
--      SI_TRANSPORTATION st ON si.REVISION_ID = st.REVISION_ID
-- WHERE si.ORIGINAL_SI_ID in ($ORIGINAL_SI_ID_LIST)

SELECT
    si.ORIGINAL_SI_ID,
    (SELECT MIN(si_sub.REVISION_DATE)
     FROM SI si_sub
     WHERE si_sub.ORIGINAL_SI_ID = si.ORIGINAL_SI_ID) AS FIRST_REVISION_DATE,
    si.REVISION_DATE,
    si.STATUS,
    si.ACKNOWLEDGEMENT_STATUS,
    si.ACKNOWLEDGEMENT_DATE,
    sic.SHIPMENT_ID,
    LISTAGG(CASE WHEN sr_carrier_booking_reference.REFERENCE_TYPE = 'Carrier Booking Reference' THEN sr_carrier_booking_reference.VALUE END, ', ')
                                                         WITHIN GROUP (ORDER BY sr_carrier_booking_reference.VALUE) AS carrier_booking_reference,
    LISTAGG(CASE WHEN sr_carrier_booking_reference.REFERENCE_TYPE = 'Bill Of Lading Reference' THEN sr_carrier_booking_reference.VALUE END, ', ')
        WITHIN GROUP (ORDER BY sr_carrier_booking_reference.VALUE) AS bill_of_lading_reference,
    si.CARRIER_COMPANY_NAME,
    si.CARRIER_COMPANY_ID,
    si.REQUESTOR_COMPANY_NAME,
    si.REQUESTOR_COMPANY_ID,
    si.SHIPPER_COMPANY_NAME,
    si.SHIPPER_COMPANY_ID,
    si.FORWARDER_COMPANY_NAME,
    si.FORWARDER_COMPANY_ID,
    si.CONSIGNEE_COMPANY_NAME,
    si.CONSIGNEE_COMPANY_ID,
    si.NOTIFY_COMPANY_NAME,
    si.NOTIFY_COMPANY_ID,
    si.NOTIFY1_COMPANY_NAME,
    si.NOTIFY1_COMPANY_ID,
    si.NOTIFY2_COMPANY_NAME,
    si.NOTIFY2_COMPANY_ID,
    sco_contract_party.company_name AS contract_party,
    sco_contract_party.ES_COMPANY_ID AS contract_party_id,
    sco_notify_party.company_name AS freight_payer,
    sco_notify_party.ES_COMPANY_ID AS freight_payer_id,
    si.MOVE_TYPE,
    si.SERVICE_TYPE,
    si.MAIN_TRANSPORT_NAME,
    si.MAIN_CONVEYANCE_NUMBER,
    st.TRANSPORT_CODE,
    si.MAIN_PLOR_GEO.CITY_NAME AS MAIN_PLOR_GEO,
    si.MAIN_POL_GEO.CITY_NAME AS MAIN_POL_GEO,
    si.MAIN_POD_GEO.CITY_NAME AS MAIN_POD_GEO,
    si.MAIN_PLOD_GEO.CITY_NAME AS MAIN_PLOD_GEO,
    si.TOTAL_CONTAINER_COUNT,
    si.SI_NAME,
    si.CHANNEL,
    si.OUTBOUND_DATE
FROM IWH.si si
    LEFT OUTER JOIN IWH.si_current sic ON si.REVISION_SI_ID = sic.REVISION_SI_ID
    LEFT OUTER JOIN IWH.SI_REFERENCE sr_carrier_booking_reference
    ON sr_carrier_booking_reference.REVISION_ID = si.REVISION_ID
    AND sr_carrier_booking_reference.REFERENCE_TYPE IN ('Carrier Booking Reference', 'Bill Of Lading Reference')
    LEFT OUTER JOIN IWH.SI_CONTAINER sc ON si.REVISION_ID = sc.REVISION_ID
    LEFT OUTER JOIN IWH.SI_COMPANY sco_contract_party ON si.REVISION_ID = sco_contract_party.REVISION_ID
    AND sco_contract_party.COMPANY_TYPE = 'Contract Party'
    LEFT OUTER JOIN IWH.SI_COMPANY sco_notify_party ON si.REVISION_ID = sco_notify_party.REVISION_ID
    AND sco_notify_party.COMPANY_TYPE = 'Notify Party'
    LEFT OUTER JOIN IWH.SI_TRANSPORTATION st ON si.REVISION_ID = st.REVISION_ID
WHERE si.ORIGINAL_SI_ID in ($ORIGINAL_SI_ID_LIST)
  AND si.REVISION_DATE = (SELECT MAX(si_sub.REVISION_DATE)
    FROM IWH.si si_sub
    WHERE si_sub.ORIGINAL_SI_ID = si.ORIGINAL_SI_ID)
GROUP BY
    si.ORIGINAL_SI_ID,
    si.REVISION_DATE,
    si.STATUS,
    si.ACKNOWLEDGEMENT_STATUS,
    si.ACKNOWLEDGEMENT_DATE,
    sic.SHIPMENT_ID,
    si.CARRIER_COMPANY_NAME,
    si.CARRIER_COMPANY_ID,
    si.REQUESTOR_COMPANY_NAME,
    si.REQUESTOR_COMPANY_ID,
    si.SHIPPER_COMPANY_NAME,
    si.SHIPPER_COMPANY_ID,
    si.FORWARDER_COMPANY_NAME,
    si.FORWARDER_COMPANY_ID,
    si.CONSIGNEE_COMPANY_NAME,
    si.CONSIGNEE_COMPANY_ID,
    si.NOTIFY_COMPANY_NAME,
    si.NOTIFY_COMPANY_ID,
    si.NOTIFY1_COMPANY_NAME,
    si.NOTIFY1_COMPANY_ID,
    si.NOTIFY2_COMPANY_NAME,
    si.NOTIFY2_COMPANY_ID,
    sco_contract_party.company_name,
    sco_contract_party.ES_COMPANY_ID,
    sco_notify_party.company_name,
    sco_notify_party.ES_COMPANY_ID,
    si.MOVE_TYPE,
    si.SERVICE_TYPE,
    si.MAIN_TRANSPORT_NAME,
    si.MAIN_CONVEYANCE_NUMBER,
    st.TRANSPORT_CODE,
    si.MAIN_PLOR_GEO.CITY_NAME,
    si.MAIN_POL_GEO.CITY_NAME,
    si.MAIN_POD_GEO.CITY_NAME,
    si.MAIN_PLOD_GEO.CITY_NAME,
    si.TOTAL_CONTAINER_COUNT,
    si.SI_NAME,
    si.CHANNEL,
    si.OUTBOUND_DATE