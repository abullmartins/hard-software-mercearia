package br.com.hardsoftware.mercearia.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordUtilTest {

    @Test
    void hashNuncaEIgualASenhaOriginal() {
        String hash = PasswordUtil.hash("minhaSenha123");
        assertNotEquals("minhaSenha123", hash);
    }

    @Test
    void confereAceitaSenhaCorreta() {
        String hash = PasswordUtil.hash("minhaSenha123");
        assertTrue(PasswordUtil.confere("minhaSenha123", hash));
    }

    @Test
    void confereRejeitaSenhaErrada() {
        String hash = PasswordUtil.hash("minhaSenha123");
        assertFalse(PasswordUtil.confere("senhaErrada", hash));
    }
}
