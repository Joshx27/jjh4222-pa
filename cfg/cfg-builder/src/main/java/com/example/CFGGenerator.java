package com.example;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class CFGGenerator {
    private static class BasicBlock {
        int id;
        List<AbstractInsnNode> instructions = new ArrayList<>();
        List<BasicBlock> successors = new ArrayList<>();
        Set<BasicBlock> predecessors = new HashSet<>();

        BasicBlock(int id) {
            this.id = id;
        }

        void addInstruction(AbstractInsnNode insn) {
            instructions.add(insn);
        }

        void addSuccessor(BasicBlock bb) {
            if (bb != null && bb != this && !successors.contains(bb)) {
                successors.add(bb);
                bb.predecessors.add(this);
            }
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append(id).append(" => ");
            for (BasicBlock succ : successors) {
                sb.append(succ.id).append(" ");
            }
            return sb.toString().trim();
        }
    }

    private List<BasicBlock> basicBlocks = new ArrayList<>();
    private Map<AbstractInsnNode, BasicBlock> instructionToBlock = new HashMap<>();

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("Usage: java -jar target/simple-test-1.0-SNAPSHOT.jar <classPath>");
            return;
        }

        String classPath = args[0];

        String outputFilePath = "cfg_output.txt";

        FileInputStream fis = new FileInputStream(classPath);
        ClassReader reader = new ClassReader(fis);

        CFGGenerator generator = new CFGGenerator();

        reader.accept(new ClassNode(Opcodes.ASM9) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String descriptor, String signature,
                    String[] exceptions) {
                if (name.equals("main")) {
                    return new MethodNode(Opcodes.ASM9) {
                        @Override
                        public void visitEnd() {
                            generator.buildCFG((MethodNode) this);
                        }
                    };
                }
                return null;
            }
        }, 0);

        generator.writeCFGWithDominators(outputFilePath);
        System.out.println("CFG and Dominators written to " + outputFilePath);
    }

    public void buildCFG(MethodNode methodNode) {
        Set<AbstractInsnNode> leaders = new HashSet<>();
        leaders.add(methodNode.instructions.getFirst());

        Set<BasicBlock> createdBlocks = new HashSet<>();

        for (AbstractInsnNode insn : methodNode.instructions) {
            if (insn instanceof JumpInsnNode) {
                JumpInsnNode jumpInsn = (JumpInsnNode) insn;
                leaders.add(jumpInsn.label);
                leaders.add(insn.getNext());
            } else if (insn instanceof LookupSwitchInsnNode) {
                LookupSwitchInsnNode switchInsn = (LookupSwitchInsnNode) insn;
                for (LabelNode label : switchInsn.labels) {
                    leaders.add(label);
                }
                leaders.add(switchInsn.dflt);
            } else if (insn instanceof TableSwitchInsnNode) {
                TableSwitchInsnNode switchInsn = (TableSwitchInsnNode) insn;
                for (LabelNode label : switchInsn.labels) {
                    leaders.add(label);
                }
                leaders.add(switchInsn.dflt);
            }
        }

        int id = 0;
        BasicBlock currentBB = null;
        for (AbstractInsnNode insn : methodNode.instructions) {
            if (leaders.contains(insn) && !createdBlocks.contains(instructionToBlock.get(insn))) {
                currentBB = new BasicBlock(id++);
                basicBlocks.add(currentBB);
                createdBlocks.add(currentBB);
            }
            if (currentBB != null) {
                currentBB.addInstruction(insn);
                instructionToBlock.put(insn, currentBB);
            }
        }

        for (AbstractInsnNode insn : methodNode.instructions) {
            BasicBlock bb = instructionToBlock.get(insn);
            if (insn instanceof JumpInsnNode) {
                JumpInsnNode jumpInsn = (JumpInsnNode) insn;
                BasicBlock targetBB = instructionToBlock.get(jumpInsn.label);
                bb.addSuccessor(targetBB);
                if (insn.getOpcode() != Opcodes.GOTO && insn.getNext() != null) {
                    BasicBlock nextBB = instructionToBlock.get(insn.getNext());
                    bb.addSuccessor(nextBB);
                }
            } else if (insn instanceof LookupSwitchInsnNode) {
                LookupSwitchInsnNode switchInsn = (LookupSwitchInsnNode) insn;
                for (LabelNode label : switchInsn.labels) {
                    bb.addSuccessor(instructionToBlock.get(label));
                }
                bb.addSuccessor(instructionToBlock.get(switchInsn.dflt));
            } else if (insn instanceof TableSwitchInsnNode) {
                TableSwitchInsnNode switchInsn = (TableSwitchInsnNode) insn;
                for (LabelNode label : switchInsn.labels) {
                    bb.addSuccessor(instructionToBlock.get(label));
                }
                bb.addSuccessor(instructionToBlock.get(switchInsn.dflt));
            } else if (insn.getNext() != null) {
                BasicBlock nextBB = instructionToBlock.get(insn.getNext());
                if (nextBB != null && bb != nextBB) {
                    bb.addSuccessor(nextBB);
                }
            }
        }
    }

    private Map<BasicBlock, Set<BasicBlock>> computeDominators() {
        Map<BasicBlock, Set<BasicBlock>> dominators = new HashMap<>();
        Set<BasicBlock> allBlocks = new HashSet<>(basicBlocks);

        for (BasicBlock bb : basicBlocks) {
            dominators.put(bb, new HashSet<>(allBlocks));
        }

        dominators.get(basicBlocks.get(0)).clear();
        dominators.get(basicBlocks.get(0)).add(basicBlocks.get(0));

        boolean changed;
        do {
            changed = false;
            for (BasicBlock bb : basicBlocks) {
                if (bb == basicBlocks.get(0))
                    continue;

                Set<BasicBlock> newDominators = new HashSet<>(allBlocks);
                for (BasicBlock pred : bb.predecessors) {
                    newDominators.retainAll(dominators.get(pred));
                }
                newDominators.add(bb);

                if (!newDominators.equals(dominators.get(bb))) {
                    dominators.put(bb, newDominators);
                    changed = true;
                }
            }
        } while (changed);

        return dominators;
    }

    private void writeCFGWithDominators(String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            Map<BasicBlock, Set<BasicBlock>> dominators = computeDominators();

            writer.write("CFG:\n");
            for (BasicBlock bb : basicBlocks) {
                writer.write(bb.toString());
                writer.write(System.lineSeparator());
            }

            writer.write("\nDOMINATORS:\n");

            for (BasicBlock bb : basicBlocks) {
                writer.write(bb.id + " => ");
                List<Integer> domIds = new ArrayList<>();
                for (BasicBlock dom : dominators.get(bb)) {
                    domIds.add(dom.id);
                }
                domIds.sort(Integer::compareTo);
                writer.write(domIds.toString().replace("[", "").replace("]", "").replace(", ", ", "));
                writer.write(System.lineSeparator());
            }
        } catch (IOException e) {
            System.err.println("Error writing CFG and dominators to file: " + e.getMessage());
        }
    }

    public void generate(String classPath, String outputFilePath) {
        throw new UnsupportedOperationException("Unimplemented method 'generate'");
    }
}
