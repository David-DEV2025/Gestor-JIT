import java.sql.Connection;
import java.sql.DriverManager;

public class TestJdbc {
    public static void main(String[] args) {
        try {
            Class.forName("org.sqlite.JDBC"); // força carregamento do driver
            Connection conn = DriverManager.getConnection("jdbc:sqlite:gestor.db");
            System.out.println("Conexão OK!");
            conn.close();
        } catch (Exception e) {
            System.out.println("ERRO:");
            e.printStackTrace();
        }
    }
}