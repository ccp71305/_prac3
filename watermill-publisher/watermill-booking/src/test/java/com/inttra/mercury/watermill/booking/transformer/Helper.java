package com.inttra.mercury.watermill.booking.transformer;

import java.net.URI;
import java.nio.file.Paths;
import java.util.stream.Collectors;

public class Helper {
    public String getFileContents(String fileName) throws Exception {
        URI fileLocation = this.getClass().getClassLoader().getResource(fileName).toURI();
        return java.nio.file.Files.lines(Paths.get(fileLocation)).collect(
                Collectors.joining());
    }
}
