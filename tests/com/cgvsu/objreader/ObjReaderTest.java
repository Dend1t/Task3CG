package com.cgvsu.objreader;

import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;

class ObjReaderTest {

    @Test
    public void testParseVertex01() {
        final ArrayList<String> wordsInLineWithoutToken = new ArrayList<>(Arrays.asList("1.01", "1.02", "1.03"));
        final Vector3f result = ObjReader.parseVertex(wordsInLineWithoutToken, 5);
        final Vector3f expectedResult = new Vector3f(1.01f, 1.02f, 1.03f);
        Assertions.assertTrue(result.equals(expectedResult));
    }

    @Test
    public void testParseVertex02() {
        final ArrayList<String> wordsInLineWithoutToken = new ArrayList<>(Arrays.asList("ab", "o", "ba"));
        ObjReaderException exception = Assertions.assertThrows(
                ObjReaderException.class,
                () -> ObjReader.parseVertex(wordsInLineWithoutToken, 10)
        );
        Assertions.assertEquals("Error parsing OBJ file on line: 10. Failed to parse float value.", exception.getMessage());
    }

    @Test
    public void testParseVertex03() {
        final ArrayList<String> wordsInLineWithoutToken = new ArrayList<>(Arrays.asList("1.0", "2.0"));
        ObjReaderException exception = Assertions.assertThrows(
                ObjReaderException.class,
                () -> ObjReader.parseVertex(wordsInLineWithoutToken, 10)
        );
        Assertions.assertEquals("Error parsing OBJ file on line: 10. Too few vertex arguments.", exception.getMessage());
    }

    @Test
    public void testParseVertex04() {
        final ArrayList<String> wordsInLineWithoutToken = new ArrayList<>(Arrays.asList("1.0", "2.0", "3.0", "4.0"));
        ObjReaderException exception = Assertions.assertThrows(
                ObjReaderException.class,
                () -> ObjReader.parseVertex(wordsInLineWithoutToken, 10)
        );
        Assertions.assertEquals("Error parsing OBJ file on line: 10. Too many vertex arguments.", exception.getMessage());
    }

    @Test
    public void testParseVertexNaN() {
        ArrayList<String> words = new ArrayList<>(Arrays.asList("NaN", "1.0", "2.0"));
        ObjReaderException exception = Assertions.assertThrows(
                ObjReaderException.class,
                () -> ObjReader.parseVertex(words, 5)
        );
        Assertions.assertEquals("Error parsing OBJ file on line: 5. Invalid float value (NaN or Infinity).", exception.getMessage());
    }

    @Test
    public void testParseTextureVertexValid() {
        final ArrayList<String> words = new ArrayList<>(Arrays.asList("0.5", "0.75"));
        final Vector2f result = ObjReader.parseTextureVertex(words, 2);
        Assertions.assertTrue(result.equals(new Vector2f(0.5f, 0.75f)));
    }

    @Test
    public void testParseTextureVertexTooManyArgs() {
        final ArrayList<String> words = new ArrayList<>(Arrays.asList("0.5", "0.75", "0.0", "1.0"));
        ObjReaderException exception = Assertions.assertThrows(
                ObjReaderException.class,
                () -> ObjReader.parseTextureVertex(words, 3)
        );
        Assertions.assertEquals("Error parsing OBJ file on line: 3. Too many texture vertex arguments.", exception.getMessage());
    }

    @Test
    public void testParseTextureVertexThreeArgs() {
        final ArrayList<String> words = new ArrayList<>(Arrays.asList("0.5", "0.75", "0.0"));
        final Vector2f result = ObjReader.parseTextureVertex(words, 3);
        Assertions.assertTrue(result.equals(new Vector2f(0.5f, 0.75f)));
    }

    @Test
    public void testParseNormalValid() {
        final ArrayList<String> words = new ArrayList<>(Arrays.asList("0.0", "1.0", "0.0"));
        final Vector3f result = ObjReader.parseNormal(words, 4);
        Assertions.assertTrue(result.equals(new Vector3f(0.0f, 1.0f, 0.0f)));
    }

    @Test
    public void testParseNormalTooManyArgs() {
        final ArrayList<String> words = new ArrayList<>(Arrays.asList("0.0", "1.0", "0.0", "2.0"));
        ObjReaderException exception = Assertions.assertThrows(
                ObjReaderException.class,
                () -> ObjReader.parseNormal(words, 4)
        );
        Assertions.assertEquals("Error parsing OBJ file on line: 4. Too many normal arguments.", exception.getMessage());
    }

    @Test
    public void testParseFaceValid() {
        final ArrayList<String> words = new ArrayList<>(Arrays.asList("1/2/3", "2/3/4", "3/4/5"));
        final Polygon result = ObjReader.parseFace(words, 10, 10, 10, 1);
        Assertions.assertEquals(Arrays.asList(0, 1, 2), result.getVertexIndices());
        Assertions.assertEquals(Arrays.asList(1, 2, 3), result.getTextureVertexIndices());
        Assertions.assertEquals(Arrays.asList(2, 3, 4), result.getNormalIndices());
    }

