package com.inttra.mercury.booking.util;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import org.joda.time.DateTime;

import java.util.Random;

@Singleton
public class TaskIdCheck {
    private UniqueIdDao uniqueIdDao;
    public Long randomId;

    @Inject
    public TaskIdCheck(UniqueIdDao uniqueIdDao) {
        this.uniqueIdDao = uniqueIdDao;
    }

    public void setTaskId() {
        DynamoHashKey<String> dynamoHashKey = new UniqueId(randomId.toString());
        if (!uniqueIdDao.findOne(dynamoHashKey).isPresent()) {
            Random random = new Random();
            randomId = random.nextInt(255) + 1L;
            uniqueIdDao.save(new UniqueId(randomId.toString(), DateTime.now()));
        }
    }
}