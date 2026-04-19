package controleurs;

import com.fasterxml.jackson.databind.ObjectMapper;
import dao.DepositDAO;
import dao.UsersDAO;
import dto.CollectionPoint;
import dto.Deposit;
import dto.UserScoreDTO;
import dto.Users;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.Reader;
import java.io.StringReader;

@WebServlet("/users/*")
public class UsersAPI extends BaseRestServlet{

    private UsersDAO usersDAO = new UsersDAO();
    private ObjectMapper objectMapper = new ObjectMapper();

    public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        res.setContentType("application/json;charset=UTF-8");
        PrintWriter out = res.getWriter();

        //verification de paramètre
        String info = req.getPathInfo();
        if (info == null || info.equals("/")) {
            sendJsonResponse(res, usersDAO.findAll(), HttpServletResponse.SC_OK);
            return;
        }

        //verification de plusieurs paramètres
        String[] splits = info.split("/");
        if (splits.length != 2) {
            res.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        //récupération du premier paramètre
        String requete = splits[1];
        if(requete.equals("leaderboard")){
            String jsonstring = objectMapper.writeValueAsString(usersDAO.getLeaderboard());
            out.println(jsonstring);
        }
        return;
    }
    @Override
    public void doPut(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        res.setContentType("application/json;charset=UTF-8");
        PrintWriter out = res.getWriter();

        String info = req.getPathInfo();
        if (info == null || "/".equals(info)) {
            sendError(res, HttpServletResponse.SC_BAD_REQUEST, "ID manquant");
            return;
        }
        String[] splits = info.split("/");
        if (splits.length != 2) {
            sendError(res, HttpServletResponse.SC_BAD_REQUEST, "URL invalide");
            return;
        }
        int id = getIdFromPath(res, info, 1);
        if (id == -1) return;

        Users existUser = usersDAO.findById(id);
        if (existUser == null){
            sendError(res, HttpServletResponse.SC_NOT_FOUND, "Point non trouvé");
            return;
        }

        try{
            Users usersModif = objectMapper.readValue(req.getInputStream(), Users.class);
            usersModif.setId(id);

            if(!usersDAO.update(usersModif)){
                sendError(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erreur de mise à jour");
                return;
            }
            sendJsonResponse(res, usersModif, HttpServletResponse.SC_OK);
        }catch (Exception e) {
            sendError(res, HttpServletResponse.SC_BAD_REQUEST, "JSON invalide");
        }
    }
    protected void doPatch(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        PrintWriter out = res.getWriter();
        String role = VerifToken.getRole(req,res);
        if(role != null){
            String info = req.getPathInfo();
            if (info == null || "/".equals(info)) {
                sendError(res, HttpServletResponse.SC_BAD_REQUEST, "ID manquant");
                return;
            }

            String[] splits = info.split("/");
            if (splits.length != 2) {
                res.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            int id = getIdFromPath(res, info, 1);
            if (id == -1) return;

            Users existingUser = usersDAO.findById(id);
            if (existingUser == null){
                sendError(res, HttpServletResponse.SC_NOT_FOUND, "User non trouvé");
                return;
            }

            try{
                Users patch = objectMapper.readValue(req.getInputStream(), Users.class);

                if(patch.getLogin() != null){
                    existingUser.setLogin(patch.getLogin());
                }
                if(patch.getPassword() != null){
                    existingUser.setPassword(patch.getPassword());
                }
                if (patch.getRole() != null){
                    existingUser.setRole(patch.getRole());
                }

                if(!usersDAO.update(existingUser)){
                    sendError(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erreur de mise à jour");
                    return;
                }

            }catch (Exception e) {
                sendError(res, HttpServletResponse.SC_BAD_REQUEST, "JSON invalide");
            }
        }else{
            sendError(res, HttpServletResponse.SC_UNAUTHORIZED, "Vous devez être authentifié pour pouvoir effectuer cette request ( ou votre token est invalide");
        }

    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        sendError(res, HttpServletResponse.SC_BAD_REQUEST, "Méthode non implémentée");
    }


    @Override
    public void doDelete(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        sendError(res, HttpServletResponse.SC_BAD_REQUEST, "Méthode non implémentée");

    }


}
