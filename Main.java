import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/** Консольная игра-квест «Путь к замку». */
public class Main {
    private static final int SIZE = 5;
    private static final char EMPTY = ' ';
    private static final char HERO = 'Г';
    private static final char CASTLE = 'З';
    private static final char SMALL = 'м';
    private static final char BIG = 'б';
    private final char[][] board = new char[SIZE][SIZE];
    private final Random random = new Random();
    private final Scanner scanner = new Scanner(System.in);
    private int heroRow;
    private int heroCol;
    private int lives = 3;
    private int difficulty;

    public static void main(String[] args) {
        new Main().play();
    }

    private void play() {
        System.out.println("=== Путь к замку ===");
        System.out.println("Твоя цель — пройти снизу вверх к замку. Координаты вводятся как строка и столбец от 1 до 5.");
        difficulty = readInt("Выбери сложность: 1 — лёгкая, 2 — средняя, 3 — сложная: ", 1, 3);
        initializeBoard();

        while (lives > 0) {
            printBoard();
            System.out.println("Жизни: " + lives);
            int row = readInt("Строка следующей клетки (1–5): ", 1, SIZE) - 1;
            int col = readInt("Столбец следующей клетки (1–5): ", 1, SIZE) - 1;
            if (Math.abs(row - heroRow) + Math.abs(col - heroCol) != 1) {
                System.out.println("Так ходить нельзя: выбери соседнюю клетку по горизонтали или вертикали.");
                continue;
            }

            char cell = board[row][col];
            heroRow = row;
            heroCol = col;
            board[row][col] = HERO;
            if (cell == SMALL || cell == BIG) {
                System.out.println(cell == SMALL ? "Маленький монстр задаёт вопрос." : "Большой монстр задаёт вопрос.");
                if (!answerQuestion(cell == BIG)) {
                    lives--;
                    System.out.println("Ответ неверный. Осталось жизней: " + lives);
                } else {
                    System.out.println("Верно! Монстр пропускает тебя.");
                }
            } else if (cell == CASTLE) {
                printBoard();
                System.out.println("Ты добрался до замка. Победа!");
                return;
            }
            if (lives == 0) break;
        }
        printBoard();
        System.out.println("Жизни закончились. Игра окончена.");
    }

    private void initializeBoard() {
        for (int r = 0; r < SIZE; r++) for (int c = 0; c < SIZE; c++) board[r][c] = EMPTY;
        int castleCol = random.nextInt(SIZE);
        board[0][castleCol] = CASTLE;
        heroRow = SIZE - 1;
        heroCol = random.nextInt(SIZE);
        board[heroRow][heroCol] = HERO;
        int monsters = 8;
        for (int i = 0; i < monsters; i++) {
            int r, c;
            do { r = random.nextInt(SIZE); c = random.nextInt(SIZE); }
            while (board[r][c] != EMPTY);
            board[r][c] = random.nextBoolean() ? SMALL : BIG;
        }
    }

    private void printBoard() {
        String border = "+---+---+---+---+---+";
        for (int r = 0; r < SIZE; r++) {
            System.out.println(border);
            for (int c = 0; c < SIZE; c++) {
                String value = board[r][c] == EMPTY ? " " : board[r][c] == HERO ? "Гг" : board[r][c] == CASTLE ? "З" : board[r][c] == SMALL ? "Мм" : "Мб";
                System.out.printf("| %-2s", value);
            }
            System.out.println("|");
        }
        System.out.println(border);
    }

    private boolean answerQuestion(boolean bigMonster) {
        if (!bigMonster) {
            int a = random.nextInt(10) + 1, b = random.nextInt(10) + 1;
            int answer = readInt("Сколько будет " + a + " + " + b + "? ", Integer.MIN_VALUE, Integer.MAX_VALUE);
            return answer == a + b;
        }
        int max = difficulty == 1 ? 10 : difficulty == 2 ? 20 : 50;
        int a = random.nextInt(max) + 1, b = random.nextInt(max) + 1;
        int answer = readInt("Большое испытание: сколько будет " + a + " × " + b + "? ", Integer.MIN_VALUE, Integer.MAX_VALUE);
        return answer == a * b;
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) { }
            System.out.println("Введи целое число" + (min == Integer.MIN_VALUE ? "." : " от " + min + " до " + max + "."));
        }
    }
}
