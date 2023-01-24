-- Network.NetworkParticipant_Hierarchy_VW source

CREATE OR REPLACE VIEW `Network`.`V_NetworkParticipant_Hierarchy` AS
SELECT np.id parentNetworkParticipantId, np2.Id childNetworkParticipantId FROM `Network`.`NetworkParticipant` np
LEFT OUTER JOIN `Network`.`COMPANY_PREDECESSOR` cp ON np.inttraCompanyId = cp.COMPANY_ID
LEFT outer JOIN `Network`.`NetworkParticipant` np2 ON cp.PREDECESSOR_COMPANY_ID = np2.inttraCompanyId