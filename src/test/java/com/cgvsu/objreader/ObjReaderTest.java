package com.cgvsu.objreader;

import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ObjReaderTest {

    @Test
    void testReadValidObjWithVerticesTexturesNormalsAndComments() {
        String objContent = "# Test triangle\n"
                + "o TriangleObject\n"
                + "v 0.0 0.0 0.0\n"
                + "v 1.0 0.0 0.0 # inline comment\n"
                + "v 0.0 1.0 0.0\n"
                + "vt 0.0 0.0\n"
                + "vt 1.0 0.0\n"
                + "vt 0.0 1.0\n"
                + "vn 0.0 0.0 1.0\n"
                + "f 1/1/1 2/2/1 3/3/1\n";

        Model model = ObjReader.read(objContent);
        assertEquals(3, model.getVertices().size());
        assertEquals(3, model.getTextureVertices().size());
        assertEquals(1, model.getNormals().size());
        assertEquals(1, model.getPolygons().size());

        assertEquals(new Vector3f(1f, 0f, 0f), model.getVertices().get(1));
        assertEquals(new Vector2f(1f, 0f), model.getTextureVertices().get(1));
        assertEquals(new Vector3f(0f, 0f, 1f), model.getNormals().get(0));

        Polygon poly = model.getPolygons().get(0);
        assertEquals(List.of(0, 1, 2), poly.getVertexIndices());
        assertEquals(List.of(0, 1, 2), poly.getTextureVertexIndices());
        assertEquals(List.of(0, 0, 0), poly.getNormalIndices());
    }

    @Test
    void testReadNegativeRelativeIndices() {
        String objContent = "v 0 0 0\n"
                + "v 1 0 0\n"
                + "v 0 1 0\n"
                + "f -3 -2 -1\n";
        Model model = ObjReader.read(objContent);
        assertEquals(List.of(0, 1, 2), model.getPolygons().get(0).getVertexIndices());
    }

    @Test
    void testReadVertexAndNormalWithoutTexture() {
        String objContent = "v 0 0 0\n"
                + "v 1 0 0\n"
                + "v 0 1 0\n"
                + "vn 0 0 1\n"
                + "f 1//1 2//1 3//1\n";
        Model model = ObjReader.read(objContent);
        Polygon p = model.getPolygons().get(0);
        assertEquals(List.of(0, 1, 2), p.getVertexIndices());
        assertTrue(p.getTextureVertexIndices().isEmpty());
        assertEquals(List.of(0, 0, 0), p.getNormalIndices());
    }

    @Test
    void testEmptyAndCommentsOnlyObj() {
        Model model = ObjReader.read("# Only comment\n   \n");
        assertTrue(model.getVertices().isEmpty());
        assertTrue(model.getPolygons().isEmpty());
    }

    @Test
    void testEdgeCasesInvalidObjThrowsObjReaderException() {
        assertThrows(IllegalArgumentException.class, () -> ObjReader.read(null));

        // Слишком мало координат у вершины
        assertThrows(ObjReaderException.class, () -> ObjReader.read("v 1.0 2.0"));

        // Нечисловая координата
        assertThrows(ObjReaderException.class, () -> ObjReader.read("v 1.0 abc 3.0"));

        // Грань менее чем из 3 вершин
        assertThrows(ObjReaderException.class, () -> ObjReader.read("v 0 0 0\nv 1 0 0\nf 1 2"));

        // Индекс 0 запрещён в формате OBJ
        assertThrows(ObjReaderException.class, () -> ObjReader.read("v 0 0 0\nv 1 0 0\nv 0 1 0\nf 0 1 2"));

        // Индекс выходит за пределы объявленных вершин
        assertThrows(ObjReaderException.class, () -> ObjReader.read("v 0 0 0\nv 1 0 0\nv 0 1 0\nf 1 2 4"));

        // Несогласованные текстурные индексы внутри одной грани
        assertThrows(ObjReaderException.class, () -> ObjReader.read(
                "v 0 0 0\n"
                        + "v 1 0 0\n"
                        + "v 0 1 0\n"
                        + "vt 0 0\n"
                        + "f 1/1 2 3\n"));
    }
}
