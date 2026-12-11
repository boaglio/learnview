package com.learnview;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.learnview.load.FileUtil;

class LearnViewApplicationTests {

    @Test
    void testReadTmpFile(@TempDir Path tmpDir) throws IOException {

        Path file = tmpDir.resolve("test-file.txt");
        Files.write(file, List.of("1st line", "2nd line"), StandardCharsets.UTF_8);

        String fileTest = FileUtil.convertFile2String(file.toString());

        assertThat(fileTest).isEqualTo("1st line\n2nd line");
    }

}
