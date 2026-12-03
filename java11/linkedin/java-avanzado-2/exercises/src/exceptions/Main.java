package exceptions;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        LoadData loadData = new LoadFileData();
        System.out.println(loadData.load("./src/data.txt"));
    }

    interface LoadData{
        List<String> load(String path);
    }

    public static class LoadFileData implements LoadData{
        @Override
        public List<String> load(String path) {
            Path file = Path.of(path);

            if (!Files.exists(file) && path.startsWith("./")) {
                Path moduleRelative = Path.of("exceptions").resolve(path.substring(2));
                if (Files.exists(moduleRelative)) {
                    file = moduleRelative;
                }
            }

            if (path.endsWith(".txt") && Files.isRegularFile(file)) {
                try {
                    return Files.readAllLines(file);
                } catch (IOException e) {
                    System.err.println("Could not read file: " + file);
                }
            } else {
                System.out.println("File not found or invalid file type");
            }
            return List.of();
        }
    }
}