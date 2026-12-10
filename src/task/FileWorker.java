package task;

import ru.vsu.cs.util.ArrayUtils;
import ru.vsu.cs.util.JTableUtils;
import ru.vsu.cs.util.SwingUtils;

import javax.swing.*;
import java.io.FileNotFoundException;

public class FileWorker {
    /**
     * Чтение матрицы из файла.
     */
    public static int[][] readInput(String inputFile) throws FileNotFoundException {
        int[][] arr = ArrayUtils.readIntArray2FromFile(inputFile);
        if (arr.length == 0 || arr[0].length == 0) {
            throw new IllegalArgumentException(String.format("Файл \"%s\": матрица пуста", inputFile));
        }
        int size = arr[0].length;
        for (int[] row : arr) {
            if  (row.length != size) {
                throw new IllegalArgumentException(String.format("Матрица не прямоугольная"));
            }
        }
        return arr;
    }

    public static void writeOutput(int[][] arr, String outputFile) throws  FileNotFoundException {
        try {
            ArrayUtils.writeArrayToFile(outputFile, arr);
        } catch (Exception e) {
            throw new FileNotFoundException(e.getMessage());
        }
    }
}
