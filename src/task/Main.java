package task;

import org.apache.commons.cli.*;
import ru.vsu.cs.util.SwingUtils;

import java.awt.Font;
import java.io.FileNotFoundException;
import java.util.Locale;

import static task.FileWorker.writeOutput;


public class Main {
    public static final String PROGRAM_NAME_IN_HELP =
            "program (-h | -w [-i <in-file>] | -i <in-file> -o <out-file> | <in-file> <out-file>)";

    public static class InputArgs {
        public String inputFile;
        public String outputFile;
        public boolean window;
        public boolean help;
        public boolean error;
    }

    public static void winMain(String inputFile) throws Exception {
        Locale.setDefault(Locale.ROOT);
        SwingUtils.setDefaultFont(Font.SANS_SERIF, 18);

        /* Создаем и показываем окно */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                FrameMain frame = new FrameMain();
                if (inputFile != null) {
                    frame.loadInputFromFile(inputFile);
                }
                frame.setVisible(true);
            }
        });
    }

    public static Options createOptions() {
        Options options = new Options();
        options.addOption("i", "input-file", true, "Входной файл");
        options.addOption("o", "output-file", true, "Выходной файл");
        options.addOption("w", "window", false, "Оконный интерфейс (с -i массив загружается из файла)");
        options.addOption("h", "help", false, "Эта справка");
        return options;
    }

    public static void printHelp(Options options) {
        new HelpFormatter().printHelp(PROGRAM_NAME_IN_HELP, options);
    }

    public static InputArgs parseCmdArgs(String[] args) {
        InputArgs params = new InputArgs();
        Options options = createOptions();
        CommandLine cmdLine;
        try {
            cmdLine = new DefaultParser().parse(options, args);
        } catch (ParseException e) {
            System.err.println(e.getMessage());
            printHelp(options);
            params.error = true;
            return params;
        }

        if (cmdLine.hasOption("h")) {
            params.help = true;
            return params;
        }

        params.window = cmdLine.hasOption("w");
        params.inputFile = cmdLine.getOptionValue("i");
        params.outputFile = cmdLine.getOptionValue("o");

        String[] positional = cmdLine.getArgs();
        if (params.inputFile == null && positional.length >= 1) {
            params.inputFile = positional[0];
        }
        if (params.outputFile == null && positional.length >= 2) {
            params.outputFile = positional[1];
        }

        if (!params.window) {
            if (params.inputFile == null) {
                System.err.println("Не задан входной файл");
                printHelp(options);
                params.error = true;
            } else if (params.outputFile == null) {
                System.err.println("Не задан выходной файл");
                printHelp(options);
                params.error = true;
            }
        }

        return params;
    }

    public static void main(String[] args) throws Exception {
        InputArgs params = parseCmdArgs(args);
        if (params.help) {
            printHelp(createOptions());
            return;
        }
        if (params.error) {
            System.exit(1);
        }
        if (params.window) {
            winMain(params.inputFile);
            return;
        }

        int[][] arr = null;
        try {
            arr = FileWorker.readInput(params.inputFile);
        } catch (FileNotFoundException e) {
            System.err.printf("Файл \"%s\" не найден%n", params.inputFile);
            System.exit(2);
        } catch (NumberFormatException e) {
            System.err.printf("Файл \"%s\": в файле должны быть целые числа%n", params.inputFile);
            System.exit(3);
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            System.exit(3);
        }

        int[][] result = null;
        try {
            result = Task.swapElements(arr);
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            System.exit(3);
        }

        try {
            writeOutput(result, params.outputFile);
        } catch (FileNotFoundException e) {
            System.err.printf("Файл \"%s\": ошибка записи%n", params.outputFile);
            System.exit(4);
        }
    }
}
