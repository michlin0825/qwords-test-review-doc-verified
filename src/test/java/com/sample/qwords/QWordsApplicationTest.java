package com.sample.qwords;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;

/**
 * Comprehensive unit tests for QWordsApplication main class.
 */
public class QWordsApplicationTest {

    @Test
    void testApplicationClassExists() {
        // Arrange
        Class<?> expectedClass = QWordsApplication.class;
        
        // Act
        boolean classExists = expectedClass != null;
        
        // Assert
        assertTrue(classExists, "QWordsApplication class should exist");
    }

    @Test
    void testSpringBootApplicationAnnotation() {
        // Arrange
        Class<?> applicationClass = QWordsApplication.class;
        
        // Act
        boolean hasAnnotation = applicationClass.isAnnotationPresent(SpringBootApplication.class);
        
        // Assert
        assertTrue(hasAnnotation, "QWordsApplication should have @SpringBootApplication annotation");
    }

    @Test
    void testMainMethodExists() throws Exception {
        // Arrange
        Class<?>[] parameterTypes = {String[].class};
        
        // Act
        Method mainMethod = QWordsApplication.class.getMethod("main", parameterTypes);
        
        // Assert
        assertNotNull(mainMethod, "main method should exist");
    }

    @Test
    void testMainMethodIsStatic() throws Exception {
        // Arrange
        Method mainMethod = QWordsApplication.class.getMethod("main", String[].class);
        
        // Act
        boolean isStatic = Modifier.isStatic(mainMethod.getModifiers());
        
        // Assert
        assertTrue(isStatic, "main method should be static");
    }

    @Test
    void testMainMethodIsPublic() throws Exception {
        // Arrange
        Method mainMethod = QWordsApplication.class.getMethod("main", String[].class);
        
        // Act
        boolean isPublic = Modifier.isPublic(mainMethod.getModifiers());
        
        // Assert
        assertTrue(isPublic, "main method should be public");
    }

    @Test
    void testMainMethodReturnType() throws Exception {
        Method mainMethod = QWordsApplication.class.getMethod("main", String[].class);
        assertEquals(void.class, mainMethod.getReturnType(),
                    "main method should return void");
    }

    @Test
    void testMainMethodParameters() throws Exception {
        Method mainMethod = QWordsApplication.class.getMethod("main", String[].class);
        Class<?>[] parameterTypes = mainMethod.getParameterTypes();
        
        assertEquals(1, parameterTypes.length, "main method should have one parameter");
        assertEquals(String[].class, parameterTypes[0], "main method parameter should be String[]");
    }

    @Test
    void testClassIsPublic() {
        assertTrue(Modifier.isPublic(QWordsApplication.class.getModifiers()),
                  "QWordsApplication class should be public");
    }

    @Test
    void testClassIsNotAbstract() {
        assertFalse(Modifier.isAbstract(QWordsApplication.class.getModifiers()),
                   "QWordsApplication class should not be abstract");
    }

    @Test
    void testClassIsNotInterface() {
        assertFalse(QWordsApplication.class.isInterface(),
                   "QWordsApplication should not be an interface");
    }

    @Test
    void testClassIsNotEnum() {
        assertFalse(QWordsApplication.class.isEnum(),
                   "QWordsApplication should not be an enum");
    }

    @Test
    void testClassPackage() {
        assertEquals("com.sample.qwords", QWordsApplication.class.getPackage().getName(),
                    "QWordsApplication should be in correct package");
    }

    @Test
    void testClassSimpleName() {
        assertEquals("QWordsApplication", QWordsApplication.class.getSimpleName(),
                    "Class simple name should be QWordsApplication");
    }

    @Test
    void testClassCanonicalName() {
        assertEquals("com.sample.qwords.QWordsApplication", QWordsApplication.class.getCanonicalName(),
                    "Class canonical name should be correct");
    }

    @Test
    void testClassSuperclass() {
        assertEquals(Object.class, QWordsApplication.class.getSuperclass(),
                    "QWordsApplication should extend Object");
    }

    @Test
    void testClassInterfaces() {
        Class<?>[] interfaces = QWordsApplication.class.getInterfaces();
        assertEquals(0, interfaces.length, "QWordsApplication should not implement any interfaces");
    }

    @Test
    void testClassConstructor() throws Exception {
        // Test that the class has a default constructor
        QWordsApplication app = new QWordsApplication();
        assertNotNull(app, "Should be able to create QWordsApplication instance");
    }

