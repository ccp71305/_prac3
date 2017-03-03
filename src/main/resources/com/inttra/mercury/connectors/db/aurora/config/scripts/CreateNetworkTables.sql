USE Network;

drop table Identifier;
drop table Address;
drop table NetworkParticipant;

create table NetworkParticipant (
	Id varchar(36), /* can be changed to autogen & GUID if needed */
	type varchar(35),
	globalId varchar(35),
	name varchar(70),
	name1 varchar(35),
	name2 varchar(35),
	status varchar(35),
	statusDate datetime,
	statusBy varchar(35),
	createdDate datetime,
	createdBy varchar(35),
	lastModifiedDate datetime,
	lastModifiedBy varchar(35),
    PRIMARY KEY ( Id )
);

create table Address (
	Id varchar(36), /* can be changed to autogen & GUID if needed */
    NetworkParticipantId varchar(36),
	type varchar(35),
	street1 varchar(35),
	street2 varchar(35),
	street3 varchar(35),
	street4 varchar(35),
	city varchar(35),
	subdivision varchar(35),
	country varchar(35),
	latitude varchar(35), /* need to agree on length of field based on precision needed */
	longitude varchar(35), /* need to agree on length of field based on precision needed */
	geoLocationId varchar(35),
	url varchar(256),
	createdDate datetime,
	createdBy varchar(35),
	lastModifiedDate datetime,
	lastModifiedBy varchar(35),
    PRIMARY KEY ( Id ),
    FOREIGN KEY (NetworkParticipantId) REFERENCES NetworkParticipant(Id)
);

create table Identifier(
	Id varchar(36), /* can be changed to autogen & GUID if needed */
	NetworkParticipantId varchar(36),
    type varchar(35),
	effectiveFrom datetime,
	effectiveUntil datetime,
	value varchar(35),
	createdDate datetime,
	createdBy varchar(35),
	lastModifiedDate datetime,
	lastModifiedBy varchar(35),
    PRIMARY KEY ( Id ),
    FOREIGN KEY (NetworkParticipantId) REFERENCES NetworkParticipant(Id)
);


