package com.learnview.load;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FileUtil {

    private static final Logger log = LoggerFactory.getLogger(FileUtil.class);

    private FileUtil() {
    }

    public static String convertFile2String(String filepath) {
        try {
            return String.join("\n", Files.readAllLines(Path.of(filepath)));
        } catch (IOException e) {
            log.info("Error reading file [{}]: {}", filepath, e.getMessage());
            return "";
        }
    }
}
