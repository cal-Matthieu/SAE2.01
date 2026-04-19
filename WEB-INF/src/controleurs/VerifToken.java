package controleurs;

import datasource.DS;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Base64;

public class VerifToken {
    public static String getRole(HttpServletRequest req, HttpServletResponse res) {
        String role = null;
        String authorization = req.getHeader("Authorization");
        if(authorization == null || !authorization.startsWith("Basic")){
            res.setStatus(401);
        }else {
            String token = authorization.substring("Basic".length()).trim();
            role = VerifToken.verifToken(token);
        }
        return role;
    }

    public static String verifToken(String token){
        String result = null;

        try {
            byte[] base64 = Base64.getDecoder().decode(token);
            String decoded = new String(base64, StandardCharsets.UTF_8);
            int idx = decoded.indexOf(':');

            if(idx < 0) {
                result = null;
            }else{
                String login = decoded.substring(0,idx);
                String pwd = decoded.substring(idx+1);

                DS ds = new DS();
                Connection con = ds.getConnection();

                String query = "SELECT * FROM users WHERE login = ? AND password = ?";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setString(1,login);
                ps.setString(2, pwd);

                ResultSet rs = ps.executeQuery();
                if(rs.next()){
                    result = rs.getString("role");
                }

                rs.close();
                ps.close();
                con.close();

            }


        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;

    }
}
