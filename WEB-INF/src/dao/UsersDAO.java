package dao;

import datasource.DS;
import dto.Users;
import dto.UserScoreDTO;
import dto.Users;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class UsersDAO {

    private DS ds;

    public UsersDAO(){
        this.ds = new DS();
    }
    public Users findById(Integer id){
        try(Connection con = ds.getConnection()){
            String query = "SELECT * FROM users where id = ? ";

            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1,id);
            ResultSet rs = ps.executeQuery();

            if(rs.next()){
                Users users = new Users();
                users.setId(rs.getInt("id"));
                users.setLogin(rs.getString("login"));
                users.setPassword(rs.getString("password"));
                users.setRole(rs.getString("role"));
                return users;
            }
            rs.close();
            ps.close();
            con.close();

        }catch(Exception e){
            e.printStackTrace();
        }
        return null;
    }
    public List<Users> findAll(){
        return null;
    }
    public void save(Users users){

    }
    public boolean update(Users users){
        try(Connection con = ds.getConnection()){
            String query = "UPDATE users set login = ?, password = ?, role = ? WHERE id = ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, users.getLogin());
            ps.setString(2,users.getPassword());
            ps.setString(3,users.getRole());
            ps.setInt(4,users.getId());

            ps.executeUpdate();

            ps.close();
            con.close();

            return true;
        }catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public void delete(Integer id){

    }
    public List<UserScoreDTO> getLeaderboard() {
        List<UserScoreDTO> leaderboard = new ArrayList<>();
        String query = "SELECT u.login, SUM(d.poids * w.pointsPerKilo) AS totalScore " +
                "FROM users u " +
                "JOIN deposit d ON u.id = d.userId " +
                "JOIN wasteType w ON d.wasteTypeId = w.id " +
                "GROUP BY u.id, u.login " +
                "ORDER BY totalScore DESC " +
                "LIMIT 10";

        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                leaderboard.add(new UserScoreDTO(
                        rs.getString("login"),
                        rs.getDouble("totalScore")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return leaderboard;
    }

}
