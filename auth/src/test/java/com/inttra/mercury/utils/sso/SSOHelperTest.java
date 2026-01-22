package com.inttra.mercury.utils.sso;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static com.inttra.mercury.utils.sso.Constants.COOKIE_DOMAIN;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_DOMAIN_E2OPEN;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_EXPIRY_IN_SECONDS;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_NAME_DOMAIN_SWITCH;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_NAME_SCOPE;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_NAME_TOKEN;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_PATH;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("SSOHelper Tests")
class SSOHelperTest {

    @Nested
    @DisplayName("getTokenCookie Tests")
    class GetTokenCookieTests {

        @Test
        @DisplayName("should create token cookie with E2OPEN domain when domainSwitchFlag is true")
        void shouldCreateTokenCookieWithE2OpenDomainWhenFlagIsTrue() {
            // Given
            String tokenString = "test-token-12345";
            boolean domainSwitchFlag = true;

            // When
            Cookie cookie = SSOHelper.getTokenCookie(tokenString, domainSwitchFlag);

            // Then
            assertThat(cookie).isNotNull();
            assertThat(cookie.getName()).isEqualTo(COOKIE_NAME_TOKEN);
            assertThat(cookie.getValue()).isEqualTo(tokenString);
            assertThat(cookie.getDomain()).isEqualTo(COOKIE_DOMAIN_E2OPEN);
            assertThat(cookie.getPath()).isEqualTo(COOKIE_PATH);
            assertThat(cookie.getMaxAge()).isEqualTo(COOKIE_EXPIRY_IN_SECONDS);
            assertThat(cookie.getVersion()).isEqualTo(0);
        }

        @Test
        @DisplayName("should create token cookie with INTTRA domain when domainSwitchFlag is false")
        void shouldCreateTokenCookieWithIntraDomainWhenFlagIsFalse() {
            // Given
            String tokenString = "test-token-67890";
            boolean domainSwitchFlag = false;

            // When
            Cookie cookie = SSOHelper.getTokenCookie(tokenString, domainSwitchFlag);

            // Then
            assertThat(cookie).isNotNull();
            assertThat(cookie.getName()).isEqualTo(COOKIE_NAME_TOKEN);
            assertThat(cookie.getValue()).isEqualTo(tokenString);
            assertThat(cookie.getDomain()).isEqualTo(COOKIE_DOMAIN);
            assertThat(cookie.getPath()).isEqualTo(COOKIE_PATH);
            assertThat(cookie.getMaxAge()).isEqualTo(COOKIE_EXPIRY_IN_SECONDS);
            assertThat(cookie.getVersion()).isEqualTo(0);
        }

        @Test
        @DisplayName("should create token cookie with empty string token")
        void shouldCreateTokenCookieWithEmptyString() {
            // Given
            String tokenString = "";
            boolean domainSwitchFlag = false;

            // When
            Cookie cookie = SSOHelper.getTokenCookie(tokenString, domainSwitchFlag);

            // Then
            assertThat(cookie).isNotNull();
            assertThat(cookie.getName()).isEqualTo(COOKIE_NAME_TOKEN);
            assertThat(cookie.getValue()).isEqualTo(tokenString);
            assertThat(cookie.getDomain()).isEqualTo(COOKIE_DOMAIN);
        }

        @Test
        @DisplayName("should create token cookie with special characters in token")
        void shouldCreateTokenCookieWithSpecialCharacters() {
            // Given
            String tokenString = "token-with-special-chars!@#$%";
            boolean domainSwitchFlag = true;

            // When
            Cookie cookie = SSOHelper.getTokenCookie(tokenString, domainSwitchFlag);

            // Then
            assertThat(cookie).isNotNull();
            assertThat(cookie.getValue()).isEqualTo(tokenString);
        }
    }

    @Nested
    @DisplayName("getScopeCookie Tests")
    class GetScopeCookieTests {

        @Test
        @DisplayName("should create scope cookie with E2OPEN domain when domainSwitchFlag is true")
        void shouldCreateScopeCookieWithE2OpenDomainWhenFlagIsTrue() {
            // Given
            String scope = "read write";
            boolean domainSwitchFlag = true;

            // When
            Cookie cookie = SSOHelper.getScopeCookie(scope, domainSwitchFlag);

            // Then
            assertThat(cookie).isNotNull();
            assertThat(cookie.getName()).isEqualTo(COOKIE_NAME_SCOPE);
            assertThat(cookie.getValue()).isEqualTo(" " + scope + " ");
            assertThat(cookie.getDomain()).isEqualTo(COOKIE_DOMAIN_E2OPEN);
            assertThat(cookie.getPath()).isEqualTo(COOKIE_PATH);
            assertThat(cookie.getMaxAge()).isEqualTo(COOKIE_EXPIRY_IN_SECONDS);
            assertThat(cookie.getVersion()).isEqualTo(0);
        }

