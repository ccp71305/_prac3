WITH si_dashboard_details AS (
    SELECT
        si.CARRIER_COMPANY_name,
        si.ACKNOWLEDGEMENT_STATUS,
        sc.ORIGINAL_SI_ID,
        (CASE WHEN si.OUTBOUND_DATE IS NOT NULL THEN 1 ELSE 0 END) Outbound_Completed,
        (CASE WHEN si.OUTBOUND_DATE IS NULL THEN NULL ELSE (si.OUTBOUND_DATE - si.REVISION_DATE) * 1440 END) inttraToCarrier,
        (CASE WHEN si.ACKNOWLEDGEMENT_DATE IS NULL THEN NULL ELSE (si.ACKNOWLEDGEMENT_DATE - si.OUTBOUND_DATE) * 1440 END) carrierToAckAccepted,
        (CASE WHEN si.ACKNOWLEDGEMENT_DATE IS NULL THEN NULL ELSE (si.ACKNOWLEDGEMENT_DATE - si.REVISION_DATE) * 1440 END) inttraToAckAccepted
    FROM iwh.si_current sc
             INNER JOIN IWH.SI si ON sc.last_revision_id = si.revision_ID
    WHERE sc.deleted_flag = 0
      AND ($CONDITION)
        AND EXISTS (SELECT 1 FROM IWH.si_company sco WHERE sco.REVISION_ID = si.REVISION_ID AND sco.ES_COMPANY_ID IN (802441)))
      AND si.CARRIER_COMPANY_ID <> 3000  -- Exclude 'UCA - DO NOT CONFIGURE'
),

     status_counts AS (
         SELECT
             CARRIER_COMPANY_name,
             COUNT(CASE WHEN ACKNOWLEDGEMENT_STATUS = 'ACCEPTED' THEN 1 END) AS accepted,
             COUNT(CASE WHEN ACKNOWLEDGEMENT_STATUS = 'PENDING' THEN 1 END) AS pending,
             COUNT(CASE WHEN ACKNOWLEDGEMENT_STATUS = 'REJECTED' THEN 1 END) AS rejected,
             COUNT(ORIGINAL_SI_ID) AS transaction_count,
             SUM(Outbound_Completed) AS sent_by_inttra_carrier_count,

             COUNT(inttraToCarrier) AS inttraToCarrier_count,
             SUM(inttraToCarrier) AS inttraToCarrier_sum,

             COUNT(carrierToAckAccepted) AS carrierToAckAccepted_count,
             SUM(carrierToAckAccepted) AS carrierToAckAccepted_sum,

             COUNT(inttraToAckAccepted) AS inttraToAckAccepted_count,
             SUM(inttraToAckAccepted) AS inttraToAckAccepted_sum
         FROM si_dashboard_details
         GROUP BY CARRIER_COMPANY_name
     )

SELECT
    CARRIER_COMPANY_name,
    transaction_count,
    sent_by_inttra_carrier_count,

    CASE
        WHEN inttraToCarrier_count = 0 THEN 0
        ELSE ROUND(inttraToCarrier_sum / inttraToCarrier_count, 2)
        END AS Inttra_to_carrier_minutes,

    CASE
        WHEN carrierToAckAccepted_count = 0 THEN 0
        ELSE ROUND(carrierToAckAccepted_sum / carrierToAckAccepted_count, 2)
        END AS carrierToAckAccepted_minutes,

    CASE
        WHEN inttraToAckAccepted_count = 0 THEN 0
        ELSE ROUND(inttraToAckAccepted_sum / inttraToAckAccepted_count, 2)
        END AS inttraToAckAccepted_minutes,

    accepted,
    pending,
    rejected,

    ROUND(((accepted * 100.0) / transaction_count), 2) || '%' AS completedCycle
FROM status_counts
ORDER BY CARRIER_COMPANY_name