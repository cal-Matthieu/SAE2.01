package datasource;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class DS {
    private String Driver;
    private String Url;
    private String Login;
    private String Password;

    public DS() {

        Properties prop = new Properties();
        try (InputStream fis = this.getClass().getClassLoader().getResourceAsStream("config.prop")) {
        //try (InputStream fis = this.getClass().getClassLoader().getResourceAsStream("config_home.prop")) {
            prop.load(fis);
            
            this.Driver = prop.getProperty("driver");
            this.Url = prop.getProperty("url");
            this.Login = prop.getProperty("login");
            this.Password = prop.getProperty("password");
            Class.forName(Driver);
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Erreur de configuration JDBC", e);
        }
    }

    public Connection getConnection() throws Exception {
        return DriverManager.getConnection(Url, Login, Password);
    }

    @Override
    public String toString() {
        return "DS [Driver=" + Driver + ", Url=" + Url + ", Login=" + Login + ", Password=" + Password + "]";
    }
}
