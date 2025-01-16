DROP TABLE IF EXISTS `CompanyPaymentTerms`;

create table CompanyPaymentTerms
(
    Id                   int auto_increment primary key,
    networkParticipantId int          not null,
    paymentTermsAccepted tinyint(1) default 0 not null,
    enrolledDate         datetime     not null,
    acceptedDate         datetime null,
    enrollmentStatus     varchar(100) not null,
    deadlineDate         datetime null,
    createdDate          datetime default CURRENT_TIMESTAMP null,
    createdBy            varchar(35) null,
    lastModifiedDate     datetime default CURRENT_TIMESTAMP null,
    lastModifiedBy       varchar(35) null,
    constraint UNQ_CompanyPaymentTerms_npId
        unique (networkParticipantId),
    constraint CompanyPaymentTerms_np_fk
        foreign key (networkParticipantId) references NetworkParticipant (id)
);