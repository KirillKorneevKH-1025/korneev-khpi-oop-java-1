package ua.khpi.oop1.lab07;

import java.util.Arrays;

public class Main {

    public static void main(String[] args) {
        System.out.println("=== Обов'язковий рівень (Варіант 2) ===");
        runRemoveTest("Повторення (з умови)", new int[]{5, 2, 5}, 5, true, 0, new int[]{2, 5});
        runRemoveTest("Відсутній елемент (з умови)", new int[]{1, 2}, 3, true, -1, new int[]{1, 2});
        runRemoveTest("Порожній масив (з умови)", new int[]{}, 5, true, -1, new int[]{});
        runRemoveTest("Один елемент (збіг)", new int[]{7}, 7, true, 0, new int[]{});
        runRemoveTest("Один елемент (без збігу)", new int[]{7}, 3, true, -1, new int[]{7});
        runRemoveTest("Типовий масив", new int[]{4, 8, 3, 8, 1}, 8, true, 1, new int[]{4, 3, 8, 1});
        runRemoveTest("Помилка (null масив)", null, 5, false, -1, null);

        System.out.println("\n--- Проміжні стани копіювання без першого входження ---");
        printCopyTrace(new int[]{4, 8, 3, 8, 1}, 8);

        System.out.println("\n=== Поглиблений рівень (Завдання B) ===");
        runSegmentTest("Дві однакові серії (з умови)", new int[]{4, 6, 9, 2, 3, 8, 1}, true, 0, 3);
        runSegmentTest("Порожній масив", new int[]{}, true, -1, 0);
        runSegmentTest("Один елемент", new int[]{7}, true, 0, 1);
        runSegmentTest("Спадний масив", new int[]{9, 6, 3, 1}, true, 0, 1);
        runSegmentTest("Повторення", new int[]{2, 2, 2, 2}, true, 0, 1);
        runSegmentTest("Друга серія довша", new int[]{5, 6, 1, 2, 4, 8, 3}, true, 2, 4);
        runSegmentTest("Весь масив зростає", new int[]{1, 3, 5, 7}, true, 0, 4);
        runSegmentTest("Помилка (null масив)", null, false, -1, 0);
    }

    // --- Обов'язковий рівень (Варіант 2) ---

    // Лінійний пошук першого входження значення target
    public static int linearSearchFirst(int[] values, int target) {
        if (values == null) {
            throw new IllegalArgumentException("Масив не може бути null");
        }
        for (int index = 0; index < values.length; index++) {
            if (values[index] == target) {
                return index;
            }
        }
        return -1;
    }

    // Створення нової копії масиву без першого входження target (вхід не змінюється)
    public static int[] removeFirstOccurrence(int[] values, int target) {
        if (values == null) {
            throw new IllegalArgumentException("Масив не може бути null");
        }
        int foundIndex = linearSearchFirst(values, target);
        if (foundIndex == -1) {
            return Arrays.copyOf(values, values.length);
        }

        int[] result = new int[values.length - 1];
        int writeIndex = 0;
        for (int readIndex = 0; readIndex < values.length; readIndex++) {
            if (readIndex != foundIndex) {
                result[writeIndex] = values[readIndex];
                writeIndex++;
            }
        }
        return result;
    }

    // Виведення проміжних станів формування нового масиву
    public static void printCopyTrace(int[] values, int target) {
        int foundIndex = linearSearchFirst(values, target);
        System.out.printf("Початковий масив: %s, ціль: %d, знайдений індекс: %d%n",
                Arrays.toString(values), target, foundIndex);
        if (foundIndex == -1) {
            System.out.println("Збіг відсутній, копія дорівнює початковому масиву.");
            return;
        }

        int[] result = new int[values.length - 1];
        int writeIndex = 0;
        for (int readIndex = 0; readIndex < values.length; readIndex++) {
            if (readIndex == foundIndex) {
                System.out.printf("  Крок read=%d (значення %d): пропущено (перше входження) -> %s%n",
                        readIndex, values[readIndex], Arrays.toString(result));
            } else {
                result[writeIndex] = values[readIndex];
                writeIndex++;
                System.out.printf("  Крок read=%d (значення %d): записано у result[%d] -> %s%n",
                        readIndex, values[readIndex], writeIndex - 1, Arrays.toString(result));
            }
        }
    }

