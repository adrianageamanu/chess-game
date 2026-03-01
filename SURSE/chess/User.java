package chess;

import java.util.ArrayList;
import java.util.List;

public class User {
    private String email;
    private String password;
    private List<Game> activeGames;
    private int totalPoints;

    public User(String email, String password) {
        this.email = email;
        this.password = password;

        this.activeGames = new ArrayList<>();
        this.totalPoints = 0;
    }

    public void addGame(Game game) {
        activeGames.add(game);
    }

    public void removeGame(Game game) {
        activeGames.remove(game);
    }

    public List<Game> getActiveGames() {
        return activeGames;
    }

    public int getPoints() {
        return totalPoints;
    }

    public void setPoints(int points) {
        totalPoints = points;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getPassword() {
        return password;
    }

}
