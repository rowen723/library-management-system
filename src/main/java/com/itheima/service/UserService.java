package com.itheima.service;

import com.itheima.mapper.UserMapper;
import com.itheima.pojo.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;

@Service
public class UserService {
    @Autowired
    private UserMapper userMapper;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public Integer register(User user) {
        checkUser(user);
        if (userMapper.findByUsername(user.getUsername()) != null) {
            throw new IllegalArgumentException("用户名已经存在");
        }
        user.setPassword(encoder.encode(user.getPassword()));
        userMapper.insert(user);
        return user.getId();
    }

    public User login(User input) {
        checkUser(input);
        User user = userMapper.findByUsername(input.getUsername());
        if (user == null || !encoder.matches(input.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        user.setPassword(null);
        return user;
    }

    private void checkUser(User user) {
        String name = user.getUsername();
        if (name == null || name.isBlank() || name.trim().length() < 2 || name.trim().length() > 20) {
            throw new IllegalArgumentException("用户名长度应为2到20个字符");
        }
        user.setUsername(name.trim());
        String password = user.getPassword();
        // BCrypt 的输入最多按 72 字节处理，超出时直接拒绝，避免密码被截断。
        if (password == null || password.isBlank() || password.length() < 6 || password.length() > 60
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("密码应为6到60个字符，且不超过72字节");
        }
    }

    public User getUserInfo(Integer id) {
        User user = userMapper.findById(id);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        return user;
    }

    public void updateAvatar(Integer userId, String avatar) {
        if (userMapper.updateAvatar(userId, avatar) == 0) {
            throw new IllegalArgumentException("用户不存在，头像修改失败");
        }
    }
}
