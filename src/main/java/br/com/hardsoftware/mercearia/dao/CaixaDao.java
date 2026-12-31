/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package br.com.hardsoftware.mercearia.dao;

import br.com.hardsoftware.mercearia.conexao.Conexao;
import br.com.hardsoftware.mercearia.model.Caixa;
import br.com.hardsoftware.mercearia.model.Funcionario;
import br.com.hardsoftware.mercearia.model.Venda;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Calendar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author alyssonkelvim
 */
public class CaixaDao {

    private static final Logger LOG = LoggerFactory.getLogger(CaixaDao.class);

    /**
     * Saldo do ultimo caixa fechado (0 quando ainda nao houve nenhum).
     *
     * Propaga a falha do banco de proposito: antes ela virava saldo 0, e o fechamento seguinte
     * gravava um saldo errado como se a mercearia tivesse comecado do zero.
     */
    public static double getUltimoSaldo() throws SQLException {
        String sql = "SELECT * FROM tbfluxo order by cdFluxo desc limit 1";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql);
             ResultSet rs = stm.executeQuery()) {
            double retorno = 0;
            while (rs.next()) {
                retorno = rs.getDouble("SaldoFluxo");
            }
            return retorno;
        }
    }

    public ArrayList<Caixa> findAll() {
        String sql = "SELECT * FROM tbfluxo ";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql);
             ResultSet rs = stm.executeQuery()) {
            ArrayList<Caixa> array = new ArrayList<>();

            while (rs.next()) {
                Caixa c = new Caixa();
                Calendar ca = Calendar.getInstance();
                c.setCodigo(rs.getInt("cdFluxo"));

                java.sql.Timestamp timestamp;
                timestamp = java.sql.Timestamp.valueOf(rs.getString("abertura"));
                Date data = new Date(timestamp.getTime());
                ca.setTime(data);
                c.setDataAbertura(ca);

                Calendar ca2 = Calendar.getInstance();

                timestamp = java.sql.Timestamp.valueOf(rs.getString("fechamento"));
                data = new Date(timestamp.getTime());
                ca2.setTime(data);
                c.setDataFechamento(ca2);

                c.setSaldo(rs.getDouble("saldoFluxo"));
                FuncionarioDao fd = new FuncionarioDao();
                Funcionario f = fd.findByCod(rs.getInt("cdFuncionario"));
                c.setFuncionario(f);

                array.add(c);
            }
            return array;
        } catch (SQLException e) {
            LOG.error("Erro ao listar caixas", e);
        }

        return null;
    }

    /**
     * Registra o fechamento de um caixa: insere a linha em tbfluxo e, para
     * cada venda vinculada, insere a linha de associacao em
     * tbvenda_has_tbfluxo. Tudo dentro de uma UNICA transacao (uma unica
     * conexao, autoCommit desligado) — ou tudo e persistido, ou nada e
     * (commit no final / rollback em qualquer falha).
     *
     * Mantem o contrato original do metodo: em caso de erro, faz rollback,
     * loga e retorna false (nao propaga a excecao), pois os chamadores
     * (CaixaControle.fecharCaixa) dependem do retorno booleano e nao de uma
     * excecao lancada.
     */
    public static boolean insert(Caixa c) throws SQLException {
        String sqlInsert = "Insert into tbfluxo(ValorFluxo, SaldoFluxo, abertura, fechamento, cdFuncionario)"
                + "values (?,?,?,?,?) ";
        String sqlItem = "Insert into tbvenda_has_tbfluxo(tbVenda_cdVenda,tbfluxo_cdFluxo)"
                + "values (?,?) ";

        try (Connection con = Conexao.getDataSource().getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement stm = con.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
                    stm.setDouble(1, c.getValor());
                    stm.setDouble(2, c.getSaldo());

                    stm.setTimestamp(3, new java.sql.Timestamp(c.getDataAbertura().getTimeInMillis()));
                    stm.setTimestamp(4, new java.sql.Timestamp(c.getDataFechamento().getTimeInMillis()));
                    stm.setInt(5, c.getFuncionario().getCodFuncionario());

                    stm.executeUpdate();

                    try (ResultSet results = stm.getGeneratedKeys()) {
                        if (results.next()) {
                            c.setCodigo(results.getInt(1));
                        }
                    }
                }

                ArrayList<Venda> lista = c.getVendas();
                for (int i = 0; i < lista.size(); i++) {
                    Venda v = lista.get(i);
                    try (PreparedStatement stmItem = con.prepareStatement(sqlItem)) {
                        stmItem.setInt(1, v.getCodVenda());
                        stmItem.setInt(2, c.getCodigo());
                        stmItem.executeUpdate();
                    }
                }

                con.commit();
                return true;
            } catch (Exception e) {
                con.rollback();
                LOG.error("Erro ao registrar fechamento de caixa", e);
                return false;
            }
        } catch (SQLException e) {
            LOG.error("Erro ao abrir conexao para registrar caixa", e);
            return false;
        }
    }

}
