package com.cgvsu.objreader;

import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;

import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class ObjReader {

	public static Model read(Path filePath) throws IOException {
		if (filePath == null) {
			throw new ObjReaderException("File path is null.", 0);
		}
		try {
			return read(Files.readString(filePath, StandardCharsets.UTF_8));
		} catch (CharacterCodingException e) {
			return read(Files.readString(filePath, Charset.forName("windows-1251")));
		}
	}

	public static Model read(String fileContent) {
		if (fileContent == null) {
			throw new ObjReaderException("OBJ file is empty.", 0);
		}
		if (fileContent.startsWith("\uFEFF")) {
			fileContent = fileContent.substring(1);
		}
		if (fileContent.isBlank()) {
			throw new ObjReaderException("OBJ file is empty.", 0);
		}

		Model result = new Model();
		List<Integer> polygonLines = new ArrayList<>();
		Boolean hasTextures = null;
		Boolean hasNormals = null;

		int lineInd = 0;
		Scanner scanner = new Scanner(fileContent);
		while (scanner.hasNextLine()) {
			lineInd++;
			String line = scanner.nextLine().split("#", 2)[0].trim();
			if (line.isEmpty()) {
				continue;
			}

			String[] words = line.split("\\s+");
			String token = words[0];
			ArrayList<String> args = new ArrayList<>(Arrays.asList(words).subList(1, words.length));

			switch (token) {
				case "v" -> result.vertices.add(parseVertex(args, lineInd));
				case "vt" -> result.textureVertices.add(parseTextureVertex(args, lineInd));
				case "vn" -> result.normals.add(parseNormal(args, lineInd));
				case "f" -> {
					Polygon polygon = parseFace(args, result.vertices.size(), result.textureVertices.size(), result.normals.size(), lineInd);
					boolean polyTextures = !polygon.getTextureVertexIndices().isEmpty();
					boolean polyNormals = !polygon.getNormalIndices().isEmpty();

					if (hasTextures == null) {
						hasTextures = polyTextures;
						hasNormals = polyNormals;
					} else if (hasTextures != polyTextures) {
						throw new ObjReaderException("Inconsistent texture vertex presence across polygons.", lineInd);
					} else if (hasNormals != polyNormals) {
						throw new ObjReaderException("Inconsistent normal presence across polygons.", lineInd);
					}

					result.polygons.add(polygon);
					polygonLines.add(lineInd);
				}
			}
		}

		if (result.vertices.isEmpty()) {
			throw new ObjReaderException("Model has no vertices.", lineInd);
		}
		if (result.polygons.isEmpty()) {
			throw new ObjReaderException("Model has no polygons.", lineInd);
		}

		for (int i = 0; i < result.polygons.size(); i++) {
			Polygon p = result.polygons.get(i);
			int line = polygonLines.get(i);
			checkIndices(p.getVertexIndices(), result.vertices.size(), "Vertex", line);
			checkIndices(p.getTextureVertexIndices(), result.textureVertices.size(), "Texture vertex", line);
			checkIndices(p.getNormalIndices(), result.normals.size(), "Normal", line);
		}

		return result;
	}

	private static void checkIndices(List<Integer> indices, int max, String name, int lineInd) {
		for (int index : indices) {
			if (index < 0 || index >= max) {
				throw new ObjReaderException(name + " index out of bounds.", lineInd);
			}
		}
	}

	private static float[] parseFloats(List<String> words, int min, int max, String name, int lineInd) {
		if (words.size() < min) {
			throw new ObjReaderException("Too few " + name + " arguments.", lineInd);
		}
		if (words.size() > max) {
			throw new ObjReaderException("Too many " + name + " arguments.", lineInd);
		}
		float[] values = new float[words.size()];
		try {
			for (int i = 0; i < words.size(); i++) {
				values[i] = Float.parseFloat(words.get(i));
				if (!Float.isFinite(values[i])) {
					throw new ObjReaderException("Invalid float value (NaN or Infinity).", lineInd);
				}
			}
			return values;
		} catch (NumberFormatException e) {
			throw new ObjReaderException("Failed to parse float value.", lineInd);
		}
	}

	protected static Vector3f parseVertex(ArrayList<String> words, int lineInd) {
		float[] v = parseFloats(words, 3, 3, "vertex", lineInd);
		return new Vector3f(v[0], v[1], v[2]);
	}

	protected static Vector2f parseTextureVertex(ArrayList<String> words, int lineInd) {
		float[] vt = parseFloats(words, 2, 3, "texture vertex", lineInd);
		return new Vector2f(vt[0], vt[1]);
	}

	protected static Vector3f parseNormal(ArrayList<String> words, int lineInd) {
		float[] vn = parseFloats(words, 3, 3, "normal", lineInd);
		return new Vector3f(vn[0], vn[1], vn[2]);
	}

	protected static Polygon parseFace(ArrayList<String> words, int vCount, int vtCount, int vnCount, int lineInd) {
		ArrayList<Integer> vIndices = new ArrayList<>();
		ArrayList<Integer> vtIndices = new ArrayList<>();
		ArrayList<Integer> vnIndices = new ArrayList<>();

		for (String word : words) {
			parseFaceWord(word, vIndices, vtIndices, vnIndices, vCount, vtCount, vnCount, lineInd);
		}

		if (vIndices.size() < 3) {
			throw new ObjReaderException("Too few polygon arguments.", lineInd);
		}
		if (!vtIndices.isEmpty() && vtIndices.size() != vIndices.size()) {
			throw new ObjReaderException("Inconsistent texture vertex indices in polygon.", lineInd);
		}
		if (!vnIndices.isEmpty() && vnIndices.size() != vIndices.size()) {
			throw new ObjReaderException("Inconsistent normal indices in polygon.", lineInd);
		}

		Polygon result = new Polygon();
		result.setVertexIndices(vIndices);
		if (!vtIndices.isEmpty()) result.setTextureVertexIndices(vtIndices);
		if (!vnIndices.isEmpty()) result.setNormalIndices(vnIndices);
		return result;
	}

	protected static void parseFaceWord(
			String word,
			ArrayList<Integer> vIndices,
			ArrayList<Integer> vtIndices,
			ArrayList<Integer> vnIndices,
			int vCount, int vtCount, int vnCount, int lineInd) {
		try {
			String[] parts = word.split("/", -1);
			switch (parts.length) {
				case 1 -> vIndices.add(resolveIndex(Integer.parseInt(parts[0]), vCount, "Vertex", lineInd));
				case 2 -> {
					vIndices.add(resolveIndex(Integer.parseInt(parts[0]), vCount, "Vertex", lineInd));
					vtIndices.add(resolveIndex(Integer.parseInt(parts[1]), vtCount, "Texture vertex", lineInd));
				}
				case 3 -> {
					vIndices.add(resolveIndex(Integer.parseInt(parts[0]), vCount, "Vertex", lineInd));
					if (!parts[1].isEmpty()) {
						vtIndices.add(resolveIndex(Integer.parseInt(parts[1]), vtCount, "Texture vertex", lineInd));
					}
					vnIndices.add(resolveIndex(Integer.parseInt(parts[2]), vnCount, "Normal", lineInd));
				}
				default -> throw new ObjReaderException("Invalid element size.", lineInd);
			}
		} catch (NumberFormatException e) {
			throw new ObjReaderException("Failed to parse int value.", lineInd);
		}
	}

	private static int resolveIndex(int rawIndex, int count, String name, int lineInd) {
		if (rawIndex == 0) {
			throw new ObjReaderException("Invalid " + name.toLowerCase() + " index: 0.", lineInd);
		}
		if (rawIndex > 0) {
			return rawIndex - 1;
		}
		int index = count + rawIndex;
		if (index < 0 || index >= count) {
			throw new ObjReaderException(name + " index out of bounds.", lineInd);
		}
		return index;
	}
}