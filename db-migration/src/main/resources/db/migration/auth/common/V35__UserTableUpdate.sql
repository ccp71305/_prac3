Update User set loginFailure = 0, userStatus = 'STAGED', userPasswordStatus = 'TEMP' where 1=1;
ALTER TABLE User MODIFY userStatus varchar(16) DEFAULT NULL;