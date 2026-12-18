package com.cgvsu.math;

public class Vector3f {
    public Vector3f(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public boolean equals(Vector3f other) {
        return Math.abs(x - other.x) < MathConstants.EPS
                && Math.abs(y - other.y) < MathConstants.EPS
                && Math.abs(z - other.z) < MathConstants.EPS;
    }

    float x, y, z;
}