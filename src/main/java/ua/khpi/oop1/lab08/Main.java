package ua.khpi.oop1.lab08;

import java.util.Arrays;

public class Main {

    public static void main(String[] args) {
        System.out.println("=== Обов'язковий рівень (Варіант 2) ===");
        runColumnMaxTest("Типова матриця 3x3",
                new int[][]{{4, 7, 1}, {2, 9, 3}, {8, 5, 3}}, true, new int[]{8, 9, 3});
        runColumnMaxTest("Від'ємні числа 2x2",
                new int[][]{{-10, -3}, {-2, -8}}, true, new int[]{-2, -3});
        runColumnMaxTest("Мінімальна матриця 1x1",
                new int[][]{{7}}, true, new int[]{7});
        runColumnMaxTest("Один рядок 1x3",
                new int[][]{{3, -5, 9}}, true, new int[]{3, -5, 9});
        runColumnMaxTest("Один стовпець 3x1",
                new int[][]{{4}, {9}, {2}}, true, new int[]{9});
        runColumnMaxTest("Порожня матриця (0 рядків)",
                new int[0][0], true, new int[0]);
        runColumnMaxTest("Матриця без стовпців (2x0)",
                new int[][]{{}, {}}, true, new int[0]);
        runColumnMaxTest("Помилка (нерегулярна матриця)",
                new int[][]{{1, 2}, {3}}, false, null);
        runColumnMaxTest("Помилка (рядок null)",
                new int[][]{new int[]{1, 2}, null}, false, null);
        runColumnMaxTest("Помилка (матриця null)",
                null, false, null);

        System.out.println("\n=== Поглиблений рівень (Завдання B: BFS) ===");
        int[][] graph = {
                {0, 1, 1, 0, 0},
                {0, 0, 0, 1, 0},
                {0, 0, 0, 0, 1},
                {0, 0, 0, 0, 1},
                {0, 0, 0, 0, 0}
        };
        runBfsTest("Пряме ребро (0 -> 1)", graph, 0, 1, true, 1);
        runBfsTest("Шлях із двох ребер (0 -> 4)", graph, 0, 4, true, 2);
        runBfsTest("Шлях із двох ребер (0 -> 3)", graph, 0, 3, true, 2);
        runBfsTest("source == target (2 -> 2)", graph, 2, 2, true, 0);
        runBfsTest("Незв'язний напрямок (4 -> 0)", graph, 4, 0, true, -1);

        int[][] singleNode = {{0}};
        runBfsTest("Граф 1x1 (0 -> 0)", singleNode, 0, 0, true, 0);

        int[][] chain8 = new int[8][8];
        for (int i = 0; i < 7; i++) {
            chain8[i][i + 1] = 1;
        }
        runBfsTest("Граничний ланцюг n=8 (0 -> 7)", chain8, 0, 7, true, 7);

        runBfsTest("Помилка (неквадратна матриця)", new int[][]{{0, 1}}, 0, 0, false, -1);
        runBfsTest("Помилка (значення 2 у матриці)", new int[][]{{0, 2}, {0, 0}}, 0, 1, false, -1);
        runBfsTest("Помилка (некоректний індекс target)", graph, 0, 5, false, -1);

        System.out.println("\n--- Трасування BFS для маршруту 0 -> 4 ---");
        traceShortestPath(graph, 0, 4);
    }

    // --- Обов'язковий рівень (Варіант 2) ---

    // Перевірка прямокутної форми; повертає кількість стовпців або кидає виняток
    public static int validateRectangularAndGetColumns(int[][] matrix) {
        if (matrix == null) {
            throw new IllegalArgumentException("Матриця не може бути null");
        }
        if (matrix.length == 0) {
            return 0;
        }
        if (matrix[0] == null) {
            throw new IllegalArgumentException("Рядок матриці не може бути null");
        }
        int columns = matrix[0].length;
        for (int row = 1; row < matrix.length; row++) {
            if (matrix[row] == null || matrix[row].length != columns) {
                throw new IllegalArgumentException("Матриця має бути прямокутною");
            }
        }
        return columns;
    }

    // Пошук максимуму кожного стовпця прямокутної матриці
    public static int[] columnMaximums(int[][] matrix) {
        int columns = validateRectangularAndGetColumns(matrix);
        if (matrix.length == 0 || columns == 0) {
            return new int[0];
        }

        int[] maximums = new int[columns];
        for (int col = 0; col < columns; col++) {
            int max = matrix[0][col];
            for (int row = 1; row < matrix.length; row++) {
                if (matrix[row][col] > max) {
                    max = matrix[row][col];
                }
            }
            maximums[col] = max;
        }
        return maximums;
    }

