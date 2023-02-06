-- Network.COMPANY_PREDECESSOR definition
-- Added Missing table
CREATE TABLE IF NOT EXISTS `Network`.`COMPANY_PREDECESSOR` (
    `COMPANY_ID` int(11) DEFAULT NULL,
    `PREDECESSOR_COMPANY_ID` int(11) DEFAULT NULL,
    `COMPANY_LEVEL` int(11) DEFAULT NULL,
    UNIQUE KEY `XPKES_COMPANY_PREDECESSOR` (`COMPANY_ID`,`PREDECESSOR_COMPANY_ID`),
    KEY `IF369_ES_COMPANY_PREDECESSOR` (`PREDECESSOR_COMPANY_ID`),
    KEY `IF370_ES_COMPANY_PREDECESSOR` (`COMPANY_ID`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- Network.V_NetworkParticipant_Hierarchy

CREATE OR REPLACE VIEW `Network`.`V_NetworkParticipant_Hierarchy` AS
SELECT np.id parentNetworkParticipantId, np2.Id childNetworkParticipantId FROM `Network`.`NetworkParticipant` np
LEFT OUTER JOIN `Network`.`COMPANY_PREDECESSOR` cp ON np.inttraCompanyId = cp.COMPANY_ID
LEFT outer JOIN `Network`.`NetworkParticipant` np2 ON cp.PREDECESSOR_COMPANY_ID = np2.inttraCompanyId;