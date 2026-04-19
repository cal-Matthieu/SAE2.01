package controleurs;

import com.fasterxml.jackson.databind.ObjectMapper;
import dao.DepositDAO;
import dto.CollectionPoint;
import dto.Deposit;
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
import java.sql.Date;

@WebServlet("/deposit/*")
public class DepositAPI extends BaseRestServlet{

    private DepositDAO depositDAO = new DepositDAO();

    public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        res.setContentType("application/json;charset=UTF-8");
        PrintWriter out = res.getWriter();

        String info = req.getPathInfo();
        if (info == null || "/".equals(info)) {
            sendJsonResponse(res, depositDAO.findAll(), HttpServletResponse.SC_OK);
            return;
        }


        //verification de plusieurs paramètres
        String[] splits = info.split("/");
        if (splits.length != 2) {
            sendError(res, HttpServletResponse.SC_BAD_REQUEST, "URL invalide");
            return;
        }

        //récupération du premier paramètre
        Integer id = getIdFromPath(res, req.getPathInfo(),1);

        if (id == null) {
            sendJsonResponse(res, depositDAO.findAll(), HttpServletResponse.SC_OK);
            return;
        }

        if (id == -1) return;

        Deposit existe = depositDAO.findById(id);
        if (existe == null) {
            sendError(res, HttpServletResponse.SC_NOT_FOUND, "Deposit non trouvé");
            return;
        }

        String jsonstring = objectMapper.writeValueAsString(depositDAO.findById(id));
        //vérification de l'ID
        Reader reader = new StringReader(jsonstring);
        Deposit deposit = objectMapper.readValue(reader, Deposit.class);

        if (deposit.getId() == 0){
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
        }

        out.println(jsonstring);
        return;
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {

        res.setContentType("application/json;charset=UTF-8");
        PrintWriter out = res.getWriter();
        String role = VerifToken.getRole(req,res);
        if(role != null) {
            Deposit deposit = objectMapper.readValue(req.getInputStream(), Deposit.class);

            if (deposit.getPoids() < 0) {
                res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Le poid n'est pas valable");
            } else {
                int l = 0;
                try {
                    l = depositDAO.save(deposit);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                if (l < 1) {
                    res.sendError(HttpServletResponse.SC_FORBIDDEN, "Erreur d'insertion");
                } else {

                }
            }
            String jsonstring = objectMapper.writeValueAsString(deposit);
            res.setStatus(HttpServletResponse.SC_CREATED);
            out.println(jsonstring);
            return;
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

            Deposit existingDeposite = depositDAO.findById(id);
            if (existingDeposite == null){
                sendError(res, HttpServletResponse.SC_NOT_FOUND, "Deposit non trouvé");
                return;
            }
            try{
                Deposit patch = objectMapper.readValue(req.getInputStream(), Deposit.class);

                if(patch.getId() != 0){
                    existingDeposite.setId(patch.getId());
                }
                if(patch.getAdresse() != null){
                    existingDeposite.setAdresse(patch.getAdresse());
                }
                if (patch.getPointid() != null){
                    existingDeposite.setPointid(patch.getPointid());
                }
                if (patch.getUserid() != null){
                    existingDeposite.setUserid(patch.getUserid());
                }
                if(patch.getWastetypeid() != null){
                    existingDeposite.setWastetypeid(patch.getWastetypeid());
                }
                if (patch.getNameDechet() != null) {
                    existingDeposite.setNameDechet(patch.getNameDechet());
                }
                if (patch.getPoids() != 0.0){
                    existingDeposite.setPoids(patch.getPoids());
                }
                if (patch.getDatedepot() != null){
                    existingDeposite.setDatedepot((Date) patch.getDatedepot());
                }
                if (patch.getCollecte() != null) {
                    existingDeposite.setCollecte(patch.getCollecte());
                }

                if(!depositDAO.update(existingDeposite)){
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
    public void doPut(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        res.setContentType("application/json;charset=UTF-8");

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

        Deposit depositeExistant = depositDAO.findById(id);
        if (depositeExistant == null) {
            sendError(res, HttpServletResponse.SC_NOT_FOUND, "Point non trouvé");
            return;
        }
        try {
            Deposit depositModif = objectMapper.readValue(req.getInputStream(), Deposit.class);
            depositModif.setId(id);

            if (!depositDAO.update(depositModif)) {
                sendError(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erreur de mise à jour");
                return;
            }

            sendJsonResponse(res, depositModif, HttpServletResponse.SC_OK);
        } catch (Exception e) {
            sendError(res, HttpServletResponse.SC_BAD_REQUEST, "JSON invalide");
        }
    }

    @Override
    public void doDelete(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        sendError(res, HttpServletResponse.SC_BAD_REQUEST, "Méthode non implémentée");
    }


  //  curl -i -H 'Content-Type: application/json' -d '{"userid":2, "pointid":2, "wastetypeid":2, "poids":13}'      -X POST http://localhost:8080/context_ecodrop/deposit/
}
