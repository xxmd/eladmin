package me.zhengjie.utils;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static me.zhengjie.utils.FileUtil.*;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FileUtilTest {

    @Test
    public void testToFile() throws IOException {
        byte[] content = "upload contents".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile upload = new MockMultipartFile("file", "example.txt", "text/plain", content);
        Path file = toFile(upload).toPath();
        try {
            assertTrue(Files.isRegularFile(file));
            assertEquals("txt", getExtensionName(file.getFileName().toString()));
            assertArrayEquals(content, Files.readAllBytes(file));
        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    public void testGetExtensionName() {
        assertEquals("foo", getExtensionName("foo"));
        assertEquals("exe", getExtensionName("bar.exe"));
    }

    @Test
    public void testGetFileNameNoEx() {
        assertEquals("foo", getFileNameNoEx("foo"));
        assertEquals("bar", getFileNameNoEx("bar.txt"));
    }

    @Test
    public void testGetSize() {
        String one = String.format("%.2f", 1.0);
        assertEquals("1000B", getSize(1000));
        assertEquals(one + "KB", getSize(1024));
        assertEquals(one + "MB", getSize(1048576));
        assertEquals(one + "GB", getSize(1073741824));
    }
}
