package com.inttra.mercury.user.persistence.mercury;

import com.inttra.mercury.auth.model.UserAttribute;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.internal.verification.VerificationModeFactory.times;

@RunWith(MockitoJUnitRunner.class)
public class UserDaoTest {
    private UserDao userDao;
    @Mock
    private UserReadOnlyMapper userReadOnlyMapper;
    @Mock
    private UserMapper userMapper;

    @Test
    public void shouldInvokeInsertUserAttributes() {
        userDao = new UserDao(userReadOnlyMapper, userMapper);
        UserAttribute userAttribute = UserAttribute.builder().userId(100)
                .legacyUser(false)
                .attributeTypeCode("Code")
                .build();
        userDao.insertOrUpdateUserAttribute(userAttribute);
        verify(userMapper, times(1)).getUserAttribute(100, false, "Code");
        verify(userMapper, times(1)).insertUserAttribute(any());
        verify(userMapper, times(0)).updateUserAttribute(any());
    }

    @Test
    public void shouldInvokeUpdateUserAttributes() {
        when(userMapper.getUserAttribute(100, false, "Code")).thenReturn(
                Arrays.asList(UserAttribute.builder().userId(100)
                        .legacyUser(false)
                        .attributeTypeCode("Code")
                        .value("false")
                        .build()));
        userDao = new UserDao(userReadOnlyMapper, userMapper);
        UserAttribute userAttribute = UserAttribute.builder().userId(100)
                .legacyUser(false)
                .attributeTypeCode("Code")
                .value("true")
                .build();
        userDao.insertOrUpdateUserAttribute(userAttribute);
        verify(userMapper, times(1)).getUserAttribute(100, false, "Code");
        verify(userMapper, times(0)).insertUserAttribute(any());
        verify(userMapper, times(1)).updateUserAttribute(any());
    }
}
