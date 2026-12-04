import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class conexao {
    // Abre uma conexão usando os dados do arquivo db.properties
    public static Connection getConexao() throws SQLException {
        Properties config = new Properties();
        try (FileInputStream arquivo = new FileInputStream("db.properties")) {
            config.load(arquivo);
        } catch (IOException e) {
            throw new SQLException(
                    "Arquivo db.properties não encontrado na pasta do projeto.");
        }
        return DriverManager.getConnection(
                config.getProperty("url"),
                config.getProperty("usuario"),
                config.getProperty("senha"));
    }
}
