WITH si_dashboard_details AS (
    SELECT
        si.REQUESTOR_COMPANY_NAME,
        si.ACKNOWLEDGEMENT_STATUS,
        sc.ORIGINAL_SI_ID,
        (CASE WHEN si.OUTBOUND_DATE IS NOT NULL THEN 1 ELSE 0 END) Outbound_Completed,
        (si.OUTBOUND_DATE - sif.REVISION_DATE) inttraToCarrier,
        (si.ACKNOWLEDGEMENT_DATE - si.OUTBOUND_DATE) carrierToAckAccepted,
        (si.ACKNOWLEDGEMENT_DATE - sif.REVISION_DATE) inttraToAckAccepted
    FROM iwh.si_current sc
             INNER JOIN IWH.SI si ON sc.last_revision_id = si.revision_ID
             INNER JOIN iwh.si sif ON sc.First_REVISION_ID = sif.Revision_ID
    WHERE sc.deleted_flag = 0
      AND si.ORIGINAL_SI_ID IN ($ORIGINAL_SI_ID_LIST)
      AND si.CARRIER_COMPANY_ID <> 3000  -- Exclude 'UCA - DO NOT CONFIGURE'
),
     GRP_TAB AS ( -- CTE Used TO calculate the SUM AND Average Values
         SELECT
             REQUESTOR_COMPANY_NAME,
             COUNT(ORIGINAL_SI_ID) transaction_count,
             SUM(Outbound_Completed) sent_by_inttra_carrier_count,
             ROUND(COALESCE(AVG(inttraToCarrier), 0) * 1440, 2) Inttra_to_carrier_minutes,
             ROUND(COALESCE(AVG(carrierToAckAccepted), 0) * 1440, 2) carrierToAckAccepted_minutes,
             ROUND(COALESCE(AVG(inttraToAckAccepted), 0) * 1440, 2) inttraToAckAccepted_minutes
         FROM si_dashboard_details
         GROUP BY REQUESTOR_COMPANY_NAME
     ),
     PVT_TAB AS (
         SELECT *
         FROM (
                  SELECT REQUESTOR_COMPANY_NAME, ACKNOWLEDGEMENT_STATUS
                  FROM si_dashboard_details
              )
                  PIVOT (
                         COUNT(*) FOR ACKNOWLEDGEMENT_STATUS IN ('ACCEPTED' AS accepted, 'PENDING' AS pending, 'REJECTED' AS rejected)
                 )
     )

SELECT
    GRP_TAB.REQUESTOR_COMPANY_NAME,
    GRP_TAB.transaction_count,
    GRP_TAB.sent_by_inttra_carrier_count,
    GRP_TAB.Inttra_to_carrier_minutes,
    GRP_TAB.carrierToAckAccepted_minutes,
    GRP_TAB.inttraToAckAccepted_minutes,
    PVT_TAB.accepted,
    PVT_TAB.pending,
    PVT_TAB.rejected,
    ROUND(((PVT_TAB.accepted / GRP_TAB.transaction_count) * 100), 2) AS completedCycle
FROM GRP_TAB
         INNER JOIN PVT_TAB ON GRP_TAB.REQUESTOR_COMPANY_NAME = PVT_TAB.REQUESTOR_COMPANY_NAME
ORDER BY GRP_TAB.REQUESTOR_COMPANY_NAME