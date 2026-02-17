DROP TABLE IF EXISTS Network.ParticipantAddOnType;


CREATE TABLE IF NOT EXISTS Network.ParticipantAddOnType
(
    id                      int auto_increment                 primary key,
    addOnType               varchar(256)                       not null unique,
    displayName             varchar(512)                       not null,
    description             text                               null,
    isActive                boolean default true               not null,
    createdDate             datetime default CURRENT_TIMESTAMP null,
    createdBy               varchar(35) null,
    lastModifiedDate        datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    lastModifiedBy          varchar(35) null
);


DROP TABLE IF EXISTS Network.ParticipantAddOnTypeAttributes;


CREATE TABLE IF NOT EXISTS Network.ParticipantAddOnTypeAttributes
(
    id                      int auto_increment                 primary key,
    addOnTypeId             int                                not null,
    addOnTypeAttribute      varchar(512)                       not null,
    value                   text                               not null,
    createdDate             datetime default CURRENT_TIMESTAMP null,
    createdBy               varchar(35) null,
    lastModifiedDate        datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    lastModifiedBy          varchar(35) null,
    constraint FK_AddOnTypeAttribute_AddOnType
        foreign key (addOnTypeId) references Network.ParticipantAddOnType(id)
);

DROP TABLE IF EXISTS Network.ParticipantAddOns;

CREATE TABLE IF NOT EXISTS Network.ParticipantAddOns
(
    id                      int auto_increment                 primary key,
    addOnTypeId             int                                not null,
    networkParticipantId    int                                not null,
    status                  varchar(512)                       not null,
    createdDate             datetime default CURRENT_TIMESTAMP null,
    createdBy               varchar(35) null,
    lastModifiedDate        datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    lastModifiedBy          varchar(35) null,
    constraint FK_ParticipantAddOns_NetworkParticipant
        foreign key (networkParticipantId) references Network.NetworkParticipant(id),
    constraint FK_ParticipantAddOns_AddOnType
        foreign key (addOnTypeId) references Network.ParticipantAddOnType(id)
);

DROP TABLE IF EXISTS Network.ParticipantAddOnAttribute;


CREATE TABLE IF NOT EXISTS Network.ParticipantAddOnAttribute (
    id                  int auto_increment                 primary key,
    addOnId             int                                not null,
    addOnAttributeType  varchar(256)                       not null,
    value               text                               not null,
    createdDate         datetime default CURRENT_TIMESTAMP null,
    createdBy           varchar(35) null,
    lastModifiedDate    datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    lastModifiedBy      varchar(35) null,
    constraint FK_ParticipantAddOnAttribute_AddOns
        foreign key (addOnId) references Network.ParticipantAddOns(id),
    constraint UQ_AddOnId_AttributeType
        unique (addOnId, addOnAttributeType)
);