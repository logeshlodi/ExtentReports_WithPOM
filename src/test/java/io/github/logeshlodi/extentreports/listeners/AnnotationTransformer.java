package io.github.logeshlodi.extentreports.listeners;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;
import org.testng.internal.annotations.DisabledRetryAnalyzer;

/**
 * Gives every @Test the RetryAnalyzer, so no test has to write {@code retryAnalyzer = RetryAnalyzer.class}.
 *
 * <p>An IAnnotationTransformer runs before TestNG reads the tests, so it cannot be added with
 * {@code @Listeners}. It is registered in the suites/*.xml files and, for {@code mvn test},
 * in the surefire configuration of pom.xml. A test that sets its own retryAnalyzer keeps it.
 */
public class AnnotationTransformer implements IAnnotationTransformer {

    @Override
    @SuppressWarnings("rawtypes")
    public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
        Class<?> currentAnalyzer = annotation.getRetryAnalyzerClass();
        if (currentAnalyzer == null || currentAnalyzer == DisabledRetryAnalyzer.class) {
            annotation.setRetryAnalyzer(RetryAnalyzer.class);
        }
    }
}
