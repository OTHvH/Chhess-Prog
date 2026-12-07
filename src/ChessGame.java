import java.util.ArrayList;
import java.util.List;

/**
 * Chess rules, independent of the window.
 * Uppercase pieces are white; lowercase pieces are black; '.' is empty.
 * Rows run from Black's back rank (0) to White's back rank (7).
 */
public class ChessGame {
    private char[][] board;
    private boolean whiteTurn;
    private boolean[] castle; // white kingside, white queenside, black kingside, black queenside
    private int enPassantRow, enPassantCol;

    public ChessGame() {
        board = new char[8][8];
        String[] rows = {
            "rnbqkbnr", "pppppppp", "........", "........",
            "........", "........", "PPPPPPPP", "RNBQKBNR"
        };
        for (int r = 0; r < 8; r++) board[r] = rows[r].toCharArray();
        whiteTurn = true;
        castle = new boolean[] {true, true, true, true};
        enPassantRow = enPassantCol = -1;
    }

    private ChessGame(ChessGame other) {
        board = new char[8][8];
        for (int r = 0; r < 8; r++) board[r] = other.board[r].clone();
        whiteTurn = other.whiteTurn;
        castle = other.castle.clone();
        enPassantRow = other.enPassantRow;
        enPassantCol = other.enPassantCol;
    }

    public char pieceAt(int row, int col) { return board[row][col]; }
    public boolean isWhiteTurn() { return whiteTurn; }
    public static boolean isWhite(char piece) { return Character.isUpperCase(piece); }
    private static boolean inside(int r, int c) { return r >= 0 && r < 8 && c >= 0 && c < 8; }

