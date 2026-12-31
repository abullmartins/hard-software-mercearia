package br.com.hardsoftware.mercearia.control;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.hardsoftware.mercearia.model.Caixa;
import br.com.hardsoftware.mercearia.model.Funcionario;
import java.sql.SQLException;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Fechamento de caixa sem MySQL: o banco e trocado por um registro de mentira. */
class CaixaControleTest {

    /** Banco de mentira: guarda o que foi gravado e falha quando o teste pede. */
    private static class RegistroFalso implements CaixaControle.RegistroCaixa {
        double saldoAnterior = 100.0;
        boolean gravou = true;
        SQLException falhaAoLer;
        SQLException falhaAoGravar;
        Caixa gravado;

        @Override
        public double ultimoSaldo() throws SQLException {
            if (falhaAoLer != null) {
                throw falhaAoLer;
            }
            return saldoAnterior;
        }

        @Override
        public boolean gravar(Caixa c) throws SQLException {
            if (falhaAoGravar != null) {
                throw falhaAoGravar;
            }
            gravado = c;
            return gravou;
        }
    }

    private RegistroFalso registro;

    @BeforeEach
    void abreCaixa() {
        CaixaControle.abrirCaixa(new Funcionario());
        registro = new RegistroFalso();
    }

    @Test
    void fechaQuandoOBancoGrava() {
        assertTrue(CaixaControle.fecharCaixa(new ArrayList<>(), registro));
        assertEquals("Fechado", CaixaControle.getStatus());
        assertEquals(100.0, registro.gravado.getSaldo(), 0.001);
    }

    @Test
    void continuaAbertoQuandoOBancoRecusa() {
        registro.gravou = false;
        assertFalse(CaixaControle.fecharCaixa(new ArrayList<>(), registro));
        assertEquals("Aberto", CaixaControle.getStatus());
    }

    @Test
    void continuaAbertoQuandoAGravacaoFalha() {
        registro.falhaAoGravar = new SQLException("banco fora do ar (simulado)");
        assertFalse(CaixaControle.fecharCaixa(new ArrayList<>(), registro));
        assertEquals("Aberto", CaixaControle.getStatus());
    }

    @Test
    void naoGravaSaldoErradoQuandoNaoConsegueLerOAnterior() {
        registro.falhaAoLer = new SQLException("banco fora do ar (simulado)");
        assertFalse(CaixaControle.fecharCaixa(new ArrayList<>(), registro));
        assertEquals("Aberto", CaixaControle.getStatus());
        assertEquals(null, registro.gravado);
    }

    @Test
    void depoisDaFalhaDaParaTentarDeNovo() {
        registro.gravou = false;
        CaixaControle.fecharCaixa(new ArrayList<>(), registro);
        registro.gravou = true;
        assertTrue(CaixaControle.fecharCaixa(new ArrayList<>(), registro));
    }

    @Test
    void naoFechaDuasVezes() {
        CaixaControle.fecharCaixa(new ArrayList<>(), registro);
        registro.gravado = null;
        assertFalse(CaixaControle.fecharCaixa(new ArrayList<>(), registro));
        assertEquals(null, registro.gravado);
    }
}
