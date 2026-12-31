package br.com.hardsoftware.mercearia.dao;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Regra de acesso por situacao do funcionario (nao precisa de banco). */
class LoginDaoTest {

    @Test
    void funcionarioAtivoEntra() {
        assertTrue(LoginDao.podeEntrar("Ativo"));
        assertTrue(LoginDao.podeEntrar(" ativo "));
    }

    @Test
    void funcionarioInativoNaoEntra() {
        assertFalse(LoginDao.podeEntrar("Inativo"));
    }

    @Test
    void situacaoVaziaOuDesconhecidaNaoEntra() {
        assertFalse(LoginDao.podeEntrar(null));
        assertFalse(LoginDao.podeEntrar(""));
        assertFalse(LoginDao.podeEntrar("Afastado"));
    }
}
