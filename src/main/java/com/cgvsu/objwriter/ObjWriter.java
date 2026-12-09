package com.cgvsu.objwriter;

import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public class ObjWriter {

    public static void writeToFile(Model model, Path filePath) throws IOException {
        if (filePath == null) {
            throw new IllegalArgumentException("File path cannot be null.");
        }
        String content = writeToString(model);
        if (filePath.getParent() != null) {
            Files.createDirectories(filePath.getParent());
        }
        Files.writeString(filePath, content, StandardCharsets.UTF_8);
    }

    public static String writeToString(Model model) {
        if (model == null) {
            throw new IllegalArgumentException("Model cannot be null.");
        }

        StringBuilder sb = new StringBuilder();

        List<Vector3f> vertices = model.getVertices();
        List<Vector2f> textureVertices = model.getTextureVertices();
        List<Vector3f> normals = model.getNormals();
        List<Polygon> polygons = model.getPolygons();

        for (Vector3f v : vertices) {
            if (v == null) {
                throw new IllegalArgumentException("Model contains a null vertex.");
            }
            sb.append(String.format(Locale.ROOT, "v %.6f %.6f %.6f%n", v.getX(), v.getY(), v.getZ()));
        }

        for (Vector2f vt : textureVertices) {
            if (vt == null) {
                throw new IllegalArgumentException("Model contains a null texture vertex.");
            }
            sb.append(String.format(Locale.ROOT, "vt %.6f %.6f%n", vt.getX(), vt.getY()));
        }

        for (Vector3f vn : normals) {
            if (vn == null) {
                throw new IllegalArgumentException("Model contains a null normal.");
            }
            sb.append(String.format(Locale.ROOT, "vn %.6f %.6f %.6f%n", vn.getX(), vn.getY(), vn.getZ()));
        }

        for (Polygon polygon : polygons) {
            if (polygon == null) {
                throw new IllegalArgumentException("Model contains a null polygon.");
            }
            List<Integer> vIdx = polygon.getVertexIndices();
            List<Integer> vtIdx = polygon.getTextureVertexIndices();
            List<Integer> vnIdx = polygon.getNormalIndices();

            if (vIdx.size() < 3) {
                throw new IllegalArgumentException("Polygon must contain at least 3 vertices.");
            }

            boolean hasTextures = !vtIdx.isEmpty();
            boolean hasNormals = !vnIdx.isEmpty();

            if (hasTextures && vtIdx.size() != vIdx.size()) {
                throw new IllegalArgumentException("Polygon texture indices size mismatch.");
            }
            if (hasNormals && vnIdx.size() != vIdx.size()) {
                throw new IllegalArgumentException("Polygon normal indices size mismatch.");
            }

            sb.append("f");
            for (int i = 0; i < vIdx.size(); i++) {
                int v = validateIndex(vIdx.get(i), vertices.size(), "vertex");
                sb.append(" ").append(v + 1);

                if (hasTextures && hasNormals) {
                    int vt = validateIndex(vtIdx.get(i), textureVertices.size(), "texture vertex");
                    int vn = validateIndex(vnIdx.get(i), normals.size(), "normal");
                    sb.append("/").append(vt + 1).append("/").append(vn + 1);
                } else if (hasTextures) {
                    int vt = validateIndex(vtIdx.get(i), textureVertices.size(), "texture vertex");
                    sb.append("/").append(vt + 1);
                } else if (hasNormals) {
                    int vn = validateIndex(vnIdx.get(i), normals.size(), "normal");
                    sb.append("//").append(vn + 1);
                }
            }
            sb.append(System.lineSeparator());
        }

        return sb.toString();
    }

    private static int validateIndex(Integer idx, int maxCount, String type) {
        if (idx == null || idx < 0 || idx >= maxCount) {
            throw new IllegalArgumentException("Invalid " + type + " index: " + idx + " (size: " + maxCount + ").");
        }
        return idx;
    }
}