    @Test
    public void testParseFaceTooFewVertices() {
        final ArrayList<String> words = new ArrayList<>(Arrays.asList("1", "2"));
        ObjReaderException exception = Assertions.assertThrows(
                ObjReaderException.class,
                () -> ObjReader.parseFace(words, 10, 10, 10, 7)
        );
        Assertions.assertEquals("Error parsing OBJ file on line: 7. Too few polygon arguments.", exception.getMessage());
    }

    @Test
    public void testParseFaceInconsistentAttributes() {
        final ArrayList<String> words = new ArrayList<>(Arrays.asList("1/1", "2", "3/2"));
        ObjReaderException exception = Assertions.assertThrows(
                ObjReaderException.class,
                () -> ObjReader.parseFace(words, 10, 10, 10, 8)
        );
        Assertions.assertEquals("Error parsing OBJ file on line: 8. Inconsistent texture vertex indices in polygon.", exception.getMessage());
    }

    @Test
    public void testParseFaceInvalidIndex() {
        final ArrayList<String> words = new ArrayList<>(Arrays.asList("0", "1", "2"));
        ObjReaderException exception = Assertions.assertThrows(
                ObjReaderException.class,
                () -> ObjReader.parseFace(words, 10, 10, 10, 9)
        );
        Assertions.assertEquals("Error parsing OBJ file on line: 9. Invalid vertex index: 0.", exception.getMessage());
    }

    @Test
    public void testParseFaceEmptyNormalAfterDoubleSlash() {
        final ArrayList<String> words = new ArrayList<>(Arrays.asList("1//", "2//", "3//"));
        ObjReaderException exception = Assertions.assertThrows(
                ObjReaderException.class,
                () -> ObjReader.parseFace(words, 10, 10, 10, 11)
        );
        Assertions.assertEquals("Error parsing OBJ file on line: 11. Failed to parse int value.", exception.getMessage());
    }

    @Test
    public void testReadWithLeadingSpacesAndEmptyLines() {
        String content = "\n  v 1 2 3\n  v 4 5 6\n  v 7 8 9\n\n  f 1 2 3\n";
        Model model = ObjReader.read(content);
        Assertions.assertEquals(3, model.vertices.size());
        Assertions.assertEquals(1, model.polygons.size());
    }

    @Test
    public void testReadVertexIndexOutOfBounds() {
        String content = "v 1 2 3\nv 4 5 6\nf 1 2 3\n";
        ObjReaderException exception = Assertions.assertThrows(
                ObjReaderException.class,
                () -> ObjReader.read(content)
        );
        Assertions.assertEquals("Error parsing OBJ file on line: 3. Vertex index out of bounds.", exception.getMessage());
    }

    @Test
    public void testReadNegativeIndices() {
        String content = """
                v 0 0 0
                v 1 0 0
                v 0 1 0
                f -3 -2 -1
                """;
        Model model = ObjReader.read(content);
        Assertions.assertEquals(Arrays.asList(0, 1, 2), model.polygons.get(0).getVertexIndices());
    }

    @Test
    public void testReadNegativeIndexOutOfBounds() {
        String content = """
                v 0 0 0
                v 1 0 0
                v 0 1 0
                f -4 -2 -1
                """;
        ObjReaderException exception = Assertions.assertThrows(
                ObjReaderException.class,
                () -> ObjReader.read(content)
        );
        Assertions.assertEquals("Error parsing OBJ file on line: 4. Vertex index out of bounds.", exception.getMessage());
    }

    @Test
    public void testReadEmptyModel() {
        ObjReaderException exception = Assertions.assertThrows(
                ObjReaderException.class,
                () -> ObjReader.read("   \n  # only comment \n ")
        );
        Assertions.assertEquals("Error parsing OBJ file on line: 3. Model has no vertices.", exception.getMessage());
    }

    @Test
    public void testReadNoPolygons() {
        String content = "v 0 0 0\nv 1 0 0\nv 0 1 0\n";
        ObjReaderException exception = Assertions.assertThrows(
                ObjReaderException.class,
                () -> ObjReader.read(content)
        );
        Assertions.assertEquals("Error parsing OBJ file on line: 3. Model has no polygons.", exception.getMessage());
    }

    @Test
    public void testReadInconsistentTexturesAcrossPolygons() {
        String content = """
                v 0 0 0
                v 1 0 0
                v 0 1 0
                vt 0 0
                vt 1 0
                vt 0 1
                f 1/1 2/2 3/3
                f 1 2 3
                """;
        ObjReaderException exception = Assertions.assertThrows(
                ObjReaderException.class,
                () -> ObjReader.read(content)
        );
        Assertions.assertEquals(
                "Error parsing OBJ file on line: 8. Inconsistent texture vertex presence across polygons.",
                exception.getMessage()
        );
    }

    @Test
    public void testReadWithInlineComments() {
        String content = """
                v 0 0 0 # first
                v 1 0 0 # second
                v 0 1 0 # third
                f 1 2 3 # triangle
                """;
        Model model = ObjReader.read(content);
        Assertions.assertEquals(3, model.vertices.size());
        Assertions.assertEquals(1, model.polygons.size());
    }
}