        @Test
        @DisplayName("should create scope cookie with INTTRA domain when domainSwitchFlag is false")
        void shouldCreateScopeCookieWithIntraDomainWhenFlagIsFalse() {
            // Given
            String scope = "admin";
            boolean domainSwitchFlag = false;

            // When
            Cookie cookie = SSOHelper.getScopeCookie(scope, domainSwitchFlag);

            // Then
            assertThat(cookie).isNotNull();
            assertThat(cookie.getName()).isEqualTo(COOKIE_NAME_SCOPE);
            assertThat(cookie.getValue()).isEqualTo(" " + scope + " ");
            assertThat(cookie.getDomain()).isEqualTo(COOKIE_DOMAIN);
            assertThat(cookie.getPath()).isEqualTo(COOKIE_PATH);
            assertThat(cookie.getMaxAge()).isEqualTo(COOKIE_EXPIRY_IN_SECONDS);
            assertThat(cookie.getVersion()).isEqualTo(0);
        }

        @Test
        @DisplayName("should add leading and trailing spaces to scope value")
        void shouldAddLeadingAndTrailingSpacesToScopeValue() {
            // Given
            String scope = "user";
            boolean domainSwitchFlag = false;

            // When
            Cookie cookie = SSOHelper.getScopeCookie(scope, domainSwitchFlag);

            // Then
            assertThat(cookie.getValue()).startsWith(" ");
            assertThat(cookie.getValue()).endsWith(" ");
            assertThat(cookie.getValue()).isEqualTo(" user ");
        }

        @Test
        @DisplayName("should create scope cookie with empty scope")
        void shouldCreateScopeCookieWithEmptyScope() {
            // Given
            String scope = "";
            boolean domainSwitchFlag = true;

            // When
            Cookie cookie = SSOHelper.getScopeCookie(scope, domainSwitchFlag);

            // Then
            assertThat(cookie).isNotNull();
            assertThat(cookie.getValue()).isEqualTo("  "); // Two spaces
        }

        @Test
        @DisplayName("should create scope cookie with multiple scopes")
        void shouldCreateScopeCookieWithMultipleScopes() {
            // Given
            String scope = "read write delete admin";
            boolean domainSwitchFlag = false;

            // When
            Cookie cookie = SSOHelper.getScopeCookie(scope, domainSwitchFlag);

            // Then
            assertThat(cookie.getValue()).isEqualTo(" " + scope + " ");
            assertThat(cookie.getValue()).contains("read write delete admin");
        }
    }

    @Nested
    @DisplayName("getDomainSwitchCookie Tests")
    class GetDomainSwitchCookieTests {

        @Test
        @DisplayName("should create domain switch cookie with E2OPEN domain when domainSwitchFlag is true")
        void shouldCreateDomainSwitchCookieWithE2OpenDomainWhenFlagIsTrue() {
            // Given
            boolean domainSwitchFlag = true;

            // When
            Cookie cookie = SSOHelper.getDomainSwitchCookie(domainSwitchFlag);

            // Then
            assertThat(cookie).isNotNull();
            assertThat(cookie.getName()).isEqualTo(COOKIE_NAME_DOMAIN_SWITCH);
            assertThat(cookie.getValue()).isEqualTo("true");
            assertThat(cookie.getDomain()).isEqualTo(COOKIE_DOMAIN_E2OPEN);
            assertThat(cookie.getPath()).isEqualTo(COOKIE_PATH);
            assertThat(cookie.getMaxAge()).isEqualTo(COOKIE_EXPIRY_IN_SECONDS);
            assertThat(cookie.getVersion()).isEqualTo(0);
        }

        @Test
        @DisplayName("should create domain switch cookie with INTTRA domain when domainSwitchFlag is false")
        void shouldCreateDomainSwitchCookieWithIntraDomainWhenFlagIsFalse() {
            // Given
            boolean domainSwitchFlag = false;

            // When
            Cookie cookie = SSOHelper.getDomainSwitchCookie(domainSwitchFlag);

            // Then
            assertThat(cookie).isNotNull();
            assertThat(cookie.getName()).isEqualTo(COOKIE_NAME_DOMAIN_SWITCH);
            assertThat(cookie.getValue()).isEqualTo("false");
            assertThat(cookie.getDomain()).isEqualTo(COOKIE_DOMAIN);
            assertThat(cookie.getPath()).isEqualTo(COOKIE_PATH);
            assertThat(cookie.getMaxAge()).isEqualTo(COOKIE_EXPIRY_IN_SECONDS);
            assertThat(cookie.getVersion()).isEqualTo(0);
        }

