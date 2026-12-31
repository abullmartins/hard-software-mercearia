package br.com.hardsoftware.mercearia.conexao;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import org.junit.jupiter.api.Test;

class ConexaoTest {

    @Test
    void deveConectarAoBancoLocal() throws Exception {
        try (Connection con = Conexao.getDataSource().getConnection()) {
            assertNotNull(con);
            assertTrue(con.isValid(2));
        }
    }
}
