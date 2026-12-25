package com.cgvsu;

import com.cgvsu.math.Transform;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Window;

import java.util.Optional;

public final class TransformDialog {
    public static Optional<Transform> show(Window owner, Transform t) {
        Dialog<Transform> dialog = new Dialog<>();
        dialog.initOwner(owner);
        dialog.setTitle("Преобразования модели");
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(14));
        grid.setHgap(8);
        grid.setVgap(10);
        grid.addRow(0, new Label("Параметр"), new Label("X"), new Label("Y"), new Label("Z"));
        String[] names = {"Перенос", "Поворот, °", "Масштаб"};
        double[] values = {t.tx(), t.ty(), t.tz(), t.rx(), t.ry(), t.rz(), t.sx(), t.sy(), t.sz()};
        TextField[] fields = new TextField[9];
        for (int i = 0; i < 9; i++) {
            if (i % 3 == 0) grid.add(new Label(names[i / 3]), 0, i / 3 + 1);
            fields[i] = new TextField(Double.toString(values[i]));
            fields[i].setPrefColumnCount(7);
            grid.add(fields[i], i % 3 + 1, i / 3 + 1);
        }
        Label error = new Label();
        error.setStyle("-fx-text-fill: #b31c23");
        grid.add(error, 0, 4, 4, 1);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane()
                .lookupButton(ButtonType.OK)
                .addEventFilter(
                        javafx.event.ActionEvent.ACTION,
                        e -> {
                            try {
                                for (int i = 0; i < 9; i++)
                                    values[i] =
                                            Double.parseDouble(
                                                    fields[i].getText().trim().replace(',', '.'));
                                create(values);
                            } catch (IllegalArgumentException ex) {
                                error.setText(
                                        ex instanceof NumberFormatException
                                                ? "Заполните все поля числами"
                                                : ex.getMessage());
                                e.consume();
                            }
                        });
        dialog.setResultConverter(button -> button == ButtonType.OK ? create(values) : null);
        return dialog.showAndWait();
    }

    private static Transform create(double[] v) {
        return new Transform(v[0], v[1], v[2], v[3], v[4], v[5], v[6], v[7], v[8]);
    }
}
