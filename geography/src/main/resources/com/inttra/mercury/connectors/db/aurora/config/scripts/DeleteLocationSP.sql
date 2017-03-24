USE Network;
DELIMITER //

DROP PROCEDURE IF EXISTS `sp_Location_DELETE_byPK`//

CREATE PROCEDURE sp_Location_DELETE_byPK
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

    DELETE FROM LocationIdentifier WHERE locationReferenceId = p_id;
    DELETE FROM LocationAKA WHERE locationReferenceId = p_id;
    DELETE FROM LocationFunction WHERE locationReferenceId = p_id;
    DELETE FROM Location WHERE Id = p_id;

    COMMIT;

  END//

COMMIT;