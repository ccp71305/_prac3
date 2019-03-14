package com.inttra.atlantida.clock;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Objects;
import java.util.Optional;

public class DeterministicClockProvider {
    private String file;

    public DeterministicClockProvider(String file) {
        this.file = Objects.requireNonNull(file, "file");
    }

    public synchronized Clock get() {
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(file), Charset.defaultCharset())) {
            Optional<String> timeString = reader.lines().findFirst();
            return timeString.map(Instant::parse)
                    .map(epoch -> Clock.fixed(epoch, ZoneOffset.UTC))
                    .orElseThrow(() -> new RuntimeException("Cannot read clock time from file."));
        } catch (FileNotFoundException ex) {
            throw new RuntimeException("Cannot find file for dynamic clock time.", ex);
        } catch (IOException ex) {
            throw new RuntimeException("Cannot read clock time from file.", ex);
        }
    }
}
