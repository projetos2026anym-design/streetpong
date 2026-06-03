package com.street.pong.utils;

import com.street.pong.exception.ClasseAssistenteException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordUtils {

    private PasswordUtils() {
        throw new ClasseAssistenteException();
    }

    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    public static String encode(String senha) {
        return ENCODER.encode(senha);
    }

    public static boolean matches(String senha, String hash) {
        return ENCODER.matches(senha, hash);
    }
}
