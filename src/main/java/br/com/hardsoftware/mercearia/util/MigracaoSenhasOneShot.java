package br.com.hardsoftware.mercearia.util;

import br.com.hardsoftware.mercearia.conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class MigracaoSenhasOneShot {

    public static void main(String[] args) throws Exception {
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement select = con.prepareStatement(
                     "SELECT cdFuncionario, senhaFuncionario FROM tbfuncionario");
             ResultSet rs = select.executeQuery()) {

            int migrados = 0;
            while (rs.next()) {
                int cod = rs.getInt("cdFuncionario");
                String senhaAtual = rs.getString("senhaFuncionario");
                if (senhaAtual == null || senhaAtual.startsWith("$2")) {
                    continue;
                }
                String hash = PasswordUtil.hash(senhaAtual);
                try (PreparedStatement update = con.prepareStatement(
                        "UPDATE tbfuncionario SET senhaFuncionario = ? WHERE cdFuncionario = ?")) {
                    update.setString(1, hash);
                    update.setInt(2, cod);
                    update.executeUpdate();
                }
                migrados++;
            }
            System.out.println("Senhas migradas para hash BCrypt: " + migrados);
        }
    }
}
