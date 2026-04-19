package dao;

import datasource.DS;
import dto.CollectionPoint;
import dto.StatusPointDTO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class CollectionPointDAO {
    private DS ds = new DS();

    public CollectionPointDAO(){
        this.ds = new DS();
    }

    public List<CollectionPoint> findAll(){
        List<CollectionPoint> collectionPoints = new ArrayList<>();
        CollectionPoint collectionPoint;
        try(Connection con = ds.getConnection()){
            String query = "SELECT * FROM collectionpoint";

            PreparedStatement ps = con.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            while(rs.next()){
                collectionPoint = new CollectionPoint();
                collectionPoint.setId(rs.getInt("id"));
                collectionPoint.setAdresse(rs.getString("adresse"));
                collectionPoint.setCapaciteMax(rs.getInt("capaciteMax"));
                collectionPoints.add(collectionPoint);
            }

            rs.close();
            ps.close();
            con.close();

        }catch(Exception e){
            e.printStackTrace();
            return null;
        }
        return collectionPoints;
    }
    public CollectionPoint findById(int id){
        try(Connection con = ds.getConnection()){
            String query = "SELECT * FROM collectionPoint where id = ? ";

            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1,id);
            ResultSet rs = ps.executeQuery();

            if(rs.next()){
                CollectionPoint collectionPoint = new CollectionPoint();
                collectionPoint.setId(rs.getInt("id"));
                collectionPoint.setAdresse(rs.getString("adresse"));
                collectionPoint.setCapaciteMax(rs.getInt("capaciteMax"));
                return collectionPoint;
            }

            rs.close();
            ps.close();
            con.close();

        }catch(Exception e){
            e.printStackTrace();
        }
        return null;
    }
    public boolean update(CollectionPoint collectionPoint){
        try (Connection con = ds.getConnection()) {

            String query = "UPDATE collectionPoint SET adresse = ?, capaciteMax = ? WHERE id = ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, collectionPoint.getAdresse());
            ps.setInt(2,collectionPoint.getCapaciteMax());
            ps.setInt(3,collectionPoint.getId());

            ps.executeUpdate();

            ps.close();
            con.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public void delete(int id){
        try (Connection con = ds.getConnection()){
            String query = "Update collectionPoint SET capaciteMax = 0 where id = ?";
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

    public StatusPointDTO getStatus(int pointId) {
        String query = "SELECT p.id, p.adresse, p.capaciteMax, " +
                "COALESCE(SUM(d.poids), 0) AS poidsTotal " +
                "FROM collectionpoint p " +
                "LEFT JOIN deposit d ON p.id = d.pointId " +
                "WHERE p.id = ? " +
                "GROUP BY p.id, p.adresse, p.capaciteMax";

        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, pointId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                double capaciteMax = rs.getDouble("capaciteMax");
                double poidsTotal = rs.getDouble("poidsTotal");

                double pourcentage = (poidsTotal / capaciteMax) * 100;
                boolean isFull = poidsTotal >= capaciteMax;

                StatusPointDTO status = new StatusPointDTO();
                status.setId(rs.getInt("id"));
                status.setAdresse(rs.getString("adresse"));
                status.setRemplissage(pourcentage);
                status.setFull(isFull);

                return status;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<CollectionPoint> findOverlodead(){
        List<CollectionPoint> all = this.findAll();
        List<CollectionPoint> overloaded = new ArrayList<>();

        for(CollectionPoint p : all){
            if(this.getStatus(p.getId()).getRemplissage() > 80){
                overloaded.add(p);
            }
        }

        return overloaded;
    }
}
