package com.inttra.mercury.messageregister.service;

import com.inttra.mercury.messageRegister.dao.MessageRegisterDao;
import com.inttra.mercury.messageRegister.model.MessageRegister;
import com.inttra.mercury.messageRegister.model.RegisterCreateResponse;
import com.inttra.mercury.messageRegister.model.RegisterCreateResponseEnum;
import com.inttra.mercury.messageRegister.model.RegisterRequest;
import com.inttra.mercury.messageRegister.model.RegisterStateEnum;
import com.inttra.mercury.messageRegister.model.RegisterUpdateResponse;
import com.inttra.mercury.messageRegister.model.RegisterUpdateResponseEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MessageRegisterServiceUnitTest {

    @Mock
    private MessageRegisterDao messageRegisterDao;

    private com.inttra.mercury.messageRegister.service.MessageRegisterService uut;

    @BeforeEach
    void setUp() {
        uut = new com.inttra.mercury.messageRegister.service.MessageRegisterService(messageRegisterDao);
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void createMessageRegister_createsNewRegister() {
        RegisterRequest request = new RegisterRequest();
        request.setKey("test-key");
        request.setTtl(300);
        
        when(messageRegisterDao.saveIfNotExist(any(MessageRegister.class))).thenReturn(new MessageRegister("test-key"));
        
        RegisterCreateResponse response = uut.createMessageRegister(request);
        
        assertNotNull(response);
        assertEquals(RegisterCreateResponseEnum.CREATED, response.getResponse());
        verify(messageRegisterDao).saveIfNotExist(any(MessageRegister.class));
    }

    @Test
    void createMessageRegister_returnsDuplicateWhenProcessingComplete() {
        RegisterRequest request = new RegisterRequest();
        request.setKey("test-key");
        request.setTtl(300);
        
        MessageRegister existingRegister = new MessageRegister("test-key");
        existingRegister.setStatus(RegisterStateEnum.PROCESSING_COMPLETE.toString());
        
        when(messageRegisterDao.saveIfNotExist(any(MessageRegister.class)))
            .thenThrow(ConditionalCheckFailedException.builder().build());
        when(messageRegisterDao.findOne(any(MessageRegister.class)))
            .thenReturn(Optional.of(existingRegister));
        
        RegisterCreateResponse response = uut.createMessageRegister(request);
        
        assertNotNull(response);
        assertEquals(RegisterCreateResponseEnum.DUPLICATE, response.getResponse());
    }

    @Test
    void createMessageRegister_returnsRetryWhenProcessingActive() {
        RegisterRequest request = new RegisterRequest();
        request.setKey("test-key");
        request.setTtl(300);
        
        MessageRegister existingRegister = new MessageRegister("test-key");
        existingRegister.setStatus(RegisterStateEnum.PROCESSING.toString());
        existingRegister.setExpirationTime(new Date(System.currentTimeMillis() + 100000));
        
        when(messageRegisterDao.saveIfNotExist(any(MessageRegister.class)))
            .thenThrow(ConditionalCheckFailedException.builder().build());
        when(messageRegisterDao.findOne(any(MessageRegister.class)))
            .thenReturn(Optional.of(existingRegister));
        
        RegisterCreateResponse response = uut.createMessageRegister(request);
        
        assertNotNull(response);
        assertEquals(RegisterCreateResponseEnum.RETRY, response.getResponse());
    }

    @Test
    void createMessageRegister_deletesExpiredAndCreatesNew() {
        RegisterRequest request = new RegisterRequest();
        request.setKey("test-key");
        request.setTtl(300);
        
        MessageRegister existingRegister = new MessageRegister("test-key");
        existingRegister.setStatus(RegisterStateEnum.PROCESSING.toString());
        existingRegister.setExpirationTime(new Date(System.currentTimeMillis() - 100000));
        
        when(messageRegisterDao.saveIfNotExist(any(MessageRegister.class)))
            .thenThrow(ConditionalCheckFailedException.builder().build())
            .thenReturn(new MessageRegister("test-key"));
        when(messageRegisterDao.findOne(any(MessageRegister.class)))
            .thenReturn(Optional.of(existingRegister));
        doNothing().when(messageRegisterDao).delete(any(MessageRegister.class));
        
        RegisterCreateResponse response = uut.createMessageRegister(request);
        
        assertNotNull(response);
        assertEquals(RegisterCreateResponseEnum.CREATED, response.getResponse());
        verify(messageRegisterDao).delete(any(MessageRegister.class));
    }

    @Test
    void updateMessageRegister_updatesProcessingToComplete() {
        RegisterRequest request = new RegisterRequest();
        request.setKey("test-key");
        request.setTtl(300);
        
        MessageRegister existingRegister = new MessageRegister("test-key");
        existingRegister.setStatus(RegisterStateEnum.PROCESSING.toString());
        
        List<MessageRegister> registers = List.of(existingRegister);
        when(messageRegisterDao.findMessageRegister(anyString())).thenReturn(registers);
        when(messageRegisterDao.save(any(MessageRegister.class))).thenReturn(existingRegister);
        
        RegisterUpdateResponse response = uut.updateMessageRegister(request);
        
        assertNotNull(response);
        assertEquals(RegisterUpdateResponseEnum.UPDATED, response.getResponse());
        verify(messageRegisterDao).save(any(MessageRegister.class));
    }

    @Test
    void updateMessageRegister_returnsDuplicateWhenAlreadyComplete() {
        RegisterRequest request = new RegisterRequest();
        request.setKey("test-key");
        request.setTtl(300);
        
        MessageRegister existingRegister = new MessageRegister("test-key");
        existingRegister.setStatus(RegisterStateEnum.PROCESSING_COMPLETE.toString());
        
        List<MessageRegister> registers = List.of(existingRegister);
        when(messageRegisterDao.findMessageRegister(anyString())).thenReturn(registers);
        
        RegisterUpdateResponse response = uut.updateMessageRegister(request);
        
        assertNotNull(response);
        assertEquals(RegisterUpdateResponseEnum.DUPLICATE, response.getResponse());
    }

    @Test
    void updateMessageRegister_throwsOnUnknownState() {
        RegisterRequest request = new RegisterRequest();
        request.setKey("test-key");
        request.setTtl(300);
        
        MessageRegister existingRegister = new MessageRegister("test-key");
        existingRegister.setStatus("UNKNOWN_STATE");
        
        List<MessageRegister> registers = List.of(existingRegister);
        when(messageRegisterDao.findMessageRegister(anyString())).thenReturn(registers);
        
        assertThrows(RuntimeException.class, () -> {
            uut.updateMessageRegister(request);
        });
    }

    @Test
    void updateMessageRegister_handlesInconsistentState() {
        RegisterRequest request = new RegisterRequest();
        request.setKey("test-key");
        request.setTtl(300);
        
        List<MessageRegister> emptyRegisters = new ArrayList<>();
        when(messageRegisterDao.findMessageRegister(anyString())).thenReturn(emptyRegisters);
        when(messageRegisterDao.save(any(MessageRegister.class))).thenReturn(new MessageRegister("test-key"));
        
        RegisterUpdateResponse response = uut.updateMessageRegister(request);
        
        assertNotNull(response);
        assertEquals(RegisterUpdateResponseEnum.INCONSISTENT, response.getResponse());
        verify(messageRegisterDao).save(any(MessageRegister.class));
    }

    @Test
    void updateMessageRegister_handlesNullList() {
        RegisterRequest request = new RegisterRequest();
        request.setKey("test-key");
        request.setTtl(300);
        
        when(messageRegisterDao.findMessageRegister(anyString())).thenReturn(null);
        when(messageRegisterDao.save(any(MessageRegister.class))).thenReturn(new MessageRegister("test-key"));
        
        RegisterUpdateResponse response = uut.updateMessageRegister(request);
        
        assertNotNull(response);
        assertEquals(RegisterUpdateResponseEnum.INCONSISTENT, response.getResponse());
        verify(messageRegisterDao).save(any(MessageRegister.class));
    }

    @Test
    void deleteMessageRegister_deletesSuccessfully() {
        MessageRegister messageRegister = new MessageRegister("test-key");
        doNothing().when(messageRegisterDao).delete(any(MessageRegister.class));
        
        assertDoesNotThrow(() -> {
            uut.deleteMessageRegister(messageRegister);
        });
        
        verify(messageRegisterDao).delete(messageRegister);
    }

    @Test
    void deleteAllMessageRegisters_deletesAllSuccessfully() {
        doNothing().when(messageRegisterDao).deleteAll();
        
        assertDoesNotThrow(() -> {
            uut.deleteAllMessageRegisters();
        });
        
        verify(messageRegisterDao).deleteAll();
    }
}
