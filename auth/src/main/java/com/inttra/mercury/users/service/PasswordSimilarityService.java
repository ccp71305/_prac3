package com.inttra.mercury.users.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.util.ResourceHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.similarity.JaccardSimilarity;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Password Similarity check service and extention to Jaccard Similarity impl.
 */
@Slf4j
public class PasswordSimilarityService extends JaccardSimilarity {
    private static double MIN_JACCARD_SIMILARITY_THRESHOLD = 0.5; // higher the number --> higher similar co-efficient
    private List<String> commonPasswords;
    @Inject
    public PasswordSimilarityService() {
        init();
    }

    /**
     * Set the common passwords to compare against,
     */
    private void init() {
        try {
            this.commonPasswords = Arrays.stream(ResourceHelper.getResourceAsString("security/commonlyusedpassword.txt").split(System.lineSeparator())).collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean validate(String password) {
        return this.validate(password, null);
    }

    public boolean validate(String password, User user) {
        if(user != null) {
            if(isSimilar(Strings.nullToEmpty(user.getFirstName()), password)
                || isSimilar(Strings.nullToEmpty(user.getSurName()), password)
                || isSimilar(Strings.nullToEmpty(user.getFirstName()) + Strings.nullToEmpty(user.getSurName()), password))  {
                log.warn("Provided password is similar to user info");
                return false;
            }
        }
        String matchedCommonPassword = this.commonPasswords.stream().filter(cmnPwd -> isSimilar(cmnPwd, password)).findFirst().orElse(null);
        if(!Strings.isNullOrEmpty(matchedCommonPassword)) {
            log.warn("Provided password is similar to common password " + matchedCommonPassword);
            return false;
        }

        return true;
    }

    private boolean isSimilar(CharSequence left, CharSequence right) {
        return this.apply(left, right) >= MIN_JACCARD_SIMILARITY_THRESHOLD;
    }
}
