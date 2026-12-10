package ru.vsu.cs.util;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;
import java.util.Scanner;

/**
 * Наша библиотека для работы с массивами.
 *
 * Сюда попадает то, что повторяется из задачи в задачу:
 * ввод, вывод, заполнение, поиск, обмен. Встретили в своей задаче
 * ещё одно такое действие – добавьте его сюда и пользуйтесь дальше.
 *
 * Копируйте класс в свои проекты целиком, вместе с пакетом
 * ru.vsu.cs.ru.vsu.cs.util.
 */
public class ArrayUtils {

    private static final Random RND = new Random();
    private static final Scanner CONSOLE = new Scanner(System.in);

    /** Объекты этого класса не нужны: все функции статические. */
    private ArrayUtils() {
    }

    // ---------------------------------------------------------------
    // Перевод в строку
    // ---------------------------------------------------------------

    /**
     * Переводит массив в строку: элементы через запятую с пробелом.
     *
     * @param arr        массив; может быть {@code null}
     * @param itemFormat формат одного элемента для {@link String#format},
     *                   например {@code "%3d"}; если {@code null} или пустой –
     *                   элементы выводятся как есть
     * @return строка вида {@code "1, 2, 3"}; для {@code null} – {@code "null"}
     */
    public static String toString(int[] arr, String itemFormat) {
        if (arr == null) {
            return "null";
        }
        if (itemFormat == null || itemFormat.isEmpty()) {
            itemFormat = "%d";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < arr.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(String.format(Locale.ROOT, itemFormat, arr[i]));
        }
        return sb.toString();
    }

    /** То же, что {@link #toString(int[], String)} без формата: элементы как есть. */
    public static String toString(int[] arr) {
        return toString(arr, null);
    }

