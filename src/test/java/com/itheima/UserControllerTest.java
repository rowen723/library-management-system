package com.itheima;

import com.itheima.controller.UserController;
import com.itheima.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {
    @Mock
    private UserService userService;
    @InjectMocks
    private UserController userController;
    @TempDir
    private Path tempDir;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(userController, "uploadDir", tempDir.toString());
    }

    @Test
    void rejectFakeImage() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "avatar.png", "image/png", "not a real image".getBytes(StandardCharsets.UTF_8));

        assertThrows(IllegalArgumentException.class, () -> userController.uploadAvatar(1, file));
        verifyNoInteractions(userService);
    }

    @Test
    void rejectImageOver4096Pixels() throws IOException {
        BufferedImage image = new BufferedImage(4097, 1, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(image, "png", output);
        MockMultipartFile file = new MockMultipartFile(
                "file", "large.png", "image/png", output.toByteArray());

        assertThrows(IllegalArgumentException.class, () -> userController.uploadAvatar(1, file));
        verifyNoInteractions(userService);
    }
}