    // Автоматична перевірка для обов'язкового рівня
    public static void runRemoveTest(String name, int[] input, int target,
                                     boolean expectValid, int expIndex, int[] expResult) {
        int[] snapshot = (input != null) ? Arrays.copyOf(input, input.length) : null;
        System.out.printf("[%s] Вхід: %s, ціль: %d%n", name, Arrays.toString(input), target);
        try {
            int actualIndex = linearSearchFirst(input, target);
            int[] actualResult = removeFirstOccurrence(input, target);

            boolean inputUnchanged = Arrays.equals(input, snapshot);
            boolean isNewCopy = (actualResult != input);
            boolean passed = expectValid
                    && actualIndex == expIndex
                    && Arrays.equals(actualResult, expResult)
                    && inputUnchanged
                    && isNewCopy;

            System.out.printf("  Фактично: index=%d, масив=%s | Очікувано: index=%d, масив=%s | Вхід збережено: %b | Статус: %s%n",
                    actualIndex, Arrays.toString(actualResult), expIndex, Arrays.toString(expResult),
                    inputUnchanged, passed ? "PASS" : "FAIL");
        } catch (IllegalArgumentException e) {
            boolean passed = !expectValid;
            System.out.printf("  Відхилено: %s | Очікувано: %s | Статус: %s%n",
                    e.getMessage(), expectValid ? "Успіх" : "Помилка", passed ? "PASS" : "FAIL");
        }
    }

    // --- Поглиблений рівень (Завдання B) ---

    // Пошук найдовшого строго висхідного неперервного фрагмента за один прохід
    // Повертає масив з двох елементів: {startIndex, length}
    public static int[] findLongestIncreasingSegment(int[] values) {
        if (values == null) {
            throw new IllegalArgumentException("Масив не може бути null");
        }
        if (values.length == 0) {
            return new int[]{-1, 0};
        }

        int bestStart = 0;
        int bestLength = 1;
        int currentStart = 0;
        int currentLength = 1;

        for (int i = 1; i < values.length; i++) {
            if (values[i] > values[i - 1]) {
                currentLength++;
                if (currentLength > bestLength) {
                    bestLength = currentLength;
                    bestStart = currentStart;
                }
            } else {
                currentStart = i;
                currentLength = 1;
            }
        }
        return new int[]{bestStart, bestLength};
    }

    // Виведення знайденого фрагмента окремим циклом
    public static void printSegment(int[] values, int start, int length) {
        System.out.print("  Фрагмент: [");
        if (start >= 0 && length > 0) {
            for (int i = start; i < start + length; i++) {
                System.out.print(values[i]);
                if (i < start + length - 1) {
                    System.out.print(", ");
                }
            }
        }
        System.out.println("]");
    }

    // Автоматична перевірка для поглибленого рівня
    public static void runSegmentTest(String name, int[] input, boolean expectValid,
                                      int expStart, int expLength) {
        int[] snapshot = (input != null) ? Arrays.copyOf(input, input.length) : null;
        System.out.printf("[%s] Вхід: %s%n", name, Arrays.toString(input));
        try {
            int[] res = findLongestIncreasingSegment(input);
            int actualStart = res[0];
            int actualLength = res[1];
            boolean inputUnchanged = Arrays.equals(input, snapshot);
            boolean passed = expectValid
                    && actualStart == expStart
                    && actualLength == expLength
                    && inputUnchanged;

            printSegment(input, actualStart, actualLength);
            System.out.printf("  Фактично: start=%d, len=%d | Очікувано: start=%d, len=%d | Статус: %s%n",
                    actualStart, actualLength, expStart, expLength, passed ? "PASS" : "FAIL");
        } catch (IllegalArgumentException e) {
            boolean passed = !expectValid;
            System.out.printf("  Відхилено: %s | Очікувано: %s | Статус: %s%n",
                    e.getMessage(), expectValid ? "Успіх" : "Помилка", passed ? "PASS" : "FAIL");
        }
    }
}