import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** A small, local two-player interface built with Java's standard Swing library. */
public class ChessWindow extends JFrame {
    private ChessGame game = new ChessGame();
    private final JButton[][] squares = new JButton[8][8];
    private final JLabel status = new JLabel();
    private final JTextArea history = new JTextArea();
    private int selectedRow = -1, selectedCol = -1, moveNumber = 1;
    private List<int[]> destinations = new ArrayList<>();
    private boolean finished;
    private static final Color LIGHT = new Color(235, 226, 207);
    private static final Color DARK = new Color(115, 145, 121);
    private static final Color INK = new Color(34, 45, 43);

    public ChessWindow() {
        super("Java Chess | Two-player chess");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(24, 18));
        root.setBorder(new EmptyBorder(24, 24, 24, 24));
        root.setBackground(new Color(247, 245, 239));
        JLabel title = new JLabel("JAVA CHESS");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(INK);
        root.add(title, BorderLayout.NORTH);

        JPanel board = new JPanel(new GridLayout(9, 9));
        board.setPreferredSize(new Dimension(585, 585));
        board.setOpaque(false);
        Font pieceFont = new Font("Segoe UI Symbol", Font.PLAIN, 43);
        for (int r = 0; r < 8; r++) {
            board.add(coordinate(String.valueOf(8 - r)));
            for (int c = 0; c < 8; c++) {
                final int row = r, col = c;
                JButton square = new JButton();
                square.setFont(pieceFont);
                square.setMargin(new Insets(0, 0, 0, 0));
                square.setFocusPainted(false);
                square.setOpaque(true);
                square.setBorderPainted(false);
                square.addActionListener(event -> select(row, col));
                squares[r][c] = square;
                board.add(square);
            }
        }
        board.add(coordinate(""));
        for (char c = 'a'; c <= 'h'; c++) board.add(coordinate(String.valueOf(c)));
        root.add(board, BorderLayout.CENTER);

        JPanel sidebar = new JPanel(new BorderLayout(0, 16));
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(230, 0));
        JPanel information = new JPanel(new GridLayout(0, 1, 0, 12));
        information.setOpaque(false);
        status.setFont(new Font("SansSerif", Font.BOLD, 19));
        information.add(status);
        information.add(new JLabel("LOCAL GAME  /  TWO PLAYERS"));
        information.add(new JLabel("<html>Click a piece, then a highlighted<br>square to move. White starts.</html>"));
        information.add(new JLabel("MOVE HISTORY"));
        sidebar.add(information, BorderLayout.NORTH);
        history.setEditable(false);
        history.setFont(new Font("Monospaced", Font.PLAIN, 14));
        history.setMargin(new Insets(12, 12, 12, 12));
        sidebar.add(new JScrollPane(history), BorderLayout.CENTER);
        JButton restart = new JButton("New game");
        restart.addActionListener(event -> {
            if (JOptionPane.showConfirmDialog(this, "Start a new game?", "New game",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                game = new ChessGame();
                history.setText("");
                moveNumber = 1;
                finished = false;
                clearSelection();
                refresh();
            }
        });
        sidebar.add(restart, BorderLayout.SOUTH);
        root.add(sidebar, BorderLayout.EAST);
        setContentPane(root);
        refresh();
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private JLabel coordinate(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(INK);
        return label;
    }

    private void select(int row, int col) {
        if (finished) return;
        if (selectedRow == row && selectedCol == col) {
            clearSelection();
        } else if (selectedRow != -1 && game.isLegal(selectedRow, selectedCol, row, col)) {
            char piece = game.pieceAt(selectedRow, selectedCol);
            char promotion = 'q';
            boolean promotes = Character.toLowerCase(piece) == 'p' && (row == 0 || row == 7);
            if (promotes) {
                String[] options = {"Queen", "Rook", "Bishop", "Knight"};
                int choice = JOptionPane.showOptionDialog(this, "Choose your new piece:", "Pawn promotion",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
                if (choice < 0) return;
                promotion = "qrbn".charAt(choice);
            }
            String notation = squareName(selectedRow, selectedCol) + " - " + squareName(row, col);
            if (promotes) notation += "=" + Character.toUpperCase(promotion);
            boolean wasWhite = game.isWhiteTurn();
            game.move(selectedRow, selectedCol, row, col, promotion);
            history.append((wasWhite ? moveNumber + ".  " : "    ") + notation + "\n");
            if (!wasWhite) moveNumber++;
            history.setCaretPosition(history.getDocument().getLength());
            clearSelection();
        } else {
            char piece = game.pieceAt(row, col);
            if (piece != '.' && ChessGame.isWhite(piece) == game.isWhiteTurn()) {
                selectedRow = row;
                selectedCol = col;
                destinations = game.legalMoves(row, col);
            } else clearSelection();
        }
        refresh();
    }

    private void clearSelection() {
        selectedRow = selectedCol = -1;
        destinations.clear();
    }

    private String squareName(int row, int col) {
        return "" + (char) ('a' + col) + (8 - row);
    }

    private void refresh() {
        boolean check = game.inCheck(game.isWhiteTurn());
        finished = !game.hasLegalMove();
        String turn = game.isWhiteTurn() ? "White" : "Black";
        status.setText(finished ? (check ? (game.isWhiteTurn() ? "Black" : "White") + " wins!" : "Stalemate — draw")
            : turn + " to move" + (check ? " — check!" : ""));
        String pieces = "KQRBNPkqrbnp";
        String symbols = "\u2654\u2655\u2656\u2657\u2658\u2659\u265A\u265B\u265C\u265D\u265E\u265F";
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                char piece = game.pieceAt(r, c);
                JButton square = squares[r][c];
                int index = pieces.indexOf(piece);
                square.setText(index < 0 ? "" : String.valueOf(symbols.charAt(index)));
                square.setForeground(new Color(23, 31, 29));
                Color color = (r + c) % 2 == 0 ? LIGHT : DARK;
                for (int[] move : destinations)
                    if (move[0] == r && move[1] == c) color = new Color(174, 193, 109);
                if (r == selectedRow && c == selectedCol) color = new Color(239, 196, 99);
                if (check && piece == (game.isWhiteTurn() ? 'K' : 'k')) color = new Color(220, 137, 123);
                square.setBackground(color);
                square.setToolTipText(squareName(r, c) + (piece == '.' ? " (empty)" : " (" + piece + ")"));
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ChessWindow().setVisible(true));
    }
}
