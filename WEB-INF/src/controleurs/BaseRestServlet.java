package controleurs;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class BaseRestServlet extends HttpServlet {
    protected final ObjectMapper objectMapper = new ObjectMapper();

    protected String getStringFromPath(String pathInfo, int index) {
        if (pathInfo == null || "/".equals(pathInfo)) return null;
        String[] splits = pathInfo.split("/");
        return splits.length > index ? splits[index] : null;
    }

    protected Integer getIdFromPath(HttpServletResponse res, String pathInfo, int index) throws IOException {
        String val = getStringFromPath(pathInfo, index);
        if (val == null){
            //sendError(res, HttpServletResponse.SC_BAD_REQUEST, "Format d'URL invalide");
            return null;
        }
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            sendError(res, HttpServletResponse.SC_BAD_REQUEST, "L'ID doit être un nombre entier");
            return -1;
        }
    }

    // envoie d'une réponse
    protected void sendJsonResponse(HttpServletResponse res, Object data, int status) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        res.setStatus(status);
        if (data != null) {
            res.getWriter().println(objectMapper.writeValueAsString(data));
        }
    }

    // Envoie une erreur formatée
    protected void sendError(HttpServletResponse res, int status, String message) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        res.setStatus(status);
        res.getWriter().println("{\"error\": \"" + message + "\"}");
    }
}