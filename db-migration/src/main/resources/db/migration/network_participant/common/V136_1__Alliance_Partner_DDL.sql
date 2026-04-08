DROP TABLE IF EXISTS Network.AlliancePartnerMap;
DROP TABLE IF EXISTS Network.AlliancePartner;

CREATE TABLE IF NOT EXISTS Network.AlliancePartner
(
    id                      int auto_increment                 primary key,
    alliancePartnerName     varchar(512)                       null,
    alliancePartnerType     varchar(512)                       null, 
    networkParticipantId    int                                not null,
    createdBy VARCHAR(255) NOT NULL,
    createdOn DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updatedBy VARCHAR(255) NOT NULL,
    updatedOn DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP,
    constraint FK_AlliancePartner_NetworkParticipant
        foreign key (networkParticipantId) references Network.NetworkParticipant(id)
);
 
 
CREATE TABLE IF NOT EXISTS Network.AlliancePartnerMap
(
    id                              int auto_increment                 primary key,
    alliancePartnerId               int                                not null,
    associatedNetworkParticipantId  int                                not null,
    createdBy VARCHAR(255) NOT NULL,
    createdOn DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updatedBy VARCHAR(255) NOT NULL,
    updatedOn DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP,
    constraint FK_AlliancePartnerMap_AlliancePartner
        foreign key (alliancePartnerId) references Network.AlliancePartner(id),
    constraint FK_AlliancePartnerMap_NetworkParticipant
        foreign key (associatedNetworkParticipantId) references Network.NetworkParticipant(id),
    constraint UK_AlliancePartner_NetworkParticipant unique (alliancePartnerId, associatedNetworkParticipantId)
);