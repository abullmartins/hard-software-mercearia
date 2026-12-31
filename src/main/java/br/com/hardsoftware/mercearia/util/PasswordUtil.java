package br.com.hardsoftware.mercearia.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

    private PasswordUtil() {
    }

    public static String hash(String senhaPura) {
        return BCrypt.hashpw(senhaPura, BCrypt.gensalt(12));
    }

    public static boolean confere(String senhaPura, String hashArmazenado) {
        if (hashArmazenado == null || !hashArmazenado.startsWith("$2")) {
            return false;
        }
        return BCrypt.checkpw(senhaPura, hashArmazenado);
    }
}
