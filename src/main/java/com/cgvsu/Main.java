package com.cgvsu;

import com.cgvsu.affinetransformation.AffineTransformer;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.objreader.ObjReader;
import com.cgvsu.objwriter.ObjWriter;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Locale.setDefault(Locale.ROOT);

        if (args.length > 0 && args[0].equals("--demo")) {
            runDemo();
            return;
        }

        runInteractiveCli();
    }

    private static void runDemo() {
        Path inputPath = Path.of("models", "cube.obj");
        Path outputPath = Path.of("models", "cube_transformed.obj");

        try {
            Model model = ObjReader.readFromFile(inputPath);
            System.out.println("Загружена модель из " + inputPath
                    + ": вершин = " + model.getVertices().size()
                    + ", полигонов = " + model.getPolygons().size());

            new AffineTransformer()
                    .scale(2.0f, 1.5f, 0.5f)
                    .rotateXDegrees(30.0f)
                    .rotateYDegrees(45.0f)
                    .rotateZDegrees(90.0f)
                    .translate(10.0f, -5.0f, 3.0f)
                    .applyTo(model);

            ObjWriter.writeToFile(model, outputPath);
            System.out.println("Преобразованная модель сохранена в " + outputPath);
        } catch (Exception e) {
            System.err.println("Ошибка при выполнении демо: " + e.getMessage());
        }
    }

    private static void runInteractiveCli() {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("=== Аффинные преобразования 3D-модели (.obj) ===");
            System.out.print("Введите путь к входному OBJ-файлу (по умолчанию models/cube.obj): ");
            String inputLine = scanner.nextLine().trim();
            Path inputPath = inputLine.isEmpty() ? Path.of("models", "cube.obj") : Path.of(inputLine);

            Model model;
            try {
                model = ObjReader.readFromFile(inputPath);
            } catch (IOException | RuntimeException e) {
                System.err.println("Не удалось загрузить модель: " + e.getMessage());
                return;
            }

            System.out.printf("Модель успешно загружена! Вершин: %d, текстурных вершин: %d, нормалей: %d, граней: %d%n",
                    model.getVertices().size(),
                    model.getTextureVertices().size(),
                    model.getNormals().size(),
                    model.getPolygons().size());

            AffineTransformer transformer = new AffineTransformer();
            boolean running = true;

            while (running) {
                System.out.println("\nВыберите действие:");
                System.out.println("1 - Переместить модель на вектор (tx, ty, tz)");
                System.out.println("2 - Повернуть модель вокруг осей X, Y, Z (в градусах)");
                System.out.println("3 - Масштабировать модель вдоль осей X, Y, Z (sx, sy, sz)");
                System.out.println("4 - Применить преобразования и сохранить в OBJ-файл");
                System.out.println("0 - Выход без сохранения");
                System.out.print("> ");

                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1": {
                        Vector3f t = promptVector(scanner, "Введите tx ty tz через пробел: ");
                        if (t != null) {
                            transformer.translate(t);
                            System.out.println("Добавлено перемещение на " + t);
                        }
                        break;
                    }
                    case "2": {
                        Vector3f r = promptVector(scanner, "Введите углы поворота rx ry rz (в градусах) через пробел: ");
                        if (r != null) {
                            transformer.rotateXDegrees(r.getX())
                                    .rotateYDegrees(r.getY())
                                    .rotateZDegrees(r.getZ());
                            System.out.println("Добавлен поворот (град): " + r);
                        }
                        break;
                    }
                    case "3": {
                        Vector3f s = promptVector(scanner, "Введите коэффициенты масштаба sx sy sz через пробел: ");
                        if (s != null) {
                            transformer.scale(s.getX(), s.getY(), s.getZ());
                            System.out.println("Добавлено масштабирование: " + s);
                        }
                        break;
                    }
                    case "4": {
                        System.out.print("Введите путь для сохранения результата (по умолчанию output.obj): ");
                        String outLine = scanner.nextLine().trim();
                        Path outputPath = outLine.isEmpty() ? Path.of("output.obj") : Path.of(outLine);
                        try {
                            transformer.applyTo(model);
                            ObjWriter.writeToFile(model, outputPath);
                            System.out.println("Результат успешно сохранён в файл: " + outputPath);
                            running = false;
                        } catch (IOException | RuntimeException e) {
                            System.err.println("Ошибка сохранения: " + e.getMessage());
                        }
                        break;
                    }
                    case "0": {
                        System.out.println("Выход.");
                        running = false;
                        break;
                    }
                    default:
                        System.out.println("Неизвестная команда. Повторите ввод.");
                        break;
                }
            }
        }
    }

    private static Vector3f promptVector(Scanner scanner, String prompt) {
        System.out.print(prompt);
        String line = scanner.nextLine().trim();
        String[] parts = line.split("\\s+");
        if (parts.length != 3) {
            System.out.println("Ошибка: нужно ввести ровно 3 числа через пробел.");
            return null;
        }
        try {
            float x = Float.parseFloat(parts[0]);
            float y = Float.parseFloat(parts[1]);
            float z = Float.parseFloat(parts[2]);
            return new Vector3f(x, y, z);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка ввода числа: " + e.getMessage());
            return null;
        }
    }
}
