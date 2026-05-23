package com.street.pong.model;

import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.Test;

public class CpfTest {

    @Test
    public void testeCpf() {
        Cpf build = new Cpf("11085139999");
        SoftAssertions.assertSoftly(s -> {
            s.assertThat(build).isNotNull();
            s.assertThat(build.getNumero()).isEqualTo("11085139999");
        });
    }

    @Test(expectedExceptions = RuntimeException.class,
            expectedExceptionsMessageRegExp = "Cpf sem digitos")
    public void testCpfSemDigitos() {
        new Cpf(null);
    }
}
