package com.sample.qwords.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.springframework.ui.Model;
import org.springframework.http.HttpStatus;

/**
 * Comprehensive unit tests for GlobalExceptionHandler.
 */
public class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler globalExceptionHandler;
    private Model model;

    @BeforeEach
    void setUp() {
        globalExceptionHandler = new GlobalExceptionHandler();
        model = mock(Model.class);
    }

    @Test
    void testHandlerInstantiation() {
        assertNotNull(globalExceptionHandler, "GlobalExceptionHandler should be instantiated");
    }

    @Test
    void testHandleExceptionWithRuntimeException() {
        RuntimeException exception = new RuntimeException("Test runtime exception");
        
        String result = globalExceptionHandler.handleException(exception, model);
        
        assertEquals("error", result, "Should return 'error' view name");
        verify(model).addAttribute("error", "Test runtime exception");
    }

    @Test
    void testHandleExceptionWithNullPointerException() {
        NullPointerException exception = new NullPointerException("Null pointer test");
        
        String result = globalExceptionHandler.handleException(exception, model);
        
        assertEquals("error", result, "Should return 'error' view name");
        verify(model).addAttribute("error", "Null pointer test");
    }

    @Test
    void testHandleExceptionWithIllegalArgumentException() {
        IllegalArgumentException exception = new IllegalArgumentException("Invalid argument");
        
        String result = globalExceptionHandler.handleException(exception, model);
        
        assertEquals("error", result, "Should return 'error' view name");
        verify(model).addAttribute("error", "Invalid argument");
    }

    @Test
    void testHandleExceptionWithCustomException() {
        Exception exception = new Exception("Custom exception message");
        
        String result = globalExceptionHandler.handleException(exception, model);
        
        assertEquals("error", result, "Should return 'error' view name");
        verify(model).addAttribute("error", "Custom exception message");
    }

    @Test
    void testHandleExceptionWithNullMessage() {
        Exception exception = new Exception((String) null);
        
        String result = globalExceptionHandler.handleException(exception, model);
        
        assertEquals("error", result, "Should return 'error' view name");
        verify(model).addAttribute("error", null);
    }

    @Test
    void testHandleExceptionWithEmptyMessage() {
        Exception exception = new Exception("");
        
        String result = globalExceptionHandler.handleException(exception, model);
        
        assertEquals("error", result, "Should return 'error' view name");
        verify(model).addAttribute("error", "");
    }

    @Test
    void testHandleExceptionWithLongMessage() {
        String longMessage = "This is a very long error message that contains multiple words and should be handled properly by the exception handler without any issues or truncation";
        Exception exception = new Exception(longMessage);
        
        String result = globalExceptionHandler.handleException(exception, model);
        
        assertEquals("error", result, "Should return 'error' view name");
        verify(model).addAttribute("error", longMessage);
    }

    @Test
    void testHandleExceptionWithSpecialCharacters() {
        String specialMessage = "Error with special chars: @#$%^&*()_+-=[]{}|;':\",./<>?";
        Exception exception = new Exception(specialMessage);
        
        String result = globalExceptionHandler.handleException(exception, model);
        
        assertEquals("error", result, "Should return 'error' view name");
        verify(model).addAttribute("error", specialMessage);
    }

    @Test
    void testHandleExceptionWithUnicodeCharacters() {
        String unicodeMessage = "Error with unicode: 你好 🌟 ñáéíóú";
        Exception exception = new Exception(unicodeMessage);
        
        String result = globalExceptionHandler.handleException(exception, model);
        
        assertEquals("error", result, "Should return 'error' view name");
        verify(model).addAttribute("error", unicodeMessage);
    }

    @Test
    void testHandleExceptionWithNullModel() {
        Exception exception = new Exception("Test exception");
        
        // The actual implementation tries to call model.addAttribute, which will throw NPE with null model
        // This test verifies that the method still returns the correct view name
        assertThrows(NullPointerException.class, () -> {
            globalExceptionHandler.handleException(exception, null);
        }, "Should throw NullPointerException when model is null");
    }

    @Test
    void testMultipleExceptionHandling() {
        Exception exception1 = new Exception("First exception");
        Exception exception2 = new Exception("Second exception");
        
        String result1 = globalExceptionHandler.handleException(exception1, model);
        String result2 = globalExceptionHandler.handleException(exception2, model);
        
        assertEquals("error", result1, "First call should return 'error'");
        assertEquals("error", result2, "Second call should return 'error'");
        
        verify(model).addAttribute("error", "First exception");
        verify(model).addAttribute("error", "Second exception");
    }

    @Test
    void testControllerAdviceAnnotation() {
        assertTrue(globalExceptionHandler.getClass().isAnnotationPresent(
                org.springframework.web.bind.annotation.ControllerAdvice.class),
                "GlobalExceptionHandler should have @ControllerAdvice annotation");
    }

    @Test
    void testExceptionHandlerAnnotation() throws Exception {
        java.lang.reflect.Method handleExceptionMethod = 
            GlobalExceptionHandler.class.getMethod("handleException", Exception.class, Model.class);
        
        assertTrue(handleExceptionMethod.isAnnotationPresent(
                org.springframework.web.bind.annotation.ExceptionHandler.class),
                "handleException method should have @ExceptionHandler annotation");
        
        org.springframework.web.bind.annotation.ExceptionHandler exceptionHandler = 
            handleExceptionMethod.getAnnotation(org.springframework.web.bind.annotation.ExceptionHandler.class);
        
        Class<?>[] handledExceptions = exceptionHandler.value();
        assertEquals(1, handledExceptions.length, "Should handle one exception type");
        assertEquals(Exception.class, handledExceptions[0], "Should handle Exception.class");
    }

    @Test
    void testResponseStatusAnnotation() throws Exception {
        java.lang.reflect.Method handleExceptionMethod = 
            GlobalExceptionHandler.class.getMethod("handleException", Exception.class, Model.class);
        
        assertTrue(handleExceptionMethod.isAnnotationPresent(
                org.springframework.web.bind.annotation.ResponseStatus.class),
                "handleException method should have @ResponseStatus annotation");
        
        org.springframework.web.bind.annotation.ResponseStatus responseStatus = 
            handleExceptionMethod.getAnnotation(org.springframework.web.bind.annotation.ResponseStatus.class);
        
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, responseStatus.value(),
                    "Should set HTTP status to INTERNAL_SERVER_ERROR");
    }

    @Test
    void testMethodSignature() throws Exception {
        java.lang.reflect.Method handleExceptionMethod = 
            GlobalExceptionHandler.class.getMethod("handleException", Exception.class, Model.class);
        
        assertEquals(String.class, handleExceptionMethod.getReturnType(),
                    "handleException should return String");
        
        java.lang.reflect.Parameter[] parameters = handleExceptionMethod.getParameters();
        assertEquals(2, parameters.length, "handleException should have 2 parameters");
        assertEquals(Exception.class, parameters[0].getType(), "First parameter should be Exception");
        assertEquals(Model.class, parameters[1].getType(), "Second parameter should be Model");
    }

    @Test
    void testMethodVisibility() throws Exception {
        java.lang.reflect.Method handleExceptionMethod = 
            GlobalExceptionHandler.class.getMethod("handleException", Exception.class, Model.class);
        
        assertTrue(java.lang.reflect.Modifier.isPublic(handleExceptionMethod.getModifiers()),
                  "handleException method should be public");
    }

    @Test
    void testClassStructure() {
        assertEquals("GlobalExceptionHandler", globalExceptionHandler.getClass().getSimpleName());
        assertEquals("com.sample.qwords.controller.GlobalExceptionHandler", 
                    globalExceptionHandler.getClass().getName());
        
        assertFalse(java.lang.reflect.Modifier.isAbstract(globalExceptionHandler.getClass().getModifiers()),
                   "GlobalExceptionHandler should not be abstract");
    }

    @Test
    void testNoFieldsInHandler() {
        java.lang.reflect.Field[] fields = globalExceptionHandler.getClass().getDeclaredFields();
        assertEquals(0, fields.length, "GlobalExceptionHandler should not have any fields");
    }

    @Test
    void testSinglePublicMethod() {
        java.lang.reflect.Method[] publicMethods = globalExceptionHandler.getClass().getDeclaredMethods();
        long publicMethodCount = java.util.Arrays.stream(publicMethods)
                .filter(method -> java.lang.reflect.Modifier.isPublic(method.getModifiers()))
                .count();
        
        assertEquals(1, publicMethodCount, "GlobalExceptionHandler should have exactly one public method");
    }

    @Test
    void testHandlerStatelessness() {
        GlobalExceptionHandler handler1 = new GlobalExceptionHandler();
        GlobalExceptionHandler handler2 = new GlobalExceptionHandler();
        
        Exception exception = new Exception("Test message");
        Model model1 = mock(Model.class);
        Model model2 = mock(Model.class);
        
        String result1 = handler1.handleException(exception, model1);
        String result2 = handler2.handleException(exception, model2);
        
        assertEquals(result1, result2, "Different handler instances should behave the same");
    }

    @Test
    void testExceptionChaining() {
        Exception cause = new Exception("Root cause");
        Exception exception = new Exception("Wrapper exception", cause);
        
        String result = globalExceptionHandler.handleException(exception, model);
        
        assertEquals("error", result, "Should return 'error' view name");
        verify(model).addAttribute("error", "Wrapper exception");
    }

    @Test
    void testConsistentBehavior() {
        Exception exception = new Exception("Consistent test");
        
        // Test multiple calls with same exception
        String result1 = globalExceptionHandler.handleException(exception, model);
        String result2 = globalExceptionHandler.handleException(exception, model);
        String result3 = globalExceptionHandler.handleException(exception, model);
        
        assertEquals("error", result1, "First call should return 'error'");
        assertEquals("error", result2, "Second call should return 'error'");
        assertEquals("error", result3, "Third call should return 'error'");
        
        assertEquals(result1, result2, "Results should be consistent");
        assertEquals(result2, result3, "Results should be consistent");
    }
}
