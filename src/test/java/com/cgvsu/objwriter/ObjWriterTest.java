package com.cgvsu.objwriter;

import com.cgvsu.affinetransformation.AffineTransformer;
import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;
import com.cgvsu.objreader.ObjReader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ObjWriterTest {

    @TempDir
    Path tempDir;

    @Test
    void testWriteAndReadRoundTripWithTransformations() throws IOException {
        Model original = new Model();
        original.getVertices().add(new Vector3f(0f, 0f, 0f));
        original.getVertices().add(new Vector3f(2f, 0f, 0f));
        original.getVertices().add(new Vector3f(0f, 2f, 0f));
        original.getTextureVertices().add(new Vector2f(0f, 0f));
        original.getTextureVertices().add(new Vector2f(1f, 0f));
        original.getTextureVertices().add(new Vector2f(0f, 1f));
        original.getNormals().add(new Vector3f(0f, 0f, 1f));

        Polygon polygon = new Polygon();
        polygon.setVertexIndices(List.of(0, 1, 2));
        polygon.setTextureVertexIndices(List.of(0, 1, 2));
        polygon.setNormalIndices(List.of(0, 0, 0));
        original.getPolygons().add(polygon);

        new AffineTransformer()
                .scale(0.5f, 0.5f, 1f)
                .translate(3f, -2f, 5f)
                .applyTo(original);

        Path outputFile = tempDir.resolve("transformed.obj");
        ObjWriter.writeToFile(original, outputFile);

        Model reloaded = ObjReader.readFromFile(outputFile);
        assertEquals(3, reloaded.getVertices().size());
        assertEquals(new Vector3f(3f, -2f, 5f), reloaded.getVertices().get(0));
        assertEquals(new Vector3f(4f, -2f, 5f), reloaded.getVertices().get(1));
        assertEquals(new Vector3f(3f, -1f, 5f), reloaded.getVertices().get(2));
        assertEquals(List.of(0, 1, 2), reloaded.getPolygons().get(0).getVertexIndices());
    }

    @Test
    void testWriteVertexOnlyAndVertexNormalFormats() {
        Model model = new Model();
        model.getVertices().add(new Vector3f(0f, 0f, 0f));
        model.getVertices().add(new Vector3f(1f, 0f, 0f));
        model.getVertices().add(new Vector3f(0f, 1f, 0f));
        model.getNormals().add(new Vector3f(0f, 0f, 1f));

        Polygon p = new Polygon();
        p.setVertexIndices(List.of(0, 1, 2));
        p.setNormalIndices(List.of(0, 0, 0));
        model.getPolygons().add(p);

        String written = ObjWriter.writeToString(model);
        assertTrue(written.contains("f 1//1 2//1 3//1"));
    }

    @Test
    void testInvalidModelDataThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> ObjWriter.writeToString(null));
        assertThrows(IllegalArgumentException.class, () -> ObjWriter.writeToFile(new Model(), null));

        // Полигон ссылается на несуществующий индекс вершины
        Model broken = new Model();
        broken.getVertices().add(new Vector3f(0f, 0f, 0f));
        broken.getVertices().add(new Vector3f(1f, 0f, 0f));
        broken.getVertices().add(new Vector3f(0f, 1f, 0f));
        Polygon poly = new Polygon();
        poly.setVertexIndices(List.of(0, 1, 5));
        broken.getPolygons().add(poly);

        assertThrows(IllegalArgumentException.class, () -> ObjWriter.writeToString(broken));
    }
}
