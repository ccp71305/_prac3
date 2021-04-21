DROP TABLE IF EXISTS ContainerEvent.OutboundThreshold;
CREATE TABLE ContainerEvent.OutboundThreshold
(
	integrationProfileFormatId int not null,
	transactionCount int not null,
	lastExecutionDatetime bigint not null,
	lastTransactionCreationDatetime bigint not null,
	locked tinyint not null,
    transactionsPerFile int not null,
    timeLimitInMinutes int not null,
	constraint OutboundThreshold_pk
		primary key (integrationProfileFormatId)
);
