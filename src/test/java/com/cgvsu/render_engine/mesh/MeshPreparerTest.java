package com.cgvsu.render_engine.mesh;

import static org.junit.jupiter.api.Assertions.*;

import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.objreader.ObjReader;

import org.junit.jupiter.api.Test;

import java.util.List;

class MeshPreparerTest {
    private final MeshPreparer preparer = new MeshPreparer();

    @Test
    void triangulatesQuadPreservingUvAndOriginalBoundary() {
        Model source =
                ObjReader.read(
                        """
                        v 0 0 0
                        v 1 0 0
                        v 1 1 0
                        v 0 1 0
                        vt 0 0
                        vt 1 0
                        vt 1 1
                        vt 0 1
                        f 1/4 2/3 3/2 4/1
                        """);
        PreparedMesh result = preparer.prepare(source);
        assertEquals(2, result.model().polygons.size());
        assertEquals(List.of(0, 1, 2), result.model().polygons.get(0).getVertexIndices());
        assertEquals(List.of(3, 2, 1), result.model().polygons.get(0).getTextureVertexIndices());
        assertEquals(List.of(0, 2, 3), result.model().polygons.get(1).getVertexIndices());
        assertEquals(List.of(3, 1, 0), result.model().polygons.get(1).getTextureVertexIndices());
        assertEquals(4, result.edges().size());
        assertFalse(result.edges().contains(new MeshEdge(0, 2)));
        assertEquals(4, source.polygons.get(0).getVertexIndices().size());
        assertTrue(source.normals.isEmpty());
        assertTrue(result.hasTextureCoordinates());
    }

    @Test
    void replacesExistingIncorrectNormals() {
        Model source =
                ObjReader.read(
                        """
                        v 0 0 0
                        v 1 0 0
                        v 0 1 0
                        vn 1 0 0
                        f 1//1 2//1 3//1
                        """);
        Model result = preparer.prepare(source).model();
        assertEquals(3, result.normals.size());
        for (Vector3f n : result.normals) {
            assertEquals(0, n.x, 1e-6);
            assertEquals(0, n.y, 1e-6);
            assertEquals(1, n.z, 1e-6);
        }
        assertEquals(List.of(0, 1, 2), result.polygons.get(0).getNormalIndices());
        assertEquals(1, source.normals.size());
        assertEquals(1, source.normals.get(0).x);
    }

    @Test
    void averagesNormalsAtSharedVertexAndNormalizes() {
        Model result =
                preparer.prepare(
                                ObjReader.read(
                                        """
                                        v 0 0 0
                                        v 1 0 0
                                        v 0 1 0
                                        v 0 0 1
                                        f 1 2 3
                                        f 1 4 2
                                        """))
                        .model();
        Vector3f n = result.normals.get(0);
        assertEquals(0, n.x, 1e-6);
        assertEquals(1 / Math.sqrt(2), n.y, 1e-6);
        assertEquals(1 / Math.sqrt(2), n.z, 1e-6);
        assertEquals(1, n.x * n.x + n.y * n.y + n.z * n.z, 1e-6);
    }

    @Test
    void reversedWindingReversesNormals() {
        Model result =
                preparer.prepare(
                                ObjReader.read(
                                        """
                                        v 0 0 0
                                        v 1 0 0
                                        v 0 1 0
                                        f 3 2 1
                                        """))
                        .model();
        assertEquals(-1, result.normals.get(0).z, 1e-6);
    }

    @Test
    void triangulatesConcavePolygonWithoutExteriorTriangles() {
        Model result =
                preparer.prepare(
                                ObjReader.read(
                                        """
                                        v 0 0 0
                                        v 2 0 0
                                        v 2 2 0
                                        v 1 1 0
                                        v 0 2 0
                                        f 1 2 3 4 5
                                        """))
                        .model();
        assertEquals(3, result.polygons.size());
        double area = 0;
        for (var triangle : result.polygons) {
            List<Integer> ids = triangle.getVertexIndices();
            Vector3f a = result.vertices.get(ids.get(0));
            Vector3f b = result.vertices.get(ids.get(1));
            Vector3f c = result.vertices.get(ids.get(2));
            double cross = (b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x);
            assertTrue(cross > 0);
            area += cross / 2;
        }
        assertEquals(3, area, 1e-6);
    }

    @Test
    void degenerateAndUnusedVerticesHaveFiniteZeroNormals() {
        Model result =
                preparer.prepare(
                                ObjReader.read(
                                        """
                                        v 0 0 0
                                        v 1 0 0
                                        v 2 0 0
                                        v 0 1 0
                                        f 1 2 3
                                        """))
                        .model();
        for (Vector3f normal : result.normals) {
            assertEquals(0, normal.x);
            assertEquals(0, normal.y);
            assertEquals(0, normal.z);
        }
        assertFalse(new PreparedMesh(result, List.of()).hasTextureCoordinates());
    }

    @Test
    void rejectsInvalidVertexIndex() {
        Model source =
                ObjReader.read(
                        """
                        v 0 0 0
                        v 1 0 0
                        v 0 1 0
                        f 1 2 3
                        """);
        source.polygons.get(0).getVertexIndices().set(2, 3);
        assertThrows(IllegalArgumentException.class, () -> preparer.prepare(source));
    }

    @Test
    void rejectsInvalidTextureIndex() {
        Model source =
                ObjReader.read(
                        """
                        v 0 0 0
                        v 1 0 0
                        v 0 1 0
                        vt 0 0
                        f 1/1 2/1 3/1
                        """);
        source.polygons.get(0).getTextureVertexIndices().set(2, 1);
        assertThrows(IllegalArgumentException.class, () -> preparer.prepare(source));
    }
}
