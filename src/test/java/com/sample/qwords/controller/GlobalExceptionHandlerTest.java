package com.sample.qwords.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.ui.Model;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Test class for GlobalExceptionHandler using AAA pattern.
 * Tests secure error handling that prevents information disclosure.
 */
public class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler globalExceptionHandler;
    
    @Mock
    private Model model;
    
    private static final String GENERIC_ERROR_MESSAGE = "An unexpected error occurred. Please try again or contact support if the problem persists.";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        globalExceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    void testHandleExceptionWithRuntimeException() {
        // Arrange
        RuntimeException exception = new RuntimeException("Test runtime exception");
        
        // Act
        String result = globalExceptionHandler.handleException(exception, model);
        
        // Assert
        assertEquals("error", result, "Should return 'error' view name");
        verify(model).addAttribute("error", GENERIC_ERROR_MESSAGE);
    }

    @Test
    void testHandleExceptionWithNullPointerException() {
        // Arrange
        NullPointerException exception = new NullPointerException("Null pointer test");
        
        // Act
        String result = globalExceptionHandler.handleException(exception, model);
        
        // Assert
        assertEquals("error", result, "Should return 'error' view name");
        verify(model).addAttribute("error", GENERIC_ERROR_MESSAGE);
    }

    @Test
    void testHandleExceptionWithIllegalArgumentException() {
        // Arrange
        IllegalArgumentException exception = new IllegalArgumentException("Invalid argument");
        
        // Act
        String result = globalExceptionHandler.handleException(exception, model);
        
        // Assert
        assertEquals("error", result, "Should return 'error' view name");
        verify(model).addAttribute("error", GENERIC_ERROR_MESSAGE);
    }

    @Test
    void testHandleExceptionWithCustomException() {
        // Arrange
        Exception exception = new Exception("Custom exception message");
        
        // Act
        String result = globalExceptionHandler.handleException(exception, model);
        
        // Assert
        assertEquals("error", result, "Should return 'error' view name");
        verify(model).addAttribute("error", GENERIC_ERROR_MESSAGE);
    }

    @Test
    void testHandleExceptionWithNullMessage() {
        // Arrange
        Exception exception = new Exception((String) null);
        
        // Act
        String result = globalExceptionHandler.handleException(exception, model);
        
        // Assert
        assertEquals("error", result, "Should return 'error' view name");
        verify(model).addAttribute("error", GENERIC_ERROR_MESSAGE);
    }

    @Test
    void testHandleExceptionWithEmptyMessage() {
        // Arrange
        Exception exception = new Exception("");
        
        // Act
        String result = globalExceptionHandler.handleException(exception, model);
        
        // Assert
        assertEquals("error", result, "Should return 'error' view name");
        verify(model).addAttribute("error", GENERIC_ERROR_MESSAGE);
    }

    @Test
    void testHandleExceptionWithLongMessage() {
        // Arrange
        Exception exception = new Exception("This is a very long error message that contains multiple words and should be handled properly by the exception handler without any issues or truncation");
        
        // Act
        String result = globalExceptionHandler.handleException(exception, model);
        
        // Assert
        assertEquals("error", result, "Should return 'error' view name");
        verify(model).addAttribute("error", GENERIC_ERROR_MESSAGE);
    }

    @Test
    void testHandleExceptionWithSpecialCharacters() {
        // Arrange
        Exception exception = new Exception("Error with special chars: @#$%^&*()_+-=[]{}|;':\",./<>?");
        
        // Act
        String result = globalExceptionHandler.handleException(exception, model);
        
        // Assert
        assertEquals("error", result, "Should return 'error' view name");
        verify(model).addAttribute("error", GENERIC_ERROR_MESSAGE);
    }

    @Test
    void testHandleExceptionWithUnicodeCharacters() {
        // Arrange
        Exception exception = new Exception("Error with unicode: 你好 🌟 ñáéíóú");
        
        // Act
        String result = globalExceptionHandler.handleException(exception, model);
        
        // Assert
        assertEquals("error", result, "Should return 'error' view name");
        verify(model).addAttribute("error", GENERIC_ERROR_MESSAGE);
    }

    @Test
    void testMultipleExceptionHandling() {
        // Arrange
        Exception exception1 = new Exception("First exception");
        Exception exception2 = new Exception("Second exception");
        
        // Act
        String result1 = globalExceptionHandler.handleException(exception1, model);
        String result2 = globalExceptionHandler.handleException(exception2, model);
        
        // Assert
        assertEquals("error", result1, "First call should return 'error' view name");
        assertEquals("error", result2, "Second call should return 'error' view name");
        verify(model, times(2)).addAttribute("error", GENERIC_ERROR_MESSAGE);
    }

    @Test
    void testHandlerIsStateless() {
        // Arrange
        Exception exception1 = new Exception("First exception");
        Exception exception2 = new Exception("Second exception");
        Model model1 = mock(Model.class);
        Model model2 = mock(Model.class);
        
        // Act
        String result1 = globalExceptionHandler.handleException(exception1, model1);
        String result2 = globalExceptionHandler.handleException(exception2, model2);
        
        // Assert
        assertEquals("error", result1, "First call should return 'error' view name");
        assertEquals("error", result2, "Second call should return 'error' view name");
        verify(model1).addAttribute("error", GENERIC_ERROR_MESSAGE);
        verify(model2).addAttribute("error", GENERIC_ERROR_MESSAGE);
    }

    @Test
    void testHandlerAnnotations() {
        // Arrange & Act
        boolean hasControllerAdvice = globalExceptionHandler.getClass()
            .isAnnotationPresent(org.springframework.web.bind.annotation.ControllerAdvice.class);
        
        // Assert
        assertTrue(hasControllerAdvice, "GlobalExceptionHandler should have @ControllerAdvice annotation");
    }

    @Test
    void testHandleExceptionMethodAnnotations() throws NoSuchMethodException {
        // Arrange
        Method handleExceptionMethod = globalExceptionHandler.getClass()
            .getMethod("handleException", Exception.class, Model.class);
        
        // Act
        boolean hasExceptionHandler = handleExceptionMethod
            .isAnnotationPresent(org.springframework.web.bind.annotation.ExceptionHandler.class);
        
        // Assert
        assertTrue(hasExceptionHandler, "handleException method should have @ExceptionHandler annotation");
    }

    @Test
    void testSinglePublicMethod() {
        // Arrange & Act
        Method[] publicMethods = globalExceptionHandler.getClass().getMethods();
        long handlerMethods = java.util.Arrays.stream(publicMethods)
            .filter(method -> method.getDeclaringClass() == GlobalExceptionHandler.class)
            .filter(method -> method.isAnnotationPresent(org.springframework.web.bind.annotation.ExceptionHandler.class))
            .count();
        
        // Assert
        assertEquals(1, handlerMethods, "GlobalExceptionHandler should have exactly one @ExceptionHandler method");
    }

    @Test
    void testHasLoggerField() {
        // Arrange & Act
        Field[] fields = globalExceptionHandler.getClass().getDeclaredFields();
        
        // Assert
        assertEquals(1, fields.length, "GlobalExceptionHandler should have exactly one field (logger)");
        assertEquals("logger", fields[0].getName(), "Field should be named 'logger'");
    }

    @Test
    void testConsistentBehavior() {
        // Arrange
        Exception exception = new Exception("Consistent test");
        
        // Act
        String result1 = globalExceptionHandler.handleException(exception, model);
        String result2 = globalExceptionHandler.handleException(exception, model);
        
        // Assert
        assertEquals(result1, result2, "Handler should return consistent results");
        verify(model, times(2)).addAttribute("error", GENERIC_ERROR_MESSAGE);
    }

    @Test
    void testExceptionChaining() {
        // Arrange
        Exception rootCause = new Exception("Root cause");
        Exception wrapperException = new Exception("Wrapper exception", rootCause);
        
        // Act
        String result = globalExceptionHandler.handleException(wrapperException, model);
        
        // Assert
        assertEquals("error", result, "Should return 'error' view name");
        verify(model).addAttribute("error", GENERIC_ERROR_MESSAGE);
    }

    @Test
    void testHandlerStatelessness() {
        // Arrange
        Exception exception1 = new Exception("Exception 1");
        Exception exception2 = new Exception("Exception 2");
        Model model1 = mock(Model.class);
        Model model2 = mock(Model.class);
        
        // Act
        globalExceptionHandler.handleException(exception1, model1);
        globalExceptionHandler.handleException(exception2, model2);
        
        // Assert - Each call should be independent
        verify(model1, times(1)).addAttribute("error", GENERIC_ERROR_MESSAGE);
        verify(model2, times(1)).addAttribute("error", GENERIC_ERROR_MESSAGE);
        verifyNoMoreInteractions(model1, model2);
    }
}
