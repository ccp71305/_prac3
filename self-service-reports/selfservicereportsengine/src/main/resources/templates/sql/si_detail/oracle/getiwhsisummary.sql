SELECT distinct
    si.ORIGINAL_SI_ID,
    (SELECT MIN(si_sub.REVISION_DATE)
     FROM IWH.SI si_sub
     WHERE si_sub.ORIGINAL_SI_ID = si.ORIGINAL_SI_ID) AS FIRST_REVISION_DATE,
    si.REVISION_DATE,
    si.STATUS,
    si.ACKNOWLEDGEMENT_STATUS,
    si.ACKNOWLEDGEMENT_DATE,
    sic.SHIPMENT_ID,
    sr.CARRIER_BOOKING_REFERENCE AS carrier_booking_reference,
    sr.BILL_OF_LADING_REFERENCE AS bill_of_lading_reference,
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
         INNER JOIN IWH.si_current sic ON si.REVISION_SI_ID = sic.REVISION_SI_ID
         LEFT OUTER JOIN (
    SELECT * FROM
        (
            SELECT si2.ORIGINAL_SI_ID, sr2.REVISION_ID, sr2.REFERENCE_TYPE, sr2.VALUE
            FROM IWH.SI si2 INNER JOIN IWH.SI_REFERENCE sr2 ON si2.REVISION_ID = sr2.REVISION_ID
        )
            PIVOT (
                   LISTAGG(VALUE, ', ' ON OVERFLOW TRUNCATE '...') WITHIN GROUP (ORDER BY VALUE) FOR REFERENCE_TYPE IN (
                'Carrier Booking Reference' AS CARRIER_BOOKING_REFERENCE,
                'Bill Of Lading Reference' AS BILL_OF_LADING_REFERENCE
            ))) sr
                         ON si.ORIGINAL_SI_ID = sr.ORIGINAL_SI_ID AND si.REVISION_ID = sr.REVISION_ID
         LEFT OUTER JOIN IWH.SI_COMPANY sco_contract_party ON si.REVISION_ID = sco_contract_party.REVISION_ID
    AND sco_contract_party.COMPANY_TYPE = 'Contract Party'
         LEFT OUTER JOIN IWH.SI_COMPANY sco_notify_party ON si.REVISION_ID = sco_notify_party.REVISION_ID
    AND sco_notify_party.COMPANY_TYPE = 'Notify Party'
         LEFT OUTER JOIN IWH.SI_TRANSPORTATION st ON si.REVISION_ID = st.REVISION_ID
WHERE si.ORIGINAL_SI_ID in ($ORIGINAL_SI_ID_LIST)
  AND si.REVISION_ID = sic.LAST_REVISION_ID
