/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package br.com.hardsoftware.mercearia.dao;

import br.com.hardsoftware.mercearia.conexao.Conexao;
import br.com.hardsoftware.mercearia.model.Produto;
import br.com.hardsoftware.mercearia.model.UnidadeProduto;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author erbert
 */
public class UnidadeProdutoDao {

    private static final Logger LOG = LoggerFactory.getLogger(UnidadeProdutoDao.class);

    public UnidadeProduto insert(UnidadeProduto up) {
        String sql = "insert into tbunidade(descricaoUnidade) value (?);";

        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {

            stm.setString(1, up.getDescricaoUnidade());

            stm.execute();

            return up;
        } catch (Exception e) {
            LOG.error("Erro ao inserir unidade", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    public UnidadeProduto alter(UnidadeProduto up) {
        String sql = "update tbunidade set " + "descricaoUnidade = ? where cdUnidade = ?";

        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {

            stm.setString(1, up.getDescricaoUnidade());
            stm.setString(2, String.valueOf(up.getCodUnidade()));

            stm.execute();

            return up;
        } catch (Exception e) {
            LOG.error("Erro ao alterar unidade", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    public boolean delete(UnidadeProduto up) {
        boolean deleted = false;
        String sql = "DELETE FROM tbunidade WHERE cdUnidade=?";

        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.clearParameters();
            stm.setInt(1, up.getCodUnidade());
            int result = stm.executeUpdate();
            if (result > 0) {
                deleted = true;
            }
        } catch (SQLException e) {
            if (e instanceof SQLIntegrityConstraintViolationException) {
                LOG.error("Erro ao excluir unidade: existem produtos cadastrados com essa unidade", e);
                JOptionPane.showMessageDialog(null, "Erro ao excluir unidade:\nExistem produtos cadastrados com essa unidade.", "Erro", JOptionPane.ERROR_MESSAGE);
            } else {
                LOG.error("Erro ao excluir unidade", e);
                JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
        return deleted;
    }

    public ArrayList<UnidadeProduto> findAll() {
        String sql = "SELECT * FROM tbunidade ";

        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql);
             ResultSet rs = stm.executeQuery()) {

            ArrayList<UnidadeProduto> array = new ArrayList<UnidadeProduto>();

            while (rs.next()) {
                UnidadeProduto u = new UnidadeProduto();

                u.setCodUnidade(rs.getInt("cdUnidade"));
                u.setDescricaoUnidade(rs.getString("descricaoUnidade"));
                array.add(u);
            }
            return array;
        } catch (Exception e) {
            LOG.error("Erro ao listar unidades", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    public UnidadeProduto findUnidade(Produto p) {
        UnidadeProduto u = new UnidadeProduto();
        String sqlProdutoUnidade = "SELECT * FROM tbprodutounidade WHERE tbProduto_cdProduto = ?";
        String sqlUnidade = "SELECT * FROM tbunidade WHERE cdUnidade = ?";

        try (Connection con = Conexao.getDataSource().getConnection()) {
            int cdUnidade = 0;

            try (PreparedStatement stm = con.prepareStatement(sqlProdutoUnidade)) {
                stm.setInt(1, p.getCodProduto());
                try (ResultSet rs = stm.executeQuery()) {
                    while (rs.next()) {
                        cdUnidade = rs.getInt("tbUnidade_cdUnidade");
                    }
                }
            }

            try (PreparedStatement stm = con.prepareStatement(sqlUnidade)) {
                stm.setInt(1, cdUnidade);
                try (ResultSet rs = stm.executeQuery()) {
                    while (rs.next()) {
                        u = new UnidadeProduto();
                        u.setCodUnidade(rs.getInt("cdUnidade"));
                        u.setDescricaoUnidade(rs.getString("descricaoUnidade"));
                    }
                }
            }
        } catch (SQLException ex) {
            LOG.error("Erro ao buscar unidade do produto", ex);
        }
        return u;
    }

    public double findValor(Produto p) {
        double valor = 0;
        String sql = "SELECT * FROM tbprodutounidade WHERE tbProduto_cdProduto = ?";

        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setInt(1, p.getCodProduto());
            try (ResultSet rs = stm.executeQuery()) {
                while (rs.next()) {
                    valor = rs.getDouble("valorProdutoUnidade");
                }
            }
        } catch (SQLException ex) {
            LOG.error("Erro ao buscar valor da unidade do produto", ex);
        }
        return valor;
    }

}
