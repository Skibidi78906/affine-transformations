package com.cgvsu.objreader;

import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class ObjReader {

    private static final String OBJ_VERTEX_TOKEN = "v";
    private static final String OBJ_TEXTURE_TOKEN = "vt";
    private static final String OBJ_NORMAL_TOKEN = "vn";
    private static final String OBJ_FACE_TOKEN = "f";

    public static Model readFromFile(Path filePath) throws IOException {
        if (filePath == null) {
            throw new IllegalArgumentException("File path cannot be null.");
        }
        String fileContent = Files.readString(filePath, StandardCharsets.UTF_8);
        return read(fileContent);
    }

    public static Model read(String fileContent) {
        if (fileContent == null) {
            throw new IllegalArgumentException("OBJ content cannot be null.");
        }

        Model result = new Model();
        int lineInd = 0;

        try (Scanner scanner = new Scanner(fileContent)) {
            while (scanner.hasNextLine()) {
                lineInd++;
                String line = scanner.nextLine();
                int commentIndex = line.indexOf('#');
                if (commentIndex != -1) {
                    line = line.substring(0, commentIndex);
                }
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                List<String> wordsInLine = new ArrayList<>(Arrays.asList(line.split("\\s+")));
                String token = wordsInLine.remove(0);

                switch (token) {
                    case OBJ_VERTEX_TOKEN:
                        result.getVertices().add(parseVertex(wordsInLine, lineInd));
                        break;
                    case OBJ_TEXTURE_TOKEN:
                        result.getTextureVertices().add(parseTextureVertex(wordsInLine, lineInd));
                        break;
                    case OBJ_NORMAL_TOKEN:
                        result.getNormals().add(parseNormal(wordsInLine, lineInd));
                        break;
                    case OBJ_FACE_TOKEN:
                        result.getPolygons().add(parseFace(
                                wordsInLine,
                                lineInd,
                                result.getVertices().size(),
                                result.getTextureVertices().size(),
                                result.getNormals().size()
                        ));
                        break;
                    default:
                        // Игнорируем прочие директивы OBJ (o, g, s, mtllib, usemtl и др.)
                        break;
                }
            }
        }
        return result;
    }

    protected static Vector3f parseVertex(List<String> wordsWithoutToken, int lineInd) {
        if (wordsWithoutToken.size() < 3) {
            throw new ObjReaderException("Too few vertex arguments.", lineInd);
        }
        if (wordsWithoutToken.size() > 4) {
            throw new ObjReaderException("Too many vertex arguments.", lineInd);
        }
        try {
            float x = Float.parseFloat(wordsWithoutToken.get(0));
            float y = Float.parseFloat(wordsWithoutToken.get(1));
            float z = Float.parseFloat(wordsWithoutToken.get(2));
            return new Vector3f(x, y, z);
        } catch (IllegalArgumentException e) {
            throw new ObjReaderException("Failed to parse float value.", lineInd);
        }
    }

    protected static Vector2f parseTextureVertex(List<String> wordsWithoutToken, int lineInd) {
        if (wordsWithoutToken.size() < 2) {
            throw new ObjReaderException("Too few texture vertex arguments.", lineInd);
        }
        if (wordsWithoutToken.size() > 3) {
            throw new ObjReaderException("Too many texture vertex arguments.", lineInd);
        }
        try {
            float u = Float.parseFloat(wordsWithoutToken.get(0));
            float v = Float.parseFloat(wordsWithoutToken.get(1));
            return new Vector2f(u, v);
        } catch (IllegalArgumentException e) {
            throw new ObjReaderException("Failed to parse float value.", lineInd);
        }
    }

    protected static Vector3f parseNormal(List<String> wordsWithoutToken, int lineInd) {
        if (wordsWithoutToken.size() != 3) {
            throw new ObjReaderException("Normal must have exactly 3 coordinates.", lineInd);
        }
        try {
            float x = Float.parseFloat(wordsWithoutToken.get(0));
            float y = Float.parseFloat(wordsWithoutToken.get(1));
            float z = Float.parseFloat(wordsWithoutToken.get(2));
            return new Vector3f(x, y, z);
        } catch (IllegalArgumentException e) {
            throw new ObjReaderException("Failed to parse float value.", lineInd);
        }
    }

    protected static Polygon parseFace(
            List<String> wordsWithoutToken,
            int lineInd,
            int verticesCount,
            int textureVerticesCount,
            int normalsCount) {

        if (wordsWithoutToken.size() < 3) {
            throw new ObjReaderException("Face must contain at least 3 vertices.", lineInd);
        }

        List<Integer> onePolygonVertexIndices = new ArrayList<>();
        List<Integer> onePolygonTextureVertexIndices = new ArrayList<>();
        List<Integer> onePolygonNormalIndices = new ArrayList<>();

        for (String word : wordsWithoutToken) {
            parseFaceWord(
                    word,
                    onePolygonVertexIndices,
                    onePolygonTextureVertexIndices,
                    onePolygonNormalIndices,
                    lineInd,
                    verticesCount,
                    textureVerticesCount,
                    normalsCount
            );
        }

        if (!onePolygonTextureVertexIndices.isEmpty()
                && onePolygonTextureVertexIndices.size() != onePolygonVertexIndices.size()) {
            throw new ObjReaderException("Inconsistent texture vertex declarations in face.", lineInd);
        }
        if (!onePolygonNormalIndices.isEmpty()
                && onePolygonNormalIndices.size() != onePolygonVertexIndices.size()) {
            throw new ObjReaderException("Inconsistent normal declarations in face.", lineInd);
        }

        Polygon result = new Polygon();
        result.setVertexIndices(onePolygonVertexIndices);
        result.setTextureVertexIndices(onePolygonTextureVertexIndices);
        result.setNormalIndices(onePolygonNormalIndices);
        return result;
    }

    protected static void parseFaceWord(
            String wordInLine,
            List<Integer> onePolygonVertexIndices,
            List<Integer> onePolygonTextureVertexIndices,
            List<Integer> onePolygonNormalIndices,
            int lineInd,
            int verticesCount,
            int textureVerticesCount,
            int normalsCount) {

        String[] wordIndices = wordInLine.split("/", -1);
        if (wordIndices.length < 1 || wordIndices.length > 3) {
            throw new ObjReaderException("Invalid element size in face.", lineInd);
        }

        try {
            int vertexIndex = resolveObjIndex(wordIndices[0], verticesCount, lineInd);
            onePolygonVertexIndices.add(vertexIndex);

            if (wordIndices.length >= 2 && !wordIndices[1].isEmpty()) {
                int textureIndex = resolveObjIndex(wordIndices[1], textureVerticesCount, lineInd);
                onePolygonTextureVertexIndices.add(textureIndex);
            }

            if (wordIndices.length == 3) {
                if (wordIndices[2].isEmpty()) {
                    throw new ObjReaderException("Empty normal index after second slash.", lineInd);
                }
                int normalIndex = resolveObjIndex(wordIndices[2], normalsCount, lineInd);
                onePolygonNormalIndices.add(normalIndex);
            }
        } catch (NumberFormatException e) {
            throw new ObjReaderException("Failed to parse int value.", lineInd);
        }
    }

    private static int resolveObjIndex(String rawIndex, int totalCount, int lineInd) {
        if (rawIndex == null || rawIndex.isEmpty()) {
            throw new ObjReaderException("Missing index value.", lineInd);
        }
        int parsed = Integer.parseInt(rawIndex);
        if (parsed == 0) {
            throw new ObjReaderException("OBJ index cannot be 0 (indices are 1-based).", lineInd);
        }
        int resolved = (parsed > 0) ? (parsed - 1) : (totalCount + parsed);
        if (resolved < 0 || resolved >= totalCount) {
            throw new ObjReaderException("Index " + parsed + " out of bounds for count " + totalCount + ".", lineInd);
        }
        return resolved;
    }
}
