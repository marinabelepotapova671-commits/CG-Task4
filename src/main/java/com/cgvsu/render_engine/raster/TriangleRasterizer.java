package com.cgvsu.render_engine.raster;

public final class TriangleRasterizer {
    public void draw(FrameBuffer frame, ScreenVertex a, ScreenVertex b, ScreenVertex c, FragmentShader shader) {
        double area = edge(a, b, c.x(), c.y());
        if (!Double.isFinite(area) || Math.abs(area) < 1e-10) {
            return;
        }
        if (area < 0) {
            ScreenVertex swap = b;
            b = c;
            c = swap;
            area = -area;
        }
        int minX = Math.max(0, (int) Math.ceil(Math.min(a.x(), Math.min(b.x(), c.x())) - 0.5));
        int maxX = Math.min(frame.width() - 1, (int) Math.floor(Math.max(a.x(), Math.max(b.x(), c.x())) - 0.5));
        int minY = Math.max(0, (int) Math.ceil(Math.min(a.y(), Math.min(b.y(), c.y())) - 0.5));
        int maxY = Math.min(frame.height() - 1, (int) Math.floor(Math.max(a.y(), Math.max(b.y(), c.y())) - 0.5));

        double inverseArea = 1 / area;
        double dxA = b.y() - c.y(), dyA = c.x() - b.x();
        double dxB = c.y() - a.y(), dyB = a.x() - c.x();
        double dxC = a.y() - b.y(), dyC = b.x() - a.x();
        double rowA = edge(b, c, minX + 0.5, minY + 0.5);
        double rowB = edge(c, a, minX + 0.5, minY + 0.5);
        double rowC = edge(a, b, minX + 0.5, minY + 0.5);
        for (int y = minY; y <= maxY; y++) {
            double ea = rowA, eb = rowB, ec = rowC;
            for (int x = minX; x <= maxX; x++) {
                if (ea >= -1e-9 && eb >= -1e-9 && ec >= -1e-9) {
                    double alpha = ea * inverseArea;
                    double beta = eb * inverseArea;
                    double gamma = ec * inverseArea;
                    float z = (float) (alpha * a.z() + beta * b.z() + gamma * c.z());
                    if (frame.depth().testAndSet(x, y, z)) {
                        frame.setColor(x, y, shader.shade(a, b, c, alpha, beta, gamma));
                    }
                }
                ea += dxA;
                eb += dxB;
                ec += dxC;
            }
            rowA += dyA;
            rowB += dyB;
            rowC += dyC;
        }
    }

    private double edge(ScreenVertex a, ScreenVertex b, double x, double y) {
        return (b.x() - a.x()) * (y - a.y()) - (b.y() - a.y()) * (x - a.x());
    }
}
