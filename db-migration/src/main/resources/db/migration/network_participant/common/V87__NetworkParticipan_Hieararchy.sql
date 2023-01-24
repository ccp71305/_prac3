-- Network.NetworkParticipant_Hierarchy_VW source

CREATE OR REPLACE VIEW `Network`.`NetworkParticipant_Hierarchy_VW` AS
SELECT
    `cp`.`COMPANY_ID` AS `ParentCompanyId`,
    `cp`.`PREDECESSOR_COMPANY_ID` AS `ChildCompanyId`,
    `npCompany`.`Id` AS `ParentNetworkParticipantId`,
    `npPreCompany`.`Id` AS `ChildNetworkParticipantId`
FROM
    ((`Network`.`COMPANY_PREDECESSOR` `cp`
        JOIN `Network`.`NetworkParticipant` `npCompany`)
        JOIN `Network`.`NetworkParticipant` `npPreCompany`)
WHERE
    ((`cp`.`PREDECESSOR_COMPANY_ID` = `npPreCompany`.`inttraCompanyId`)
        AND (`cp`.`COMPANY_ID` = `npCompany`.`inttraCompanyId`));