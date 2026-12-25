package com.cgvsu.render_engine;

import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.render_engine.mesh.MeshPreparer;
import com.cgvsu.render_engine.raster.DrawCall;
import com.cgvsu.render_engine.raster.FrameBuffer;
import com.cgvsu.render_engine.raster.Light;
import com.cgvsu.render_engine.raster.RenderOptions;
import com.cgvsu.render_engine.raster.SoftwareRenderer;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;

import java.util.ArrayList;
import java.util.List;

public final class RenderEngine {
    private final SoftwareRenderer renderer = new SoftwareRenderer();
    private FrameBuffer frame;
    private WritableImage image;
    private int[] pixels;

    public void renderScene(
            GraphicsContext graphics,
            Camera camera,
            List<SceneObject> objects,
            int width,
            int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        if (frame == null || frame.width() != width || frame.height() != height) {
            frame = new FrameBuffer(width, height);
            image = new WritableImage(width, height);
            pixels = new int[Math.multiplyExact(width, height)];
        }

        camera.setAspectRatio((float) width / height);
        Light light = headlight(camera);
        List<DrawCall> calls = new ArrayList<>();
        for (SceneObject object : objects) {
            calls.add(
                    new DrawCall(
                            object.mesh(),
                            new ProjectionAdapter(camera, object.modelMatrix()),
                            object.options(),
                            object.texture(),
                            light));
        }
        renderer.render(frame, calls);
        frame.copyPixelsTo(pixels);
        image.getPixelWriter()
                .setPixels(0, 0, width, height, PixelFormat.getIntArgbInstance(), pixels, 0, width);
        graphics.drawImage(image, 0, 0);
    }

    private Light headlight(Camera camera) {
        Vector3f position = camera.getPosition();
        Vector3f target = camera.getTarget();
        double x = (double) position.x - target.x;
        double y = (double) position.y - target.y;
        double z = (double) position.z - target.z;
        if (x == 0 && y == 0 && z == 0) {
            z = 1;
        }
        return new Light(x, y, z, 0.25);
    }

    public static void render(
            GraphicsContext graphics, Camera camera, Model mesh, int width, int height) {
        SceneObject object =
                new SceneObject(
                        new MeshPreparer().prepare(mesh),
                        GraphicConveyor.rotateScaleTranslate(),
                        RenderOptions.defaults(),
                        null);
        new RenderEngine().renderScene(graphics, camera, List.of(object), width, height);
    }
}
