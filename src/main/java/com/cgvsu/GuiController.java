package com.cgvsu;

import com.cgvsu.math.Matrix4f;
import com.cgvsu.math.Transform;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.objreader.ObjReader;
import com.cgvsu.objwriter.ObjWriter;
import com.cgvsu.render_engine.Camera;
import com.cgvsu.render_engine.CameraControls;
import com.cgvsu.render_engine.CameraFramer;
import com.cgvsu.render_engine.CameraManager;
import com.cgvsu.render_engine.RenderEngine;
import com.cgvsu.render_engine.SceneObject;
import com.cgvsu.render_engine.TextureLoader;
import com.cgvsu.render_engine.raster.RenderOptions;
import com.cgvsu.scene.SceneItem;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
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
    private final TextureLoader textureLoader = new TextureLoader();
    private final CameraFramer cameraFramer = new CameraFramer();
    private final CameraManager cameras =
            new CameraManager(
                    new Camera(new Vector3f(0, 0, 6), new Vector3f(0, 0, 0), 1.0F, 1, 0.05F, 1000));
    @FXML private ComboBox<SceneItem> models;
    @FXML private Label stats;
    @FXML private Label hint;
    private int sequence;

    private SceneItem active() {
        return models.getValue();
    }

    @FXML
    private void transformModel() {
        SceneItem item = active();
        if (item == null) return;
        TransformDialog.show(canvas.getScene().getWindow(), item.transform)
                .ifPresent(
                        value -> {
                            item.transform = value;
                            requestRender();
                        });
    }

    @FXML
    private void resetTransform() {
        if (active() != null) active().transform = Transform.IDENTITY;
        requestRender();
    }

    private void syncSelection() {
        SceneItem item = active();
        stats.setText(
                item == null
                        ? "Нет модели"
                        : item.model().vertices.size()
                                + " вершин   ·   "
                                + item.model().polygons.size()
                                + " граней");
        hint.setVisible(models.getItems().isEmpty());
        textureItem.setDisable(
                item == null || item.texture == null || !item.mesh().hasTextureCoordinates());
        textureItem.setSelected(item != null && item.textured);
        requestRender();
    }

    @FXML
    private void removeModel() {
        int index = models.getSelectionModel().getSelectedIndex();
        if (index < 0) return;
        models.getItems().remove(index);
        if (!models.getItems().isEmpty())
            models.getSelectionModel().select(Math.min(index, models.getItems().size() - 1));
        syncSelection();
    }

    @FXML
    private void removeVertex() {
        edit(true);
    }

    @FXML
    private void removeFace() {
        edit(false);
    }

    private void edit(boolean vertex) {
        SceneItem item = active();
        if (item == null) return;
        int n = vertex ? item.model().vertices.size() : item.model().polygons.size();
        if (n == 0) {
            showError("Удаление", "Список пуст");
            return;
        }
        TextInputDialog dialog = new TextInputDialog();
        dialog.initOwner(canvas.getScene().getWindow());
        dialog.setTitle(item.toString());
        dialog.setHeaderText(
                vertex ? "Удалить вершину и все грани, которые её содержат" : "Удалить грань");
        dialog.setContentText("Номер в OBJ (1–" + n + ")");
        dialog.showAndWait()
                .ifPresent(
                        s -> {
                            try {
                                int id = Integer.parseInt(s.strip());
                                if (id < 1 || id > n) throw new NumberFormatException();
                                item.delete(vertex, id - 1);
                                syncSelection();
                            } catch (NumberFormatException e) {
                                showError("Неверный номер", "Введите целое число от 1 до " + n);
                            }
                        });
    }

    @FXML
    private void saveLocal() {
        save(false);
    }

    @FXML
    private void saveWorld() {
        save(true);
    }

    private void save(boolean world) {
        SceneItem item = active();
        if (item == null) {
            showError("Сохранение", "Выберите модель");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle(world ? "Сохранить с преобразованиями" : "Сохранить без преобразований");
        chooser.setInitialFileName(world ? "world.obj" : "local.obj");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("OBJ", "*.obj"));
        File file = chooser.showSaveDialog(canvas.getScene().getWindow());
        if (file == null) return;
        try {
            String text =
                    ObjWriter.write(
                            item.model(), world ? item.transform.matrix() : Matrix4f.identity());
            Files.writeString(file.toPath(), text);
        } catch (IOException | RuntimeException e) {
            showError("Ошибка сохранения", e.getMessage());
        }
    }

    private boolean renderPending;

    @FXML
    private void initialize() {
        models.valueProperty().addListener((o, old, value) -> syncSelection());
        new CameraControls().bind(canvas, cameras, this::requestRender);
        anchorPane.widthProperty().addListener((observable, oldValue, newValue) -> resizeCanvas());
        anchorPane.heightProperty().addListener((observable, oldValue, newValue) -> resizeCanvas());
        textureItem.setDisable(true);
        refreshCameraMenu();
        requestRender();
    }

    private void resizeCanvas() {
        canvas.setWidth(Math.max(0, anchorPane.getWidth()));
        canvas.setHeight(Math.max(0, anchorPane.getHeight() - 80));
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
        List<SceneObject> objects = new ArrayList<>();
        for (SceneItem item : models.getItems()) {
            RenderOptions options =
                    new RenderOptions(
                            wireframeItem.isSelected(),
                            item.textured,
                            lightingItem.isSelected(),
                            item.color);
            objects.add(
                    new SceneObject(item.mesh(), item.transform.matrix(), options, item.texture));
        }
        renderEngine.renderScene(
                canvas.getGraphicsContext2D(), cameras.active(), objects, width, height);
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
        if (loaded.polygons.isEmpty()) throw new IllegalArgumentException("В файле нет полигонов");
        SceneItem item = new SceneItem((sequence + 1) + " · " + path.getFileName(), loaded);
        sequence++;
        models.getItems().add(item);
        models.getSelectionModel().select(item);
        onFrameModel();
    }

    @FXML
    private void onLoadTexture() {
        if (active() == null || !active().mesh().hasTextureCoordinates()) {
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
        if (active() == null || !active().mesh().hasTextureCoordinates()) {
            throw new IllegalStateException("Load a model with UV coordinates first.");
        }
        active().texture = textureLoader.load(path);
        active().textured = true;
        syncSelection();
    }

    @FXML
    private void onRemoveTexture() {
        if (active() == null) return;
        active().texture = null;
        active().textured = false;
        syncSelection();
    }

    @FXML
    private void onChooseColor() {
        SceneItem item = active();
        if (item == null) return;
        Color modelColor =
                Color.rgb((item.color >> 16) & 255, (item.color >> 8) & 255, item.color & 255);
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
                            item.color = toArgb(color);
                            requestRender();
                        });
    }

    @FXML
    private void onRenderOptionsChanged() {
        if (active() != null) active().textured = textureItem.isSelected();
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
        Model bounds = new Model();
        for (SceneItem item : models.getItems()) item.addWorldVertices(bounds);
        frameBounds(bounds);
    }

    @FXML
    private void frameSelected() {
        Model bounds = new Model();
        if (active() != null) active().addWorldVertices(bounds);
        frameBounds(bounds);
    }

    private void frameBounds(Model bounds) {
        if (bounds.vertices.isEmpty()) return;
        float aspect = (float) (Math.max(1, canvas.getWidth()) / Math.max(1, canvas.getHeight()));
        cameras.replaceActive(cameraFramer.frame(bounds, aspect));
        requestRender();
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
