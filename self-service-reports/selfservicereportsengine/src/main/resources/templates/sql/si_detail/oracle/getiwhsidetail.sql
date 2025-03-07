WITH ContainerData AS (
    SELECT
        REVISION_ID,
        CONTAINER_NUMBER AS CONTAINER_NUMBERS,
        CONTAINER_PROFILE_CODE,
        CONTAINER_TYPE,
        REEFER_TEMP || ' ' || REEFER_TEMP_UOM AS REEFER_TEMPS,
        WEIGHT,
        REEFER_COMMENTS_CLOB_ID
    FROM IWH.SI_CONTAINER
)
SELECT
    si.ORIGINAL_SI_ID,
    si.REVISION_ID,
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
    LISTAGG(CASE WHEN sr_carrier_booking_reference.REFERENCE_TYPE = 'Shipper Reference' THEN sr_carrier_booking_reference.VALUE END, ', ')
    WITHIN GROUP (ORDER BY sr_carrier_booking_reference.VALUE) AS shipper_reference,
    LISTAGG(CASE WHEN sr_carrier_booking_reference.REFERENCE_TYPE = 'Forwarder Reference' THEN sr_carrier_booking_reference.VALUE END, ', ')
    WITHIN GROUP (ORDER BY sr_carrier_booking_reference.VALUE) AS forwarder_reference,
    LISTAGG(CASE WHEN sr_carrier_booking_reference.REFERENCE_TYPE = 'Contract Reference' THEN sr_carrier_booking_reference.VALUE END, ', ')
    WITHIN GROUP (ORDER BY sr_carrier_booking_reference.VALUE) AS contract_reference,
    LISTAGG(CASE WHEN sr_carrier_booking_reference.REFERENCE_TYPE = 'Export Reference' THEN sr_carrier_booking_reference.VALUE END, ', ')
    WITHIN GROUP (ORDER BY sr_carrier_booking_reference.VALUE) AS export_reference,
    LISTAGG(CASE WHEN sr_carrier_booking_reference.REFERENCE_TYPE = 'Purchase Order' THEN sr_carrier_booking_reference.VALUE END, ', ')
    WITHIN GROUP (ORDER BY sr_carrier_booking_reference.VALUE) AS purchase_order_reference,
    LISTAGG(CASE WHEN sr_carrier_booking_reference.REFERENCE_TYPE = 'Consignee Order Reference' THEN sr_carrier_booking_reference.VALUE END, ', ')
    WITHIN GROUP (ORDER BY sr_carrier_booking_reference.VALUE) AS consignee_order_reference,
    LISTAGG(CASE WHEN sr_carrier_booking_reference.REFERENCE_TYPE = 'Transaction Reference (ITN)' THEN sr_carrier_booking_reference.VALUE END, ', ')
    WITHIN GROUP (ORDER BY sr_carrier_booking_reference.VALUE) AS itn_reference,
    LISTAGG(CASE WHEN sr_carrier_booking_reference.REFERENCE_TYPE = 'Federal Maritime Commission (FMC) Forwarders' THEN sr_carrier_booking_reference.VALUE END, ', ')
    WITHIN GROUP (ORDER BY sr_carrier_booking_reference.VALUE) AS fmc_reference,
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
    cd.CONTAINER_NUMBERS,
    sli.line_item_id,
    cd.CONTAINER_PROFILE_CODE,
    cd.CONTAINER_TYPE,
    sli.PACKAGE_LEVEL,
    DBMS_LOB.SUBSTR(sci.value, 4000, 1) AS MARKS_AND_NUMBERS,
    sli.PACKAGE_COUNT,
    sli.PACKAGE_TYPE,
    sli.CARGO_DESCRIPTION_INIT,
    sli.HARMONIZED_SYSTEM_CODE,
    sli.SCHEDULE_B_CODE,
    sh.UN_NUMBER,
    cd.REEFER_COMMENTS_CLOB_ID,
    cd.REEFER_TEMPS,
    cd.WEIGHT,
    si.SI_NAME,
    si.CHANNEL,
    si.OUTBOUND_DATE,
    DBMS_LOB.SUBSTR(sli.NCM_CODE_LIST, 4000, 1) AS NCM_CODE_LIST
FROM IWH.si
    LEFT OUTER JOIN IWH.si_current sic ON si.REVISION_SI_ID = sic.REVISION_SI_ID
    LEFT OUTER JOIN IWH.SI_REFERENCE sr_carrier_booking_reference
    ON sr_carrier_booking_reference.REVISION_ID = si.REVISION_ID
    AND sr_carrier_booking_reference.REFERENCE_TYPE IN ('Carrier Booking Reference', 'Bill Of Lading Reference', 'Shipper Reference', 'Forwarder Reference', 'Contract Reference', 'Export Reference', 'Purchase Order', 'Consignee Order Reference', 'Transaction Reference (ITN)', 'Federal Maritime Commission (FMC) Forwarders')
    LEFT OUTER JOIN ContainerData cd ON si.REVISION_ID = cd.REVISION_ID
    LEFT OUTER JOIN IWH.SI_COMPANY sco_contract_party ON si.REVISION_ID = sco_contract_party.REVISION_ID
    AND sco_contract_party.COMPANY_TYPE = 'Contract Party'
    LEFT OUTER JOIN IWH.SI_COMPANY sco_notify_party ON si.REVISION_ID = sco_notify_party.REVISION_ID
    AND sco_notify_party.COMPANY_TYPE = 'Notify Party'
    LEFT OUTER JOIN IWH.SI_LINE_ITEM sli ON si.REVISION_ID = sli.REVISION_ID
    LEFT OUTER JOIN IWH.SI_TRANSPORTATION st ON si.REVISION_ID = st.REVISION_ID
    LEFT OUTER JOIN IWH.SI_HAZMAT sh ON sli.LINE_ITEM_ID = sh.LINE_ITEM_ID
    LEFT OUTER JOIN IWH.SI_CLOB sci ON sli.MARKS_AND_NUMBERS_CLOB_ID = sci.clob_id
WHERE si.ORIGINAL_SI_ID IN ($ORIGINAL_SI_ID_LIST)
GROUP BY
    si.ORIGINAL_SI_ID,
    si.REVISION_ID,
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
    cd.CONTAINER_NUMBERS,
    sli.line_item_id,
    cd.CONTAINER_PROFILE_CODE,
    cd.CONTAINER_TYPE,
    sli.PACKAGE_LEVEL,
    DBMS_LOB.SUBSTR(sci.value, 4000, 1),
    sli.PACKAGE_COUNT,
    sli.PACKAGE_TYPE,
    sli.CARGO_DESCRIPTION_INIT,
    sli.HARMONIZED_SYSTEM_CODE,
    sli.SCHEDULE_B_CODE,
    sh.UN_NUMBER,
    cd.REEFER_COMMENTS_CLOB_ID,
    cd.REEFER_TEMPS,
    cd.WEIGHT,
    si.SI_NAME,
    si.CHANNEL,
    si.OUTBOUND_DATE,
    DBMS_LOB.SUBSTR(sli.NCM_CODE_LIST, 4000, 1)
