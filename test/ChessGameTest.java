/** Run with java -cp out ChessGameTest. Throws on the first failed check. */
public class ChessGameTest {
    private static void require(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static void play(ChessGame game, String from, String to) {
        require(game.move(8 - (from.charAt(1) - '0'), from.charAt(0) - 'a',
            8 - (to.charAt(1) - '0'), to.charAt(0) - 'a', 'q'), from + "-" + to);
    }

    // Replay paths into fresh games to keep the production API small.
    private static long countPaths(String path, int depth) {
        ChessGame game = new ChessGame();
        for (int i = 0; i < path.length(); i += 4)
            game.move(path.charAt(i) - '0', path.charAt(i + 1) - '0',
                path.charAt(i + 2) - '0', path.charAt(i + 3) - '0', 'q');
        if (depth == 0) return 1;
        long count = 0;
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++)
                for (int[] target : game.legalMoves(r, c))
                    count += countPaths(path + r + c + target[0] + target[1], depth - 1);
        return count;
    }

    // Small custom positions exercise endgames without dozens of setup moves.
    private static ChessGame position(String... rows) throws Exception {
        ChessGame game = new ChessGame();
        java.lang.reflect.Field field = ChessGame.class.getDeclaredField("board");
        field.setAccessible(true);
        char[][] board = new char[8][8];
        for (int r = 0; r < 8; r++) board[r] = rows[r].toCharArray();
        field.set(game, board);
        return game;
    }

    public static void main(String[] args) throws Exception {
        ChessGame game = new ChessGame();
        require(!game.move(7, 0, 5, 0, 'q'), "Rook cannot jump over pawn");
        require(!game.move(1, 0, 2, 0, 'q'), "White must move first");
        require(countPaths("", 1) == 20, "Initial position: 20 legal moves");
        require(countPaths("", 2) == 400, "Initial position: 400 depth-two positions");
        require(countPaths("", 3) == 8902, "Initial position: 8902 depth-three positions");

        play(game, "f2", "f3");
        play(game, "e7", "e5");
        play(game, "g2", "g4");
        play(game, "d8", "h4");
        require(game.inCheck(true) && !game.hasLegalMove(), "Fool's mate");
        require(!game.move(6, 0, 5, 0, 'q'), "Cannot ignore check");

        game = new ChessGame();
        play(game, "e2", "e4"); play(game, "a7", "a6");
        play(game, "e4", "e5"); play(game, "d7", "d5");
        play(game, "e5", "d6");
        require(game.pieceAt(3, 3) == '.' && game.pieceAt(2, 3) == 'P', "En passant capture");

        game = new ChessGame();
        play(game, "e2", "e4"); play(game, "e7", "e5");
        play(game, "g1", "f3"); play(game, "b8", "c6");
        play(game, "f1", "c4"); play(game, "g8", "f6");
        play(game, "e1", "g1");
        require(game.pieceAt(7, 6) == 'K' && game.pieceAt(7, 5) == 'R' &&
            game.pieceAt(7, 7) == '.', "Castling moves king and rook");
        game = position(".......k", "P.......", "........", "........",
                        "........", "........", "........", ".......K");
        require(game.move(1, 0, 0, 0, 'n') && game.pieceAt(0, 0) == 'N', "Underpromotion");

        game = position("........", "........", "........", "........",
                        "........", "......q.", ".....k..", ".......K");
        require(!game.inCheck(true) && !game.hasLegalMove(), "Stalemate");

        game = position("k...r...", "........", "........", "........",
                        "........", "........", "....R...", "....K...");
        require(!game.isLegal(6, 4, 6, 3), "Pinned rook cannot expose king");

        game = position("k....r..", "........", "........", "........",
                        "........", "........", "........", "....K..R");
        require(!game.isLegal(7, 4, 7, 6), "Cannot castle through check");

        game = new ChessGame();
        play(game, "e2", "e4"); play(game, "a7", "a6");
        play(game, "e4", "e5"); play(game, "d7", "d5");
        play(game, "h2", "h3"); play(game, "a6", "a5");
        require(!game.isLegal(3, 4, 2, 3), "En passant expires after one turn");
        System.out.println("PASS: opening move counts, turns, blocked and pinned pieces, checkmate,");
        System.out.println("stalemate, castling and castling through check, en passant and expiry, promotion.");
    }
}
