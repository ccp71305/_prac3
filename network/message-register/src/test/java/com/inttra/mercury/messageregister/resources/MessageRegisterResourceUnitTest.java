//package com.inttra.mercury.messageregister.resources;
//
//import com.inttra.mercury.messageRegister.model.MessageRegister;
//import com.inttra.mercury.messageRegister.model.RegisterCreateResponse;
//import com.inttra.mercury.messageRegister.model.RegisterCreateResponseEnum;
//import com.inttra.mercury.messageRegister.model.RegisterRequest;
//import com.inttra.mercury.messageRegister.model.RegisterUpdateResponse;
//import com.inttra.mercury.messageRegister.model.RegisterUpdateResponseEnum;
//import com.inttra.mercury.messageRegister.service.MessageRegisterService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.junit.jupiter.params.ParameterizedTest;
//import org.junit.jupiter.params.provider.ValueSource;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//public class MessageRegisterResourceUnitTest {
//
//    @Mock
//    private MessageRegisterService messageRegisterService;
//
//    private com.inttra.mercury.messageRegister.resources.MessageRegisterResource uut;
//
//    @BeforeEach
//    void setUp() {
//        uut = new com.inttra.mercury.messageRegister.resources.MessageRegisterResource(messageRegisterService);
//    }
//
//    @Test
//    void toString_doesNotThrow() {
//        assertDoesNotThrow(() -> String.valueOf(uut));
//    }
//
//    @Test
//    void registerCreate_returnsCreateResponse() {
//        RegisterRequest request = new RegisterRequest();
//        request.setKey("test-key");
//        request.setTtl(300);
//
//        RegisterCreateResponse expectedResponse = new RegisterCreateResponse(RegisterCreateResponseEnum.CREATED);
//        when(messageRegisterService.createMessageRegister(any(RegisterRequest.class))).thenReturn(expectedResponse);
//
//        RegisterCreateResponse result = uut.registerCreate(request);
//
//        assertNotNull(result);
//        assertEquals(expectedResponse, result);
//        verify(messageRegisterService).createMessageRegister(request);
//    }
//
//    @Test
//    void registerCreate_handlesException() {
//        RegisterRequest request = new RegisterRequest();
//        request.setKey("test-key");
//        request.setTtl(300);
//
//        when(messageRegisterService.createMessageRegister(any(RegisterRequest.class)))
//            .thenThrow(new RuntimeException("Test exception"));
//
//        assertThrows(RuntimeException.class, () -> {
//            uut.registerCreate(request);
//        });
//
//        verify(messageRegisterService).createMessageRegister(request);
//    }
//
//    @Test
//    void registerUpdate_returnsUpdateResponse() {
//        RegisterRequest request = new RegisterRequest();
//        request.setKey("test-key");
//        request.setTtl(300);
//
//        RegisterUpdateResponse expectedResponse = new RegisterUpdateResponse(RegisterUpdateResponseEnum.UPDATED);
//        when(messageRegisterService.updateMessageRegister(any(RegisterRequest.class))).thenReturn(expectedResponse);
//
//        RegisterUpdateResponse result = uut.registerUpdate(request);
//
//        assertNotNull(result);
//        assertEquals(expectedResponse, result);
//        verify(messageRegisterService).updateMessageRegister(request);
//    }
//
//    @Test
//    void deleteRegister_deletesSuccessfully() {
//        String key = "test-key";
//        doNothing().when(messageRegisterService).deleteMessageRegister(any(MessageRegister.class));
//
//        assertDoesNotThrow(() -> {
//            uut.deleteRegister(key);
//        });
//
//        verify(messageRegisterService).deleteMessageRegister(any(MessageRegister.class));
//    }
//
//    @ParameterizedTest
//    @ValueSource(strings = { "test", "valid-key" })
//    void deleteRegister_stringBranch(String val) {
//        doNothing().when(messageRegisterService).deleteMessageRegister(any(MessageRegister.class));
//
//        assertDoesNotThrow(() -> {
//            uut.deleteRegister(val);
//        });
//
//        verify(messageRegisterService).deleteMessageRegister(any(MessageRegister.class));
//    }
//
//    @Test
//    void deleteAllRegister_deletesAllSuccessfully() {
//        doNothing().when(messageRegisterService).deleteAllMessageRegisters();
//
//        assertDoesNotThrow(() -> {
//            uut.deleteAllRegister();
//        });
//
//        verify(messageRegisterService).deleteAllMessageRegisters();
//    }
//}
