USE Network;
DELIMITER //

DROP PROCEDURE IF EXISTS `sp_NetworkParticipant_DELETE_byPK`//

CREATE PROCEDURE sp_NetworkParticipant_DELETE_byPK
  (
    IN p_Id VARCHAR(36)
  )

  BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
      ROLLBACK;
      GET DIAGNOSTICS CONDITION 1 @sqlstate = RETURNED_SQLSTATE, @errno = MYSQL_ERRNO, @text = MESSAGE_TEXT;
      SET @full_error = CONCAT("ERROR ", @errno, " (", @sqlstate, "): ", @text);
      SELECT @full_error;
    END;

    START TRANSACTION;

    DELETE FROM Address
    WHERE NetworkParticipantId = p_id;
    DELETE FROM NetworkParticipant
    WHERE id = p_id;

    COMMIT;

  END//

COMMIT;