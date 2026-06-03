package com.street.pong.config.exception;

import org.testng.annotations.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class ExceptionCodeTest {

    @Test
    public void values() {
        assertThat(ExceptionCode.values()).hasSize(15);
    }
}
