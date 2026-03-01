package chess;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class JsonReaderUtil {

    private JsonReaderUtil() {
    }

    private static Colors toColor(String colorStr) {
        if (colorStr == null) return null;
        try {
            return Colors.valueOf(colorStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static Position toPosition(String posStr) {
        if (posStr == null || posStr.length() != 2) return null;
        char x = posStr.charAt(0);
        int y = asInt(posStr.substring(1), -1);
        if (y < 1 || y > 8 || x < 'A' || x > 'H') return null;
        return new Position(x, y);
    }

    private static Piece createPiece(String type, Colors color, Position position) {
        if (type == null || color == null || position == null) return null;
        switch (type.toUpperCase()) {
            case "K": return new King(color, position);
            case "Q": return new Queen(color, position);
            case "R": return new Rook(color, position);
            case "B": return new Bishop(color, position);
            case "N": return new Knight(color, position);
            case "P": return new Pawn(color, position);
            default: return null;
        }
    }

    public static List<User> readAccounts(Path path) throws IOException, ParseException {
        if (path == null || !Files.exists(path)) {
            return new ArrayList<User>();
        }
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JSONParser parser = new JSONParser();
            Object root = parser.parse(reader);
            JSONArray arr = asArray(root);
            List<User> result = new ArrayList<User>();
            if (arr == null) return result;

            for (Object item : arr) {
                JSONObject obj = asObject(item);
                if (obj == null) continue;

                String email = asString(obj.get("email"));
                String password = asString(obj.get("password"));
                int points = asInt(obj.get("points"), 0);

                User acc = new User(email, password);
                acc.setPoints(points);
                result.add(acc);
            }
            return result;
        }
    }

    public static Map<Long, Game> readGamesAsMap(Path path) throws IOException, ParseException {
        Map<Long, Game> map = new HashMap<Long, Game>();
        if (path == null || !Files.exists(path)) return map;

        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JSONParser parser = new JSONParser();
            Object root = parser.parse(reader);
            JSONArray arr = asArray(root);
            if (arr == null) return map;

            for (Object item : arr) {
                JSONObject obj = asObject(item);
                if (obj == null) continue;

                long id = asLong(obj.get("id"), -1);
                if (id < 0)
                    continue;

                Player p1 = null;
                Player p2 = null;

                JSONArray playersArr = asArray(obj.get("players"));
                if (playersArr != null) {
                    for (Object pItem : playersArr) {
                        JSONObject pObj = asObject(pItem);
                        if (pObj == null) continue;
                        String name = asString(pObj.get("email"));
                        if (name == null) name = asString(pObj.get("name"));

                        String colorStr = asString(pObj.get("color"));
                        Colors color = toColor(colorStr);

                        if (color == Colors.WHITE) p1 = new Player(name, color);
                        else if (color == Colors.BLACK) p2 = new Player(name, color);
                    }
                }

                if (p1 == null || p2 == null) continue;

                Game g = new Game((int) id, p1, p2);
                g.getBoard().pieces.clear();

                String colorStr = asString(obj.get("currentPlayerColor"));
                Colors currentPlayerColor = toColor(colorStr);
                if (currentPlayerColor != null && g.getCurrentPlayer().getColor() != currentPlayerColor) {
                    g.switchPlayer();
                }

                JSONArray boardArr = asArray(obj.get("board"));
                if (boardArr != null) {
                    for (Object bItem : boardArr) {
                        JSONObject bObj = asObject(bItem);
                        if (bObj == null) continue;

                        String type = asString(bObj.get("type"));
                        String pieceColorStr = asString(bObj.get("color"));
                        String positionStr = asString(bObj.get("position"));

                        Colors pieceColor = toColor(pieceColorStr);
                        Position position = toPosition(positionStr);
                        Piece piece = createPiece(type, pieceColor, position);

                        if (piece != null) {
                            g.getBoard().addPiece(piece);
                            if (piece.getColor() == p1.getColor()) p1.addOwnedPiece(piece);
                            else p2.addOwnedPiece(piece);
                        }
                    }
                }

                JSONArray movesArr = asArray(obj.get("moves"));
                if (movesArr != null) {
                    for (Object mItem : movesArr) {
                        JSONObject mObj = asObject(mItem);
                        if (mObj == null) continue;

                        String playerColorStr = asString(mObj.get("playerColor"));
                        String fromStr = asString(mObj.get("from"));
                        String toStr = asString(mObj.get("to"));

                        Colors moveColor = toColor(playerColorStr);
                        Position from = toPosition(fromStr);
                        Position to = toPosition(toStr);

                        Piece capturedPiece = null;
                        Object capObj = mObj.get("captured") != null ? mObj.get("captured") : mObj.get("capturedPiece");
                        JSONObject capturedJson = asObject(capObj);

                        if (capturedJson != null) {
                            String capType = asString(capturedJson.get("type"));
                            String capColorStr = asString(capturedJson.get("color"));
                            Colors capColor = toColor(capColorStr);
                            capturedPiece = createPiece(capType, capColor, new Position('A', 1));
                        }

                        if (moveColor != null && from != null && to != null) {
                            Player p = (moveColor == p1.getColor()) ? p1 : p2;
                            g.addMove(p, from, to, capturedPiece);
                        }
                    }
                }
                map.put(id, g);
            }
        }
        return map;
    }

    private static JSONArray asArray(Object o) {
        return (o instanceof JSONArray) ? (JSONArray) o : null;
    }

    private static JSONObject asObject(Object o) {
        return (o instanceof JSONObject) ? (JSONObject) o : null;
    }

    private static String asString(Object o) {
        return o == null ? null : String.valueOf(o);
    }

    private static int asInt(Object o, int def) {
        if (o instanceof Number)
            return ((Number) o).intValue();
        try {
            return o != null ? Integer.parseInt(String.valueOf(o)) : def;
        } catch (NumberFormatException e) { return def; }
    }
    private static long asLong(Object o, long def) {
        if (o instanceof Number)
            return ((Number) o).longValue();
        try {
            return o != null ? Long.parseLong(String.valueOf(o)) : def;
        }
        catch (NumberFormatException e) { return def; }
    }
}