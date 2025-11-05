import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class SudokuSolverGUI extends JFrame {
    private static final int SIZE = 9;
    private final JTextField[][] cells = new JTextField[SIZE][SIZE];

    public SudokuSolverGUI() {
        super("Sudoku Solver");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8,8));

        JPanel gridPanel = new JPanel(new GridLayout(9, 9));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        Font cellFont = new Font(Font.SANS_SERIF, Font.BOLD, 20);

        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                JTextField tf = new JTextField();
                tf.setHorizontalAlignment(JTextField.CENTER);
                tf.setFont(cellFont);
                int top = (r % 3 == 0) ? 2 : 1;
                int left = (c % 3 == 0) ? 2 : 1;
                int bottom = (r == SIZE-1) ? 2 : 1;
                int right = (c == SIZE-1) ? 2 : 1;
                tf.setBorder(BorderFactory.createMatteBorder(top,left,bottom,right, Color.DARK_GRAY));
                tf.addKeyListener(new KeyAdapter() {
                    @Override
                    public void keyTyped(KeyEvent e) {
                        char ch = e.getKeyChar();
                        String text = tf.getText();
                        if (ch == '\b' || ch == KeyEvent.VK_DELETE || ch == '\n' || ch == '\r') return;
                        if (!Character.isDigit(ch) || ch == '0' || text.length() >= 1) {
                            e.consume();
                        }
                    }
                    @Override
                    public void keyReleased(KeyEvent e) {
                        String txt = tf.getText().trim();
                        if (txt.length() == 0) return;
                        if (txt.length() > 1) txt = txt.substring(0,1);
                        if (!txt.matches("[1-9]")) tf.setText("");
                        else tf.setText(txt);
                    }
                });
                cells[r][c] = tf;
                gridPanel.add(tf);
            }
        }

        JPanel controlPanel = new JPanel();
        JButton solveBtn = new JButton("Solve");
        JButton clearBtn = new JButton("Clear");
        JButton exampleBtn = new JButton("Load Example");
        controlPanel.add(solveBtn);
        controlPanel.add(clearBtn);
        controlPanel.add(exampleBtn);

        add(gridPanel, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.SOUTH);
        setSize(520, 600);
        setLocationRelativeTo(null);

        solveBtn.addActionListener(e -> onSolve());
        clearBtn.addActionListener(e -> clearGrid());
        exampleBtn.addActionListener(e -> loadExample());
    }

    private void onSolve() {
        int[][] board = new int[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                String s = cells[r][c].getText().trim();
                board[r][c] = s.isEmpty() ? 0 : Integer.parseInt(s);
            }
        }

        if (!isValidBoard(board)) {
            JOptionPane.showMessageDialog(this, "The board has conflicts (duplicate digits in row/col/box). Fix them and try again.",
                    "Invalid puzzle", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean solved = solve(board);
        if (solved) {
            for (int r = 0; r < SIZE; r++) {
                for (int c = 0; c < SIZE; c++) {
                    cells[r][c].setText(Integer.toString(board[r][c]));
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "No solution exists for the given puzzle.",
                    "Unsolvable", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void clearGrid() {
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++)
                cells[r][c].setText("");
    }

    private void loadExample() {
        int[][] example = {
            {5,3,0,0,7,0,0,0,0},
            {6,0,0,1,9,5,0,0,0},
            {0,9,8,0,0,0,0,6,0},
            {8,0,0,0,6,0,0,0,3},
            {4,0,0,8,0,3,0,0,1},
            {7,0,0,0,2,0,0,0,6},
            {0,6,0,0,0,0,2,8,0},
            {0,0,0,4,1,9,0,0,5},
            {0,0,0,0,8,0,0,7,9}
        };
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++)
                cells[r][c].setText(example[r][c] == 0 ? "" : Integer.toString(example[r][c]));
    }

    private boolean isValidBoard(int[][] board) {
        for (int i = 0; i < SIZE; i++) {
            boolean[] seenRow = new boolean[10];
            boolean[] seenCol = new boolean[10];
            for (int j = 0; j < SIZE; j++) {
                int a = board[i][j];
                if (a != 0) {
                    if (seenRow[a]) return false;
                    seenRow[a] = true;
                }
                int b = board[j][i];
                if (b != 0) {
                    if (seenCol[b]) return false;
                    seenCol[b] = true;
                }
            }
        }
        for (int br = 0; br < SIZE; br += 3) {
            for (int bc = 0; bc < SIZE; bc += 3) {
                boolean[] seen = new boolean[10];
                for (int r = br; r < br + 3; r++) {
                    for (int c = bc; c < bc + 3; c++) {
                        int v = board[r][c];
                        if (v != 0) {
                            if (seen[v]) return false;
                            seen[v] = true;
                        }
                    }
                }
            }
        }
        return true;
    }

    private boolean solve(int[][] board) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (board[row][col] == 0) {
                    for (int num = 1; num <= 9; num++) {
                        if (isSafe(board, row, col, num)) {
                            board[row][col] = num;
                            if (solve(board)) return true;
                            board[row][col] = 0;
                        }
                    }
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isSafe(int[][] board, int row, int col, int num) {
        for (int x = 0; x < SIZE; x++) {
            if (board[row][x] == num) return false;
            if (board[x][col] == num) return false;
        }
        int startRow = row - row % 3, startCol = col - col % 3;
        for (int r = startRow; r < startRow + 3; r++)
            for (int c = startCol; c < startCol + 3; c++)
                if (board[r][c] == num) return false;
        return true;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SudokuSolverGUI app = new SudokuSolverGUI();
            app.setVisible(true);
        });
    }
}
