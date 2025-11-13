package com.inttra.mercury.messageRegister.service;

import com.google.inject.Inject;
import com.inttra.mercury.messageRegister.dao.MessageRegisterDao;
import com.inttra.mercury.messageRegister.model.MessageRegister;
import com.inttra.mercury.messageRegister.model.RegisterCreateResponse;
import com.inttra.mercury.messageRegister.model.RegisterCreateResponseEnum;
import com.inttra.mercury.messageRegister.model.RegisterRequest;
import com.inttra.mercury.messageRegister.model.RegisterStateEnum;
import com.inttra.mercury.messageRegister.model.RegisterUpdateResponse;
import com.inttra.mercury.messageRegister.model.RegisterUpdateResponseEnum;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;

import java.time.OffsetDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Slf4j
public class MessageRegisterService {
    private static final int REGISTER_COMPLETE_TTL_IN_DAYS = 1;
    private MessageRegisterDao messageRegisterDao;

    @Inject
    public MessageRegisterService(MessageRegisterDao messageRegisterDao) {
        this.messageRegisterDao = messageRegisterDao;
    }

    private static Date calcExpiresForRegistrationProcessing(OffsetDateTime offsetDateTime, int ttl) {
        return Date.from(offsetDateTime.plusSeconds(ttl).toInstant());
    }

    private static Date calcExpiresForRegistrationComplete(OffsetDateTime offsetDateTime, int ttlInDays) {
        return Date.from(offsetDateTime.plusDays(ttlInDays).toInstant());
    }

    /*
    Create the Message Register
        - If no records in the message registry, create a new message register.
        - if a record exist in the message registry
            - with status "PROCESSING"; but Expired; -> create a new message register.
            - with status "PROCESSING"; but Active -> Try later
            - with status "DONE"- > Inform client of a duplicate
     */
    public RegisterCreateResponse createMessageRegister(RegisterRequest registerRequest) {
        try {
            createRegister(registerRequest);
            return new RegisterCreateResponse(RegisterCreateResponseEnum.CREATED);
        } catch (ConditionalCheckFailedException e) {
            try {
                return messageRegisterExist(registerRequest);
            } catch (ConditionalCheckFailedException ex) {
                return createMessageRegister(registerRequest);
            }
        }
    }

    private void createRegister(RegisterRequest registerRequest) {
        OffsetDateTime now = OffsetDateTime.now();
        messageRegisterDao.saveIfNotExist(new MessageRegister(registerRequest.getKey(), now,
                calcExpiresForRegistrationProcessing(now, registerRequest.getTtl()), RegisterStateEnum.PROCESSING.toString()));
    }


    private RegisterCreateResponse messageRegisterExist(RegisterRequest registerRequest) {
        Optional<MessageRegister> register = messageRegisterDao.findOne(new MessageRegister(registerRequest.getKey()));
        if (isRegisterProcessingComplete(register)) {
            return new RegisterCreateResponse(RegisterCreateResponseEnum.DUPLICATE);
        } else if (isRegisterProcessingActive(register)) {
            return new RegisterCreateResponse(RegisterCreateResponseEnum.RETRY);
        } else { //MessageRegister present; but Expired
            log.info("MessageRegister present, but Expired; Key - " + registerRequest.getKey());
            messageRegisterDao.delete(new MessageRegister(registerRequest.getKey()));
            createRegister(registerRequest);
            return new RegisterCreateResponse(RegisterCreateResponseEnum.CREATED);
        }
    }

    public RegisterUpdateResponse updateMessageRegister(RegisterRequest registerRequest) {
        List<MessageRegister> messageRegisters = messageRegisterDao.findMessageRegister(registerRequest.getKey());
        OffsetDateTime now = OffsetDateTime.now();
        if (messageRegisters != null && messageRegisters.size() >= 1) {
            String status = messageRegisters.get(0).getStatus();
            if (RegisterStateEnum.valueOf(status) == RegisterStateEnum.PROCESSING) {
                MessageRegister updMessageRegister = messageRegisters.get(0);
                updMessageRegister.setStatus(RegisterStateEnum.PROCESSING_COMPLETE.toString());
                updMessageRegister.setExpirationTime(calcExpiresForRegistrationComplete(now, REGISTER_COMPLETE_TTL_IN_DAYS));
                messageRegisterDao.save(updMessageRegister);
                return new RegisterUpdateResponse(RegisterUpdateResponseEnum.UPDATED);
            } else if (RegisterStateEnum.valueOf(status) == RegisterStateEnum.PROCESSING_COMPLETE) {
                return new RegisterUpdateResponse(RegisterUpdateResponseEnum.DUPLICATE);
            } else {
                throw new RuntimeException("unKnown state");
            }
        } else {
            log.warn("Inconsistent State, Key - " + registerRequest.getKey());
            messageRegisterDao.save(new MessageRegister(registerRequest.getKey(), now,
                    calcExpiresForRegistrationComplete(now, REGISTER_COMPLETE_TTL_IN_DAYS), RegisterStateEnum.PROCESSING_COMPLETE.toString()));
            return new RegisterUpdateResponse(RegisterUpdateResponseEnum.INCONSISTENT);
        }
    }

    private boolean isRegisterProcessingComplete(Optional<MessageRegister> register) {
        return register.isPresent() &&
                RegisterStateEnum.PROCESSING_COMPLETE.toString().equals(register.get().getStatus());
    }

    private boolean isRegisterProcessingActive(Optional<MessageRegister> messageRegister) {
        return messageRegister.isPresent() &&
                RegisterStateEnum.PROCESSING.toString().equals(messageRegister.get().getStatus()) &&
                messageRegister.get().getExpirationTime().after(new Date());
    }

    public void deleteMessageRegister(MessageRegister messageRegister) {
        messageRegisterDao.delete(messageRegister);
    }

    public void deleteAllMessageRegisters() {
        messageRegisterDao.deleteAll();
    }
}
