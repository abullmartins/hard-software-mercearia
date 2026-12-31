package br.com.hardsoftware.mercearia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import br.com.hardsoftware.mercearia.conexao.Conexao;
import br.com.hardsoftware.mercearia.model.Estado;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EstadoDao {

    private static final Logger LOG = LoggerFactory.getLogger(EstadoDao.class);

    public Estado findByCod(int cod) {
        String sql = "SELECT * FROM tbestado where cdEstado = ?";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql)) {
            stm.setInt(1, cod);
            try (ResultSet rs = stm.executeQuery()) {
                Estado c = new Estado();
                while (rs.next()) {
                    c = new Estado();
                    c.setNmEstado(rs.getString("nmEstado"));
                    c.setCodEstado(rs.getInt("cdEstado"));
                    c.setSiglaEstado(rs.getString("siglaEstado"));
                }
                return c;
            }
        } catch (SQLException e) {
            LOG.error("Erro ao buscar estado por codigo", e);
        }

        return null;
    }

    public ArrayList<Estado> findAll() {
        String sql = "SELECT * FROM tbestado ";
        try (Connection con = Conexao.getDataSource().getConnection();
             PreparedStatement stm = con.prepareStatement(sql);
             ResultSet rs = stm.executeQuery()) {

            ArrayList<Estado> array = new ArrayList<Estado>();
            while (rs.next()) {
                Estado estado = new Estado();

                estado.setCodEstado(rs.getInt("cdEstado"));
                estado.setNmEstado(rs.getString("nmEstado"));
                estado.setSiglaEstado(rs.getString("siglaEstado"));
                array.add(estado);
            }
            return array;
        } catch (SQLException e) {
            LOG.error("Erro ao listar estados", e);
        }

        return null;
    }

}
