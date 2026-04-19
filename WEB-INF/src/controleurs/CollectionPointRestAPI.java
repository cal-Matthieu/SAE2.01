package controleurs;

import dao.CollectionPointDAO;
import dto.CollectionPoint;
import dto.StatusPointDTO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/points/*")
public class CollectionPointRestAPI extends BaseRestServlet{

    private final CollectionPointDAO collectionPointDao = new CollectionPointDAO();

    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        String role = VerifToken.getRole(req, res);


        String info = req.getPathInfo();

        String segment1 = getStringFromPath(info, 1);
        String segment2 = getStringFromPath(info, 2);
        String segment3 = getStringFromPath(info, 3);

        if ("overloaded".equalsIgnoreCase(segment1)) {
            if(role.equals("admin")){
                if (segment2 != null) {
                    sendError(res, HttpServletResponse.SC_BAD_REQUEST, "URL invalide");
                    return;
                }
                sendJsonResponse(res, collectionPointDao.findOverlodead(), HttpServletResponse.SC_OK);
                return;
            }else{
                sendError(res,HttpServletResponse.SC_BAD_REQUEST, "Vous n'êtes pas admin, ou token invalide");
            }

        }


        Integer id = getIdFromPath(res, info,1);
        if (id == null) {
            sendJsonResponse(res, collectionPointDao.findAll(), HttpServletResponse.SC_OK);
            return;
        }
        if (id == -1) return;

        if (segment2 != null) {
            if (!"status".equalsIgnoreCase(segment2)) {
                sendError(res, HttpServletResponse.SC_BAD_REQUEST, "Sous-ressource inconnue");
                return;
            }
            if (segment3 != null) {
                sendError(res, HttpServletResponse.SC_BAD_REQUEST, "URL invalide");
                return;
            }
            StatusPointDTO status = collectionPointDao.getStatus(id);
            if (status == null) {
                sendError(res, HttpServletResponse.SC_NOT_FOUND, "Point non trouvé");
                return;
            }
            sendJsonResponse(res, status, HttpServletResponse.SC_OK);
            return;
        }

        CollectionPoint cp = collectionPointDao.findById(id);
        if (cp == null) {
            sendError(res, HttpServletResponse.SC_NOT_FOUND, "Point non trouvé");
            return;
        }
        sendJsonResponse(res, cp, HttpServletResponse.SC_OK);
    }



    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        sendError(res, HttpServletResponse.SC_BAD_REQUEST, "Méthode non implémentée");
    }

    protected void doPut(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");

        String role = VerifToken.getRole(req,res);
        if(role != null){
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

            CollectionPoint existant = collectionPointDao.findById(id);
            if (existant == null) {
                sendError(res, HttpServletResponse.SC_NOT_FOUND, "Point non trouvé");
                return;
            }

            try {
                CollectionPoint collectionPointModif = objectMapper.readValue(req.getInputStream(), CollectionPoint.class);
                collectionPointModif.setId(id);

                if (!collectionPointDao.update(collectionPointModif)) {
                    sendError(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erreur de mise à jour");
                    return;
                }

                sendJsonResponse(res, collectionPointModif, HttpServletResponse.SC_OK);
            } catch (Exception e) {
                sendError(res, HttpServletResponse.SC_BAD_REQUEST, "JSON invalide");
            }
        }else{
            sendError(res, HttpServletResponse.SC_UNAUTHORIZED, "Vous devez être authentifié pour pouvoir effectuer cette request ( ou votre token est invalide");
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

            CollectionPoint existingCollectionPoint = collectionPointDao.findById(id);
            if (existingCollectionPoint == null) {
                sendError(res, HttpServletResponse.SC_NOT_FOUND, "Point non trouvé");
                return;
            }

            try {
                CollectionPoint patch = objectMapper.readValue(req.getInputStream(), CollectionPoint.class);

                if (patch.getAdresse() != null) {
                    existingCollectionPoint.setAdresse(patch.getAdresse());
                }
                if (patch.getCapaciteMax() != 0) {
                    existingCollectionPoint.setCapaciteMax(patch.getCapaciteMax());
                }

                if (!collectionPointDao.update(existingCollectionPoint)) {
                    sendError(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erreur de mise à jour");
                    return;
                }

                sendJsonResponse(res, existingCollectionPoint, HttpServletResponse.SC_OK);
            } catch (Exception e) {
                sendError(res, HttpServletResponse.SC_BAD_REQUEST, "JSON invalide");
            }
        }else{
            sendError(res, HttpServletResponse.SC_UNAUTHORIZED, "Vous devez être authentifié pour pouvoir effectuer cette request ( ou votre token est invalide");
        }



    }
    protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        res.setContentType("application/json;charset=UTF-8");

        String role = VerifToken.getRole(req,res);
        if(role == null){
            sendError(res, HttpServletResponse.SC_FORBIDDEN, "Votre token est invalide, il est vide");
            return;
        }
        if(role.equals("admin")){
            String info = req.getPathInfo();
            if (info == null || "/".equals(info)) {
                sendError(res, HttpServletResponse.SC_BAD_REQUEST, "ID manquant");
                return;
            }

            int id = getIdFromPath(res, info, 1);
            if (id == -1) return;

            String action = getStringFromPath(info, 2);
            if (action == null) {
                sendError(res, HttpServletResponse.SC_BAD_REQUEST, "Format attendu : /points/{id}/clear");
                return;
            }

            if (!"clear".equalsIgnoreCase(action)) {
                sendError(res, HttpServletResponse.SC_BAD_REQUEST, "Action inconnue (utilisez 'clear')");
                return;
            }

            CollectionPoint existant = collectionPointDao.findById(id);
            if (existant == null) {
                sendError(res, HttpServletResponse.SC_NOT_FOUND, "Point non trouvé");
                return;
            }

            try{
                collectionPointDao.delete(id);
            }catch (Exception e){
                sendError(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erreur vidage");
                return;
            }

            res.setStatus(HttpServletResponse.SC_NO_CONTENT);
        }else{
            sendError(res, HttpServletResponse.SC_FORBIDDEN, "Vous n'êtes pas authentifié en tant qu'admin");
            return;
        }
    }
}