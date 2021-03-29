USE ContainerEvent;

CREATE TABLE IF NOT EXISTS ContainerEvent.OutboundThreshold
(
	integrationProfileFormatId int not null,
	transactionCount bigint not null,
	lastExecutionDatetime bigint not null,
	lastTransactionCreationDatetime bigint not null,
	locked tinint not null,
	constraint OutboundThreshold_pk
		primary key (integrationProfileFormatId)
) ENGINE=InnoDB;

