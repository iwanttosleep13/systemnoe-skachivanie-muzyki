import java.io.IOException;
import java.nio.file.*;
import java.util.Scanner;
import java.io.*;
import java.net.URI;
import java.net.URLConnection;

public class Main {
    public static void main(String[] args) {
        String file = args.length == 0 ? "links.txt" : args[0];

        // в каждой строке ссылка и имя файла через пробел
        try (Scanner sc = new Scanner(Path.of(file))) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] pair = Download.parse(line);
                if (pair.length != 2) {
                    System.out.println("укажи ссылку и имя файла");
                    continue;
                }
                try {
                    Download.save(pair[0], Path.of(pair[1]));
                } catch (IOException | IllegalArgumentException e) {
                    System.out.println("ошибка скачивания: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("не удалось открыть список ссылок: " + file);
        }
        System.out.println("работа закончена");
    }
}

class Download {
    static void save(String address, Path file) throws IOException {
        URLConnection connection = URI.create(address).toURL().openConnection();
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(30000);
        Files.createDirectories(file.toAbsolutePath().getParent());
        try (InputStream in = connection.getInputStream()) {
            Files.copy(in, file, StandardCopyOption.REPLACE_EXISTING);
        }
        System.out.println("скачан файл: " + file);
    }

    static String[] parse(String line) {
        return line.trim().split("\\s+", 2);
    }
}
