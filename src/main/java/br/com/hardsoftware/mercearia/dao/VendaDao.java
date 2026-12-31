/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package br.com.hardsoftware.mercearia.dao;

import br.com.hardsoftware.mercearia.conexao.Conexao;
import br.com.hardsoftware.mercearia.model.Caixa;
import br.com.hardsoftware.mercearia.model.Funcionario;
import br.com.hardsoftware.mercearia.model.Produto;
import br.com.hardsoftware.mercearia.model.Venda;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author alyssonkelvim
 */
public class VendaDao {

    private static final Logger LOG = LoggerFactory.getLogger(VendaDao.class);

    public ArrayList<Venda> findAll() {
        String sql = "SELECT * FROM tbvenda ";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql);
             ResultSet rs = stm.executeQuery()) {
            ArrayList<Venda> array = new ArrayList<>();

            while (rs.next()) {
                Venda venda = new Venda();
                ClienteDao cd = new ClienteDao();

                venda.setCliente(cd.findByCod(rs.getInt("tbCliente_cdCliente")));
                venda.setCodVenda(rs.getInt("cdVenda"));
                Date d = new Date(rs.getDate("dtVenda").getTime());
                venda.setDataVenda(d);
                ArrayList<Produto> prodList = listarProdutos(rs.getInt("cdVenda"));
                venda.setProdList(prodList);
                FuncionarioDao fd = new FuncionarioDao();
                Funcionario f = fd.findByCod(rs.getInt("tbFuncionario_cdFuncionario"));
                venda.setVendedor(f);
                venda.setValorTotal(rs.getDouble("valorTotalVenda"));
                array.add(venda);
            }
            return array;
        } catch (SQLException e) {
            LOG.error("Erro ao listar vendas", e);
        }

        return null;
    }

    public Venda findByCod(int cod) {
        String sql = "SELECT * FROM tbvenda where cdVenda = ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setInt(1, cod);
            try (ResultSet rs = stm.executeQuery()) {
                while (rs.next()) {
                    Venda venda = new Venda();
                    ClienteDao cd = new ClienteDao();

                    venda.setCliente(cd.findByCod(rs.getInt("tbCliente_cdCliente")));
                    venda.setCodVenda(rs.getInt("cdVenda"));
                    Date d = new Date(rs.getDate("dtVenda").getTime());
                    venda.setDataVenda(d);
                    ArrayList<Produto> prodList = listarProdutos(rs.getInt("cdVenda"));
                    venda.setProdList(prodList);
                    FuncionarioDao fd = new FuncionarioDao();
                    Funcionario f = fd.findByCod(rs.getInt("tbFuncionario_cdFuncionario"));
                    venda.setVendedor(f);
                    venda.setValorTotal(rs.getDouble("valorTotalVenda"));
                    return venda;
                }
            }
        } catch (SQLException e) {
            LOG.error("Erro ao buscar venda por codigo", e);
        }

        return null;
    }

    public ArrayList<Venda> findByCaixa(Caixa c) {
        String sql = "SELECT * \n"
                + "FROM tbvenda v, tbvenda_has_tbfluxo vf, tbfluxo f\n"
                + "WHERE vf.tbVenda_cdVenda = v.cdVenda and  vf.tbfluxo_cdFluxo = f.cdFluxo and f.cdFluxo = ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setInt(1, c.getCodigo());
            try (ResultSet rs = stm.executeQuery()) {
                ArrayList<Venda> array = new ArrayList<>();
                while (rs.next()) {
                    Venda venda = findByCod(rs.getInt("cdVenda"));
                    array.add(venda);
                }
                return array;
            }
        } catch (SQLException e) {
            LOG.error("Erro ao buscar vendas por caixa", e);
        }

        return null;
    }

    private ArrayList<Produto> listarProdutos(int codVenda) throws SQLException {
        String sql = "SELECT * FROM tbprodutovenda where tbVenda_cdVenda = ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setInt(1, codVenda);
            try (ResultSet rs = stm.executeQuery()) {
                ArrayList<Produto> l = new ArrayList<>();
                while (rs.next()) {
                    ProdutoDao pd = new ProdutoDao();
                    Produto p = pd.findByCod(rs.getInt("tbProduto_cdProduto"));
                    p.setQtdProduto(rs.getInt("qtProduto"));
                    p.setPrecoProduto(rs.getDouble("precoProduto"));
                    l.add(p);
                }
                return l;
            }
        }
    }

    /**
     * Registra uma venda: insere a linha em tbvenda, obtem a chave gerada,
     * insere uma linha em tbprodutovenda para cada produto vendido e
     * decrementa o estoque de cada produto. Tudo dentro de uma UNICA
     * transacao (uma unica conexao, autoCommit desligado) — ou tudo e
     * persistido (venda + itens + baixa de estoque), ou nada e (commit no
     * final / rollback em qualquer falha).
     *
     * A conferencia de estoque insuficiente (e o dialogo de confirmacao ao
     * usuario, quando aplicavel) e feita ANTES de abrir a transacao, numa
     * passagem somente-leitura sobre os itens da venda — assim nenhum lock
     * do InnoDB fica retido enquanto o sistema espera o usuario responder a
     * um JOptionPane modal (o que poderia travar outro caixa/terminal ou
     * estourar innodb_lock_wait_timeout se o operador demorar a responder).
     * As decisoes do usuario (quanto decrementar de cada produto) sao
     * calculadas nessa fase e apenas aplicadas dentro da transacao, sem mais
     * nenhuma interacao com o usuario ali dentro.
     *
     * O decremento de estoque em si e feito de forma atomica pelo proprio
     * MySQL (UPDATE ... SET qtdProduto = qtdProduto - ?), evitando o
     * "lost update" de duas vendas concorrentes do mesmo produto lendo o
     * mesmo valor antigo e uma sobrescrever o decremento da outra.
     *
     * Mantem o contrato original do metodo: em caso de erro (incluindo a
     * recusa do usuario a prosseguir com estoque insuficiente), loga e
     * retorna null (nao propaga a excecao), pois o chamador
     * (CaixaControle.fecharVenda) trata o retorno da venda, nao uma excecao
     * lancada por este metodo.
     */
    public Venda insertVenda(Venda v) throws SQLException {
        String sqlInsertVenda = "Insert into tbvenda(tbFuncionario_cdFuncionario, tbCliente_cdCliente, dtVenda, valorTotalVenda)"
                + "values (?,?,?,?) ";
        String sqlInsertItem = "Insert into tbprodutovenda(tbProduto_cdProduto, tbVenda_cdVenda, qtProduto, precoProduto)"
                + "values (?,?,?,?) ";
        String sqlSelectProduto = "SELECT * FROM tbproduto where cdProduto = ?";
        String sqlUpdateEstoque = "UPDATE tbproduto SET qtdProduto = qtdProduto - ? WHERE cdProduto = ?";

        ArrayList<Produto> lista = v.getProdList();

        // 1) Passagem somente-leitura: confere estoque de cada item e resolve,
        //    via dialogo (se necessario), quanto decrementar de cada produto.
        //    Nenhuma transacao esta aberta aqui.
        int[] decrementos = new int[lista.size()];
        try (Connection con = Conexao.getDataSource().getConnection()) {
            for (int i = 0; i < lista.size(); i++) {
                Produto p = lista.get(i);
                int estoqueAtual = 0;

                try (PreparedStatement stmSelect = con.prepareStatement(sqlSelectProduto)) {
                    stmSelect.setInt(1, p.getCodProduto());
                    try (ResultSet rs = stmSelect.executeQuery()) {
                        while (rs.next()) {
                            estoqueAtual = rs.getInt("qtdProduto");
                        }
                    }
                }

                int restante = estoqueAtual - p.getQtdProduto();
                int decremento = p.getQtdProduto();
                if (restante < 0) {
                    int opc = JOptionPane.showConfirmDialog(null,
                            "Quantidade insuficiente de " + p + " no estoque!\nDeseja Continuar?",
                            "ERRO - Produto em falta no Estoque",
                            JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);
                    // Fechar a janela no "X" devolve CLOSED_OPTION: so um "Sim" explicito prossegue.
                    if (opc != JOptionPane.YES_OPTION) {
                        LOG.warn("Venda cancelada pelo usuario: quantidade insuficiente de {} no estoque", p);
                        return null;
                    }
                    // Usuario optou por continuar: leva o estoque desse produto a zero.
                    decremento = estoqueAtual;
                }
                decrementos[i] = decremento;
            }
        } catch (SQLException e) {
            LOG.error("Erro ao verificar estoque antes de registrar venda", e);
            return null;
        }

        // 2) Transacao: insere venda + itens e aplica os decrementos ja
        //    decididos. Nenhuma interacao com o usuario ocorre aqui dentro.
        try (Connection con = Conexao.getDataSource().getConnection()) {
            con.setAutoCommit(false);
            try {
                int codVendaGerado = 0;

                try (PreparedStatement stm = con.prepareStatement(sqlInsertVenda, Statement.RETURN_GENERATED_KEYS)) {
                    stm.setInt(1, v.getVendedor().getCodFuncionario());
                    if (v.getCliente() != null) {
                        stm.setInt(2, v.getCliente().getCodCliente());
                    } else {
                        stm.setInt(2, 0);
                    }

                    long dataVenda = v.getDataVenda().getTime();
                    Date data = new Date(dataVenda);

                    stm.setDate(3, data);
                    stm.setDouble(4, v.getValorTotal());
                    stm.executeUpdate();

                    try (ResultSet results = stm.getGeneratedKeys()) {
                        if (results.next()) {
                            codVendaGerado = results.getInt(1);
                            v.setCodVenda(codVendaGerado);
                        }
                    }
                }

                for (int i = 0; i < lista.size(); i++) {
                    Produto p = lista.get(i);

                    try (PreparedStatement stmItem = con.prepareStatement(sqlInsertItem)) {
                        stmItem.setInt(1, p.getCodProduto());
                        stmItem.setInt(2, codVendaGerado);
                        stmItem.setInt(3, p.getQtdProduto());
                        stmItem.setDouble(4, p.getPrecoProduto());
                        stmItem.executeUpdate();
                    }

                    try (PreparedStatement stmUpdate = con.prepareStatement(sqlUpdateEstoque)) {
                        stmUpdate.setInt(1, decrementos[i]);
                        stmUpdate.setInt(2, p.getCodProduto());
                        stmUpdate.executeUpdate();
                    }
                }

                con.commit();
                return v;
            } catch (Exception e) {
                con.rollback();
                LOG.error("Erro ao registrar venda", e);
                return null;
            }
        } catch (SQLException e) {
            LOG.error("Erro ao abrir conexao para registrar venda", e);
            return null;
        }
    }

}
