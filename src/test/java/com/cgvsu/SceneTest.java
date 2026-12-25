package com.cgvsu;

import static org.junit.jupiter.api.Assertions.*;

import com.cgvsu.math.*;
import com.cgvsu.objreader.*;
import com.cgvsu.objwriter.ObjWriter;
import com.cgvsu.scene.*;

import org.junit.jupiter.api.Test;

class SceneTest {
    static final String OBJ =
            """
            v 0 0 0
            v 1 0 0
            v 1 1 0
            v 0 1 0
            vt 0 0
            vt 1 0
            vt 1 1
            vn 0 0 1
            f 1/1/1 2/2/1 3/3/1
            f -4//1 -2//1 -1//1 # negative
            """;

    @Test
    void roundTrip() {
        var m = ObjReader.read(OBJ);
        var r = ObjReader.read(ObjWriter.write(m, Matrix4f.identity()));
        for (int i = 0; i < 2; i++) {
            var a = m.polygons.get(i);
            var b = r.polygons.get(i);
            assertEquals(a.getVertexIndices(), b.getVertexIndices());
            assertEquals(a.getTextureVertexIndices(), b.getTextureVertexIndices());
            assertEquals(a.getNormalIndices(), b.getNormalIndices());
        }
    }

    @Test
    void fourFormats() {
        var m = ObjReader.read(OBJ + "f 1 2 3\nf 1/1 2/2 3/3");
        assertEquals(4, ObjReader.read(ObjWriter.write(m, Matrix4f.identity())).polygons.size());
    }

    @Test
    void weights() {
        assertEquals(2, ObjReader.read("  v 4 0 0 2").vertices.get(0).x);
    }

    @Test
    void diagnostics() {
        for (String s :
                new String[] {
                    "v NaN 0 1",
                    "f 0 1 2",
                    "f 1 2",
                    "f 1 2 5",
                    "f 1/1 2 3",
                    "f 1/ 2 3",
                    "vn 1 0",
                    "v 1 2 3 0"
                })
            assertTrue(
                    assertThrows(ObjReaderException.class, () -> ObjReader.read(OBJ + s))
                            .getMessage()
                            .contains("11."));
    }

    @Test
    void deleteVertex() {
        var m = ObjReader.read(OBJ);
        var result = GeometryEditor.delete(m, true, 1);
        assertEquals(1, result.polygons.size());
        assertEquals(java.util.List.of(0, 1, 2), result.polygons.get(0).getVertexIndices());
        assertEquals(4, m.vertices.size());
    }

    @Test
    void deleteFace() {
        var item = new SceneItem("a", ObjReader.read(OBJ));
        item.delete(false, 1);
        assertEquals(1, item.mesh().model().polygons.size());
        assertThrows(IndexOutOfBoundsException.class, () -> item.delete(false, 1));
        assertEquals(1, item.model().polygons.size());
    }

    @Test
    void independentModels() {
        var a = new SceneItem("a", ObjReader.read(OBJ));
        var b = new SceneItem("b", ObjReader.read(OBJ));
        a.transform = new Transform(8, 0, 0, 0, 0, 0, 1, 1, 1);
        assertEquals(
                8,
                ObjReader.read(ObjWriter.write(a.model(), a.transform.matrix())).vertices.get(0).x);
        assertEquals(0, a.model().vertices.get(0).x);
        assertEquals(Transform.IDENTITY, b.transform);
    }

    @Test
    void mirror() {
        var m = ObjReader.read(ObjWriter.write(ObjReader.read(OBJ), Matrix4f.scale(-1, 1, 1)));
        assertEquals(java.util.List.of(2, 1, 0), m.polygons.get(0).getTextureVertexIndices());
        assertEquals(1, m.normals.get(0).z);
    }
}
