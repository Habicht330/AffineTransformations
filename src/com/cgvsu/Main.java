package com.cgvsu;

import com.cgvsu.affine.AffineTransformer;
import com.cgvsu.math.Matrix4f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.objreader.ObjReader;
import com.cgvsu.objwriter.ObjWriter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Scanner;

/**
 * Программа аффинных преобразований модели.
 *
 * Пакетный режим:
 *   java com.cgvsu.Main in.obj out.obj tx ty tz rotX rotY rotZ sx sy sz
 *   (углы в градусах; параметры после out.obj можно не указывать - тогда преобразование тождественное)
 *
 * Без аргументов запускается интерактивное меню.
 */
public class Main {

    public static void main(String[] args) throws IOException {
        if (args.length >= 2) {
            batchMode(args);
        } else {
            interactiveMode();
        }
    }

    private static void batchMode(String[] args) throws IOException {
        Model model = load(Path.of(args[0]));
        AffineTransformer.Params p = new AffineTransformer.Params();
        float[] v = new float[9];
        float[] defaults = {0, 0, 0, 0, 0, 0, 1, 1, 1};
        for (int i = 0; i < 9; i++) {
            v[i] = (args.length > 2 + i) ? Float.parseFloat(args[2 + i]) : defaults[i];
        }
        p = new AffineTransformer.Params(v[0], v[1], v[2], v[3], v[4], v[5], v[6], v[7], v[8]);

        Model result = AffineTransformer.transform(model, p);
        ObjWriter.write(result, Path.of(args[1]));
        System.out.println("Matrix M = T*Rz*Ry*Rx*S:");
        System.out.print(AffineTransformer.buildMatrix(p));
        System.out.println("Saved to " + args[1]);
    }

    private static void interactiveMode() throws IOException {
        Scanner in = new Scanner(System.in).useLocale(Locale.US);
        Model original = null;
        AffineTransformer.Params p = new AffineTransformer.Params();

        while (true) {
            System.out.println();
            System.out.println("=== Аффинные преобразования модели ===");
            System.out.println("1. Загрузить модель (.obj)");
            System.out.println("2. Задать перенос (x y z)");
            System.out.println("3. Задать поворот (углы вокруг X, Y, Z в градусах)");
            System.out.println("4. Задать масштаб (sx sy sz)");
            System.out.println("5. Показать текущие параметры и матрицу");
            System.out.println("6. Сбросить преобразование");
            System.out.println("7. Применить и сохранить в .obj");
            System.out.println("0. Выход");
            System.out.print("> ");
            if (!in.hasNextLine()) {
                return;
            }
            String choice = in.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> {
                        System.out.print("Путь к файлу: ");
                        original = load(Path.of(in.nextLine().trim()));
                        System.out.println("Загружено: вершин " + original.vertices.size()
                                + ", текстурных " + original.textureVertices.size()
                                + ", нормалей " + original.normals.size()
                                + ", полигонов " + original.polygons.size());
                    }
                    case "2" -> {
                        System.out.print("x y z: ");
                        p.tx = in.nextFloat();
                        p.ty = in.nextFloat();
                        p.tz = in.nextFloat();
                        in.nextLine();
                    }
                    case "3" -> {
                        System.out.print("угол X, угол Y, угол Z (градусы): ");
                        p.rotX = in.nextFloat();
                        p.rotY = in.nextFloat();
                        p.rotZ = in.nextFloat();
                        in.nextLine();
                    }
                    case "4" -> {
                        System.out.print("sx sy sz (>1 растяжение, <1 сжатие): ");
                        p.sx = in.nextFloat();
                        p.sy = in.nextFloat();
                        p.sz = in.nextFloat();
                        in.nextLine();
                    }
                    case "5" -> printParams(p);
                    case "6" -> {
                        p = new AffineTransformer.Params();
                        System.out.println("Преобразование сброшено.");
                    }
                    case "7" -> {
                        if (original == null) {
                            System.out.println("Сначала загрузите модель.");
                            break;
                        }
                        System.out.print("Путь для сохранения: ");
                        Path out = Path.of(in.nextLine().trim());
                        Model result = AffineTransformer.transform(original, p);
                        ObjWriter.write(result, out);
                        System.out.println("Сохранено: " + out);
                    }
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Неизвестная команда.");
                }
            } catch (java.util.InputMismatchException e) {
                in.nextLine();
                System.out.println("Ошибка: ожидались числа.");
            } catch (RuntimeException | IOException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private static void printParams(AffineTransformer.Params p) {
        System.out.printf(Locale.US, "Перенос: (%.3f, %.3f, %.3f)%n", p.tx, p.ty, p.tz);
        System.out.printf(Locale.US, "Поворот (град.): X=%.3f Y=%.3f Z=%.3f%n", p.rotX, p.rotY, p.rotZ);
        System.out.printf(Locale.US, "Масштаб: (%.3f, %.3f, %.3f)%n", p.sx, p.sy, p.sz);
        System.out.println("Матрица M = T*Rz*Ry*Rx*S:");
        System.out.print(AffineTransformer.buildMatrix(p));
    }

    private static Model load(Path path) throws IOException {
        System.out.println("Loading model ...");
        return ObjReader.read(Files.readString(path));
    }
}
