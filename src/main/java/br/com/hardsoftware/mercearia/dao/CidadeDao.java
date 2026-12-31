package br.com.hardsoftware.mercearia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import br.com.hardsoftware.mercearia.conexao.Conexao;
import br.com.hardsoftware.mercearia.model.Cidade;
import br.com.hardsoftware.mercearia.model.Estado;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CidadeDao {

    private static final Logger LOG = LoggerFactory.getLogger(CidadeDao.class);

    public Cidade findByCod(int cod) {
        String sql = "SELECT * FROM tbcidade where cdCidade = ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setInt(1, cod);
            try (ResultSet rs = stm.executeQuery()) {
                Cidade c = new Cidade();
                while (rs.next()) {
                    c = new Cidade();
                    c.setNmCidade(rs.getString("nmCidade"));
                    c.setCdCidade(rs.getInt("cdCidade"));
                    EstadoDao e = new EstadoDao();
                    c.setEstado(e.findByCod(rs.getInt("tbEstado_cdEstado")));

                }
                return c;
            }
        } catch (SQLException e) {
            LOG.error("Erro ao buscar cidade por codigo", e);
        }

        return null;
    }

    public ArrayList<Cidade> findByEstado(Estado estado) {
        String sql = "SELECT * FROM tbcidade where tbestado_cdEstado = ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setInt(1, estado.getCodEstado());
            try (ResultSet rs = stm.executeQuery()) {
                ArrayList<Cidade> array = new ArrayList<Cidade>();
                while (rs.next()) {
                    Cidade cidade = new Cidade();

                    cidade.setCdCidade(rs.getInt("cdCidade"));
                    cidade.setNmCidade(rs.getString("nmCidade"));
                    cidade.setEstado(estado);
                    array.add(cidade);
                }
                return array;
            }
        } catch (SQLException e) {
            LOG.error("Erro ao buscar cidades por estado", e);
        }

        return null;
    }

}