    public static void runColumnMaxTest(String name, int[][] matrix, boolean expectValid, int[] expected) {
        System.out.printf("[%s]%n", name);
        try {
            int[] actual = columnMaximums(matrix);
            boolean passed = expectValid && Arrays.equals(actual, expected);
            if (actual.length == 0) {
                System.out.printf("  Фактично: максимуми відсутні [] | Очікувано: %s | Статус: %s%n",
                        Arrays.toString(expected), passed ? "PASS" : "FAIL");
            } else {
                System.out.printf("  Фактично: %s | Очікувано: %s | Статус: %s%n",
                        Arrays.toString(actual), Arrays.toString(expected), passed ? "PASS" : "FAIL");
            }
        } catch (IllegalArgumentException e) {
            boolean passed = !expectValid;
            System.out.printf("  Відхилено: %s | Очікувано: %s | Статус: %s%n",
                    e.getMessage(), expectValid ? "Успіх" : "Помилка", passed ? "PASS" : "FAIL");
        }
    }

    // --- Поглиблений рівень (Завдання B) ---

    // Перевірка квадратної матриці суміжності 1..8 зі значень 0/1 та індексів
    public static void validateGraphInput(int[][] graph, int source, int target) {
        if (graph == null || graph.length < 1 || graph.length > 8) {
            throw new IllegalArgumentException("Розмір графа має бути від 1 до 8");
        }
        int n = graph.length;
        for (int row = 0; row < n; row++) {
            if (graph[row] == null || graph[row].length != n) {
                throw new IllegalArgumentException("Матриця суміжності має бути квадратною");
            }
            for (int col = 0; col < n; col++) {
                int val = graph[row][col];
                if (val != 0 && val != 1) {
                    throw new IllegalArgumentException("Елементи матриці мають дорівнювати 0 або 1");
                }
            }
        }
        if (source < 0 || source >= n || target < 0 || target >= n) {
            throw new IllegalArgumentException("Індекси source або target поза межами [0, n-1]");
        }
    }

    // Пошук довжини найкоротшого шляху методом BFS (черга на масиві int[])
    public static int shortestPathLength(int[][] graph, int source, int target) {
        validateGraphInput(graph, source, target);
        if (source == target) {
            return 0;
        }

        int n = graph.length;
        int[] distance = new int[n];
        Arrays.fill(distance, -1);
        distance[source] = 0;

        int[] queue = new int[n];
        int head = 0;
        int tail = 0;
        queue[tail++] = source;

        while (head < tail) {
            int current = queue[head++];
            if (current == target) {
                return distance[current];
            }
            for (int next = 0; next < n; next++) {
                if (graph[current][next] == 1 && distance[next] == -1) {
                    distance[next] = distance[current] + 1;
                    queue[tail++] = next;
                }
            }
        }
        return -1;
    }

    // Виведення проміжних кроків BFS для одного нетривіального набору
    public static void traceShortestPath(int[][] graph, int source, int target) {
        validateGraphInput(graph, source, target);
        int n = graph.length;
        int[] distance = new int[n];
        Arrays.fill(distance, -1);
        distance[source] = 0;

        int[] queue = new int[n];
        int head = 0;
        int tail = 0;
        queue[tail++] = source;

        System.out.printf("Старт: source=%d, target=%d, distance=%s%n",
                source, target, Arrays.toString(distance));

        int step = 1;
        while (head < tail) {
            int current = queue[head++];
            if (current == target) {
                System.out.printf("Крок %d: вилучено вершину %d (ціль знайдено!), довжина=%d%n",
                        step, current, distance[current]);
                return;
            }
            for (int next = 0; next < n; next++) {
                if (graph[current][next] == 1 && distance[next] == -1) {
                    distance[next] = distance[current] + 1;
                    queue[tail++] = next;
                }
            }
            System.out.printf("Крок %d: оброблено вершину %d | head=%d, tail=%d | distance=%s%n",
                    step++, current, head, tail, Arrays.toString(distance));
        }
        System.out.println("Ціль недосяжна, результат: -1");
    }

    public static void runBfsTest(String name, int[][] graph, int source, int target,
                                  boolean expectValid, int expectedLength) {
        System.out.printf("[%s]%n", name);
        try {
            int actual = shortestPathLength(graph, source, target);
            boolean passed = expectValid && actual == expectedLength;
            System.out.printf("  Фактично: %d | Очікувано: %d | Статус: %s%n",
                    actual, expectedLength, passed ? "PASS" : "FAIL");
        } catch (IllegalArgumentException e) {
            boolean passed = !expectValid;
            System.out.printf("  Відхилено: %s | Очікувано: %s | Статус: %s%n",
                    e.getMessage(), expectValid ? "Успіх" : "Помилка", passed ? "PASS" : "FAIL");
        }
    }
}