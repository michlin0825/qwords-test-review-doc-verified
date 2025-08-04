package com.sample.qwords.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.springframework.ui.Model;

/**
 * Comprehensive unit tests for HomeController using AAA pattern.
 */
public class HomeControllerTest {

    private HomeController homeController;
    private Model model;

    @BeforeEach
    void setUp() {
        homeController = new HomeController();
        model = mock(Model.class);
    }

    @Test
    void testControllerInstantiation() {
        // Arrange
        HomeController controller = homeController;
        
        // Act
        boolean isNotNull = controller != null;
        
        // Assert
        assertTrue(isNotNull, "HomeController should be instantiated");
    }

    @Test
    void testIndexReturnsCorrectViewName() {
        // Arrange
        String expectedViewName = "home";
        
        // Act
        String actualViewName = homeController.index(model);
        
        // Assert
        assertEquals(expectedViewName, actualViewName, "index method should return 'home' view name");
    }

    @Test
    void testIndexWithNullModel() {
        // Arrange
        Model nullModel = null;
        String expectedViewName = "home";
        
        // Act
        String actualViewName = homeController.index(nullModel);
        
        // Assert
        assertEquals(expectedViewName, actualViewName, "index method should return 'home' even with null model");
    }

    @Test
    void testIndexWithMockModel() {
        // Arrange
        String expectedViewName = "home";
        
        // Act
        String actualViewName = homeController.index(model);
        
        // Assert
        assertEquals(expectedViewName, actualViewName, "index method should return 'home' with mock model");
        verifyNoInteractions(model);
    }

    @Test
    void testControllerAnnotation() {
        // Arrange
        Class<?> controllerClass = homeController.getClass();
        
        // Act
        boolean hasControllerAnnotation = controllerClass.isAnnotationPresent(
                org.springframework.stereotype.Controller.class);
        
        // Assert
        assertTrue(hasControllerAnnotation, "HomeController should have @Controller annotation");
    }

    @Test
    void testIndexMethodExists() throws Exception {
        // Arrange
        Class<?>[] parameterTypes = {Model.class};
        
        // Act
        java.lang.reflect.Method indexMethod = HomeController.class.getMethod("index", parameterTypes);
        Class<?> returnType = indexMethod.getReturnType();
        
        // Assert
        assertNotNull(indexMethod, "index method should exist");
        assertEquals(String.class, returnType, "index method should return String");
    }

    @Test
    void testGetMappingAnnotation() throws Exception {
        // Arrange
        java.lang.reflect.Method indexMethod = HomeController.class.getMethod("index", Model.class);
        
        // Act
        boolean hasGetMapping = indexMethod.isAnnotationPresent(
                org.springframework.web.bind.annotation.GetMapping.class);
        org.springframework.web.bind.annotation.GetMapping getMapping = 
            indexMethod.getAnnotation(org.springframework.web.bind.annotation.GetMapping.class);
        String[] paths = getMapping.value();
        
        // Assert
        assertTrue(hasGetMapping, "index method should have @GetMapping annotation");
        assertEquals(1, paths.length, "GetMapping should have one path");
        assertEquals("/", paths[0], "GetMapping should map to root path");
    }

    @Test
    void testMultipleIndexCalls() {
        // Arrange
        String expectedResult = "home";
        
        // Act
        String result1 = homeController.index(model);
        String result2 = homeController.index(model);
        String result3 = homeController.index(model);
        
        // Assert
        assertEquals(expectedResult, result1, "First call should return 'home'");
        assertEquals(expectedResult, result2, "Second call should return 'home'");
        assertEquals(expectedResult, result3, "Third call should return 'home'");
        assertEquals(result1, result2, "Multiple calls should return same result");
        assertEquals(result2, result3, "Multiple calls should return same result");
    }

    @Test
    void testControllerStatelessness() {
        // Arrange
        HomeController controller1 = new HomeController();
        HomeController controller2 = new HomeController();
        
        // Act
        String result1 = controller1.index(model);
        String result2 = controller2.index(model);
        
        // Assert
        assertEquals(result1, result2, "Different controller instances should behave the same");
    }

    @Test
    void testModelParameterHandling() {
        // Arrange
        Model realModel = mock(Model.class);
        String expectedResult = "home";
        
        // Act
        String result = homeController.index(realModel);
        
        // Assert
        assertEquals(expectedResult, result, "Should work with any Model implementation");
        verifyNoInteractions(realModel);
    }

    @Test
    void testMethodVisibility() throws Exception {
        // Arrange
        java.lang.reflect.Method indexMethod = HomeController.class.getMethod("index", Model.class);
        
        // Act
        boolean isPublic = java.lang.reflect.Modifier.isPublic(indexMethod.getModifiers());
        
        // Assert
        assertTrue(isPublic, "index method should be public");
    }

    @Test
    void testClassStructure() {
        // Arrange
        Class<?> controllerClass = homeController.getClass();
        String expectedSimpleName = "HomeController";
        String expectedFullName = "com.sample.qwords.controller.HomeController";
        
        // Act
        String actualSimpleName = controllerClass.getSimpleName();
        String actualFullName = controllerClass.getName();
        boolean isAbstract = java.lang.reflect.Modifier.isAbstract(controllerClass.getModifiers());
        
        // Assert
        assertEquals(expectedSimpleName, actualSimpleName);
        assertEquals(expectedFullName, actualFullName);
        assertFalse(isAbstract, "HomeController should not be abstract");
    }

    @Test
    void testControllerPackage() {
        // Arrange
        String expectedPackage = "com.sample.qwords.controller";
        
        // Act
        String actualPackage = homeController.getClass().getPackage().getName();
        
        // Assert
        assertEquals(expectedPackage, actualPackage, "HomeController should be in correct package");
    }

    @Test
    void testNoFieldsInController() {
        // Arrange
        int expectedFieldCount = 0;
        
        // Act
        java.lang.reflect.Field[] fields = homeController.getClass().getDeclaredFields();
        int actualFieldCount = fields.length;
        
        // Assert
        assertEquals(expectedFieldCount, actualFieldCount, "HomeController should not have any fields (stateless)");
    }

    @Test
    void testSinglePublicMethod() {
        // Arrange
        long expectedPublicMethodCount = 1;
        
        // Act
        java.lang.reflect.Method[] publicMethods = homeController.getClass().getDeclaredMethods();
        long actualPublicMethodCount = java.util.Arrays.stream(publicMethods)
                .filter(method -> java.lang.reflect.Modifier.isPublic(method.getModifiers()))
                .count();
        
        // Assert
        assertEquals(expectedPublicMethodCount, actualPublicMethodCount, 
                    "HomeController should have exactly one public method");
    }

    @Test
    void testControllerInheritance() {
        // Arrange
        Class<?> expectedSuperclass = Object.class;
        
        // Act
        Class<?> actualSuperclass = homeController.getClass().getSuperclass();
        
        // Assert
        assertEquals(expectedSuperclass, actualSuperclass, "HomeController should extend Object directly");
    }

    @Test
    void testControllerInterfaces() {
        // Arrange
        int expectedInterfaceCount = 0;
        
        // Act
        Class<?>[] interfaces = homeController.getClass().getInterfaces();
        int actualInterfaceCount = interfaces.length;
        
        // Assert
        assertEquals(expectedInterfaceCount, actualInterfaceCount, 
                    "HomeController should not implement any interfaces");
    }
}
