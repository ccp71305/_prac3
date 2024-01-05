CREATE OR REPLACE VIEW `Network`.`V_NetworkParticipant_Hierarchy` AS
SELECT np.id parentNetworkParticipantId, np2.Id childNetworkParticipantId, cp.COMPANY_LEVEL companyLevel
FROM `Network`.`NetworkParticipant` np
    INNER JOIN `Network`.`COMPANY_PREDECESSOR` cp ON np.inttraCompanyId = cp.COMPANY_ID
    INNER JOIN `Network`.`NetworkParticipant` np2 ON cp.PREDECESSOR_COMPANY_ID = np2.inttraCompanyId;