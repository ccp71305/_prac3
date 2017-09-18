select NetworkParticipantId INTO @participant from Identifier where value = 'MSCU';

INSERT INTO CarrierService (`name`, `networkParticipantId`) VALUES ('A3C ANL', @participant);