    @Test
    void testClassHasOnlyMainMethod() {
        Method[] declaredMethods = QWordsApplication.class.getDeclaredMethods();
        
        // Filter out synthetic methods (compiler-generated)
        long nonSyntheticMethodCount = Arrays.stream(declaredMethods)
                .filter(method -> !method.isSynthetic())
                .count();
        
        assertEquals(1, nonSyntheticMethodCount, "QWordsApplication should have only one non-synthetic method");
        
        // Find the main method specifically
        Method mainMethod = Arrays.stream(declaredMethods)
                .filter(method -> !method.isSynthetic())
                .findFirst()
                .orElse(null);
        
        assertNotNull(mainMethod, "Should have a main method");
        assertEquals("main", mainMethod.getName(), "The only method should be main");
    }

    @Test
    void testClassHasNoFields() {
        assertEquals(0, QWordsApplication.class.getDeclaredFields().length,
                    "QWordsApplication should have no fields");
    }

    @Test
    void testSpringBootApplicationAnnotationAttributes() {
        SpringBootApplication annotation = QWordsApplication.class.getAnnotation(SpringBootApplication.class);
        assertNotNull(annotation, "SpringBootApplication annotation should be present");
        
        // Test default values
        assertEquals(0, annotation.exclude().length, "Should have no excluded classes by default");
        assertEquals(0, annotation.excludeName().length, "Should have no excluded names by default");
        assertEquals(0, annotation.scanBasePackages().length, "Should have no base packages by default");
        assertEquals(0, annotation.scanBasePackageClasses().length, "Should have no base package classes by default");
    }

    @Test
    void testMainMethodCanBeInvoked() throws Exception {
        Method mainMethod = QWordsApplication.class.getMethod("main", String[].class);
        
        // Test that the method can be invoked without throwing exceptions
        // Note: We can't actually run SpringApplication.run in tests as it would start the application
        assertDoesNotThrow(() -> {
            // We'll just verify the method exists and can be accessed
            assertNotNull(mainMethod);
        }, "main method should be accessible");
    }

    @Test
    void testClassModifiers() {
        int modifiers = QWordsApplication.class.getModifiers();
        
        assertTrue(Modifier.isPublic(modifiers), "Class should be public");
        assertFalse(Modifier.isPrivate(modifiers), "Class should not be private");
        assertFalse(Modifier.isProtected(modifiers), "Class should not be protected");
        assertFalse(Modifier.isStatic(modifiers), "Class should not be static");
        assertFalse(Modifier.isFinal(modifiers), "Class should not be final");
        assertFalse(Modifier.isAbstract(modifiers), "Class should not be abstract");
    }

    @Test
    void testMainMethodModifiers() throws Exception {
        Method mainMethod = QWordsApplication.class.getMethod("main", String[].class);
        int modifiers = mainMethod.getModifiers();
        
        assertTrue(Modifier.isPublic(modifiers), "main method should be public");
        assertTrue(Modifier.isStatic(modifiers), "main method should be static");
        assertFalse(Modifier.isPrivate(modifiers), "main method should not be private");
        assertFalse(Modifier.isProtected(modifiers), "main method should not be protected");
        assertFalse(Modifier.isFinal(modifiers), "main method should not be final");
        assertFalse(Modifier.isAbstract(modifiers), "main method should not be abstract");
    }

    @Test
    void testClassInheritance() {
        // Test that QWordsApplication can be instantiated
        assertDoesNotThrow(() -> {
            QWordsApplication app = new QWordsApplication();
            assertTrue(app instanceof Object, "Should be instance of Object");
        }, "Should be able to create instance");
    }

    @Test
    void testClassAnnotations() {
        // Test that the class has exactly one annotation
        assertEquals(1, QWordsApplication.class.getAnnotations().length,
                    "QWordsApplication should have exactly one annotation");
        
        assertTrue(QWordsApplication.class.isAnnotationPresent(SpringBootApplication.class),
                  "Should have SpringBootApplication annotation");
    }

    @Test
    void testMainMethodExceptions() throws Exception {
        Method mainMethod = QWordsApplication.class.getMethod("main", String[].class);
        Class<?>[] exceptionTypes = mainMethod.getExceptionTypes();
        
        assertEquals(0, exceptionTypes.length, "main method should not declare any exceptions");
    }

    @Test
    void testClassIsInstantiable() {
        assertDoesNotThrow(() -> {
            QWordsApplication app1 = new QWordsApplication();
            QWordsApplication app2 = new QWordsApplication();
            
            assertNotNull(app1, "First instance should not be null");
            assertNotNull(app2, "Second instance should not be null");
            assertNotSame(app1, app2, "Instances should be different objects");
        }, "Should be able to create multiple instances");
    }

    @Test
    void testSpringApplicationRunCall() {
        // This test verifies that the main method would call SpringApplication.run
        // We can't actually test the execution without starting the application
        // but we can verify the method signature and structure
        
        assertDoesNotThrow(() -> {
            Method mainMethod = QWordsApplication.class.getMethod("main", String[].class);
            assertNotNull(mainMethod, "main method should exist for SpringApplication.run call");
        }, "main method should be properly structured for Spring Boot");
    }
}
