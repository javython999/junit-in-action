package com.errday.junit.chapter1.part2.assumptions.environment;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class TestEnvironment {
    private JavaSpecification javaSpecification;
    private OperationSystem operationSystem;

    public boolean isWindows() {
        return operationSystem.getName().contains("Windows");
    }

    public boolean isAmd64Architecture() {
        return "amd64".equals(operationSystem.getArchitecture());
    }

    public String getJavaVersion() {
        return javaSpecification.getVersion();
    }
}
