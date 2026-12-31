/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package br.com.hardsoftware.mercearia.dao;

import br.com.hardsoftware.mercearia.conexao.Conexao;
import br.com.hardsoftware.mercearia.model.Cidade;
import br.com.hardsoftware.mercearia.model.Fornecedor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author Erbert
 */
public class FornecedorDao implements IFornecedorDao {

    private static final Logger LOG = LoggerFactory.getLogger(FornecedorDao.class);

    @Override
    public Fornecedor insert(Fornecedor fo) {
        String sql = "Insert into tbfornecedor("
                + "tbCidade_cdCidade, entregaFornecedor, situacaoFornecedor, observFornecedor,"
                + "nmFornecedor, cpfFornecedor, emailFornecedor, enderecoFornecedor, telefoneFornecedor, celularFornecedor, cepFornecedor)"
                + "values(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);";

        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {

            stm.setInt(1, fo.getCidadeFornecedor().getCdCidade());
            stm.setBoolean(2, fo.isEntregaFornecedor());
            stm.setString(3, fo.getSituacaoFornecedor());
            stm.setString(4, fo.getObservFornecedor());
            stm.setString(5, fo.getNmFornecedor());
            stm.setString(6, fo.getCnpjFornecedor());
            stm.setString(7, fo.getEmailFornecedor());
            stm.setString(8, fo.getEnderecoFornecedor());
            stm.setString(9, fo.getTelefoneFornecedor());
            stm.setString(10, fo.getCelularFornecedor());
            stm.setString(11, fo.getCepFornecedor());

            stm.execute();

            return fo;
        } catch (SQLException e) {
            LOG.error("Erro ao inserir fornecedor", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    @Override
    public Fornecedor alter(Fornecedor fo) {
        String sql = "update tbfornecedor set " + "tbCidade_cdCidade = ?, " + "entregaFornecedor = ?, " + "situacaoFornecedor = ?, "
                + "observFornecedor = ?, " + "nmFornecedor = ?, " + "cpfFornecedor = ?, " + "emailFornecedor = ?, " + "enderecoFornecedor = ?, "
                + "telefoneFornecedor = ?, " + "celularFornecedor = ?," + " cepFornecedor = ? where cdFornecedor = ?";

        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {

            stm.setInt(1, fo.getCidadeFornecedor().getCdCidade());
            stm.setBoolean(2, fo.isEntregaFornecedor());
            stm.setString(3, fo.getSituacaoFornecedor());
            stm.setString(4, fo.getObservFornecedor());
            stm.setString(5, fo.getNmFornecedor());
            stm.setString(6, fo.getCnpjFornecedor());
            stm.setString(7, fo.getEmailFornecedor());
            stm.setString(8, fo.getEnderecoFornecedor());
            stm.setString(9, fo.getTelefoneFornecedor());
            stm.setString(10, fo.getCelularFornecedor());
            stm.setString(11, fo.getCepFornecedor());
            stm.setInt(12, fo.getCodFornecedor());

            stm.execute();

        } catch (SQLException e) {
            LOG.error("Erro ao alterar fornecedor", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    @Override
    public boolean delete(Fornecedor c) {
        String sql = "update tbfornecedor set situacaoFornecedor = \"Inativo\" where cdFornecedor = ?";

        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setInt(1, c.getCodFornecedor());
            stm.execute();

            return true;

        } catch (SQLException e) {
            LOG.error("Erro ao excluir fornecedor", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    @Override
    public List<Fornecedor> findAll() {
        String sql = "SELECT * FROM tbfornecedor where situacaoFornecedor = \"Ativo\"";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql);
             ResultSet rs = stm.executeQuery()) {

            return mapear(rs);

        } catch (SQLException e) {
            LOG.error("Erro ao listar fornecedores", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    @Override
    public List<Fornecedor> findByName(String nome) {
        String sql = "SELECT * FROM tbfornecedor where situacaoFornecedor = \"Ativo\" and nmFornecedor like ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {

            stm.setString(1, "%" + nome + "%");
            try (ResultSet rs = stm.executeQuery()) {
                return mapear(rs);
            }

        } catch (SQLException e) {
            LOG.error("Erro ao buscar fornecedores por nome", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    public List<Fornecedor> findInativeByName(String nome) {
        String sql = "SELECT * FROM tbfornecedor where situacaoFornecedor = \"Inativo\" and nmFornecedor like ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {

            stm.setString(1, "%" + nome + "%");
            try (ResultSet rs = stm.executeQuery()) {
                return mapear(rs);
            }

        } catch (SQLException e) {
            LOG.error("Erro ao buscar fornecedores inativos por nome", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    @Override
    public Fornecedor findByCod(int cod) {
        String sql = "SELECT * FROM tbfornecedor where situacaoFornecedor = \"Ativo\" and cdFornecedor like ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setInt(1, cod);
            try (ResultSet rs = stm.executeQuery()) {
                List<Fornecedor> lista = mapear(rs);
                return lista.isEmpty() ? new Fornecedor() : lista.get(lista.size() - 1);
            }

        } catch (SQLException e) {
            LOG.error("Erro ao buscar fornecedor por codigo", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    public Fornecedor findByCnpj(String cnpj) {
        String sql = "SELECT * FROM tbfornecedor where situacaoFornecedor = \"Ativo\" and cpfFornecedor like ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setString(1, cnpj);
            try (ResultSet rs = stm.executeQuery()) {
                List<Fornecedor> lista = mapear(rs);
                return lista.isEmpty() ? new Fornecedor() : lista.get(lista.size() - 1);
            }

        } catch (SQLException e) {
            LOG.error("Erro ao buscar fornecedor por cnpj", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    public Fornecedor findInativeByCod(int cod) {
        String sql = "SELECT * FROM tbfornecedor where situacaoFornecedor = \"Inativo\" and cdFornecedor like ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setInt(1, cod);
            try (ResultSet rs = stm.executeQuery()) {
                List<Fornecedor> lista = mapear(rs);
                return lista.isEmpty() ? new Fornecedor() : lista.get(lista.size() - 1);
            }

        } catch (SQLException e) {
            LOG.error("Erro ao buscar fornecedor inativo por codigo", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    public Fornecedor findByCpf(String cnpj) {
        String sql = "SELECT * FROM tbfornecedor where situacaoFornecedor = \"Ativo\" and cnpjFornecedor like ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setString(1, cnpj);
            try (ResultSet rs = stm.executeQuery()) {
                Fornecedor fornecedor = new Fornecedor();

                while (rs.next()) {
                    fornecedor = new Fornecedor();
                    CidadeDao cidadeDao = new CidadeDao();
                    fornecedor.setCodFornecedor(rs.getInt("cdFornecedor"));
                    fornecedor.setEntregaFornecedor(rs.getBoolean("entregaFornecedor"));
                    fornecedor.setCidadeFornecedor(cidadeDao.findByCod(rs.getInt("tbCidade_cdCidade")));
                    fornecedor.setSituacaoFornecedor(rs.getString("situacaoFornecedor"));
                    fornecedor.setObservFornecedor(rs.getString("observFornecedor"));
                    fornecedor.setNmFornecedor(rs.getString("nmFornecedor"));
                    fornecedor.setCnpjFornecedor(rs.getString("cnpjFornecedor"));
                    fornecedor.setEmailFornecedor(rs.getString("emailFornecedor"));
                    fornecedor.setEnderecoFornecedor(rs.getString("enderecoFornecedor"));
                    fornecedor.setTelefoneFornecedor(rs.getString("telefoneFornecedor"));
                    fornecedor.setCelularFornecedor(rs.getString("celularFornecedor"));
                    fornecedor.setCepFornecedor(rs.getString("cepFornecedor"));
                }

                return fornecedor;
            }

        } catch (SQLException e) {
            LOG.error("Erro ao buscar fornecedor por cpf", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    @Override
    public List<Fornecedor> findByCity(Cidade cidade) {
        String sql = "SELECT * FROM tbfornecedor where situacaoFornecedor = \"Ativo\" and tbCidade_cdCidade like ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {

            stm.setInt(1, cidade.getCdCidade());
            try (ResultSet rs = stm.executeQuery()) {
                return mapear(rs);
            }

        } catch (SQLException e) {
            LOG.error("Erro ao buscar fornecedores por cidade", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    @Override
    public List<Fornecedor> findInative() {
        String sql = "SELECT * FROM tbfornecedor where situacaoFornecedor = \"Inativo\"";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql);
             ResultSet rs = stm.executeQuery()) {

            return mapear(rs);

        } catch (SQLException e) {
            LOG.error("Erro ao listar fornecedores inativos", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    private List<Fornecedor> mapear(ResultSet rs) throws SQLException {
        ArrayList<Fornecedor> array = new ArrayList<Fornecedor>();
        CidadeDao cidadeDao = new CidadeDao();
        while (rs.next()) {
            Fornecedor fornecedor = new Fornecedor();
            fornecedor.setCodFornecedor(rs.getInt("cdFornecedor"));
            fornecedor.setEntregaFornecedor(rs.getBoolean("entregaFornecedor"));
            fornecedor.setCidadeFornecedor(cidadeDao.findByCod(rs.getInt("tbCidade_cdCidade")));
            fornecedor.setSituacaoFornecedor(rs.getString("situacaoFornecedor"));
            fornecedor.setObservFornecedor(rs.getString("observFornecedor"));
            fornecedor.setNmFornecedor(rs.getString("nmFornecedor"));
            fornecedor.setCnpjFornecedor(rs.getString("cpfFornecedor"));
            fornecedor.setEmailFornecedor(rs.getString("emailFornecedor"));
            fornecedor.setEnderecoFornecedor(rs.getString("enderecoFornecedor"));
            fornecedor.setTelefoneFornecedor(rs.getString("telefoneFornecedor"));
            fornecedor.setCelularFornecedor(rs.getString("celularFornecedor"));
            fornecedor.setCepFornecedor(rs.getString("cepFornecedor"));
            array.add(fornecedor);
        }
        return array;
    }
}
