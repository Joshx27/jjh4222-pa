package com.agent.hw2.agent;

import java.lang.instrument.Instrumentation;

public class AgentMain {
    public static void premain(String agentArgs, Instrumentation inst) {
        System.out.println("The agent is now undercover.");
        inst.addTransformer(new Transformer());
    }
}
