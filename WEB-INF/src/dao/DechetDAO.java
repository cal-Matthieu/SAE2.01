package dao;

import dto.Dechet;
import datasource.DS;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DechetDAO {
    private DS ds;

    public DechetDAO(){
        this.ds = new DS();
    }

    public List<Dechet> findAll(){
        List<Dechet> dechets = new ArrayList<>();

        try(Connection con = ds.getConnection()){
            String query = "SELECT * FROM wastetype";

            PreparedStatement ps = con.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            while(rs.next()){
                Dechet dechet = new Dechet();
                dechet.setId(rs.getInt("id"));
                dechet.setNom(rs.getString("nom"));
                dechet.setPointsPerKilo(rs.getInt("pointsPerKilo"));
                dechets.add(dechet);
            }

            rs.close();
            ps.close();
            con.close();  

        }catch(Exception e){
            e.printStackTrace();
            return null;
        }
        return dechets;
    }
    public Dechet findById(int id){
        try(Connection con = ds.getConnection()){
            String query = "SELECT * FROM wastetype WHERE id = ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if(rs.next()){
                Dechet dechet = new Dechet();
                dechet.setId(rs.getInt("id"));
                dechet.setNom(rs.getString("nom"));
                dechet.setPointsPerKilo(rs.getInt("pointsPerKilo"));
                return dechet;
            }

            rs.close();
            ps.close();
        }catch(Exception e){
            e.printStackTrace();
        }
        return null;
    }

    public void save(Dechet dechet) {
        try (Connection con = ds.getConnection()) {

            String query = "INSERT INTO wastetype(nom,pointsperkilo) VALUES (?,?)";
            PreparedStatement ps = con.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, dechet.getNom());
            ps.setInt(2,dechet.getPointsPerKilo());

            ps.executeUpdate();

            // On récupère l'ID généré par le SERIAL de PostgreSQL
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    dechet.setId(rs.getInt(1)); // Met à jour l'ID de l'objet avant de le renvoyer
                }
            }

            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return;
    }

    public void update(Dechet dechet){
        try (Connection con = ds.getConnection()) {

            String query = "UPDATE wastetype SET nom = ?, pointsperkilo = ? WHERE id = ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, dechet.getNom());
            ps.setInt(2,dechet.getPointsPerKilo());
            ps.setInt(3,dechet.getId());

            ps.executeUpdate();

            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return;
    }
    public void delete(int id){
        try (Connection con = ds.getConnection()){
            String query = "DELETE From wastetype where id = ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, id);

            ps.executeUpdate();

            ps.close();
            con.close();
        }catch (Exception e){
            e.printStackTrace();
        }
        return;
    }
}
