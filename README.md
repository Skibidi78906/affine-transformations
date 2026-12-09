# Аффинные преобразования 3D-модели (Задание №8)

Программа на Java для загрузки 3D-моделей в формате Wavefront `.obj`, выполнения произвольных аффинных преобразований с использованием однородных матриц `4x4` и сохранения результата обратно в `.obj`.

## Возможности программы
- **Чтение модели (`ObjReader`)**: загрузка вершин (`v`), текстурных координат (`vt`), нормалей (`vn`) и полигонов (`f`), включая относительные отрицательные индексы и строгую валидацию входных данных (`ObjReaderException`).
- **Аффинные преобразования через матрицы 4x4 (`Matrix4f`, `AffineTransformer`)**:
  - Перемещение модели на произвольный вектор `(tx, ty, tz)`;
  - Поворот вокруг каждой из осей `X`, `Y`, `Z` на произвольный угол (в градусах или радианах);
  - Масштабирование вдоль каждой из осей `(sx, sy, sz)` (растяжение, сжатие, отражение);
  - Композиция нескольких преобразований через умножение матриц и корректный пересчёт нормалей через транспонированную обратную матрицу (`inverse-transpose`).
- **Сохранение модели (`ObjWriter`)**: экспорт преобразованной модели в формат `.obj` для просмотра в Blender / MeshLab / 3D Viewer.
- **Юнит-тесты (`JUnit 5`)**: 31 тест, проверяющий как штатные сценарии, так и крайние случаи (деление на 0 в однородных координатах `w = 0`, нормализация нулевого вектора, вырожденное масштабирование, `NaN`/`Infinity`, `null`, битые индексы в `.obj` и др.).

## Структура проекта
```text
affine-transformations/
├── pom.xml
├── .gitignore
├── models/
│   └── cube.obj
└── src/
    ├── main/java/com/cgvsu/
    │   ├── Main.java
    │   ├── affinetransformation/AffineTransformer.java
    │   ├── math/
    │   │   ├── Matrix4f.java
    │   │   ├── Vector2f.java
    │   │   └── Vector3f.java
    │   ├── model/
    │   │   ├── Model.java
    │   │   └── Polygon.java
    │   ├── objreader/
    │   │   ├── ObjReader.java
    │   │   └── ObjReaderException.java
    │   └── objwriter/
    │       └── ObjWriter.java
    └── test/java/com/cgvsu/
        ├── affinetransformation/AffineTransformerTest.java
        ├── math/
        │   ├── Matrix4fTest.java
        │   └── Vector3fTest.java
        ├── objreader/ObjReaderTest.java
        └── objwriter/ObjWriterTest.java
```

## Сборка и запуск

### Запуск юнит-тестов
```bash
mvn test
```

### Интерактивный запуск
```bash
mvn compile exec:java -Dexec.mainClass="com.cgvsu.Main"
```

### Быстрый демо-режим
Преобразует `models/cube.obj` и сохраняет результат в `models/cube_transformed.obj`:
```bash
mvn compile exec:java -Dexec.mainClass="com.cgvsu.Main" -Dexec.args="--demo"
```
