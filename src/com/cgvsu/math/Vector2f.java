package com.cgvsu.math;

public class Vector2f {
    public Vector2f(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public boolean equals(Vector2f other) {
        return Math.abs(x - other.x) < MathConstants.EPS
                && Math.abs(y - other.y) < MathConstants.EPS;
    }

    float x, y;
}