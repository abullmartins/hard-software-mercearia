package br.com.hardsoftware.mercearia.conexao;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import javax.swing.JOptionPane;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Conexao {

    private static final Logger LOG = LoggerFactory.getLogger(Conexao.class);
    private static HikariDataSource dataSource;
    private static boolean falhouInicializacao = false;
    public static String status = "Não conectou...";

    private static synchronized HikariDataSource inicializar() {
        if (dataSource != null) {
            return dataSource;
        }
        if (falhouInicializacao) {
            // Ja tentamos e falhamos antes: falha de forma clara e imediata,
            // sem tentar reconectar nem reexibir o dialogo de erro a cada chamada.
            throw new IllegalStateException(
                    "Nao foi possivel conectar ao banco de dados. Verifique config.properties.");
        }
        Properties props = carregarConfig();

        HikariConfig config = new HikariConfig();
        String url = "jdbc:mysql://" + props.getProperty("db.host", "localhost")
                + ":" + props.getProperty("db.port", "3306")
                + "/" + props.getProperty("db.name", "bdmercado")
                + "?useUnicode=true&characterEncoding=UTF-8&serverTimezone=America/Sao_Paulo";
        config.setJdbcUrl(url);
        config.setUsername(props.getProperty("db.user", "root"));
        config.setPassword(props.getProperty("db.password", ""));
        config.setMaximumPoolSize(10);
        config.setConnectionTimeout(10_000);

        try {
            dataSource = new HikariDataSource(config);
            status = "STATUS--->Conectado com sucesso!";
            LOG.info("Pool de conexoes inicializado com sucesso para {}", url);
        } catch (Exception e) {
            status = "STATUS--->Não foi possível realizar conexão";
            falhouInicializacao = true;
            LOG.error("Falha ao inicializar pool de conexoes", e);
            JOptionPane.showMessageDialog(null,
                    "Não foi possível conectar ao Banco de Dados:\n\n" + e.getMessage(),
                    "ERRO - Problemas na Conexão com o Banco", JOptionPane.ERROR_MESSAGE);
            throw new IllegalStateException(
                    "Nao foi possivel conectar ao banco de dados. Verifique config.properties.", e);
        }
        return dataSource;
    }

    private static Properties carregarConfig() {
        Properties props = new Properties();
        Path externo = Path.of("config.properties");
        try {
            if (Files.exists(externo)) {
                try (InputStream in = new FileInputStream(externo.toFile())) {
                    props.load(in);
                    LOG.info("Configuracao carregada de {}", externo.toAbsolutePath());
                    return props;
                }
            }
            try (InputStream in = Conexao.class.getResourceAsStream("/config.properties")) {
                if (in != null) {
                    props.load(in);
                }
            }
        } catch (IOException e) {
            LOG.warn("Nao foi possivel ler config.properties, usando valores padrao", e);
        }
        return props;
    }

    public static javax.sql.DataSource getDataSource() {
        return inicializar();
    }
}
