SELECT
    si.ORIGINAL_SI_ID,
    (SELECT FIRST_REVISION_DATE FROM (SELECT si.REVISION_DATE FROM SI ORDER BY si.REVISION_DATE) WHERE ROWNUM = 1) AS FirstrivisionDate,
    si.REVISION_DATE,
    si.STATUS,
    si.ACKNOWLEDGEMENT_STATUS,
    si.ACKNOWLEDGEMENT_DATE,
    sic.SHIPMENT_ID,
    4 AS carrier_booking_reference,
    8 AS bill_of_lading_reference,
    2 AS shipper_reference,
    3 AS forwarder_reference,
    12 AS contract_reference,
    14 AS export_reference,
    1 AS purchase_order_reference,
    11 AS consignee_order_reference,
    13 AS itn_reference,
    6 AS fmc_reference,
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
    si.NOTIFY2_COMPANY_ID,
    si.NOTIFY2_COMPANY_ID,
    si.NOTIFY2_COMPANY_ID,
    si.NOTIFY2_COMPANY_ID,
    si.MOVE_TYPE,
    si.SERVICE_TYPE,
    si.MAIN_TRANSPORT_NAME,
    si.MAIN_CONVEYANCE_NUMBER,
    sit.TRANSPORT_CODE,--imo
    si.MAIN_PLOR_GEO,
    si.MAIN_POL_GEO,
    si.MAIN_POD_GEO,
    si.MAIN_PLOD_GEO,
    sico.CONTAINER_NUMBER,
    sico.CONTAINER_PROFILE_CODE,
    sico.CONTAINER_TYPE,
    sili.PACKAGE_LEVEL,
    sili.MARKS_AND_NUMBERS_CLOB_ID,
    sili.PACKAGE_COUNT,
    sili.PACKAGE_TYPE,
    sili.CARGO_DESCRIPTION_INIT,
    sili.HARMONIZED_SYSTEM_CODE,
    sili.NCM_CODE_LIST,
    sili.SCHEDULE_B_CODE,
    sih.UN_NUMBER,
    sico.REEFER_COMMENTS_CLOB_ID,
    sico.WEIGHT,
    sico.WEIGHT,
    SI.SI_NAME,
    SI.CHANNEL,
    SI.CHANNEL
FROM si
        JOIN
    si_current sic ON si.REVISION_SI_ID = sic.REVISION_SI_ID
        JOIN
    SI_LINE_ITEM sili ON si.REVISION_ID = sili.REVISION_ID
        JOIN
    SI_HAZMAT sih ON sih.LINE_ITEM_ID = sili.LINE_ITEM_ID
        JOIN
    SI_COMPANY sc ON si.REVISION_ID = sc.REVISION_ID
        JOIN
    SI_CONTAINER sico ON si.REVISION_ID = sico.REVISION_ID
        JOIN
    si_transportation sit ON si.REVISION_ID = sit.REVISION_ID
WHERE si.ORIGINAL_SI_ID in ($ORIGINAL_SI_ID_LIST)