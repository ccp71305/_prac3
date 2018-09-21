ALTER TABLE `NetworkParticipant` ADD COLUMN `inttraCompanyId` int(11) NOT null after `Id`;
UPDATE `NetworkParticipant` NP INNER JOIN Identifier NPI on NPI.networkParticipantId = NP.Id  and NPI.type = 'inttraCompanyId' set NP.inttraCompanyId = NPI.value;
CREATE INDEX NP_inttraCompanyId ON NetworkParticipant(inttraCompanyId);
CREATE INDEX NP_companyName ON NetworkParticipant(name);