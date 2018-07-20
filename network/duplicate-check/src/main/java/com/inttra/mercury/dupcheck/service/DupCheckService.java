package com.inttra.mercury.dupcheck.service;

import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.google.inject.Inject;
import com.inttra.mercury.dupcheck.dao.DupCheckDao;
import com.inttra.mercury.dupcheck.model.Lock;
import com.inttra.mercury.dupcheck.model.LockRequest;
import com.inttra.mercury.dupcheck.model.LockResponse;
import com.inttra.mercury.dupcheck.model.LockResponseCodeEnum;
import com.inttra.mercury.dupcheck.model.LockStateEnum;
import com.inttra.mercury.dupcheck.model.PermLockResponse;
import com.inttra.mercury.dupcheck.model.PermLockResponseCodeEnum;

import java.time.OffsetDateTime;
import java.util.Date;
import java.util.Optional;

public class DupCheckService {
    private static final int PERM_LOCK_TTL_IN_DAYS = 1;
    private DupCheckDao dupCheckDao;

    @Inject
    public DupCheckService(DupCheckDao dupCheckDao) {
        this.dupCheckDao = dupCheckDao;
    }

    private static Date calcExpiresForInitialLock(OffsetDateTime offsetDateTime, int ttl) {
        return Date.from(offsetDateTime.plusSeconds(ttl).toInstant());
    }

    private static Date calcExpiresForPermLock(OffsetDateTime offsetDateTime, int ttlInDays) {
        return Date.from(offsetDateTime.plusDays(ttlInDays).toInstant());
    }

    /*
    Lock operation -> Acquire the lock
        - If no records in table, create a Lock
        - If a permanent Lock exist, inform the client - The client can handle it as a duplicate case.
        - If an Active Lock exist, inform the client - The client can call again for the lock.
        - If a Expired Lock exist, try to create a new lock
     */
    public LockResponse acquireLock(LockRequest lockRequest) {
        try {
            createLock(lockRequest);
            return new LockResponse(LockResponseCodeEnum.LOCK_CREATED);
        } catch (ConditionalCheckFailedException e) {
            try {
                return handleExceptionForAcquireLock(lockRequest);
            } catch (ConditionalCheckFailedException ex) {
                return acquireLock(lockRequest);
            }
        }
    }

    private void createLock(LockRequest lockRequest) {
        OffsetDateTime now = OffsetDateTime.now();
        dupCheckDao.saveIfNotExist(new Lock(lockRequest.getData(), now,
                calcExpiresForInitialLock(now, lockRequest.getTtl()), LockStateEnum.LOCKED.toString()));
    }


    private LockResponse handleExceptionForAcquireLock(LockRequest lockRequest) {
        Optional<Lock> lock = dupCheckDao.findOne(new Lock(lockRequest.getData()));
        if (isPermLockPresent(lock)) {
            return new LockResponse(LockResponseCodeEnum.PERM_LOCK_PRESENT);
        } else if (isLockActive(lock)) {
            return new LockResponse(LockResponseCodeEnum.LOCK_PRESENT);
        } else { //Lock present; but Expired
            dupCheckDao.delete(new Lock(lockRequest.getData()));
            createLock(lockRequest); //Acquire lock again..
            return new LockResponse(LockResponseCodeEnum.LOCK_CREATED);
        }
    }

    public PermLockResponse permLock(String data) {
        Optional<Lock> lock = dupCheckDao.findOne(new Lock(data));
        OffsetDateTime now = OffsetDateTime.now();
        if (lock.isPresent()) {
            String status = lock.get().getStatus();
            if (LockStateEnum.valueOf(status) == LockStateEnum.LOCKED) {
                Lock updLock = lock.get();
                updLock.setStatus(LockStateEnum.PERM_LOCKED.toString());
                updLock.setExpirationTime(calcExpiresForPermLock(now, PERM_LOCK_TTL_IN_DAYS));
                dupCheckDao.save(updLock);
                return new PermLockResponse(PermLockResponseCodeEnum.PERM_LOCK_CREATED);
            } else if (LockStateEnum.valueOf(status) == LockStateEnum.PERM_LOCKED) {
                return new PermLockResponse(PermLockResponseCodeEnum.PERM_LOCK_PRESENT);
            } else {
                throw new RuntimeException("unKnown state");
            }
        } else {
            dupCheckDao.saveIfNotExist(new Lock(data, now, calcExpiresForPermLock(now, PERM_LOCK_TTL_IN_DAYS), LockStateEnum.PERM_LOCKED.toString()));
            return new PermLockResponse(PermLockResponseCodeEnum.INCONSISTENT);
        }
    }

    private boolean isPermLockPresent(Optional<Lock> lock) {
        return lock.isPresent() &&
                LockStateEnum.PERM_LOCKED.toString().equals(lock.get().getStatus());
    }

    private boolean isLockActive(Optional<Lock> lock) {
        return lock.isPresent() &&
                LockStateEnum.LOCKED.toString().equals(lock.get().getStatus()) &&
                lock.get().getExpirationTime().after(new Date());
    }

    public void deleteLock(Lock lock) {
        dupCheckDao.delete(lock);
    }

    public void deleteAllLocks() {
        dupCheckDao.deleteAll();
    }
}
