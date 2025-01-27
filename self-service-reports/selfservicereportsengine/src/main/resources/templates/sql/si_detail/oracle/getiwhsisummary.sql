SELECT
    si.ORIGINAL_SI_ID,
    (SELECT REVISION_DATE
     FROM (SELECT si.REVISION_DATE
           FROM SI
           ORDER BY si.REVISION_DATE ASC)
     WHERE ROWNUM = 1
    ) AS FIRST_REVISION_DATE,
    si.REVISION_DATE,
    si.STATUS,
    si.ACKNOWLEDGEMENT_STATUS,
    si.ACKNOWLEDGEMENT_DATE,
    sic.SHIPMENT_ID,
    (SELECT sr.VALUE
     FROM SI_REFERENCE sr
     WHERE sr.REFERENCE_TYPE = 'Carrier Booking Reference'
       AND sr.REVISION_ID = si.REVISION_ID) AS carrier_booking_reference,
    (SELECT sr.VALUE
     FROM SI_REFERENCE sr
     WHERE sr.REFERENCE_TYPE = 'Bill Of Lading Reference'
       AND sr.REVISION_ID = si.REVISION_ID) AS bill_of_lading_reference,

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
    (SELECT sicom.company_name
     FROM SI_COMPANY sicom WHERE sicom.COMPANY_TYPE = 'Contract Party'
                             AND sicom.REVISION_ID = si.REVISION_ID) AS contract_party,
    (SELECT sicom.company_id
     FROM SI_COMPANY sicom WHERE sicom.COMPANY_TYPE = 'Contract Party'
                             AND sicom.REVISION_ID = si.REVISION_ID) AS contract_party_id,

    (SELECT sicom.company_name
     FROM SI_COMPANY sicom WHERE sicom.COMPANY_TYPE = 'Notify Party'
                             AND sicom.REVISION_ID = si.REVISION_ID) AS freight_payer,

    (SELECT sicom.company_id
     FROM SI_COMPANY sicom WHERE sicom.COMPANY_TYPE = 'Notify Party'
                             AND sicom.REVISION_ID = si.REVISION_ID) AS freight_payer_id,
    si.MOVE_TYPE,
    si.SERVICE_TYPE,
    si.MAIN_TRANSPORT_NAME,
    si.MAIN_CONVEYANCE_NUMBER,
    (SELECT st.TRANSPORT_CODE  FROM SI_TRANSPORTATION st WHERE st.REVISION_ID = si.REVISION_ID ) AS TRANSPORT_CODE,
    si.MAIN_PLOR_GEO,
    si.MAIN_POL_GEO,
    si.MAIN_POD_GEO,
    si.MAIN_PLOD_GEO,

    si.SUMMARY_CONTAINER_COUNT,
    SI.SI_NAME,
    SI.CHANNEL,
    SI.OUTBOUND_DATE
FROM si
         LEFT OUTER JOIN
     si_current sic ON si.REVISION_SI_ID = sic.REVISION_SI_ID
WHERE si.ORIGINAL_SI_ID in ($ORIGINAL_SI_ID_LIST)
