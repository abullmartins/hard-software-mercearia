/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package br.com.hardsoftware.mercearia.dao;

import br.com.hardsoftware.mercearia.conexao.Conexao;
import br.com.hardsoftware.mercearia.model.Categoria;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author erbert
 */
public class CategoriaDao {

    private static final Logger LOG = LoggerFactory.getLogger(CategoriaDao.class);

    public Categoria insert(Categoria cat) {
        String sql = "insert into tbcategoria( nmCategoria, descricaoCategoria) values (?, ?);";

        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {

            stm.setString(1, cat.getNmCategoria());
            stm.setString(2, cat.getDescricaoCategoria());

            stm.execute();

            return cat;
        } catch (SQLException e) {
            LOG.error("Erro ao inserir categoria", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    public Categoria alter(Categoria cat) {
        String sql = "update tbcategoria set " + "nmCategoria = ? " + ", descricaoCategoria = ? where cdCategoria = ? ";

        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {

            stm.setString(1, cat.getNmCategoria());
            stm.setString(2, cat.getDescricaoCategoria());
            stm.setString(3, String.valueOf(cat.getCdCategoria()));

            stm.execute();

            return cat;
        } catch (SQLException e) {
            LOG.error("Erro ao alterar categoria", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    public boolean delete(Categoria cat) {
        boolean deleted = false;
        String sql = "delete from tbcategoria where cdCategoria = ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.clearParameters();
            stm.setInt(1, cat.getCdCategoria());
            int result = stm.executeUpdate();
            if (result > 0) {
                deleted = true;
            }
        } catch (SQLException e) {
            if (e instanceof SQLIntegrityConstraintViolationException) {
                LOG.error("Erro ao excluir categoria: existem produtos cadastrados com essa categoria", e);
                JOptionPane.showMessageDialog(null, "Erro ao excluir categoria:\nExistem produtos cadastrados com essa categoria.", "Erro", JOptionPane.ERROR_MESSAGE);
            } else {
                LOG.error("Erro ao excluir categoria", e);
                JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
        return deleted;
    }

    public ArrayList<Categoria> findAll() {
        String sql = "SELECT * FROM tbcategoria ";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql);
             ResultSet rs = stm.executeQuery()) {

            ArrayList<Categoria> array = new ArrayList<Categoria>();
            while (rs.next()) {
                Categoria categoria = new Categoria();
                categoria.setCdCategoria(rs.getInt("cdCategoria"));
                categoria.setNmCategoria(rs.getString("nmCategoria"));
                categoria.setDescricaoCategoria(rs.getString("descricaoCategoria"));
                array.add(categoria);
            }
            return array;
        } catch (SQLException e) {
            LOG.error("Erro ao listar categorias", e);
        }

        return null;
    }

    public Categoria findByCod(int cod) {
        String sql = "SELECT * FROM tbcategoria where cdCategoria = ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setInt(1, cod);
            try (ResultSet rs = stm.executeQuery()) {
                Categoria c = new Categoria();
                while (rs.next()) {
                    c = new Categoria();
                    c.setCdCategoria(cod);
                    c.setDescricaoCategoria(rs.getString("descricaoCategoria"));
                    c.setNmCategoria(rs.getString("nmCategoria"));
                }
                return c;
            }
        } catch (SQLException e) {
            LOG.error("Erro ao buscar categoria por codigo", e);
        }

        return null;
    }

}
