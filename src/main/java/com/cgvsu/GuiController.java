package com.cgvsu;

import com.cgvsu.math.Transform;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.objreader.ObjReader;
import com.cgvsu.render_engine.Camera;
import com.cgvsu.render_engine.CameraControls;
import com.cgvsu.render_engine.CameraFramer;
import com.cgvsu.render_engine.CameraManager;
import com.cgvsu.render_engine.RenderEngine;
import com.cgvsu.render_engine.SceneObject;
import com.cgvsu.render_engine.TextureLoader;
import com.cgvsu.render_engine.mesh.MeshPreparer;
import com.cgvsu.render_engine.mesh.PreparedMesh;
import com.cgvsu.render_engine.raster.RenderOptions;
import com.cgvsu.render_engine.raster.Texture;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class GuiController {
    @FXML private AnchorPane anchorPane;
    @FXML private Canvas canvas;
    @FXML private CheckMenuItem wireframeItem;
    @FXML private CheckMenuItem textureItem;
    @FXML private CheckMenuItem lightingItem;
    @FXML private Menu activeCameraMenu;
    @FXML private MenuItem deleteCameraItem;

    private final RenderEngine renderEngine = new RenderEngine();
    private final MeshPreparer meshPreparer = new MeshPreparer();
    private final TextureLoader textureLoader = new TextureLoader();
    private final CameraFramer cameraFramer = new CameraFramer();
    private final CameraManager cameras =
            new CameraManager(
                    new Camera(new Vector3f(0, 0, 6), new Vector3f(0, 0, 0), 1.0F, 1, 0.05F, 1000));
    private Transform transform = Transform.IDENTITY;

    @FXML
    private void transformModel() {
        if (mesh != null)
            TransformDialog.show(canvas.getScene().getWindow(), transform)
                    .ifPresent(
                            value -> {
                                transform = value;
                                requestRender();
                            });
    }

    @FXML
    private void resetTransform() {
        transform = Transform.IDENTITY;
        requestRender();
    }

    private Model mesh;
    private PreparedMesh preparedMesh;
    private Texture texture;
    private Color modelColor = Color.web("#7399bd");
    private boolean renderPending;

    @FXML
    private void initialize() {
        new CameraControls().bind(canvas, cameras, this::requestRender);
        anchorPane.widthProperty().addListener((observable, oldValue, newValue) -> resizeCanvas());
        anchorPane.heightProperty().addListener((observable, oldValue, newValue) -> resizeCanvas());
        textureItem.setDisable(true);
        refreshCameraMenu();
        requestRender();
    }

    private void resizeCanvas() {
        canvas.setWidth(Math.max(0, anchorPane.getWidth()));
        canvas.setHeight(Math.max(0, anchorPane.getHeight() - 30));
        requestRender();
    }

    public void requestRender() {
        if (!renderPending) {
            renderPending = true;
            Platform.runLater(
                    () -> {
                        renderPending = false;
                        render();
                    });
        }
    }

    private void render() {
        int width = (int) canvas.getWidth();
        int height = (int) canvas.getHeight();
        if (width < 1 || height < 1) {
            return;
        }
        if (preparedMesh == null) {
            canvas.getGraphicsContext2D().setFill(Color.web("#f4f4f4"));
            canvas.getGraphicsContext2D().fillRect(0, 0, width, height);
            return;
        }

        RenderOptions options =
                new RenderOptions(
                        wireframeItem.isSelected(),
                        textureItem.isSelected(),
                        lightingItem.isSelected(),
                        toArgb(modelColor));
        SceneObject object = new SceneObject(preparedMesh, transform.matrix(), options, texture);
        renderEngine.renderScene(
                canvas.getGraphicsContext2D(), cameras.active(), List.of(object), width, height);
    }

    private int toArgb(Color color) {
        return 0xff000000
                | ((int) Math.round(color.getRed() * 255) << 16)
                | ((int) Math.round(color.getGreen() * 255) << 8)
                | (int) Math.round(color.getBlue() * 255);
    }

    @FXML
    private void onOpenModelMenuItemClick() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Load Model");
        chooser.getExtensionFilters()
                .add(new FileChooser.ExtensionFilter("Model (*.obj)", "*.obj", "*.OBJ"));
        File file = chooser.showOpenDialog(canvas.getScene().getWindow());
        if (file == null) {
            return;
        }

        try {
            loadModel(file.toPath());
        } catch (IOException | RuntimeException e) {
            showError("Cannot load model", e.getMessage());
        }
    }

    void loadModel(Path path) throws IOException {
        Model loaded = ObjReader.read(Files.readString(path));
        PreparedMesh prepared = meshPreparer.prepare(loaded);
        if (prepared.model().polygons.isEmpty()) {
            throw new IllegalArgumentException("The model has no polygons");
        }
        float aspect = (float) (Math.max(1, canvas.getWidth()) / Math.max(1, canvas.getHeight()));
        Camera framed = cameraFramer.frame(loaded, aspect);
        mesh = loaded;
        transform = Transform.IDENTITY;
        preparedMesh = prepared;
        cameras.replaceActive(framed);
        if (!preparedMesh.hasTextureCoordinates()) {
            textureItem.setSelected(false);
        }
        textureItem.setDisable(texture == null || !preparedMesh.hasTextureCoordinates());
        requestRender();
    }

    @FXML
    private void onLoadTexture() {
        if (preparedMesh == null || !preparedMesh.hasTextureCoordinates()) {
            showError("Cannot apply texture", "Load a model with UV coordinates first.");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Load Texture");
        chooser.getExtensionFilters()
                .add(
                        new FileChooser.ExtensionFilter(
                                "Images", "*.png", "*.jpg", "*.jpeg", "*.bmp", "*.gif", "*.PNG",
                                "*.JPG", "*.JPEG"));
        File file = chooser.showOpenDialog(canvas.getScene().getWindow());
        if (file == null) {
            return;
        }
        try {
            loadTexture(file.toPath());
        } catch (IOException | RuntimeException e) {
            showError("Cannot load texture", e.getMessage());
        }
    }

    void loadTexture(Path path) throws IOException {
        if (preparedMesh == null || !preparedMesh.hasTextureCoordinates()) {
            throw new IllegalStateException("Load a model with UV coordinates first.");
        }
        texture = textureLoader.load(path);
        textureItem.setDisable(false);
        textureItem.setSelected(true);
        requestRender();
    }

    @FXML
    private void onRemoveTexture() {
        texture = null;
        textureItem.setSelected(false);
        textureItem.setDisable(true);
        requestRender();
    }

    @FXML
    private void onChooseColor() {
        Dialog<Color> dialog = new Dialog<>();
        dialog.setTitle("Model Color");
        dialog.initOwner(canvas.getScene().getWindow());
        ColorPicker picker = new ColorPicker(modelColor);
        dialog.getDialogPane().setContent(picker);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(button -> button == ButtonType.OK ? picker.getValue() : null);
        dialog.showAndWait()
                .ifPresent(
                        color -> {
                            modelColor = color;
                            requestRender();
                        });
    }

    @FXML
    private void onRenderOptionsChanged() {
        requestRender();
    }

    @FXML
    private void onAddCamera() {
        cameras.addCamera();
        refreshCameraMenu();
        requestRender();
    }

    @FXML
    private void onDeleteCamera() {
        cameras.deleteActive();
        refreshCameraMenu();
        requestRender();
    }

    @FXML
    private void onFrameModel() {
        if (mesh != null) {
            float aspect =
                    (float) (Math.max(1, canvas.getWidth()) / Math.max(1, canvas.getHeight()));
            cameras.replaceActive(cameraFramer.frame(mesh, aspect));
            requestRender();
        }
    }

    private void refreshCameraMenu() {
        activeCameraMenu.getItems().clear();
        ToggleGroup group = new ToggleGroup();
        List<CameraManager.Entry> entries = cameras.entries();
        for (int i = 0; i < entries.size(); i++) {
            int index = i;
            RadioMenuItem item = new RadioMenuItem(entries.get(i).name());
            item.setToggleGroup(group);
            item.setSelected(index == cameras.activeIndex());
            item.setOnAction(
                    event -> {
                        cameras.select(index);
                        item.setSelected(true);
                        requestRender();
                    });
            activeCameraMenu.getItems().add(item);
        }
        deleteCameraItem.setDisable(entries.size() <= 1);
        activeCameraMenu.setText("Active: " + entries.get(cameras.activeIndex()).name());
        group.selectedToggleProperty()
                .addListener(
                        (observable, previous, current) -> {
                            if (current instanceof RadioMenuItem item) {
                                activeCameraMenu.setText("Active: " + item.getText());
                            }
                        });
    }

    private void moveCamera(float x, float y, float z) {
        if (z != 0) CameraControls.zoom(cameras.active(), Math.exp(z * .1));
        else CameraControls.orbit(cameras.active(), x * .1, y * .1);
        requestRender();
    }

    @FXML
    public void handleCameraForward(ActionEvent event) {
        moveCamera(0, 0, -1);
    }

    @FXML
    public void handleCameraBackward(ActionEvent event) {
        moveCamera(0, 0, 1);
    }

    @FXML
    public void handleCameraLeft(ActionEvent event) {
        moveCamera(1, 0, 0);
    }

    @FXML
    public void handleCameraRight(ActionEvent event) {
        moveCamera(-1, 0, 0);
    }

    @FXML
    public void handleCameraUp(ActionEvent event) {
        moveCamera(0, 1, 0);
    }

    @FXML
    public void handleCameraDown(ActionEvent event) {
        moveCamera(0, -1, 0);
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(canvas.getScene().getWindow());
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message == null ? "Unknown error" : message);
        alert.showAndWait();
    }
}
