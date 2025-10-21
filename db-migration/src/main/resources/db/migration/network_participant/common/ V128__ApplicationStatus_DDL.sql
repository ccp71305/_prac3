CREATE TABLE IF NOT EXISTS Network.ApplicationStatus
(
    id               int auto_increment                 primary key,
    applicationName  text                               not null,
    status           text                               not null,
    statusDate       datetime default CURRENT_TIMESTAMP not null,
    active           tinyint(1) default 1               not null,
    display          tinyint(1) default 1               not null,
    createdDate      datetime default CURRENT_TIMESTAMP null,
    createdBy        text null,
    lastModifiedDate datetime default CURRENT_TIMESTAMP null,
    lastModifiedBy   text null,
    constraint UNQ_ApplicationName
        unique (applicationName(255))
);