package com.errday.junit.chapter1.part2.assumptions;

import com.errday.junit.chapter1.part2.assumptions.environment.JavaSpecification;
import com.errday.junit.chapter1.part2.assumptions.environment.OperationSystem;
import com.errday.junit.chapter1.part2.assumptions.environment.TestEnvironment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.junit.jupiter.api.Assumptions.assumingThat;

public class AssumptionsTest {
    private static String EXPECTED_JAVA_VERSION = "21";
    private static TestEnvironment environment = new TestEnvironment(
            new JavaSpecification(System.getProperty("java.vm.specification.version")),
            new OperationSystem(System.getProperty("os.name"), System.getProperty("os.arch"))
    );

    private SUT systemUnderTest = new SUT();

    /**
     * OS 환경이 Windows라는 가정을 만족하지 않을 경우 테스트가 실행되지 않는다.
     */
    @BeforeEach
    void setUp() {
        assumeTrue(environment.isWindows());
    }

    /**
     * Java 버전이 예상한 버전과 일치하는 경우 테스트가 실행된다.
     */
    @Test
    void noJobToRun() {
        assumingThat(
                () -> environment.getJavaVersion().equals(EXPECTED_JAVA_VERSION),
                () -> assertFalse(systemUnderTest.hasJobToRun())
        );
    }

    /**
     * 아키텍처가 amd64인 경우 테스트가 실행된다.
     */
    @Test
    void jobToRun() {
        assumeTrue(environment.isAmd64Architecture());
        systemUnderTest.run(new Job());

        assertTrue(systemUnderTest.hasJobToRun());
    }
}
