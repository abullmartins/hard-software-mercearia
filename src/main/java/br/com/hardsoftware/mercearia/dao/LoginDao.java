/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package br.com.hardsoftware.mercearia.dao;
import br.com.hardsoftware.mercearia.conexao.Conexao;
import br.com.hardsoftware.mercearia.model.Funcionario;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author alyssonkelvim
 */
public class LoginDao {

    private static final Logger LOG = LoggerFactory.getLogger(LoginDao.class);

    /**
     * So entra quem esta "Ativo". Situacao vazia ou desconhecida tambem e recusada: na duvida,
     * negar o acesso e mais seguro do que liberar.
     */
    static boolean podeEntrar(String situacao) {
        return situacao != null && "Ativo".equalsIgnoreCase(situacao.trim());
    }

    public static Funcionario login(String usuario, String senha) throws NoSuchAlgorithmException{
        String sql = "SELECT * FROM tbfuncionario where loginFuncionario = ?";

        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {

            stm.setString(1, usuario);
            try (ResultSet rs = stm.executeQuery()) {

                Funcionario funcionario = null;
                while (rs.next()) {
                    String hashArmazenado = rs.getString("senhaFuncionario");
                    if (!br.com.hardsoftware.mercearia.util.PasswordUtil.confere(senha, hashArmazenado)) {
                        return null;
                    }
                    // Desligar o funcionario no cadastro precisa tirar tambem o acesso ao sistema.
                    if (!podeEntrar(rs.getString("situacaoFuncionario"))) {
                        LOG.warn("Login recusado: funcionario {} nao esta ativo", rs.getInt("cdFuncionario"));
                        return null;
                    }

                    funcionario= new Funcionario();
                    CidadeDao cidadeDao = new CidadeDao();

                    funcionario.setNmFuncionario(rs.getString("nmFuncionario"));
                    funcionario.setCodFuncionario(rs.getInt("cdFuncionario"));
                    funcionario.setCpfFuncionario(rs.getString("cpfFuncionario"));
                    funcionario.setCidadeFuncionario(cidadeDao.findByCod(rs.getInt("tbCidade_cdCidade")));

                    Date data = rs.getDate("dtNascFuncionario");
                    SimpleDateFormat d = new SimpleDateFormat("dd/MM/yyyy");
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
                }
                return funcionario;
            }
        } catch (SQLException e) {
            LOG.error("Erro ao executar login", e);
        }

        return null;
    }
}
