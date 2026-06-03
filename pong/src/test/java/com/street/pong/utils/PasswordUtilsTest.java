package com.street.pong.utils;

import org.testng.annotations.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class PasswordUtilsTest {

    @Test
    public void encode() {
        String hash = PasswordUtils.encode("Teste@123");
        assertThat(hash).startsWith("$2a$10$");
        assertThat(PasswordUtils.matches("Teste@123", hash)).isTrue();
    }

    @Test
    public void matches() {
        String hash1 = PasswordUtils.encode("Teste@123");
        String hash2 = PasswordUtils.encode("Teste@123");
        assertThat(hash1).isNotEqualTo(hash2);
        assertThat(PasswordUtils.matches("Teste@123", hash1)).isTrue();
        assertThat(PasswordUtils.matches("Teste@123", hash2)).isTrue();
        assertThat(PasswordUtils.matches("SenhaErrada", hash1)).isFalse();
    }

}