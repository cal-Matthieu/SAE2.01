package dto;

public class UserScoreDTO {
    private String login;
    private double score;

    public UserScoreDTO(String login, double score) {
        this.login = login;
        this.score = score;
    }

    // Getters pour Jackson (JSON)
    public String getLogin() { return login; }
    public double getScore() { return score; }
}