    /**
     * Переводит массив в строку: элементы через запятую с пробелом.
     *
     * @param arr        массив; может быть {@code null}
     * @param itemFormat формат одного элемента для {@link String#format},
     *                   например {@code "%5.2f"}; если {@code null} или пустой –
     *                   элементы выводятся функцией {@link #toString(double)}
     * @return строка вида {@code "1.5, 2"}; для {@code null} – {@code "null"}
     */
    public static String toString(double[] arr, String itemFormat) {
        if (arr == null) {
            return "null";
        }
        boolean noFormat = itemFormat == null || itemFormat.isEmpty();

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < arr.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(noFormat ? toString(arr[i]) : String.format(Locale.ROOT, itemFormat, arr[i]));
        }
        return sb.toString();
    }

    // не более 6 знаков после точки, нули в конце не пишутся; разделителя тысяч нет
    private static final DecimalFormat DOUBLE_FORMAT =
            new DecimalFormat("0.######", DecimalFormatSymbols.getInstance(Locale.ROOT));

    /**
     * Переводит число в строку: не более 6 знаков после точки, нули в
     * конце дробной части не пишутся: {@code 1.5}, {@code 2},
     * {@code 0.333333}.
     *
     * @param value число
     * @return строка с числом; дробная часть – через точку
     */
    public static String toString(double value) {
        String s = DOUBLE_FORMAT.format(value);
        return s.equals("-0") ? "0" : s;  // -0.0000001 округляется до "-0"
    }

    /** То же, что {@link #toString(double[], String)} без формата: элементы как есть. */
    public static String toString(double[] arr) {
        return toString(arr, null);
    }

    /*
    // Для любопытных: то же через класс Arrays. Arrays.toString даёт
    // "[1, 2, 3]" – остаётся отрезать квадратные скобки. Формат элемента
    // так не задать.
    public static String toString(int[] arr) {
        if (arr == null) {
            return "null";
        }
        String str = Arrays.toString(arr);
        return str.substring(1, str.length() - 1);
    }

    // Для любопытных: то же через Stream API (Java 8 и старше) – каждый
    // элемент форматируется, а Collectors.joining склеивает их через ", ".
    public static String toString(int[] arr, String itemFormat) {
        String format = (itemFormat == null || itemFormat.isEmpty()) ? "%d" : itemFormat;
        return Arrays.stream(arr)
                .mapToObj(x -> String.format(Locale.ROOT, format, x))
                .collect(java.ru.vsu.cs.util.stream.Collectors.joining(", "));
    }
    */

    // ---------------------------------------------------------------
    // Перевод из строки и ввод
    // ---------------------------------------------------------------

    /**
     * Разбирает строку с целыми числами в массив.
     * Разделители – пробелы, запятые и точки с запятой в любом количестве:
     * {@code "3 -1, 7; 10"} -> {@code [3, -1, 7, 10]}.
     *
     * @param str строка с числами
     * @return массив чисел; для пустой строки – массив длины 0
     * @throws NumberFormatException если в строке встретилось не целое число
     */
    public static int[] toIntArray(String str) {
        String trimmed = str.trim();
        if (trimmed.isEmpty()) {
            return new int[0];
        }

        String[] parts = trimmed.split("[\\s,;]+");
        int[] result = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = Integer.parseInt(parts[i]);
        }
        return result;
    }

    /**
     * Разбирает строку с вещественными числами в массив.
     * Разделители – пробелы, запятые и точки с запятой в любом количестве;
     * дробная часть отделяется точкой: {@code "1.5 -2; 3"}.
     *
     * @param str строка с числами
     * @return массив чисел; для пустой строки – массив длины 0
     * @throws NumberFormatException если в строке встретилось не число
     */
    public static double[] toDoubleArray(String str) {
        String trimmed = str.trim();
        if (trimmed.isEmpty()) {
            return new double[0];
        }

        String[] parts = trimmed.split("[\\s,;]+");
        double[] result = new double[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = Double.parseDouble(parts[i]);
        }
        return result;
    }

    /*
    // Для любопытных: разбор строки с помощью Scanner. Длина массива
    // заранее неизвестна, поэтому числа сначала собираются в список
    // List<Integer>, а потом переводятся в int[].
    public static int[] toIntArray(String str) {
        Scanner scanner = new Scanner(str);
        scanner.useLocale(Locale.ROOT);
        scanner.useDelimiter("(\\s|[,;])+");
        java.ru.vsu.cs.util.List<Integer> list = new java.ru.vsu.cs.util.ArrayList<>();
        while (scanner.hasNext()) {
            list.add(scanner.nextInt());
        }
        return toPrimitive(list.toArray(new Integer[0]));
    }

    // Для любопытных: «магия» Stream API – строка режется на части,
    // каждая часть переводится в число, результат собирается в массив.
    public static int[] toIntArray(String str) {
        String trimmed = str.trim();
        if (trimmed.isEmpty()) {
            return new int[0];
        }
        return Arrays.stream(trimmed.split("[\\s,;]+"))
                .mapToInt(Integer::parseInt)
                .toArray();
    }
    */

    /**
     * Читает с консоли массив целых чисел, введённый одной строкой.
     * При ошибке во вводе сообщает о ней и просит ввести снова.
     *
     * @param arrName имя массива для подсказки; может быть {@code null}
     * @return введённый массив
     */
    public static int[] readIntArrayFromConsole(String arrName) {
        String prompt = (arrName == null || arrName.isEmpty())
                ? "Введите массив:"
                : "Введите массив " + arrName + ":";
        while (true) {
            System.out.println(prompt);
            String line = CONSOLE.nextLine();
            try {
                return toIntArray(line);
            } catch (NumberFormatException e) {
                System.out.print("Ошибка во вводе, ещё раз. ");
            }
        }
    }

    /** То же, что {@link #readIntArrayFromConsole(String)} без имени массива в подсказке. */
    public static int[] readIntArrayFromConsole() {
        return readIntArrayFromConsole(null);
    }

    /**
     * Читает с консоли массив вещественных чисел, введённый одной строкой.
     * При ошибке во вводе сообщает о ней и просит ввести снова.
     *
     * @param arrName имя массива для подсказки; может быть {@code null}
     * @return введённый массив
     */
    public static double[] readDoubleArrayFromConsole(String arrName) {
        String prompt = (arrName == null || arrName.isEmpty())
                ? "Введите массив:"
                : "Введите массив " + arrName + ":";
        while (true) {
            System.out.println(prompt);
            String line = CONSOLE.nextLine();
            try {
                return toDoubleArray(line);
            } catch (NumberFormatException e) {
                System.out.print("Ошибка во вводе, ещё раз. ");
            }
        }
    }

    /** То же, что {@link #readDoubleArrayFromConsole(String)} без имени массива в подсказке. */
    public static double[] readDoubleArrayFromConsole() {
        return readDoubleArrayFromConsole(null);
    }

    /*
    // Для любопытных: один ввод с консоли на все случаи – с помощью
    // обобщённого типа <T> и функционального интерфейса Function
    // (Java 8 и старше). Как именно строка превращается в значение,
    // передаётся параметром: ArrayUtils::toIntArray, Integer::parseInt...
    public static <T> T readFromConsole(String prompt, java.ru.vsu.cs.util.function.Function<String, T> converter) {
        while (true) {
            System.out.println(prompt);
            String line = CONSOLE.nextLine();
            try {
                return converter.apply(line);
            } catch (RuntimeException e) {
                System.out.print("Ошибка во вводе, ещё раз. ");
            }
        }
    }

    // И тогда ввод массивов – одна строка:
    public static int[] readIntArrayFromConsole(String arrName) {
        return readFromConsole("Введите массив " + arrName + ":", ArrayUtils::toIntArray);
    }

    public static double[] readDoubleArrayFromConsole(String arrName) {
        return readFromConsole("Введите массив " + arrName + ":", ArrayUtils::toDoubleArray);
    }
    */

    // ---------------------------------------------------------------
    // Файлы (задание 7)
    // ---------------------------------------------------------------

    /**
     * Читает массив целых чисел из первой строки текстового файла,
     * см. {@link #toIntArray(String)}.
     *
     * @param fileName имя файла
     * @return массив чисел; для пустого файла – массив длины 0
     * @throws FileNotFoundException если файла нет
     * @throws NumberFormatException если в строке встретилось не целое число
     */
    public static int[] readIntArrayFromFile(String fileName) throws FileNotFoundException {
        try (Scanner scanner = new Scanner(new File(fileName), "UTF-8")) {
            return scanner.hasNextLine() ? toIntArray(scanner.nextLine()) : new int[0];
        }
    }

    /**
     * Записывает массив в текстовый файл одной строкой,
     * см. {@link #toString(int[], String)}.
     *
     * @param fileName   имя файла; если файл есть, он перезаписывается
     * @param arr        массив
     * @param itemFormat формат одного элемента; может быть {@code null}
     * @throws FileNotFoundException если файл нельзя создать
     */
    public static void writeArrayToFile(String fileName, int[] arr, String itemFormat)
            throws FileNotFoundException {
        writeTextToFile(fileName, toString(arr, itemFormat));
    }

    /** То же, что {@link #writeArrayToFile(String, int[], String)} без формата элемента. */
    public static void writeArrayToFile(String fileName, int[] arr) throws FileNotFoundException {
        writeArrayToFile(fileName, arr, null);
    }

    /**
     * Читает все строки текстового файла.
     *
     * @param fileName имя файла
     * @return строки файла; для пустого файла – массив длины 0
     * @throws FileNotFoundException если файла нет
     */
    public static String[] readLinesFromFile(String fileName) throws FileNotFoundException {
        String[] lines = new String[0];
        try (Scanner scanner = new Scanner(new File(fileName), "UTF-8")) {
            while (scanner.hasNextLine()) {
                lines = Arrays.copyOf(lines, lines.length + 1);
                lines[lines.length - 1] = scanner.nextLine();
            }
        }
        return lines;
    }

    /*
    // Для любопытных: в стандартной библиотеке есть готовое чтение всех
    // строк файла – Files.readAllLines (пакет java.nio.file). Оно
    // бросает IOException, поэтому и сигнатура другая.
    public static String[] readLinesFromFile(String fileName) throws java.io.IOException {
        return java.nio.file.Files
                .readAllLines(java.nio.file.Path.of(fileName), StandardCharsets.UTF_8)
                .toArray(new String[0]);
    }
    */

    /**
     * Читает массив вещественных чисел из первой строки текстового файла,
     * см. {@link #toDoubleArray(String)}.
     *
     * @param fileName имя файла
     * @return массив чисел; для пустого файла – массив длины 0
     * @throws FileNotFoundException если файла нет
     * @throws NumberFormatException если в строке встретилось не число
     */
    public static double[] readDoubleArrayFromFile(String fileName) throws FileNotFoundException {
        try (Scanner scanner = new Scanner(new File(fileName), "UTF-8")) {
            return scanner.hasNextLine() ? toDoubleArray(scanner.nextLine()) : new double[0];
        }
    }

    /**
     * Читает двумерный массив целых чисел из текстового файла: строка
     * файла – строка массива, см. {@link #toIntArray2(String[])}.
     *
     * @param fileName имя файла
     * @return двумерный массив; длины строк могут различаться
     * @throws FileNotFoundException если файла нет
     * @throws NumberFormatException если встретилось не целое число
     */
    public static int[][] readIntArray2FromFile(String fileName) throws FileNotFoundException {
        return toIntArray2(readLinesFromFile(fileName));
    }

    /**
     * Читает двумерный массив вещественных чисел из текстового файла,
     * см. {@link #toDoubleArray2(String[])}.
     *
     * @param fileName имя файла
     * @return двумерный массив; длины строк могут различаться
     * @throws FileNotFoundException если файла нет
     * @throws NumberFormatException если встретилось не число
     */
    public static double[][] readDoubleArray2FromFile(String fileName) throws FileNotFoundException {
        return toDoubleArray2(readLinesFromFile(fileName));
    }

    /**
     * Записывает текст в файл в кодировке UTF-8.
     *
     * @param fileName имя файла; если файл есть, он перезаписывается
     * @param text     текст
     * @throws FileNotFoundException если файл нельзя создать
     */
    private static void writeTextToFile(String fileName, String text) throws FileNotFoundException {
        try (PrintWriter out = new PrintWriter(fileName, StandardCharsets.UTF_8)) {
            out.println(text);
        } catch (FileNotFoundException e) {
            throw e;
        } catch (IOException e) {
            throw new FileNotFoundException(e.getMessage());
        }
    }

    /**
     * Записывает массив в текстовый файл одной строкой,
     * см. {@link #toString(double[], String)}.
     *
     * @param fileName   имя файла; если файл есть, он перезаписывается
     * @param arr        массив
     * @param itemFormat формат одного элемента; может быть {@code null}
     * @throws FileNotFoundException если файл нельзя создать
     */
    public static void writeArrayToFile(String fileName, double[] arr, String itemFormat)
            throws FileNotFoundException {
        writeTextToFile(fileName, toString(arr, itemFormat));
    }

    /** То же, что {@link #writeArrayToFile(String, double[], String)} без формата элемента. */
    public static void writeArrayToFile(String fileName, double[] arr) throws FileNotFoundException {
        writeArrayToFile(fileName, arr, null);
    }

    /**
     * Записывает двумерный массив в текстовый файл: строка массива –
     * строка файла, см. {@link #toString(int[][], String)}.
     *
     * @param fileName   имя файла; если файл есть, он перезаписывается
     * @param arr2       двумерный массив
     * @param itemFormat формат одного элемента; может быть {@code null}
     * @throws FileNotFoundException если файл нельзя создать
     */
    public static void writeArrayToFile(String fileName, int[][] arr2, String itemFormat)
            throws FileNotFoundException {
        writeTextToFile(fileName, toString(arr2, itemFormat));
    }

    /** То же, что {@link #writeArrayToFile(String, int[][], String)} без формата элемента. */
    public static void writeArrayToFile(String fileName, int[][] arr2) throws FileNotFoundException {
        writeArrayToFile(fileName, arr2, null);
    }

    /**
     * Записывает двумерный массив в текстовый файл: строка массива –
     * строка файла, см. {@link #toString(double[][], String)}.
     *
     * @param fileName   имя файла; если файл есть, он перезаписывается
     * @param arr2       двумерный массив
     * @param itemFormat формат одного элемента; может быть {@code null}
     * @throws FileNotFoundException если файл нельзя создать
     */
    public static void writeArrayToFile(String fileName, double[][] arr2, String itemFormat)
            throws FileNotFoundException {
        writeTextToFile(fileName, toString(arr2, itemFormat));
    }

    /** То же, что {@link #writeArrayToFile(String, double[][], String)} без формата элемента. */
    public static void writeArrayToFile(String fileName, double[][] arr2) throws FileNotFoundException {
        writeArrayToFile(fileName, arr2, null);
    }

    // ---------------------------------------------------------------
    // Создание
    // ---------------------------------------------------------------

    /**
     * Создаёт массив из случайных целых чисел.
     *
     * @param length длина массива
     * @param min    наименьшее возможное значение (включительно)
     * @param max    наибольшее возможное значение (включительно)
     * @return новый массив длины {@code length}
     */
    public static int[] createRandomIntArray(int length, int min, int max) {
        int[] arr = new int[length];
        for (int i = 0; i < arr.length; i++) {
            arr[i] = min + RND.nextInt(max - min + 1);
        }
        return arr;
    }

    /** То же, что {@link #createRandomIntArray(int, int, int)} с наименьшим значением 0. */
    public static int[] createRandomIntArray(int length, int max) {
        return createRandomIntArray(length, 0, max);
    }

    // ---------------------------------------------------------------
    // Типовые приёмы
    // ---------------------------------------------------------------

    /**
     * Считает сумму элементов массива.
     *
     * @param arr массив
     * @return сумма элементов; для пустого массива – 0
     */
    public static int sum(int[] arr) {
        int sum = 0;
        for (int value : arr) {
            sum += value;
        }
        return sum;
    }

    /*
    // Для любопытных: то же через Stream API.
    public static int sum(int[] arr) {
        return Arrays.stream(arr).sum();
    }
    */

    /**
     * Считает среднее арифметическое элементов массива.
     *
     * @param arr массив
     * @return среднее; для пустого массива – {@code NaN}
     */
    public static double average(int[] arr) {
        return (double) sum(arr) / arr.length;
    }

    /**
     * Ищет значение в массиве.
     *
     * @param arr   массив
     * @param value искомое значение
     * @return индекс первого вхождения {@code value}; -1, если его нет
     */
    public static int indexOf(int[] arr, int value) {
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] == value) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Ищет максимальный элемент.
     *
     * @param arr массив
     * @return индекс первого максимального элемента; -1 для пустого массива
     */
    public static int indexOfMax(int[] arr) {
        if (arr.length == 0) {
            return -1;
        }

        int iMax = 0;
        for (int i = 1; i < arr.length; i++) {
            if (arr[i] > arr[iMax]) {
                iMax = i;
            }
        }
        return iMax;
    }

    /**
     * Ищет минимальный элемент.
     *
     * @param arr массив
     * @return индекс первого минимального элемента; -1 для пустого массива
     */
    public static int indexOfMin(int[] arr) {
        if (arr.length == 0) {
            return -1;
        }

        int iMin = 0;
        for (int i = 1; i < arr.length; i++) {
            if (arr[i] < arr[iMin]) {
                iMin = i;
            }
        }
        return iMin;
    }

    /**
     * Меняет местами два элемента массива.
     *
     * @param arr массив
     * @param i   индекс первого элемента
     * @param j   индекс второго элемента
     */
    public static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

    /**
     * Переворачивает массив на месте: первый элемент становится
     * последним и наоборот.
     *
     * @param arr массив
     */
    public static void reverse(int[] arr) {
        for (int i = 0, j = arr.length - 1; i < j; i++, j--) {
            swap(arr, i, j);
        }
    }

    /**
     * Сортирует массив пузырьком по возрастанию, на месте.
     *
     * @param arr массив
     */
    public static void bubbleSort(int[] arr) {
        for (int i = arr.length - 1; i > 0; i--) {
            for (int j = 0; j < i; j++) {
                if (arr[j] > arr[j + 1]) {
                    swap(arr, j, j + 1);
                }
            }
        }
    }

    // ---------------------------------------------------------------
    // int[] <-> Integer[] (нужно для сортировки с компаратором)
    // ---------------------------------------------------------------

    /**
     * Переводит массив {@code int} в массив {@code Integer}: нужно,
     * например, для {@link Arrays#sort(Object[], java.util.Comparator)}.
     *
     * @param arr массив {@code int}
     * @return новый массив {@code Integer} с теми же значениями
     */
    public static Integer[] toObject(int[] arr) {
        Integer[] result = new Integer[arr.length];
        for (int i = 0; i < arr.length; i++) {
            result[i] = arr[i];  // упаковка int -> Integer
        }
        return result;
    }

    /**
     * Переводит массив {@code Integer} обратно в массив {@code int}.
     *
     * @param arr массив {@code Integer} без {@code null}
     * @return новый массив {@code int} с теми же значениями
     * @throws NullPointerException если в массиве есть {@code null}
     */
    public static int[] toPrimitive(Integer[] arr) {
        int[] result = new int[arr.length];
        for (int i = 0; i < arr.length; i++) {
            result[i] = arr[i];  // распаковка Integer -> int
        }
        return result;
    }

    /**
     * Переводит массив {@code Double} в массив {@code double}
     * (нужно для JTableUtils).
     *
     * @param arr массив {@code Double} без {@code null}
     * @return новый массив {@code double} с теми же значениями
     * @throws NullPointerException если в массиве есть {@code null}
     */
    public static double[] toPrimitive(Double[] arr) {
        double[] result = new double[arr.length];
        for (int i = 0; i < arr.length; i++) {
            result[i] = arr[i];  // распаковка Double -> double
        }
        return result;
    }

    /**
     * Переводит массив {@code double} в массив {@code Double}.
     *
     * @param arr массив {@code double}
     * @return новый массив {@code Double} с теми же значениями
     */
    public static Double[] toObject(double[] arr) {
        Double[] result = new Double[arr.length];
        for (int i = 0; i < arr.length; i++) {
            result[i] = arr[i];  // упаковка double -> Double
        }
        return result;
    }

    /**
     * Переводит массив {@code char} в массив {@code Character}.
     *
     * @param arr массив {@code char}
     * @return новый массив {@code Character} с теми же значениями
     */
    public static Character[] toObject(char[] arr) {
        Character[] result = new Character[arr.length];
        for (int i = 0; i < arr.length; i++) {
            result[i] = arr[i];  // упаковка char -> Character
        }
        return result;
    }

    /**
     * Переводит массив {@code Character} обратно в массив {@code char}.
     *
     * @param arr массив {@code Character} без {@code null}
     * @return новый массив {@code char} с теми же значениями
     * @throws NullPointerException если в массиве есть {@code null}
     */
    public static char[] toPrimitive(Character[] arr) {
        char[] result = new char[arr.length];
        for (int i = 0; i < arr.length; i++) {
            result[i] = arr[i];  // распаковка Character -> char
        }
        return result;
    }

    /**
     * Переводит массив {@code boolean} в массив {@code Boolean}.
     *
     * @param arr массив {@code boolean}
     * @return новый массив {@code Boolean} с теми же значениями
     */
    public static Boolean[] toObject(boolean[] arr) {
        Boolean[] result = new Boolean[arr.length];
        for (int i = 0; i < arr.length; i++) {
            result[i] = arr[i];  // упаковка boolean -> Boolean
        }
        return result;
    }

    /**
     * Переводит массив {@code Boolean} обратно в массив {@code boolean}.
     *
     * @param arr массив {@code Boolean} без {@code null}
     * @return новый массив {@code boolean} с теми же значениями
     * @throws NullPointerException если в массиве есть {@code null}
     */
    public static boolean[] toPrimitive(Boolean[] arr) {
        boolean[] result = new boolean[arr.length];
        for (int i = 0; i < arr.length; i++) {
            result[i] = arr[i];  // распаковка Boolean -> boolean
        }
        return result;
    }

    // ---------------------------------------------------------------
    // Двумерные массивы (лекция 6)
    // ---------------------------------------------------------------

    /**
     * Переводит двумерный массив в строку: каждая строка массива –
     * на своей строке текста, элементы через запятую с пробелом.
     *
     * @param arr2       двумерный массив; может быть {@code null},
     *                   отдельные строки – тоже
     * @param itemFormat формат одного элемента, см.
     *                   {@link #toString(int[], String)}
     * @return многострочный текст; для {@code null} – {@code "null"}
     */
    public static String toString(int[][] arr2, String itemFormat) {
        if (arr2 == null) {
            return "null";
        }

        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < arr2.length; r++) {
            if (r > 0) {
                sb.append(System.lineSeparator());
            }
            sb.append(toString(arr2[r], itemFormat));  // строка - int[]
        }
        return sb.toString();
    }

    /** То же, что {@link #toString(int[][], String)} без формата: элементы как есть. */
    public static String toString(int[][] arr2) {
        return toString(arr2, null);
    }

    /**
     * Разбирает строки текста в двумерный массив: каждая строка текста
     * становится строкой массива, см. {@link #toIntArray(String)}.
     * Длины строк могут различаться.
     *
     * @param lines строки текста
     * @return новый двумерный массив из {@code lines.length} строк
     * @throws NumberFormatException если встретилось не целое число
     */
    public static int[][] toIntArray2(String[] lines) {
        int[][] arr2 = new int[lines.length][];
        for (int r = 0; r < lines.length; r++) {
            arr2[r] = toIntArray(lines[r]);
        }
        return arr2;
    }

    /**
     * Проверяет, что массив прямоугольный: все строки существуют
     * и одной длины.
     *
     * @param arr2 двумерный массив
     * @return {@code true}, если массив прямоугольный
     */
    public static boolean isRectangular(int[][] arr2) {
        for (int[] row : arr2) {
            if (row == null || row.length != arr2[0].length) {
                return false;
            }
        }
        return true;
    }

    /**
     * Разбирает строки текста в двумерный массив вещественных чисел,
     * см. {@link #toDoubleArray(String)}. Длины строк могут различаться.
     *
     * @param lines строки текста
     * @return новый двумерный массив из {@code lines.length} строк
     * @throws NumberFormatException если встретилось не число
     */
    public static double[][] toDoubleArray2(String[] lines) {
        double[][] arr2 = new double[lines.length][];
        for (int r = 0; r < lines.length; r++) {
            arr2[r] = toDoubleArray(lines[r]);
        }
        return arr2;
    }

    /**
     * Переводит двумерный массив в строку: каждая строка массива –
     * на своей строке текста, элементы через запятую с пробелом.
     *
     * @param arr2       двумерный массив; может быть {@code null},
     *                   отдельные строки – тоже
     * @param itemFormat формат одного элемента, см.
     *                   {@link #toString(double[], String)}
     * @return многострочный текст; для {@code null} – {@code "null"}
     */
    public static String toString(double[][] arr2, String itemFormat) {
        if (arr2 == null) {
            return "null";
        }

        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < arr2.length; r++) {
            if (r > 0) {
                sb.append(System.lineSeparator());
            }
            sb.append(toString(arr2[r], itemFormat));  // строка - double[]
        }
        return sb.toString();
    }

    /** То же, что {@link #toString(double[][], String)} без формата: элементы как есть. */
    public static String toString(double[][] arr2) {
        return toString(arr2, null);
    }

    /**
     * Проверяет, что массив прямоугольный: все строки существуют
     * и одной длины.
     *
     * @param arr2 двумерный массив
     * @return {@code true}, если массив прямоугольный
     */
    public static boolean isRectangular(double[][] arr2) {
        for (double[] row : arr2) {
            if (row == null || row.length != arr2[0].length) {
                return false;
            }
        }
        return true;
    }

    /**
     * Читает строки с консоли до первой пустой строки (или до конца ввода).
     *
     * @return введённые строки без завершающей пустой
     */
    public static String[] readLinesFromConsole() {
        String[] lines = new String[0];
        while (CONSOLE.hasNextLine()) {
            String line = CONSOLE.nextLine();
            if (line.trim().isEmpty()) {
                break;
            }
            lines = Arrays.copyOf(lines, lines.length + 1);
            lines[lines.length - 1] = line;
        }
        return lines;
    }

    /**
     * Подсказка для ввода двумерного массива.
     *
     * @param arrName имя массива; может быть {@code null}
     * @return текст подсказки
     */
    private static String array2Prompt(String arrName) {
        return (arrName == null || arrName.isEmpty())
                ? "Введите двумерный массив (в конце - пустая строка):"
                : "Введите двумерный массив " + arrName
                        + " (в конце - пустая строка):";
    }

    /**
     * Читает с консоли двумерный массив: по строке массива на строке
     * текста, конец ввода – пустая строка. Если ввели не число, а также
     * строки разной длины при {@code checkMatrix}, просит ввести массив снова.
     *
     * @param arrName     имя массива для подсказки; может быть {@code null}
     * @param checkMatrix требовать, чтобы массив был прямоугольным
     * @return введённый массив
     */
    public static int[][] readIntArray2FromConsole(String arrName, boolean checkMatrix) {
        while (true) {
            System.out.println(array2Prompt(arrName));
            try {
                int[][] arr2 = toIntArray2(readLinesFromConsole());
                if (!checkMatrix || isRectangular(arr2)) {
                    return arr2;
                }
                System.out.print("Строки разной длины, ещё раз. ");
            } catch (NumberFormatException e) {
                System.out.print("Ошибка во вводе, ещё раз. ");
            }
        }
    }

    /** То же, что {@link #readIntArray2FromConsole(String, boolean)}, массив обязательно прямоугольный. */
    public static int[][] readIntArray2FromConsole(String arrName) {
        return readIntArray2FromConsole(arrName, true);
    }

    /** То же, что {@link #readIntArray2FromConsole(String, boolean)} без имени массива в подсказке. */
    public static int[][] readIntArray2FromConsole(boolean checkMatrix) {
        return readIntArray2FromConsole(null, checkMatrix);
    }

    /** То же, что {@link #readIntArray2FromConsole(String, boolean)}: без имени, массив прямоугольный. */
    public static int[][] readIntArray2FromConsole() {
        return readIntArray2FromConsole(null, true);
    }

    /**
     * Читает с консоли двумерный массив вещественных чисел,
     * см. {@link #readIntArray2FromConsole(String, boolean)}.
     *
     * @param arrName     имя массива для подсказки; может быть {@code null}
     * @param checkMatrix требовать, чтобы массив был прямоугольным
     * @return введённый массив
     */
    public static double[][] readDoubleArray2FromConsole(String arrName, boolean checkMatrix) {
        while (true) {
            System.out.println(array2Prompt(arrName));
            try {
                double[][] arr2 = toDoubleArray2(readLinesFromConsole());
                if (!checkMatrix || isRectangular(arr2)) {
                    return arr2;
                }
                System.out.print("Строки разной длины, ещё раз. ");
            } catch (NumberFormatException e) {
                System.out.print("Ошибка во вводе, ещё раз. ");
            }
        }
    }

    /** То же, что {@link #readDoubleArray2FromConsole(String, boolean)} без имени массива в подсказке. */
    public static double[][] readDoubleArray2FromConsole(boolean checkMatrix) {
        return readDoubleArray2FromConsole(null, checkMatrix);
    }

    /** То же, что {@link #readDoubleArray2FromConsole(String, boolean)}: без имени, массив прямоугольный. */
    public static double[][] readDoubleArray2FromConsole() {
        return readDoubleArray2FromConsole(null, true);
    }

    /**
     * Создаёт прямоугольный массив из случайных целых чисел.
     *
     * @param rowCount число строк
     * @param colCount число столбцов
     * @param min      наименьшее возможное значение (включительно)
     * @param max      наибольшее возможное значение (включительно)
     * @return новый массив {@code rowCount} x {@code colCount}
     */
    public static int[][] createRandomIntMatrix(int rowCount, int colCount,
                                                int min, int max) {
        int[][] arr2 = new int[rowCount][];
        for (int r = 0; r < rowCount; r++) {
            arr2[r] = createRandomIntArray(colCount, min, max);
        }
        return arr2;
    }

    /** То же, что {@link #createRandomIntMatrix(int, int, int, int)} с наименьшим значением 0. */
    public static int[][] createRandomIntMatrix(int rowCount, int colCount, int max) {
        return createRandomIntMatrix(rowCount, colCount, 0, max);
    }

    /**
     * Делает полную (глубокую) копию двумерного массива: копируется
     * не только массив строк, но и каждая строка.
     *
     * @param arr2 двумерный массив
     * @return новый массив, не связанный с исходным
     */
    public static int[][] copy(int[][] arr2) {
        int[][] result = new int[arr2.length][];
        for (int r = 0; r < arr2.length; r++) {
            result[r] = arr2[r] == null ? null : arr2[r].clone();
        }
        return result;
    }

    /*
    // Для любопытных: глубокая копия через Stream API – каждая строка
    // клонируется, результат собирается в новый int[][].
    public static int[][] copy(int[][] arr2) {
        return Arrays.stream(arr2)
                .map(row -> row == null ? null : row.clone())
                .toArray(int[][]::new);
    }
    */

    /**
     * Считает сумму элементов столбца прямоугольного массива.
     *
     * @param arr2 двумерный массив
     * @param c    номер столбца
     * @return сумма элементов столбца {@code c}
     */
    public static int columnSum(int[][] arr2, int c) {
        int sum = 0;
        for (int[] row : arr2) {
            sum += row[c];
        }
        return sum;
    }

    /**
     * Меняет местами две строки двумерного массива: переставляются
     * только ссылки, сами строки не копируются.
     *
     * @param arr2 двумерный массив
     * @param r1   номер первой строки
     * @param r2   номер второй строки
     */
    public static void swapRows(int[][] arr2, int r1, int r2) {
        int[] temp = arr2[r1];
        arr2[r1] = arr2[r2];
        arr2[r2] = temp;
    }

    /**
     * Меняет местами два столбца прямоугольного массива.
     *
     * @param arr2 двумерный массив
     * @param c1   номер первого столбца
     * @param c2   номер второго столбца
     */
    public static void swapColumns(int[][] arr2, int c1, int c2) {
        for (int[] row : arr2) {
            swap(row, c1, c2);
        }
    }

    /**
     * Создаёт транспонированный массив: строки исходного становятся
     * столбцами нового.
     *
     * @param arr2 прямоугольный массив
     * @return новый массив, у которого {@code result[c][r] == arr2[r][c]}
     */
    public static int[][] transposed(int[][] arr2) {
        int rowCount = arr2.length;
        int colCount = arr2[0].length;
        int[][] result = new int[colCount][rowCount];
        for (int r = 0; r < rowCount; r++) {
            for (int c = 0; c < colCount; c++) {
                result[c][r] = arr2[r][c];
            }
        }
        return result;
    }
}
