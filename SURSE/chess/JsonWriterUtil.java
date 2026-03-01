package chess;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;


public final class JsonWriterUtil {

    private JsonWriterUtil() {
    }

    private static String formatArrayManually(JSONArray array) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        int count = 0;
        for (Object item : array) {
            if (count > 0) sb.append(",\n");
            if (item instanceof JSONObject) {
                sb.append(formatObjectManually((JSONObject) item, "\t"));
            } else {
                sb.append("\t").append(item.toString());
            }
            count++;
        }
        sb.append("\n]");
        return sb.toString();
    }

    private static String formatObjectManually(JSONObject obj, String indent) {
        StringBuilder sb = new StringBuilder();
        sb.append(indent).append("{\n");
        int count = 0;
        Set<String> keys = obj.keySet();
        for (String key : keys) {
            if (count > 0) sb.append(",\n");
            sb.append(indent).append("\t\"").append(key).append("\": ");
            Object value = obj.get(key);
            if (value instanceof String) {
                sb.append("\"").append(value).append("\"");
            } else if (value instanceof JSONArray) {
                sb.append(formatSubArray((JSONArray) value, indent + "\t"));
            } else if (value instanceof JSONObject) {
                sb.append(formatObjectManually((JSONObject) value, indent + "\t"));
            } else {
                sb.append(value);
            }
            count++;
        }
        sb.append("\n").append(indent).append("}");
        return sb.toString();
    }

    private static String formatSubArray(JSONArray array, String baseIndent) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        int count = 0;
        for (Object item : array) {
            if (count > 0) sb.append(",\n");
            if (item instanceof JSONObject) {
                sb.append(formatObjectManually((JSONObject) item, baseIndent + "\t"));
            } else {
                sb.append(baseIndent).append("\t").append(item.toString());
            }
            count++;
        }
        sb.append("\n").append(baseIndent).append("]");
        return sb.toString();
    }

    public static void writeAccounts(Path path, List<User> accounts) throws IOException {
        if (path == null || accounts == null) return;

        JSONArray accountsArray = new JSONArray();

        for (User user : accounts) {
            JSONObject userObj = new JSONObject();

            userObj.put("email", user.getEmail());
            userObj.put("password", user.getPassword());
            userObj.put("points", user.getPoints());

            JSONArray gamesArray = new JSONArray();
            List<Game> activeGames = user.getActiveGames();

            if (activeGames != null) {
                for (Game game : activeGames) {
                    gamesArray.add((long) game.getGameId());
                }
            }

            userObj.put("games", gamesArray);
            accountsArray.add(userObj);
        }

        try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write(formatArrayManually(accountsArray));
        }
    }

    public static void writeGames(Path path, Map<Long, Game> gamesMap) throws IOException {
        if (path == null || gamesMap == null) return;

        JSONArray gamesArray = new JSONArray();
        List<Game> games = gamesMap.values().stream().toList();

        for (Game game : games) {
            JSONObject gameObj = new JSONObject();

            gameObj.put("id", (long) game.getGameId());

            Player player1 = game.getPlayer1();
            Player player2 = game.getPlayer2();
            JSONArray playersArray = new JSONArray();
            playersArray.add(createPlayerObject(player1));
            playersArray.add(createPlayerObject(player2));
            gameObj.put("players", playersArray);

            Player currentPlayer = game.getCurrentPlayer();
            if (currentPlayer != null) {
                gameObj.put("currentPlayerColor", currentPlayer.getColor().toString().toLowerCase());
            }

            JSONArray boardArray = new JSONArray();
            Board board = game.getBoard();

            List<Piece> allPieces = board.getPieces();

            if (allPieces != null) {
                for (Piece piece : allPieces) {
                    boardArray.add(createPieceObject(piece));
                }
            }
            gameObj.put("board", boardArray);

            JSONArray movesArray = new JSONArray();
            List<Move> moveHistory = game.getMoveHistory();
            if (moveHistory != null) {
                for (Move move : moveHistory) {
                    movesArray.add(createMoveObject(move));
                }
            }
            gameObj.put("moves", movesArray);

            gamesArray.add(gameObj);
        }

        try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write(formatArrayManually(gamesArray));
        }
    }


    private static JSONObject createPlayerObject(Player player) {
        JSONObject playerObj = new JSONObject();
        if (player != null) {
            playerObj.put("email", player.getName());
            playerObj.put("color", player.getColor().toString().toUpperCase());
        }
        return playerObj;
    }

    private static JSONObject createPieceObject(Piece piece) {
        JSONObject pieceObj = new JSONObject();
        if (piece != null) {
            pieceObj.put("type", String.valueOf(piece.type()));
            pieceObj.put("color", piece.getColor().toString().toUpperCase());
            pieceObj.put("position", piece.getPosition().toString());
        }
        return pieceObj;
    }

    private static JSONObject createMoveObject(Move move) {
        JSONObject moveObj = new JSONObject();
        if (move != null) {
            moveObj.put("playerColor", move.getPlayerColor().toString().toUpperCase());
            moveObj.put("from", move.getFrom().toString());
            moveObj.put("to", move.getTo().toString());

            if (move.getCapturedPiece() != null) {
                JSONObject capturedObj = new JSONObject();
                capturedObj.put("type", String.valueOf(move.getCapturedPiece().type()));
                capturedObj.put("color", move.getCapturedPiece().getColor().toString().toUpperCase());
                moveObj.put("captured", capturedObj);
            }
        }
        return moveObj;
    }
}