    public List<int[]> legalMoves(int row, int col) {
        List<int[]> moves = new ArrayList<>();
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++)
                if (isLegal(row, col, r, c)) moves.add(new int[] {r, c});
        return moves;
    }

    public boolean isLegal(int fromRow, int fromCol, int toRow, int toCol) {
        if (!inside(fromRow, fromCol) || !inside(toRow, toCol)) return false;
        char piece = board[fromRow][fromCol], target = board[toRow][toCol];
        if (piece == '.' || isWhite(piece) != whiteTurn) return false;
        if (target != '.' && (isWhite(target) == whiteTurn || Character.toLowerCase(target) == 'k'))
            return false;
        if (!canMove(fromRow, fromCol, toRow, toCol)) return false;
        ChessGame copy = new ChessGame(this);
        copy.applyMove(fromRow, fromCol, toRow, toCol, 'q');
        return !copy.inCheck(whiteTurn);
    }

    public boolean move(int fromRow, int fromCol, int toRow, int toCol, char promotion) {
        promotion = Character.toLowerCase(promotion);
        if ("qrbn".indexOf(promotion) < 0 || !isLegal(fromRow, fromCol, toRow, toCol)) return false;
        applyMove(fromRow, fromCol, toRow, toCol, promotion);
        whiteTurn = !whiteTurn;
        return true;
    }

    private boolean canMove(int r, int c, int tr, int tc) {
        char piece = board[r][c];
        int dr = tr - r, dc = tc - c;
        switch (Character.toLowerCase(piece)) {
            case 'p':
                int direction = isWhite(piece) ? -1 : 1;
                int start = isWhite(piece) ? 6 : 1;
                if (dc == 0 && board[tr][tc] == '.') {
                    if (dr == direction) return true;
                    return r == start && dr == 2 * direction && board[r + direction][c] == '.';
                }
                return Math.abs(dc) == 1 && dr == direction &&
                    (board[tr][tc] != '.' || (tr == enPassantRow && tc == enPassantCol));
            case 'n': return Math.abs(dr) * Math.abs(dc) == 2;
            case 'b': return Math.abs(dr) == Math.abs(dc) && clearPath(r, c, tr, tc);
            case 'r': return (dr == 0 || dc == 0) && clearPath(r, c, tr, tc);
            case 'q':
                return (dr == 0 || dc == 0 || Math.abs(dr) == Math.abs(dc)) && clearPath(r, c, tr, tc);
            case 'k':
                if (Math.max(Math.abs(dr), Math.abs(dc)) == 1) return true;
                return canCastle(r, c, tr, tc);
            default: return false;
        }
    }

    private boolean clearPath(int r, int c, int tr, int tc) {
        if (r == tr && c == tc) return false;
        int stepRow = Integer.signum(tr - r), stepCol = Integer.signum(tc - c);
        r += stepRow;
        c += stepCol;
        while (r != tr || c != tc) {
            if (board[r][c] != '.') return false;
            r += stepRow;
            c += stepCol;
        }
        return true;
    }

    private boolean canCastle(int r, int c, int tr, int tc) {
        int home = whiteTurn ? 7 : 0;
        if (r != home || tr != home || c != 4 || (tc != 2 && tc != 6)) return false;
        int index = (whiteTurn ? 0 : 2) + (tc == 6 ? 0 : 1);
        int rookCol = tc == 6 ? 7 : 0;
        if (!castle[index] || board[r][rookCol] != (whiteTurn ? 'R' : 'r')) return false;
        if (!clearPath(r, c, r, rookCol) || inCheck(whiteTurn)) return false;
        // Test the crossing square with the king removed from its starting square.
        ChessGame crossing = new ChessGame(this);
        crossing.board[r][c] = '.';
        int middle = tc == 6 ? 5 : 3;
        crossing.board[r][middle] = whiteTurn ? 'K' : 'k';
        return !crossing.inCheck(whiteTurn);
    }

    private void applyMove(int r, int c, int tr, int tc, char promotion) {
        char piece = board[r][c];
        if (Character.toLowerCase(piece) == 'p' && tc != c && board[tr][tc] == '.')
            board[r][tc] = '.'; // en passant
        if (Character.toLowerCase(piece) == 'k') {
            int index = isWhite(piece) ? 0 : 2;
            castle[index] = castle[index + 1] = false;
            if (Math.abs(tc - c) == 2) {
                int rookCol = tc == 6 ? 7 : 0;
                board[r][tc == 6 ? 5 : 3] = board[r][rookCol];
                board[r][rookCol] = '.';
            }
        }
        // Moving from or capturing on a rook's home square removes that right.
        if ((r == 7 && c == 7) || (tr == 7 && tc == 7)) castle[0] = false;
        if ((r == 7 && c == 0) || (tr == 7 && tc == 0)) castle[1] = false;
        if ((r == 0 && c == 7) || (tr == 0 && tc == 7)) castle[2] = false;
        if ((r == 0 && c == 0) || (tr == 0 && tc == 0)) castle[3] = false;
        board[r][c] = '.';
        board[tr][tc] = piece;
        if (Character.toLowerCase(piece) == 'p' && (tr == 0 || tr == 7))
            board[tr][tc] = isWhite(piece) ? Character.toUpperCase(promotion) : promotion;
        enPassantRow = enPassantCol = -1;
        if (Character.toLowerCase(piece) == 'p' && Math.abs(tr - r) == 2) {
            enPassantRow = (r + tr) / 2;
            enPassantCol = c;
        }
    }

    public boolean inCheck(boolean white) {
        char king = white ? 'K' : 'k';
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++)
                if (board[r][c] == king) return attacked(r, c, !white);
        return false;
    }

    private boolean attacked(int tr, int tc, boolean byWhite) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                char p = board[r][c];
                if (p == '.' || isWhite(p) != byWhite) continue;
                int dr = tr - r, dc = tc - c;
                switch (Character.toLowerCase(p)) {
                    case 'p':
                        if (dr == (byWhite ? -1 : 1) && Math.abs(dc) == 1) return true;
                        break;
                    case 'n':
                        if (Math.abs(dr) * Math.abs(dc) == 2) return true;
                        break;
                    case 'k':
                        if (Math.max(Math.abs(dr), Math.abs(dc)) == 1) return true;
                        break;
                    default:
                        boolean straight = dr == 0 || dc == 0;
                        boolean diagonal = Math.abs(dr) == Math.abs(dc);
                        char type = Character.toLowerCase(p);
                        if (((type == 'r' && straight) || (type == 'b' && diagonal) ||
                             (type == 'q' && (straight || diagonal))) && clearPath(r, c, tr, tc))
                            return true;
                }
            }
        }
        return false;
    }

    public boolean hasLegalMove() {
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++)
                if (board[r][c] != '.' && isWhite(board[r][c]) == whiteTurn &&
                    !legalMoves(r, c).isEmpty()) return true;
        return false;
    }
}
