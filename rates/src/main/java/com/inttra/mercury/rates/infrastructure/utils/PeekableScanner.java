package com.inttra.mercury.rates.infrastructure.utils;

import java.util.Scanner;

public class PeekableScanner {
    private final Scanner scanner;
    private final Scanner peekingScanner;
    private String peekLine;

    public PeekableScanner(String source) {
        this.scanner = new Scanner(source);
        this.peekingScanner = new Scanner(source);
        this.peekLine = peekingScanner.hasNextLine() ? peekingScanner.nextLine() : null;
    }

    public boolean hasNextLine() {
        return scanner.hasNextLine();
    }

    public String nextLine() {
        peekLine = peekingScanner.hasNextLine() ? peekingScanner.nextLine() : null;
        return scanner.nextLine();
    }

    public String peekLine() {
        return peekLine;
    }
}

