package com.inttra.mercury.messageregister.support;

import com.inttra.mercury.messageRegister.support.Expires;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

public class ExpiresUnitTest {

    @Test
    void expiresAttributeNameConstant_hasCorrectValue() {
        assertEquals("expirationTime", Expires.EXPIRES_ON_ATTRIBUTE_NAME);
    }

    @Test
    void expires_interfaceCanBeImplemented() {
        Expires implementation = new Expires() {
            @Override
            public Date getExpirationTime() {
                return new Date();
            }
        };
        
        assertNotNull(implementation);
        assertDoesNotThrow(() -> {
            var result = implementation.getExpirationTime();
        });
    }

    @Test
    void getExpirationTime_canReturnNull() {
        Expires implementation = new Expires() {
            @Override
            public Date getExpirationTime() {
                return null;
            }
        };
        
        assertDoesNotThrow(() -> {
            var result = implementation.getExpirationTime();
            assertNull(result);
        });
    }

    @Test
    void getExpirationTime_canReturnDate() {
        Date expectedDate = new Date();
        Expires implementation = new Expires() {
            @Override
            public Date getExpirationTime() {
                return expectedDate;
            }
        };
        
        assertDoesNotThrow(() -> {
            var result = implementation.getExpirationTime();
            assertNotNull(result);
            assertEquals(expectedDate, result);
        });
    }
}
