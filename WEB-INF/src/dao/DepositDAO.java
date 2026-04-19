package dao;

import datasource.DS;
import dto.Deposit;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DepositDAO {

    private DS ds;

    public DepositDAO(){
        this.ds = new DS();
    }
    public List<Deposit> findAll() {
        List<Deposit> deposits = new ArrayList<>();
        // Requête avec jointures pour les infos textuelles
        String query = "SELECT d.id, d.poids, d.userId, d.datedepot, d.collecte, w.nom AS waste_name, p.adresse AS point_address " +
                "FROM deposit d " +
                "JOIN wasteType w ON d.wasteTypeId = w.id " +
                "JOIN collectionpoint p ON d.pointId = p.id";
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Deposit d = new Deposit();
                d.setId(rs.getInt("id"));
                d.setPoids(rs.getDouble("poids"));
                d.setUserid(rs.getInt("userId"));
                d.setNameDechet(rs.getString("waste_name"));
                d.setAdresse(rs.getString("point_address"));
                d.setDatedepot(rs.getDate("datedepot"));
                d.setCollecte(rs.getBoolean("collecte"));
                deposits.add(d);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return deposits;
    }
    public int save(Deposit deposit) throws Exception {
        double poidsActuel = getSommePoidsByPoint(deposit.getPointid());
        int capaciteMax = getCapaciteMax(deposit.getPointid());

        if (poidsActuel + deposit.getPoids() > capaciteMax) {
            return 0;
        }

        String query = "INSERT INTO deposit (userId, pointId, wasteTypeId, poids) VALUES (?, ?, ?, ?)";
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, deposit.getUserid());
            ps.setInt(2, deposit.getPointid());
            ps.setInt(3, deposit.getWastetypeid());
            ps.setDouble(4, deposit.getPoids());
            int l  = ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    deposit.setId(rs.getInt(1)); // Met à jour l'ID de l'objet avant de le renvoyer
                }
            }
            return l;
        }
    }


    public double getSommePoidsByPoint(int pointId) {
        String query = "SELECT SUM(poids) FROM deposit WHERE pointId = ?";
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, pointId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getDouble(1); // Retourne la somme totale des dépôts
            }
        } catch (Exception e) { e.printStackTrace(); }
        return 0.0;
    }

    public int getCapaciteMax(int pointId) {
        String query = "SELECT capaciteMax FROM collectionpoint WHERE id = ?";
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, pointId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("capaciteMax");
            }
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }



    public Deposit findById(int id){
        Deposit deposit = null;

        try(Connection con = ds.getConnection()){
            String query = "SELECT d.id, d.poids, d.userId, d.pointId, d.wasteTypeId, d.datedepot, d.collecte, " +
                    "w.nom AS waste_name, p.adresse AS point_address " +
                    "FROM deposit d " +
                    "JOIN wasteType w ON d.wasteTypeId = w.id " +
                    "JOIN collectionpoint p ON d.pointId = p.id WHERE d.id = ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if(rs.next()){
                deposit = new Deposit();
                deposit.setId(rs.getInt("id"));
                deposit.setPoids(rs.getDouble("poids"));
                deposit.setUserid(rs.getInt("userId"));
                deposit.setNameDechet(rs.getString("waste_name"));
                deposit.setAdresse(rs.getString("point_address"));
                deposit.setPointid(rs.getInt("pointId"));
                deposit.setWastetypeid(rs.getInt("wasteTypeId"));
                deposit.setDatedepot(rs.getDate("datedepot"));
                deposit.setCollecte(rs.getBoolean("collecte"));
            }

            rs.close();
            ps.close();
            con.close();

        }catch(Exception e){
            e.printStackTrace();
        }
        return deposit;
    }

    public boolean update(Deposit deposit){
        try (Connection con = ds.getConnection()) {

            String query = "UPDATE deposit SET userid = ?, pointid = ?, wastetypeid = ?, poids = ?, datedepot = ?, collecte = ?  WHERE id = ?";
            PreparedStatement ps = con.prepareStatement(query);

            ps.setInt(1,deposit.getUserid());
            ps.setInt(2,deposit.getPointid());
            ps.setInt(3,deposit.getWastetypeid());
            ps.setDouble(4,deposit.getPoids());
            ps.setDate(5,deposit.getDatedepot());
            ps.setBoolean(6,deposit.getCollecte() != null ? deposit.getCollecte() : false);
            ps.setInt(7,deposit.getId());

            ps.executeUpdate();

            ps.close();
            con.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public void delete(Deposit deposit){

    }

}
