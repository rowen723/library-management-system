package com.itheima.controller;

import com.itheima.common.Result;
import com.itheima.pojo.User;
import com.itheima.service.UserService;
import com.itheima.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.UUID;

@RestController
public class UserController {
    @Autowired
    private UserService userService;
    @Value("${app.upload-dir}")
    private String uploadDir;

    @PostMapping("/register")
    public Result<Integer> register(@RequestBody User user) {
        return Result.success(userService.register(user));
    }

    @PostMapping("/login")
    public Result<String> login(@RequestBody User user) {
        User loginUser = userService.login(user);
        return Result.success(JwtUtils.generateJwt(loginUser.getId()));
    }

    @GetMapping("/user/info")
    public Result<User> getUserInfo(@RequestAttribute("userId") Integer userId) {
        return Result.success(userService.getUserInfo(userId));
    }

    @PostMapping("/user/avatar")
    public Result<String> uploadAvatar(@RequestAttribute("userId") Integer userId,
                                       @RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("请选择头像");
        }
        Path dir = Path.of(uploadDir, "avatars").toAbsolutePath();
        Files.createDirectories(dir);
        String fileName = UUID.randomUUID() + getExtension(file);
        Path target = dir.resolve(fileName);
        String url = "/uploads/avatars/" + fileName;
        try {
            file.transferTo(target);
            userService.updateAvatar(userId, url);
        } catch (IOException | RuntimeException e) {
            Files.deleteIfExists(target);
            throw e;
        }
        return Result.success(url);
    }

    // 根据图片内容判断格式，不能只看文件名
    private String getExtension(MultipartFile file) {
        try (ImageInputStream in = ImageIO.createImageInputStream(file.getInputStream())) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(in);
            if (readers.hasNext()) {
                ImageReader reader = readers.next();
                try {
                    reader.setInput(in);
                    String type = reader.getFormatName();
                    if (reader.getWidth(0) > 4096 || reader.getHeight(0) > 4096) {
                        throw new IllegalArgumentException("头像宽高不能超过4096像素");
                    }
                    if ("JPEG".equalsIgnoreCase(type) || "PNG".equalsIgnoreCase(type)) {
                        reader.read(0);
                        return "PNG".equalsIgnoreCase(type) ? ".png" : ".jpg";
                    }
                } finally {
                    reader.dispose();
                }
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("图片无法读取");
        }
        throw new IllegalArgumentException("请上传JPG或PNG图片");
    }
}
