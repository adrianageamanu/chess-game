package chess;

import gui.LoginFrame;
import org.json.simple.parser.ParseException;
import javax.swing.*;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class Main {
    private static Main instance;
    private List<User> users;
    private Map<Long, Game> games;
    private User currentUser;
    private long nextGameId = 1;

    private Main() {
        this.users = new ArrayList<User>();
        this.games = new HashMap<Long, Game>();
        read();
    }

    public static Main getInstance() {
        if (instance == null)
            instance = new Main();
        return instance;
    }

    public void read() {
        Path accountsPath = Paths.get("input", "accounts.json");
        Path gamesPath = Paths.get("input", "games.json");
        try {
            users = JsonReaderUtil.readAccounts(accountsPath);
            games = JsonReaderUtil.readGamesAsMap(gamesPath);

            for (int i = 0; i < users.size(); i++) {
                User user = users.get(i);
                user.getActiveGames().clear();

                for (Game game : games.values()) {
                    if (user.getEmail().equals(game.getPlayer1().getName()) ||
                            user.getEmail().equals(game.getPlayer2().getName())) {

                        user.addGame(game);
                    }
                }
            }

            if (!games.isEmpty()) {
                long maxId = 0;
                for (Long id : games.keySet()) {
                    if (id > maxId) {
                        maxId = id;
                    }
                }
                nextGameId = maxId + 1;
            }
        } catch (IOException | ParseException e) {
            System.err.println("Error loading data: " + e.getMessage());
        }
    }

    public void write() {
        try {
            JsonWriterUtil.writeAccounts(Paths.get("input", "accounts.json"), users);
            JsonWriterUtil.writeGames(Paths.get("input", "games.json"), games);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public User login(String email, String password) {
        for (int i = 0; i < users.size(); i++) {
            User user = users.get(i);
            if (user.getEmail().equals(email) && user.getPassword().equals(password)) {
                this.currentUser = user;
                return user;
            }
        }
        return null;
    }

    public User newAccount(String email, String password) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getEmail().equals(email))
                return null;
        }
        User newUser = new User(email, password);
        users.add(newUser);
        write();
        return newUser;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public long getNextGameId() {
        return nextGameId++;
    }

    public Map<Long, Game> getGames() {
        return this.games;
    }

    public static void main(String[] args) {
        Main.getInstance();

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                LoginFrame login = new LoginFrame();
                login.setVisible(true);
            }
        });
    }
}