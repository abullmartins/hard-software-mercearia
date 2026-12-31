/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package br.com.hardsoftware.mercearia.dao;

import br.com.hardsoftware.mercearia.conexao.Conexao;
import br.com.hardsoftware.mercearia.model.Categoria;
import br.com.hardsoftware.mercearia.model.Produto;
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
 * @author Alysson
 */
public class ProdutoDao implements IProdutoDao {

    private static final Logger LOG = LoggerFactory.getLogger(ProdutoDao.class);

    public Produto insert(Produto p) {
        String sqlInsert = "insert into tbproduto("
                + "nmProduto, codigoBarraProduto, marcaProduto,"
                + " precoProduto, tbCategoria_CdCategoria, descricaoProduto, "
                + "qtdProduto) "
                + "values (?,?,?,?,?,?,?);";
        String sqlUltimo = "select * from tbproduto order by cdProduto desc limit 1";
        String sqlUnidade = "insert into tbprodutounidade(tbproduto_cdProduto, tbunidade_cdUnidade, valorProdutoUnidade)"
                + "values (?,?,?)";

        try (Connection con = Conexao.getDataSource().getConnection()) {

            try (PreparedStatement stm = con.prepareStatement(sqlInsert)) {
                stm.setString(1, p.getNmProduto()); // ('posição da interrogação que quer substituir', valor )
                stm.setString(2, p.getCodigoBarraProduto());
                stm.setString(3, p.getMarcaProduto());
                stm.setString(4, p.getPrecoProduto() + "");
                stm.setString(5, p.getCategoria().getCdCategoria() + "");
                stm.setString(6, p.getDescricaoProduto());
                stm.setString(7, p.getQtdProduto() + "");
                stm.execute();
            }

            int cdProduto = 1000;
            try (PreparedStatement stm = con.prepareStatement(sqlUltimo);
                 ResultSet rs = stm.executeQuery()) {
                while (rs.next()) {
                    cdProduto = rs.getInt("cdProduto");
                }
            }

            try (PreparedStatement stm = con.prepareStatement(sqlUnidade)) {
                stm.setInt(1, cdProduto);
                stm.setInt(2, p.getUnidadeProduto().getCodUnidade());
                stm.setDouble(3, p.getValorProduto());
                stm.execute();
            }

            return p;

        } catch (SQLException e) {
            LOG.error("Erro ao inserir produto", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    @Override
    public Produto alter(Produto p) {
        String sqlProduto = "update tbproduto set " + "nmProduto = ?, " + "codigoBarraProduto = ? ," + "marcaProduto = ? ,"
                + "precoProduto = ?, " + " tbCategoria_CdCategoria = ? ," + " descricaoProduto = ?, " + " qtdProduto = ? where cdProduto = ?";
        String sqlUnidade = "update tbprodutounidade "
                + "set tbunidade_cdUnidade = ?, "
                + "valorProdutoUnidade = ?"
                + " where tbproduto_cdProduto = ?";

        try (Connection con = Conexao.getDataSource().getConnection()) {

            try (PreparedStatement stm = con.prepareStatement(sqlProduto)) {
                stm.setString(1, p.getNmProduto()); // ('posição da interrogação que quer substituir', valor )
                stm.setString(2, p.getCodigoBarraProduto());
                stm.setString(3, p.getMarcaProduto());
                stm.setString(4, p.getPrecoProduto() + "");
                stm.setString(5, p.getCategoria().getCdCategoria() + "");
                stm.setString(6, p.getDescricaoProduto());
                stm.setString(7, p.getQtdProduto() + "");
                stm.setInt(8, p.getCodProduto());
                stm.execute();
            }

            try (PreparedStatement stm = con.prepareStatement(sqlUnidade)) {
                stm.setInt(3, p.getCodProduto());
                stm.setInt(1, p.getUnidadeProduto().getCodUnidade());
                stm.setDouble(2, p.getValorProduto());
                stm.execute();
            }

            return p;

        } catch (SQLException e) {
            LOG.error("Erro ao alterar produto", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    @Override
    public List<Produto> findAll() {
        String sql = "select * from tbproduto";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql);
             ResultSet rs = stm.executeQuery()) {

            return mapear(rs);

        } catch (SQLException e) {
            LOG.error("Erro ao listar produtos", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    @Override
    public List<Produto> findByName(String nome) {
        String sql = "select * from tbproduto where nmproduto like  ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {

            stm.setString(1, "%" + nome + "%");
            try (ResultSet rs = stm.executeQuery()) {
                return mapear(rs);
            }

        } catch (SQLException e) {
            LOG.error("Erro ao buscar produtos por nome", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    public List<Produto> findByVenda(String nome) {
        String sql = "select * from tbproduto where nmproduto like  ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {

            stm.setString(1, "%" + nome + "%");
            try (ResultSet rs = stm.executeQuery()) {
                return mapear(rs);
            }

        } catch (SQLException e) {
            LOG.error("Erro ao buscar produtos para venda", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    @Override
    public Produto findByCod(int cod) {
        String sql = "select * from tbproduto where cdproduto = ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setInt(1, cod);
            try (ResultSet rs = stm.executeQuery()) {
                List<Produto> lista = mapear(rs);
                return lista.isEmpty() ? new Produto() : lista.get(lista.size() - 1);
            }

        } catch (SQLException e) {
            LOG.error("Erro ao buscar produto por codigo", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    @Override
    public Produto findByCodBarras(String codBarras) {
        String sql = "select * from tbproduto where codigoBarraProduto like ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setString(1, codBarras);
            try (ResultSet rs = stm.executeQuery()) {
                List<Produto> lista = mapear(rs);
                return lista.isEmpty() ? new Produto() : lista.get(lista.size() - 1);
            }

        } catch (SQLException e) {
            LOG.error("Erro ao buscar produto por codigo de barras", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    public ArrayList<Produto> findByCategoria(Categoria categoria) {
        String sql = "select * from tbproduto where tbCategoria_cdCategoria = ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setInt(1, categoria.getCdCategoria());
            try (ResultSet rs = stm.executeQuery()) {
                return new ArrayList<>(mapear(rs));
            }

        } catch (SQLException e) {
            LOG.error("Erro ao buscar produtos por categoria", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    public ArrayList<Produto> findByNameCategoria(String nome, Categoria categoria) {
        String sql = "select * from tbproduto where tbCategoria_cdCategoria = ? and nmproduto like  ? ";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setInt(1, categoria.getCdCategoria());
            stm.setString(2, "%" + nome + "%");
            try (ResultSet rs = stm.executeQuery()) {
                return new ArrayList<>(mapear(rs));
            }

        } catch (SQLException e) {
            LOG.error("Erro ao buscar produtos por nome e categoria", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    public void delete(Produto p) {
        String sqlUnidade = "DELETE FROM `tbprodutounidade` WHERE `tbprodutounidade`.`tbProduto_cdProduto` = ?";
        String sqlProduto = "delete from tbproduto where cdProduto = ?";
        try (Connection con = Conexao.getDataSource().getConnection()) {

            try (PreparedStatement stm = con.prepareStatement(sqlUnidade)) {
                stm.setInt(1, p.getCodProduto());
                stm.execute();
            }

            try (PreparedStatement stm = con.prepareStatement(sqlProduto)) {
                stm.setInt(1, p.getCodProduto());
                stm.execute();
            }

        } catch (SQLException e) {
            LOG.error("Erro ao excluir produto", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public ArrayList<Produto> findAllOrderByQtd() {
        String sql = "select * from tbproduto order by qtdProduto";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql);
             ResultSet rs = stm.executeQuery()) {

            return new ArrayList<>(mapear(rs));

        } catch (SQLException e) {
            LOG.error("Erro ao listar produtos ordenados por quantidade", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    private List<Produto> mapear(ResultSet rs) throws SQLException {
        List<Produto> lista = new ArrayList<Produto>();
        CategoriaDao cd = new CategoriaDao();
        UnidadeProdutoDao ud = new UnidadeProdutoDao();
        while (rs.next()) {
            Produto produto = new Produto();
            produto.setCodProduto(rs.getInt("cdProduto"));
            produto.setNmProduto(rs.getString("nmProduto"));
            produto.setCodigoBarraProduto(rs.getString("codigoBarraProduto"));
            produto.setMarcaProduto(rs.getString("marcaProduto"));
            produto.setPrecoProduto(rs.getDouble("precoProduto"));
            produto.setCategoria(cd.findByCod(rs.getInt("tbCategoria_cdCategoria")));
            produto.setDescricaoProduto(rs.getString("descricaoProduto"));
            produto.setQtdProduto(rs.getInt("qtdProduto"));
            produto.setValorProduto(ud.findValor(produto));
            produto.setUnidadeProduto(ud.findUnidade(produto));
            lista.add(produto);
        }
        return lista;
    }

}
