package com.inttra.mercury.security;

import lombok.extern.slf4j.Slf4j;
import org.mindrot.jbcrypt.BCrypt;

@Slf4j
public class CryptoLib {

    private static final int DEFAULT_LOG_ROUNDS = 10;
    private final int logRounds;

    public CryptoLib(int logRounds) {
        this.logRounds = logRounds;
    }

    public CryptoLib() {
        this.logRounds = DEFAULT_LOG_ROUNDS;
    }

    public String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(logRounds));
    }

    public boolean verifyHash(String password, String hash) {
        return BCrypt.checkpw(password, hash);
    }

}
