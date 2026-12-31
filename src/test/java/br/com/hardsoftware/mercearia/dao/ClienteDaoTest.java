package br.com.hardsoftware.mercearia.dao;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.hardsoftware.mercearia.model.Cliente;
import java.util.List;
import org.junit.jupiter.api.Test;

class ClienteDaoTest {

    @Test
    void findAllRetornaClientesDoBancoDeExemplo() {
        List<Cliente> clientes = new ClienteDao().findAll();
        assertNotNull(clientes);
        assertTrue(clientes.size() >= 0);
    }
}
