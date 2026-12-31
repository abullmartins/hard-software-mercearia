package br.com.hardsoftware.mercearia.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import br.com.hardsoftware.mercearia.conexao.Conexao;
import br.com.hardsoftware.mercearia.model.Cidade;
import br.com.hardsoftware.mercearia.model.Cliente;
import javax.swing.JOptionPane;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ClienteDao implements IClienteDao {

    private static final Logger LOG = LoggerFactory.getLogger(ClienteDao.class);

    public Cliente insert(Cliente cliente) {
        String sql = "insert into tbcliente("
                + "nmCliente, cpfCliente, emailcliente,"
                + " rgcliente, situacaoCliente,enderecoCliente, "
                + "dtNascCliente, sexoCliente, tbCidade_cdCidade, celularCliente, telefoneCliente, cepCliente) "
                + "values (?,?,?,?,?,?,?,?,?,?,?,?);";

        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {

            stm.setString(1, cliente.getNmCliente());
            stm.setString(2, cliente.getCpfCliente());
            stm.setString(3, cliente.getEmailCliente());
            stm.setString(4, cliente.getRg());
            stm.setString(5, cliente.getSituacaoCliente());
            stm.setString(6, cliente.getEndereco());

            SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
            java.sql.Date data = new java.sql.Date(format.parse(cliente.getDtNascCliente()).getTime());
            stm.setDate(7, data);
            stm.setString(8, String.valueOf(cliente.getSexoCliente()));
            stm.setInt(9, cliente.getCidadeCliente().getCdCidade());
            stm.setString(10, cliente.getCelularCliente());
            stm.setString(11, cliente.getTelefoneCliente());
            stm.setString(12, cliente.getCepCliente());
            stm.executeUpdate();

            return cliente;
        } catch (Exception e) {
            LOG.error("Erro ao inserir cliente", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    public Cliente alter(Cliente cliente) {
        String sql = "update tbcliente set "
                + "nmCliente = ?, cpfCliente = ?, emailcliente = ?, rgcliente = ?, situacaoCliente = ?, "
                + "enderecoCliente = ?, dtNascCliente = ?, sexoCliente = ?, tbCidade_cdCidade = ?, "
                + "celularCliente = ?, telefoneCliente = ?, cepCliente = ? where cdCliente = ? ";

        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {

            stm.setString(1, cliente.getNmCliente());
            stm.setString(2, cliente.getCpfCliente());
            stm.setString(3, cliente.getEmailCliente());
            stm.setString(4, cliente.getRg());
            stm.setString(5, cliente.getSituacaoCliente());
            stm.setString(6, cliente.getEndereco());

            SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
            java.sql.Date data = new java.sql.Date(format.parse(cliente.getDtNascCliente()).getTime());
            stm.setDate(7, data);
            stm.setString(8, String.valueOf(cliente.getSexoCliente()));
            stm.setInt(9, cliente.getCidadeCliente().getCdCidade());
            stm.setString(10, cliente.getCelularCliente());
            stm.setString(11, cliente.getTelefoneCliente());
            stm.setString(12, cliente.getCepCliente());
            stm.setInt(13, cliente.getCodCliente());
            stm.executeUpdate();

            return cliente;
        } catch (Exception e) {
            LOG.error("Erro ao alterar cliente", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    public boolean delete(Cliente cliente) {
        String sql = "update tbcliente set situacaoCliente = 'Inativo' where cdcliente = ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setInt(1, cliente.getCodCliente());
            stm.executeUpdate();
            return true;
        } catch (SQLException e) {
            LOG.error("Erro ao excluir cliente", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    public List<Cliente> findAll() {
        String sql = "SELECT * FROM tbcliente where situacaoCliente = 'Ativo' and cdCliente != 0";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql);
             ResultSet rs = stm.executeQuery()) {
            return mapear(rs);
        } catch (Exception e) {
            LOG.error("Erro ao listar clientes", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    public List<Cliente> findByName(String nome) {
        String sql = "SELECT * FROM tbcliente where situacaoCliente = 'Ativo' and nmcliente like ? and cdCliente != 0";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setString(1, "%" + nome + "%");
            try (ResultSet rs = stm.executeQuery()) {
                return mapear(rs);
            }
        } catch (Exception e) {
            LOG.error("Erro ao buscar cliente por nome", e);
        }
        return null;
    }

    public List<Cliente> findInativeByName(String nome) {
        String sql = "SELECT * FROM tbcliente where situacaoCliente = 'Inativo' and nmcliente like ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setString(1, "%" + nome + "%");
            try (ResultSet rs = stm.executeQuery()) {
                return mapear(rs);
            }
        } catch (Exception e) {
            LOG.error("Erro ao buscar cliente inativo por nome", e);
        }
        return null;
    }

    @Override
    public Cliente findByCod(int cod) {
        String sql = "SELECT * FROM tbcliente where situacaoCliente = 'Ativo' and cdcliente = ? and cdCliente != 0";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setInt(1, cod);
            try (ResultSet rs = stm.executeQuery()) {
                List<Cliente> lista = mapear(rs);
                return lista.isEmpty() ? new Cliente() : lista.get(0);
            }
        } catch (Exception e) {
            LOG.error("Erro ao buscar cliente por codigo", e);
        }
        return null;
    }

    public Cliente findInativeByCod(int cod) {
        String sql = "SELECT * FROM tbcliente where situacaoCliente = 'Inativo' and cdcliente = ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setInt(1, cod);
            try (ResultSet rs = stm.executeQuery()) {
                List<Cliente> lista = mapear(rs);
                return lista.isEmpty() ? new Cliente() : lista.get(0);
            }
        } catch (Exception e) {
            LOG.error("Erro ao buscar cliente inativo por codigo", e);
        }
        return null;
    }

    @Override
    public Cliente findByCpf(String cpf) {
        String sql = "SELECT * FROM tbcliente where situacaoCliente = 'Ativo' and cpfcliente = ? and cdCliente != 0";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setString(1, cpf);
            try (ResultSet rs = stm.executeQuery()) {
                List<Cliente> lista = mapear(rs);
                return lista.isEmpty() ? new Cliente() : lista.get(0);
            }
        } catch (Exception e) {
            LOG.error("Erro ao buscar cliente por cpf", e);
        }
        return null;
    }

    @Override
    public List<Cliente> findByCity(Cidade cidade) {
        String sql = "SELECT * FROM tbcliente where situacaoCliente = 'Ativo' and tbCidade_cdCidade = ? and cdCliente != 0";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setInt(1, cidade.getCdCidade());
            try (ResultSet rs = stm.executeQuery()) {
                return mapear(rs);
            }
        } catch (Exception e) {
            LOG.error("Erro ao buscar clientes por cidade", e);
        }
        return null;
    }

    @Override
    public List<Cliente> findInative() {
        String sql = "SELECT * FROM tbcliente where situacaoCliente = 'Inativo'";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql);
             ResultSet rs = stm.executeQuery()) {
            return mapear(rs);
        } catch (Exception e) {
            LOG.error("Erro ao listar clientes inativos", e);
        }
        return null;
    }

    private List<Cliente> mapear(ResultSet rs) throws SQLException {
        ArrayList<Cliente> lista = new ArrayList<>();
        CidadeDao cidadeDao = new CidadeDao();
        SimpleDateFormat f = new SimpleDateFormat("dd/MM/yyyy");
        while (rs.next()) {
            Cliente cliente = new Cliente();
            cliente.setNmCliente(rs.getString("nmCliente"));
            cliente.setCodCliente(rs.getInt("cdCliente"));
            cliente.setCpfCliente(rs.getString("cpfCliente"));
            cliente.setCidadeCliente(cidadeDao.findByCod(rs.getInt("tbCidade_cdCidade")));
            Date data = rs.getDate("DtNascCliente");
            cliente.setDtNascCliente(data == null ? "" : f.format(data));
            cliente.setEmailCliente(rs.getString("emailCliente"));
            cliente.setEndereco(rs.getString("enderecoCliente"));
            cliente.setRg(rs.getString("rgCliente"));
            cliente.setSexoCliente(rs.getString("sexoCliente").charAt(0));
            cliente.setSituacaoCliente(rs.getString("situacaoCliente"));
            cliente.setTelefoneCliente(rs.getString("telefoneCliente"));
            cliente.setCelularCliente(rs.getString("celularCliente"));
            cliente.setCepCliente(rs.getString("cepCliente"));
            lista.add(cliente);
        }
        return lista;
    }
}
