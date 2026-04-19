package controleurs;

import dao.DechetDAO;
import dto.Dechet;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/dechets/*")
public class DechetRestAPI extends BaseRestServlet {
    private final DechetDAO dechetDao = new DechetDAO();

    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        Integer id = getIdFromPath(res, req.getPathInfo(),1);

        if (id == null) {
            sendJsonResponse(res, dechetDao.findAll(), HttpServletResponse.SC_OK);
            return;
        }
        if (id == -1) return;

        Dechet dechet = dechetDao.findById(id);
        if (dechet == null) {
            sendError(res, HttpServletResponse.SC_NOT_FOUND, "Déchet introuvable");
            return;
        }
        sendJsonResponse(res, dechet, HttpServletResponse.SC_OK);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String role = VerifToken.getRole(req, res);
        if(role!=null){
            try {

                Dechet dechet = objectMapper.readValue(req.getInputStream(), Dechet.class);

                if (dechet.getNom() == null || dechet.getNom().isEmpty()) {
                    sendError(res, HttpServletResponse.SC_BAD_REQUEST, "Le nom est obligatoire");
                    return;
                }

                dechetDao.save(dechet);
                sendJsonResponse(res, dechet, HttpServletResponse.SC_CREATED);
            } catch (Exception e) {
                sendError(res, HttpServletResponse.SC_BAD_REQUEST, "JSON invalid");
            }
        }else{
            sendError(res, HttpServletResponse.SC_UNAUTHORIZED, "Vous devez être authentifié pour pouvoir effectuer cette request ( ou votre token est invalide");
        }

    }

    protected void doPut(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String role = VerifToken.getRole(req,res);
        if(role != null){
            Integer id = getIdFromPath(res, req.getPathInfo(),1);
            if (id == null){
                sendError(res, HttpServletResponse.SC_BAD_REQUEST, "ID manquant");
                return;
            }

            if(id == -1) return;

            Dechet existant = dechetDao.findById(id);
            if (existant == null) {
                sendError(res, HttpServletResponse.SC_NOT_FOUND, "Inexistant");
                return;
            }

            try {
                Dechet dechetModifie = objectMapper.readValue(req.getInputStream(), Dechet.class);
                dechetModifie.setId(id);
                dechetDao.update(dechetModifie);
                sendJsonResponse(res, dechetModifie, HttpServletResponse.SC_OK);
            } catch (Exception e) {
                sendError(res, HttpServletResponse.SC_BAD_REQUEST, "JSON invalid");
            }
        }else{
            sendError(res, HttpServletResponse.SC_UNAUTHORIZED, "Vous devez être authentifié pour pouvoir effectuer cette request ( ou votre token est invalide");
        }


    }

    protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String role = VerifToken.getRole(req,res);
        if(role == null || !role.equals("admin")){
            sendError(res, HttpServletResponse.SC_FORBIDDEN, "Vous n'êtes pas authentifié en tant qu'admin ou votre token est invalide");
            return;
        }
            Integer id = getIdFromPath(res, req.getPathInfo(),1);
            if (id == null){
                sendError(res, HttpServletResponse.SC_BAD_REQUEST, "ID manquant");
                return;
            }

            if(id == -1) return;

            if (dechetDao.findById(id) == null) {
                sendError(res, HttpServletResponse.SC_NOT_FOUND, "Inexistant");
                return;
            }

            dechetDao.delete(id);
            res.setStatus(HttpServletResponse.SC_NO_CONTENT);

    }
}