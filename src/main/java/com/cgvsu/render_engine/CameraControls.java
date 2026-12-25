package com.cgvsu.render_engine;

import com.cgvsu.math.Vector3f;

import javafx.scene.canvas.Canvas;
import javafx.scene.input.MouseButton;

public final class CameraControls {
    private double x, y;

    public void bind(Canvas canvas, CameraManager cameras, Runnable redraw) {
        canvas.setOnMousePressed(
                e -> {
                    x = e.getX();
                    y = e.getY();
                });
        canvas.setOnMouseDragged(
                e -> {
                    double dx = e.getX() - x, dy = e.getY() - y;
                    x = e.getX();
                    y = e.getY();
                    if (e.getButton() == MouseButton.PRIMARY)
                        orbit(cameras.active(), -dx * .008, dy * .008);
                    else
                        pan(
                                cameras.active(),
                                -dx / Math.max(1, canvas.getHeight()),
                                dy / Math.max(1, canvas.getHeight()));
                    redraw.run();
                });
        canvas.setOnScroll(
                e -> {
                    zoom(cameras.active(), Math.exp(-e.getDeltaY() * .003));
                    redraw.run();
                });
    }

    public static void orbit(Camera c, double yaw, double pitch) {
        Vector3f v = c.getPosition().minus(c.getTarget());
        double r = v.length();
        if (r == 0) return;
        double a = Math.atan2(v.x, v.z) + yaw;
        double b = Math.max(-1.56, Math.min(1.56, Math.asin(v.y / r) + pitch));
        c.setPosition(
                c.getTarget()
                        .plus(
                                new Vector3f(
                                                (float) (Math.cos(b) * Math.sin(a)),
                                                (float) Math.sin(b),
                                                (float) (Math.cos(b) * Math.cos(a)))
                                        .times(r)));
    }

    public static void pan(Camera c, double dx, double dy) {
        Vector3f v = c.getPosition().minus(c.getTarget());
        Vector3f right = new Vector3f(0, 1, 0).cross(v.unit()).unit();
        Vector3f up = v.unit().cross(right);
        Vector3f delta = right.times(dx).plus(up.times(dy)).times(v.length());
        c.movePosition(delta);
        c.moveTarget(delta);
    }

    public static void zoom(Camera c, double factor) {
        Vector3f v = c.getPosition().minus(c.getTarget());
        double radius = Math.max(c.near() * 1.1, Math.min(c.far() * .95, v.length() * factor));
        c.setPosition(c.getTarget().plus(v.unit().times(radius)));
    }
}
