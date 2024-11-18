package com.agent.hw2.agent;

import org.objectweb.asm.*;
import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.security.ProtectionDomain;
import java.util.HashMap;
import java.util.Map;
import java.io.FileWriter;
import java.io.IOException;

public class Transformer implements ClassFileTransformer {

    public static final Map<String, Integer> methodCallCounts = new HashMap<>();

    @Override
    public byte[] transform(ClassLoader loader, String className, Class<?> classBeingRedefined,
            ProtectionDomain protectionDomain, byte[] classfileBuffer) {
        try {
            // Transform only classes containing "Input" in their name
            if (className.contains("Input")) {
                System.out.println("Transforming class: " + className);
                ClassReader cr = new ClassReader(classfileBuffer);
                ClassWriter cw = new ClassWriter(cr, ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);

                ClassVisitor cv = new ClassVisitor(Opcodes.ASM9, cw) {
                    @Override
                    public MethodVisitor visitMethod(int access, String name, String descriptor, String signature,
                            String[] exceptions) {
                        MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);
                        return new MethodVisitor(Opcodes.ASM9, mv) {
                            @Override
                            public void visitCode() {
                                final String currentMethodName = className + "." + name;
                                // Increment the method call count
                                methodCallCounts.put(currentMethodName,
                                        methodCallCounts.getOrDefault(currentMethodName, 0) + 1);
                                super.visitCode();
                            }
                        };
                    }
                };

                cr.accept(cv, 0);
                return cw.toByteArray();
            }
        } catch (Exception e) {
            System.out.println("Error: Unable to transform " + e.getMessage());
            e.printStackTrace();
        }
        return classfileBuffer;
    }

    public static void writeToOutputFile() throws IOException {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> entry : methodCallCounts.entrySet()) {
            sb.append(entry.getKey()).append(" ").append(entry.getValue()).append("\n");
        }
        String outputFilePath = "output.txt";
        try (FileWriter writer = new FileWriter(outputFilePath)) {
            writer.write(sb.toString());
        }
    }

    static {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                writeToOutputFile(); // Write the counts to the output file on shutdown
            } catch (Exception e) {
                System.out.println("Error creating output file");
                e.printStackTrace();
            }
        }));
    }
}
