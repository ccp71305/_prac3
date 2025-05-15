-- ION-12053 - Creating a view for connection requests for mapping reports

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
WHERE `ccr`.`active` = 1;


CREATE OR REPLACE VIEW `redshiftetl`.`v_connections_requests` AS
SELECT * FROM `Network`.`V_Connections_Requests`;