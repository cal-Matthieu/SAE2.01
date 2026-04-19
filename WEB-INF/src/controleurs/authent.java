package controleurs;

import datasource.DS;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.sound.midi.Soundbank;
import java.io.Console;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLOutput;
import java.util.Base64;
import java.util.UUID;

@WebServlet("/auth/token")
public class authent  extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            PrintWriter out = res.getWriter();

            //Recupération des informations du users
            String login = req.getParameter("login");
            String pwd = req.getParameter("password");

            //Init du DS pour les requêtes
            DS ds = new DS();
            Connection con = ds.getConnection();

            //Requete pour verif si le users est bien dans la base
            String query = "SELECT * FROM users WHERE login = ? AND password =?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, login);
            ps.setString(2, pwd);

            System.out.println("REQUETE : ");
            System.out.println(ps);

            ResultSet rs = ps.executeQuery();
            if(rs.next()){ //On genere le token
                String loginpwd = login+":"+pwd;
                String tokenBase64 = Base64.getEncoder().encodeToString(loginpwd.getBytes());

                out.println("Votre token : ");
                out.println(tokenBase64);

            }else{
                out.println("Vous êtes inconnu ici");
            }


            //close la connectin
            con.close();
            rs.close();
            ps.close();



        }catch (Exception e){
            e.printStackTrace();
        }
    }
}
