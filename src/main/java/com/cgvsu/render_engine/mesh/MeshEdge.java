package com.cgvsu.render_engine.mesh;

public record MeshEdge(int first, int second) {
    public MeshEdge {
        if (first > second) {
            int temp = first;
            first = second;
            second = temp;
        }
    }
}
