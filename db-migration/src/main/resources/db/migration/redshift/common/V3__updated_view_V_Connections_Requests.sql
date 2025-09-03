-- ION-13220_VIEW_UPDATE_FOR_CARRIER_COMMENTS_AND_LOA_STATUS

CREATE OR REPLACE VIEW `V_Connections_Requests` AS
select
    `customernp`.`name` as `customerCompanyName`,
    `customernp`.`inttraCompanyId` as `customerCompanyId`,
    `customernp`.`globalId` as `globalId`,
    `a`.`street1` as `address`,
    `a`.`city` as `city`,
    `a`.`country` as `country`,
    `carriernp`.`name` as `carrierName`,
    `carriernp`.`inttraCompanyId` as `carrierCompanyId`,
    `ccrdf`.`fieldValue` as `carrierComments`,
    `ccrsr`.`reason_id` as `reasonId`,
    `ccmsr`.`reason_description` as `reason`,
    CASE
        WHEN `ccr`.`loaId` IS NULL THEN 'NOT REQUIRED'
        ELSE 'UPLOADED'
        END AS `loaStatus`,
    (
        select
            GROUP_CONCAT(distinct(module) SEPARATOR ',') as 'Requested Products'
        from
            `CarrierConnection_Request_ServiceModule`
        where
            `carrierconnection_request_id` = `ccr`.`id`) as `services`,
    `ccr`.`status` as `status`,
    case
        when `ccr`.`status` = 'PENDING_APPROVAL' then DATEDIFF (CURDATE(),
                                                                `ccr`.`lastModifiedDate`)
        else null
        end AS `pendingDays`,
    `ccr`.`createdDate` as `createdDate` ,
    `ccr`.`lastModifiedDate` as `lastModifiedDate`
FROM
    `Network`.`CarrierConnection_Request` `ccr`
        inner join `Network`.`NetworkParticipant` `carNp` on
        `ccr`.`carrierNetworkParticipantId` = `carNp`.`Id`
        inner join `Network`.`NetworkParticipant` `customernp` on
        `ccr`.`customerNetworkParticipantId` = `customernp`.`Id`
        inner join `Network`.`NetworkParticipant` `carriernp` ON
        `ccr`.`carrierNetworkParticipantId` = `carriernp`.`Id`
        left join `Address` `a` on
        `ccr`.`customerNetworkParticipantId` = `a`.`NetworkParticipantId`
        left join `Network`.`CarrierConnection_Request_DataField` `ccrdf` on
        `ccr`.`id` = `ccrdf`.`carrierconnection_request_id` and `ccrdf`.`fieldName` = 'carrierComments'
        left join `Network`.`CarrierConnection_Request_Status_Reason` `ccrsr` on
        `ccr`.`id` = `ccrsr`.`carrierconnection_request_id`
        left join `Network`.`CarrierConnection_Mapping_Status_Reason` `ccmsr` on
        `ccrsr`.`reason_id` = `ccmsr`.`id`
WHERE `ccr`.`active` = 1;


CREATE OR REPLACE VIEW `redshiftetl`.`v_connections_requests` AS
SELECT * FROM `Network`.`V_Connections_Requests`;