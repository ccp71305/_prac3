USE Network;

DROP TABLE IF EXISTS Network.ScheduleCutoffOffset;

# Product decided not to use monthly offsets
# Meaning, the offset will remain the same throughout the year
# Terminal cutoff offest in April is the same as in November or December
DROP TABLE IF EXISTS Network.ScheduleCutoffOffset;

CREATE TABLE Network.ScheduleCutoffOffset
(
   Id               INT           NOT NULL AUTO_INCREMENT,
   scac             VARCHAR(35)   NOT NULL,
   unloc            VARCHAR(35)   NOT NULL,
   terminalCutoff   INT           NOT NULL,
   PRIMARY KEY (id)
)
ENGINE=InnoDB;

CREATE UNIQUE INDEX CutoffOffset_comp_loc_idx
   ON Network.ScheduleCutoffOffset (scac ASC, unloc ASC);