        @Test
        @DisplayName("should set cookie value as string representation of boolean")
        void shouldSetCookieValueAsStringRepresentationOfBoolean() {
            // When
            Cookie cookieTrue = SSOHelper.getDomainSwitchCookie(true);
            Cookie cookieFalse = SSOHelper.getDomainSwitchCookie(false);

            // Then
            assertThat(cookieTrue.getValue()).isEqualTo(String.valueOf(true));
            assertThat(cookieFalse.getValue()).isEqualTo(String.valueOf(false));
        }
    }

    @Nested
    @DisplayName("getDomainSwitchCookieOldDomain Tests")
    class GetDomainSwitchCookieOldDomainTests {

        @Test
        @DisplayName("should create domain switch cookie with old INTTRA domain when domainSwitchFlag is true")
        void shouldCreateDomainSwitchCookieWithOldDomainWhenFlagIsTrue() {
            // Given
            boolean domainSwitchFlag = true;

            // When
            Cookie cookie = SSOHelper.getDomainSwitchCookieOldDomain(domainSwitchFlag);

            // Then
            assertThat(cookie).isNotNull();
            assertThat(cookie.getName()).isEqualTo(COOKIE_NAME_DOMAIN_SWITCH);
            assertThat(cookie.getValue()).isEqualTo("true");
            assertThat(cookie.getDomain()).isEqualTo(COOKIE_DOMAIN); // Always old domain
            assertThat(cookie.getPath()).isEqualTo(COOKIE_PATH);
            assertThat(cookie.getMaxAge()).isEqualTo(COOKIE_EXPIRY_IN_SECONDS);
            assertThat(cookie.getVersion()).isEqualTo(0);
        }

        @Test
        @DisplayName("should create domain switch cookie with old INTTRA domain when domainSwitchFlag is false")
        void shouldCreateDomainSwitchCookieWithOldDomainWhenFlagIsFalse() {
            // Given
            boolean domainSwitchFlag = false;

            // When
            Cookie cookie = SSOHelper.getDomainSwitchCookieOldDomain(domainSwitchFlag);

            // Then
            assertThat(cookie).isNotNull();
            assertThat(cookie.getName()).isEqualTo(COOKIE_NAME_DOMAIN_SWITCH);
            assertThat(cookie.getValue()).isEqualTo("false");
            assertThat(cookie.getDomain()).isEqualTo(COOKIE_DOMAIN); // Always old domain
            assertThat(cookie.getPath()).isEqualTo(COOKIE_PATH);
            assertThat(cookie.getMaxAge()).isEqualTo(COOKIE_EXPIRY_IN_SECONDS);
            assertThat(cookie.getVersion()).isEqualTo(0);
        }

        @Test
        @DisplayName("should always use old domain regardless of domainSwitchFlag value")
        void shouldAlwaysUseOldDomainRegardlessOfFlag() {
            // When
            Cookie cookieTrue = SSOHelper.getDomainSwitchCookieOldDomain(true);
            Cookie cookieFalse = SSOHelper.getDomainSwitchCookieOldDomain(false);

            // Then
            assertThat(cookieTrue.getDomain()).isEqualTo(COOKIE_DOMAIN);
            assertThat(cookieFalse.getDomain()).isEqualTo(COOKIE_DOMAIN);
            assertThat(cookieTrue.getDomain()).isNotEqualTo(COOKIE_DOMAIN_E2OPEN);
            assertThat(cookieFalse.getDomain()).isNotEqualTo(COOKIE_DOMAIN_E2OPEN);
        }

        @Test
        @DisplayName("should set cookie value as string representation of boolean")
        void shouldSetCookieValueAsStringRepresentationOfBoolean() {
            // When
            Cookie cookieTrue = SSOHelper.getDomainSwitchCookieOldDomain(true);
            Cookie cookieFalse = SSOHelper.getDomainSwitchCookieOldDomain(false);

            // Then
            assertThat(cookieTrue.getValue()).isEqualTo(String.valueOf(true));
            assertThat(cookieFalse.getValue()).isEqualTo(String.valueOf(false));
        }
    }
}
