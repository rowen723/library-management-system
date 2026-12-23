package com.itheima;

import com.itheima.mapper.UserMapper;
import com.itheima.pojo.User;
import com.itheima.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    private UserMapper userMapper;
    @InjectMocks
    private UserService userService;

    private User reader() {
        User user = new User();
        user.setUsername("xiaolin");
        user.setPassword("reader123");
        return user;
    }

    @Test
    void registerAndLogin() {
        User saved = reader();
        userService.register(saved);
        verify(userMapper).insert(saved);
        assertNotEquals("reader123", saved.getPassword());
        assertTrue(new BCryptPasswordEncoder().matches("reader123", saved.getPassword()));

        when(userMapper.findByUsername("xiaolin")).thenReturn(saved);
        User user = userService.login(reader());
        assertEquals("xiaolin", user.getUsername());
        assertNull(user.getPassword());
    }

    @Test
    void existingName() {
        when(userMapper.findByUsername("xiaolin")).thenReturn(reader());
        assertThrows(IllegalArgumentException.class, () -> userService.register(reader()));
        verify(userMapper, never()).insert(any());
    }

    @Test
    void shortPassword() {
        User user = reader();
        user.setPassword("123");
        assertThrows(IllegalArgumentException.class, () -> userService.register(user));
        verifyNoInteractions(userMapper);
    }

    @Test
    void wrongPassword() {
        User saved = reader();
        saved.setPassword(new BCryptPasswordEncoder().encode("oldPassword"));
        when(userMapper.findByUsername("xiaolin")).thenReturn(saved);
        assertThrows(IllegalArgumentException.class, () -> userService.login(reader()));
    }

    @Test
    void getUserInfo() {
        User saved = reader();
        saved.setId(1);
        when(userMapper.findById(1)).thenReturn(saved);

        assertEquals("xiaolin", userService.getUserInfo(1).getUsername());
    }

    @Test
    void missingUserInfo() {
        when(userMapper.findById(99)).thenReturn(null);
        assertThrows(IllegalArgumentException.class, () -> userService.getUserInfo(99));
    }

    @Test
    void updateAvatar() {
        when(userMapper.updateAvatar(1, "/uploads/avatars/test.png")).thenReturn(1);

        userService.updateAvatar(1, "/uploads/avatars/test.png");
        verify(userMapper).updateAvatar(1, "/uploads/avatars/test.png");
    }

    @Test
    void passwordOver72Utf8Bytes() {
        User user = reader();
        user.setPassword("密".repeat(25)); // 25 个汉字按 UTF-8 编码后超过 72 字节

        assertThrows(IllegalArgumentException.class, () -> userService.register(user));
        verifyNoInteractions(userMapper);
    }
}
