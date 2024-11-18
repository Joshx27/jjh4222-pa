package com.example;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

class CFGGeneratorTest {

    @Test
    void testIfStatements() throws Exception {
        String classPath = "target/classes/com/example/Test_IF.class";
        String outputFilePath = "cfg_output.txt";

        File outputFile = new File(outputFilePath);
        if (outputFile.exists()) {
            outputFile.delete();
        }

        String[] args = { classPath };
        CFGGenerator.main(args);

        String actualOutput = new String(Files.readAllBytes(outputFile.toPath()));

        String expectedOutput = """
                CFG:
                0 => 2 1
                1 => 3
                2 => 3
                3 =>

                DOMINATORS:
                0 => 0
                1 => 0, 1
                2 => 0, 2
                3 => 0, 3
                """;

        String normalizedExpected = expectedOutput.trim().replace("\r\n", "\n").stripTrailing();
        String normalizedActual = actualOutput.trim().replace("\r\n", "\n").stripTrailing();

        assertEquals(normalizedExpected, normalizedActual, "The actual output does not match the expected output.");
    }

    @Test
    void testLoops() throws Exception {
        String classPath = "target/classes/com/example/Test_LOOP.class";
        String outputFilePath = "cfg_output.txt";

        File outputFile = new File(outputFilePath);
        if (outputFile.exists()) {
            outputFile.delete();
        }

        String[] args = { classPath };
        CFGGenerator.main(args);

        String actualOutput = new String(Files.readAllBytes(outputFile.toPath()));

        String expectedOutput = """
                CFG:
                0 => 1
                1 => 7 2
                2 => 4 3
                3 => 6
                4 => 6 5
                5 => 6
                6 => 1
                7 =>

                DOMINATORS:
                0 => 0
                1 => 0, 1
                2 => 0, 1, 2
                3 => 0, 1, 2, 3
                4 => 0, 1, 2, 4
                5 => 0, 1, 2, 4, 5
                6 => 0, 1, 2, 6
                7 => 0, 1, 7
                """;

        String normalizedExpected = expectedOutput.trim().replace("\r\n", "\n").stripTrailing();
        String normalizedActual = actualOutput.trim().replace("\r\n", "\n").stripTrailing();

        assertEquals(normalizedExpected, normalizedActual, "The actual output does not match the expected output.");
    }

    @Test
    void testSwitchStatements() throws Exception {
        String classPath = "target/classes/com/example/Test_SWITCH.class";
        String outputFilePath = "cfg_output.txt";

        File outputFile = new File(outputFilePath);
        if (outputFile.exists()) {
            outputFile.delete();
        }

        String[] args = { classPath };
        CFGGenerator.main(args);

        String actualOutput = new String(Files.readAllBytes(outputFile.toPath()));

        String expectedOutput = """
                CFG:
                0 => 1 2 3 4 5
                1 => 6
                2 => 6
                3 => 6
                4 => 6
                5 => 6
                6 =>

                DOMINATORS:
                0 => 0
                1 => 0, 1
                2 => 0, 2
                3 => 0, 3
                4 => 0, 4
                5 => 0, 5
                6 => 0, 6
                """;

        String normalizedExpected = expectedOutput.trim().replace("\r\n", "\n").stripTrailing();
        String normalizedActual = actualOutput.trim().replace("\r\n", "\n").stripTrailing();

        assertEquals(normalizedExpected, normalizedActual, "The actual output does not match the expected output.");
    }
}
