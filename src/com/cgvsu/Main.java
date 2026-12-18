package com.cgvsu;

import com.cgvsu.model.Model;
import com.cgvsu.objreader.ObjReader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {

    public static void main(String[] args) throws IOException {
        try (var files = Files.walk(Path.of("3DModels"))) {
            for (Path file : files.filter(p -> p.toString().toLowerCase().endsWith(".obj")).sorted().toList()) {
                System.out.println("\nLoading: " + file);
                try {
                    Model model = ObjReader.read(file);
                    System.out.println("Vertices: " + model.vertices.size()
                            + ", Texture vertices: " + model.textureVertices.size()
                            + ", Normals: " + model.normals.size()
                            + ", Polygons: " + model.polygons.size());
                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        }
    }
}