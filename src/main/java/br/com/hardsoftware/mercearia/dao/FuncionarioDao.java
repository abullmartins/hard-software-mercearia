package br.com.hardsoftware.mercearia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import br.com.hardsoftware.mercearia.conexao.Conexao;
import br.com.hardsoftware.mercearia.model.Cidade;
import br.com.hardsoftware.mercearia.model.Funcionario;
import javax.swing.JOptionPane;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FuncionarioDao implements IFuncionarioDao {

    private static final Logger LOG = LoggerFactory.getLogger(FuncionarioDao.class);

    @Override
    public Funcionario insert(Funcionario f) {
        String sql = "insert into tbfuncionario("
                + "nmFuncionario, cpfFuncionario, emailFuncionario, rgFuncionario, "
                + "situacaoFuncionario, enderecoFuncionario, dtNascFuncionario, "
                + "sexoFuncionario, tbCidade_cdCidade, telefoneFuncionario, celularFuncionario, "
                + "cargoFuncionario, loginFuncionario, senhaFuncionario, salarioFuncionario, cepFuncionario)"
                + "values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);";

        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {

            stm.setString(1, f.getNmFuncionario());
            stm.setString(2, f.getCpfFuncionario());
            stm.setString(3, f.getEmailFuncionario());
            stm.setString(4, f.getRgFuncionario());
            stm.setString(5, f.getSituacaoFuncionario());
            stm.setString(6, f.getEnderecoFuncionario());

            SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
            java.sql.Date data = new java.sql.Date(format.parse(f.getDtNascFuncionario()).getTime());
            stm.setDate(7, data);

            stm.setString(8, String.valueOf(f.getSexoFuncionario()));
            stm.setInt(9, f.getCidadeFuncionario().getCdCidade());
            stm.setString(10, f.getTelefoneFuncionario());
            stm.setString(11, f.getCelularFuncionario());
            stm.setString(12, f.getCargoFuncionario());
            stm.setString(13, f.getLoginFunconario());
            stm.setString(14, br.com.hardsoftware.mercearia.util.PasswordUtil.hash(f.getSenhaFuncionario()));
            stm.setDouble(15, f.getSalarioFuncionario());
            stm.setString(16, f.getCepFuncionario());

            stm.execute();

            return f;

        } catch (Exception e) {
            LOG.error("Erro ao inserir funcionario", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    /**
     *
     * @param f
     * @return
     */
    public Funcionario alter(Funcionario f) {
        String sql = "update tbfuncionario set " + "nmFuncionario = ?, " + " cpfFuncionario = ?, "
                + " emailFuncionario = ?, " + " rgFuncionario = ?, " + " situacaoFuncionario = ?, "
                + " enderecoFuncionario = ?, " + " dtNascFuncionario = ?, " + " sexoFuncionario = ?, "
                + " tbCidade_cdCidade = ?, " + " telefoneFuncionario = ?, " + " celularFuncionario = ?, "
                + " cargoFuncionario = ?, " + " loginFuncionario = ?, " + " senhaFuncionario = ?, "
                + " salarioFuncionario = ?, " + " cepFuncionario = ? " + " where cdFuncionario = ? ";

        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {

            stm.setString(1, f.getNmFuncionario());
            stm.setString(2, f.getCpfFuncionario());
            stm.setString(3, f.getEmailFuncionario());
            stm.setString(4, f.getRgFuncionario());
            stm.setString(5, f.getSituacaoFuncionario());
            stm.setString(6, f.getEnderecoFuncionario());

            SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
            java.sql.Date data = new java.sql.Date(format.parse(f.getDtNascFuncionario()).getTime());
            stm.setDate(7, data);

            stm.setString(8, String.valueOf(f.getSexoFuncionario()));
            stm.setInt(9, f.getCidadeFuncionario().getCdCidade());
            stm.setString(10, f.getTelefoneFuncionario());
            stm.setString(11, f.getCelularFuncionario());
            stm.setString(12, f.getCargoFuncionario());
            stm.setString(13, f.getLoginFunconario());

            String senhaParaSalvar = f.getSenhaFuncionario();
            if (senhaParaSalvar != null && !senhaParaSalvar.startsWith("$2")) {
                senhaParaSalvar = br.com.hardsoftware.mercearia.util.PasswordUtil.hash(senhaParaSalvar);
            }
            stm.setString(14, senhaParaSalvar);

            stm.setDouble(15, f.getSalarioFuncionario());
            stm.setString(16, f.getCepFuncionario());
            stm.setInt(17, f.getCodFuncionario());

            stm.execute();

            return f;
        } catch (Exception e) {
            LOG.error("Erro ao alterar funcionario", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            return null;
        }

    }

    @Override
    public boolean delete(Funcionario f) {
        String sql = "update tbfuncionario set situacaoFuncionario = \"Inativo\" where cdFuncionario = ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setInt(1, f.getCodFuncionario());
            stm.execute();

            return true;

        } catch (SQLException e) {
            LOG.error("Erro ao excluir funcionario", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    @Override
    public List<Funcionario> findAll() {
        String sql = "SELECT * FROM tbfuncionario where situacaoFuncionario = \"Ativo\"";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql);
             ResultSet rs = stm.executeQuery()) {
            return mapear(rs);
        } catch (SQLException e) {
            LOG.error("Erro ao listar funcionarios", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    @Override
    public List<Funcionario> findByName(String nome) {
        String sql = "SELECT * FROM tbfuncionario where situacaoFuncionario = \"Ativo\" and nmFuncionario like ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setString(1, "%" + nome + "%");
            try (ResultSet rs = stm.executeQuery()) {
                return mapear(rs);
            }
        } catch (SQLException e) {
            LOG.error("Erro ao buscar funcionarios por nome", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    public List<Funcionario> findInativeByName(String nome) {
        String sql = "SELECT * FROM tbfuncionario where situacaoFuncionario = \"Inativo\" and nmFuncionario like ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setString(1, "%" + nome + "%");
            try (ResultSet rs = stm.executeQuery()) {
                return mapear(rs);
            }
        } catch (SQLException e) {
            LOG.error("Erro ao buscar funcionarios inativos por nome", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    @Override
    public Funcionario findByCod(int cod) {
        String sql = "SELECT * FROM tbfuncionario where situacaoFuncionario = \"Ativo\" and cdFuncionario like ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setInt(1, cod);
            try (ResultSet rs = stm.executeQuery()) {
                List<Funcionario> lista = mapear(rs);
                return lista.isEmpty() ? new Funcionario() : lista.get(lista.size() - 1);
            }
        } catch (SQLException e) {
            LOG.error("Erro ao buscar funcionario por codigo", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    public Funcionario findInativeByCod(int cod) {
        String sql = "SELECT * FROM tbfuncionario where situacaoFuncionario = \"Inativo\" and cdFuncionario like ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setInt(1, cod);
            try (ResultSet rs = stm.executeQuery()) {
                List<Funcionario> lista = mapear(rs);
                return lista.isEmpty() ? new Funcionario() : lista.get(lista.size() - 1);
            }
        } catch (SQLException e) {
            LOG.error("Erro ao buscar funcionario inativo por codigo", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    @Override
    public Funcionario findByCpf(String cpf) {
        String sql = "SELECT * FROM tbfuncionario where situacaoFuncionario = \"Ativo\" and cpfFuncionario like ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setString(1, cpf);
            try (ResultSet rs = stm.executeQuery()) {
                List<Funcionario> lista = mapear(rs);
                return lista.isEmpty() ? new Funcionario() : lista.get(lista.size() - 1);
            }
        } catch (SQLException e) {
            LOG.error("Erro ao buscar funcionario por cpf", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    @Override
    public List<Funcionario> findByCity(Cidade cidade) {
        String sql = "SELECT * FROM tbfuncionario where situacaoFuncionario = \"Ativo\" and tbCidade_cdCidade like ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setInt(1, cidade.getCdCidade());
            try (ResultSet rs = stm.executeQuery()) {
                return mapear(rs);
            }
        } catch (SQLException e) {
            LOG.error("Erro ao buscar funcionarios por cidade", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    @Override
    public List<Funcionario> findInative() {
        String sql = "SELECT * FROM tbfuncionario where situacaoFuncionario = \"Inativo\"";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql);
             ResultSet rs = stm.executeQuery()) {
            return mapear(rs);
        } catch (SQLException e) {
            LOG.error("Erro ao listar funcionarios inativos", e);
            JOptionPane.showMessageDialog(null, "Erro ao Executar SQL: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    private List<Funcionario> mapear(ResultSet rs) throws SQLException {
        ArrayList<Funcionario> array = new ArrayList<>();
        CidadeDao cidadeDao = new CidadeDao();
        SimpleDateFormat d = new SimpleDateFormat("dd/MM/yyyy");
        while (rs.next()) {
            Funcionario funcionario = new Funcionario();

            funcionario.setNmFuncionario(rs.getString("nmFuncionario"));
            funcionario.setCodFuncionario(rs.getInt("cdFuncionario"));
            funcionario.setCpfFuncionario(rs.getString("cpfFuncionario"));
            funcionario.setCidadeFuncionario(cidadeDao.findByCod(rs.getInt("tbCidade_cdCidade")));

            Date data = rs.getDate("dtNascFuncionario");
            funcionario.setDtNascFuncionario("" + d.format(data));

            funcionario.setEnderecoFuncionario(rs.getString("enderecoFuncionario"));
            funcionario.setRgFuncionario(rs.getString("rgFuncionario"));
            funcionario.setSexoFuncionario(rs.getString("sexoFuncionario").charAt(0));
            funcionario.setTelefoneFuncionario(rs.getString("telefoneFuncionario"));
            funcionario.setCelularFuncionario(rs.getString("celularFuncionario"));
            funcionario.setCargoFuncionario(rs.getString("cargoFuncionario"));
            funcionario.setLoginFunconario(rs.getString("loginFuncionario"));
            funcionario.setSenhaFuncionario(rs.getString("senhaFuncionario"));
            funcionario.setSalarioFuncionario(rs.getDouble("salarioFuncionario"));
            funcionario.setSituacaoFuncionario(rs.getString("situacaoFuncionario"));
            funcionario.setEmailFuncionario(rs.getString("emailFuncionario"));
            funcionario.setCepFuncionario(rs.getString("cepFuncionario"));

            array.add(funcionario);
        }
        return array;
    }

}
