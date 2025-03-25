DROP TABLE IF EXISTS `UserPaymentTerms`;

create table UserPaymentTerms
(
    Id                   int auto_increment primary key,
    userId               int                                  not null,
    legacyUser           tinyint(1) default 0                 not null,
    paymentTermsAccepted tinyint(1) default 0                 not null,
    acceptedDate         datetime                             null,
    createdDate          datetime   default CURRENT_TIMESTAMP null,
    createdBy            varchar(35)                          null,
    lastModifiedDate     datetime   default CURRENT_TIMESTAMP null,
    lastModifiedBy       varchar(35)                          null,
    constraint UNQ_UserPaymentTerms_userId
        unique (userId, legacyUser)
);