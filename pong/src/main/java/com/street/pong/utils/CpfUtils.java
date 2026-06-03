package com.street.pong.utils;

import com.street.pong.exception.ClasseAssistenteException;

public class CpfUtils {

    private CpfUtils() {
        throw new ClasseAssistenteException();
    }

    public static String limpaCPF(String cpf) {
        return cpf.replace(".", "").replace("-", "");
    }

}
