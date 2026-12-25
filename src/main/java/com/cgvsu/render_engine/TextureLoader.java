package com.cgvsu.render_engine;

import com.cgvsu.render_engine.raster.Texture;
import javafx.scene.image.Image;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.PixelReader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public final class TextureLoader {
    public Texture load(Path path) throws IOException {
        try (InputStream stream = Files.newInputStream(path)) {
            Image image = new Image(stream);
            PixelReader reader = image.getPixelReader();
            int width = (int) image.getWidth();
            int height = (int) image.getHeight();
            if (image.isError() || reader == null || width <= 0 || height <= 0) {
                throw new IOException("Cannot decode texture: " + path.getFileName());
            }
            int[] pixels = new int[Math.multiplyExact(width, height)];
            reader.getPixels(0, 0, width, height, PixelFormat.getIntArgbInstance(), pixels, 0, width);
            return new Texture(width, height, pixels);
        }
    }
}
