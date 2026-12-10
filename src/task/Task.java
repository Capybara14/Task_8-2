package task;


import java.util.Arrays;

public class Task {
    public static int[][] swapElements(int[][] arr) {
        if (arr == null || arr.length == 0 || arr[0].length == 0) {
            throw new IllegalArgumentException("Матрица пуста");
        }

        int minCol = findLastMinColumn(arr);
        int maxCol = findFirstMaxColumn(arr);

        int[][] copy = Arrays.stream(arr)
                .map(int[]::clone)
                .toArray(int[][]::new);

        swapColumns(copy, minCol, maxCol);
        return copy;
    }

    private static int findLastMinColumn(int[][] arr) {
        int minItem = arr[0][0];
        int minCol = 0;
        for (int j = 0; j < arr[0].length; j++) {
            for (int i = 0; i < arr.length; i++) {
                if (arr[i][j] <= minItem) {
                    minItem = arr[i][j];
                    minCol = j;
                }
            }
        }
        return minCol;
    }

    private static int findFirstMaxColumn(int[][] arr) {
        int maxItem = arr[0][0];
        int maxCol = 0;
        for (int j = 0; j < arr[0].length; j++) {
            for (int i = 0; i < arr.length; i++) {
                if (arr[i][j] > maxItem) {
                    maxItem = arr[i][j];
                    maxCol = j;
                }
            }
        }
        return maxCol;
    }

    private static void swapColumns(int[][] arr, int col1, int col2) {
        if (col1 == col2) {
            return;
        }
        for (int i = 0; i < arr.length; i++) {
            int temp = arr[i][col1];
            arr[i][col1] = arr[i][col2];
            arr[i][col2] = temp;
        }
    }
}
