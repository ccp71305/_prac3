-- Network.V_NetworkParticipant_Hierarchy source

CREATE OR REPLACE
VIEW `V_NetworkParticipant_Hierarchy` AS
SELECT
    `np`.`Id` AS `parentNetworkParticipantId`,
    `np`.`inttraCompanyId` AS `parentInttraCompanyId`,
    `np`.`name` AS `parentCompanyname`,
    `np2`.`Id` AS `childNetworkParticipantId`,
    `np2`.`inttraCompanyId` AS `childInttraCompanyId`,
    `np2`.`name` AS `childCompanyname`,
    `cp`.`COMPANY_LEVEL` AS `companyLevel`
FROM
    ((`NetworkParticipant` `np`
        JOIN `COMPANY_PREDECESSOR` `cp` ON
        ((`np`.`inttraCompanyId` = `cp`.`COMPANY_ID`)))
        JOIN `NetworkParticipant` `np2` ON
        ((`cp`.`PREDECESSOR_COMPANY_ID` = `np2`.`inttraCompanyId`)));