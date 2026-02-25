-- View for ParticipantAddOnType
CREATE OR REPLACE VIEW `redshiftetl`.`participantaddontype` AS
SELECT * FROM `Network`.`ParticipantAddOnType`;

-- View for ParticipantAddOnTypeAttributes
CREATE OR REPLACE VIEW `redshiftetl`.`participantaddontypeattributes` AS
SELECT * FROM `Network`.`ParticipantAddOnTypeAttributes`;

-- View for ParticipantAddOns
CREATE OR REPLACE VIEW `redshiftetl`.`participantaddons` AS
SELECT * FROM `Network`.`ParticipantAddOns`;

-- View for ParticipantAddOnAttribute
CREATE OR REPLACE VIEW `redshiftetl`.`participantaddonattribute` AS
SELECT * FROM `Network`.`ParticipantAddOnAttribute`;