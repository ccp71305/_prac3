package com.inttra.mercury.webbl.validation;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.webbl.model.WebBL;
import com.inttra.mercury.webbl.model.types.Channel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Only Getters and Adders
 */
@NoArgsConstructor
public class ValidationContext {

    private static final Logger logger = LoggerFactory.getLogger(ValidationContext.class);

    @Getter
    private InttraPrincipal actor;

    @Getter
    @Setter
    private WebBL webBL;

    @Getter
    private final List<ValidationRule> validationRules = new ArrayList<>();

    @Getter
    private final List<ValidationError> validationErrors = new ArrayList<>();

    @Getter
    private Channel channel;


    public void addValidationRule(ValidationRule validationRule) {
        validationRules.add(validationRule);
    }

    public void addAllValidationError(List<ValidationError> validationErrors) {
        this.validationErrors.addAll(validationErrors);
    }

    public void addValidationError(ValidationError validationError) {
        this.validationErrors.add(validationError);
    }

    public boolean hasValidationError() {
        return !this.validationErrors.isEmpty() && validationErrors.stream().filter(o -> o != null && o.getValidationType() != null).anyMatch(o -> o.getValidationType().equalsIgnoreCase(ValidationType.ERROR.getValidationType()));
    }

    public Locale getLocale() {
        if (actor instanceof User user) {
            String preferredLanguage = user.getPreferredLanguage();
            if (StringUtils.isNotBlank(preferredLanguage)) {
                // auth represents this as lang_country formatted string, e.g. fr_FR
                String[] parts = preferredLanguage.split("_", 2);
                if (parts.length == 1) {
                    return new Locale.Builder().setLanguage(parts[0]).build();
                } else {
                    return new Locale.Builder().setLanguage(parts[0]).setRegion(parts[1]).build();
                }
            } else {
                return Locale.getDefault();
            }
        } else {
            return Locale.getDefault();
        }
    }
}
