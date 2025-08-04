package com.sample.qwords.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.springframework.ui.Model;
import com.sample.qwords.service.WordSelectionService;
import com.sample.qwords.model.GameStatus;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Comprehensive unit tests for GameController.
 */
public class GameControllerTest {

    private GameController gameController;
    private WordSelectionService wordSelectionService;
    private Model model;

    @BeforeEach
    void setUp() {
        wordSelectionService = mock(WordSelectionService.class);
        gameController = new GameController(wordSelectionService);
        model = mock(Model.class);
    }

    @Test
    void testControllerInstantiation() {
        assertNotNull(gameController, "GameController should be instantiated");
    }

    @Test
    void testConstructorWithWordSelectionService() {
        WordSelectionService service = mock(WordSelectionService.class);
        GameController controller = new GameController(service);
        assertNotNull(controller, "GameController should be created with WordSelectionService");
    }

    @Test
    void testIndexMethodInitializesGame() {
        when(wordSelectionService.getWord()).thenReturn("HELLO");
        
        String result = gameController.index("TestUser", model);
        
        assertEquals("game", result, "index should return 'game' view");
        verify(wordSelectionService).selectNewWord();
        verify(wordSelectionService).getWord();
    }

    @Test
    void testIndexMethodSetsModelAttributes() {
        when(wordSelectionService.getWord()).thenReturn("HELLO");
        
        gameController.index("TestUser", model);
        
        verify(model).addAttribute("word", "HELLO");
        verify(model).addAttribute("message", "Make your first guess!");
        verify(model).addAttribute("result", "");
        verify(model).addAttribute("status", GameStatus.INPROGRESS);
        verify(model).addAttribute("user", "TestUser");
        verify(model).addAttribute("attempts", 0);
    }

    @Test
    void testIndexWithDifferentUsers() {
        when(wordSelectionService.getWord()).thenReturn("WORLD");
        
        gameController.index("Alice", model);
        verify(model).addAttribute("user", "Alice");
        
        reset(model);
        gameController.index("Bob", model);
        verify(model).addAttribute("user", "Bob");
    }

    @Test
    void testIndexPrintsCurrentWord() {
        when(wordSelectionService.getWord()).thenReturn("HELLO");
        
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outputStream));
        
        try {
            gameController.index("TestUser", model);
            String output = outputStream.toString();
            assertTrue(output.contains("Current word: HELLO"), "Should print current word");
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    void testMakeGuessCorrectGuess() {
        when(model.getAttribute("word")).thenReturn("HELLO");
        when(model.getAttribute("attempts")).thenReturn(2);
        
        String result = gameController.makeGuess("HELLO", model, "TestUser");
        
        assertEquals("game", result, "makeGuess should return 'game' view");
        verify(model).addAttribute("status", GameStatus.SUCCESS);
        verify(model).addAttribute("message", "Congratulations, you guessed the word!");
    }

    @Test
    void testMakeGuessIncorrectGuessWithAttemptsRemaining() {
        when(model.getAttribute("word")).thenReturn("HELLO");
        when(model.getAttribute("attempts")).thenReturn(2);
        
        String result = gameController.makeGuess("WORLD", model, "TestUser");
        
        assertEquals("game", result, "makeGuess should return 'game' view");
        verify(model).addAttribute("status", GameStatus.INPROGRESS);
        verify(model).addAttribute("message", "Try again!");
        verify(model).addAttribute("attempts", 3);
    }

    @Test
    void testMakeGuessGameOverAfterSixAttempts() {
        when(model.getAttribute("word")).thenReturn("HELLO");
        when(model.getAttribute("attempts")).thenReturn(5);
        
        String result = gameController.makeGuess("WORLD", model, "TestUser");
        
        assertEquals("game", result, "makeGuess should return 'game' view");
        verify(model).addAttribute("status", GameStatus.FAILED);
        verify(model).addAttribute("message", "Game over, you ran out of attempts!");
        verify(model).addAttribute("attempts", 6);
    }

    @Test
    void testMakeGuessCaseInsensitive() {
        when(model.getAttribute("word")).thenReturn("HELLO");
        when(model.getAttribute("attempts")).thenReturn(1);
        
        String result = gameController.makeGuess("hello", model, "TestUser");
        
        verify(model).addAttribute("status", GameStatus.SUCCESS);
        verify(model).addAttribute("message", "Congratulations, you guessed the word!");
    }

    @Test
    void testMakeGuessUpdatesModelAttributes() {
        when(model.getAttribute("word")).thenReturn("HELLO");
        when(model.getAttribute("attempts")).thenReturn(1);
        
        gameController.makeGuess("WORLD", model, "TestUser");
        
        verify(model).addAttribute("user", "TestUser");
        verify(model).addAttribute("guess", "WORLD");
        verify(model).addAttribute(eq("result"), anyString());
        verify(model).addAttribute("attempts", 2);
    }

    @Test
    void testMakeGuessPrintsDebugInfo() {
        when(model.getAttribute("word")).thenReturn("HELLO");
        when(model.getAttribute("attempts")).thenReturn(1);
        
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outputStream));
        
        try {
            gameController.makeGuess("WORLD", model, "TestUser");
            String output = outputStream.toString();
            assertTrue(output.contains("User TestUser made a guess: WORLD"), "Should print user guess");
            assertTrue(output.contains("Guess: WORLD, user: TestUser"), "Should print guess info");
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    void testGetAttemptsWithNullModel() throws Exception {
        java.lang.reflect.Method getAttemptsMethod = GameController.class.getDeclaredMethod("getAttempts", Model.class);
        getAttemptsMethod.setAccessible(true);
        
        when(model.getAttribute("attempts")).thenReturn(null);
        
        int result = (Integer) getAttemptsMethod.invoke(gameController, model);
        assertEquals(0, result, "getAttempts should return 0 when model attribute is null");
    }

    @Test
    void testGetAttemptsWithValidValue() throws Exception {
        java.lang.reflect.Method getAttemptsMethod = GameController.class.getDeclaredMethod("getAttempts", Model.class);
        getAttemptsMethod.setAccessible(true);
        
        when(model.getAttribute("attempts")).thenReturn(3);
        
        int result = (Integer) getAttemptsMethod.invoke(gameController, model);
        assertEquals(3, result, "getAttempts should return the model attribute value");
    }

    @Test
    void testAddAttemptWithNullValue() throws Exception {
        java.lang.reflect.Method addAttemptMethod = GameController.class.getDeclaredMethod("addAttempt", Integer.class);
        addAttemptMethod.setAccessible(true);
        
        int result = (Integer) addAttemptMethod.invoke(gameController, (Integer) null);
        assertEquals(1, result, "addAttempt should return 1 when input is null");
    }

    @Test
    void testAddAttemptWithValidValue() throws Exception {
        java.lang.reflect.Method addAttemptMethod = GameController.class.getDeclaredMethod("addAttempt", Integer.class);
        addAttemptMethod.setAccessible(true);
        
        int result = (Integer) addAttemptMethod.invoke(gameController, 5);
        assertEquals(6, result, "addAttempt should increment the input value");
    }

    @Test
    void testControllerAnnotations() {
        assertTrue(gameController.getClass().isAnnotationPresent(
                org.springframework.stereotype.Controller.class),
                "GameController should have @Controller annotation");
        
        assertTrue(gameController.getClass().isAnnotationPresent(
                org.springframework.web.bind.annotation.SessionAttributes.class),
                "GameController should have @SessionAttributes annotation");
    }

    @Test
    void testSessionAttributesConfiguration() {
        org.springframework.web.bind.annotation.SessionAttributes sessionAttributes = 
            gameController.getClass().getAnnotation(org.springframework.web.bind.annotation.SessionAttributes.class);
        
        String[] attributes = sessionAttributes.value();
        assertEquals(2, attributes.length, "Should have 2 session attributes");
        assertTrue(java.util.Arrays.asList(attributes).contains("word"), "Should include 'word' in session attributes");
        assertTrue(java.util.Arrays.asList(attributes).contains("attempts"), "Should include 'attempts' in session attributes");
    }

    @Test
    void testIndexMethodMapping() throws Exception {
        java.lang.reflect.Method indexMethod = GameController.class.getMethod("index", String.class, Model.class);
        assertTrue(indexMethod.isAnnotationPresent(
                org.springframework.web.bind.annotation.GetMapping.class),
                "index method should have @GetMapping annotation");
        
        org.springframework.web.bind.annotation.GetMapping getMapping = 
            indexMethod.getAnnotation(org.springframework.web.bind.annotation.GetMapping.class);
        assertEquals("/game", getMapping.value()[0], "GetMapping should map to '/game'");
    }

    @Test
    void testMakeGuessMethodMapping() throws Exception {
        java.lang.reflect.Method makeGuessMethod = GameController.class.getMethod("makeGuess", String.class, Model.class, String.class);
        assertTrue(makeGuessMethod.isAnnotationPresent(
                org.springframework.web.bind.annotation.PostMapping.class),
                "makeGuess method should have @PostMapping annotation");
        
        org.springframework.web.bind.annotation.PostMapping postMapping = 
            makeGuessMethod.getAnnotation(org.springframework.web.bind.annotation.PostMapping.class);
        assertEquals("/game", postMapping.value()[0], "PostMapping should map to '/game'");
    }

    @Test
    void testRequestParamAnnotation() throws Exception {
        java.lang.reflect.Method indexMethod = GameController.class.getMethod("index", String.class, Model.class);
        java.lang.reflect.Parameter[] parameters = indexMethod.getParameters();
        
        assertTrue(parameters[0].isAnnotationPresent(
                org.springframework.web.bind.annotation.RequestParam.class),
                "First parameter should have @RequestParam annotation");
    }

    @Test
    void testMultipleGameSessions() {
        when(wordSelectionService.getWord()).thenReturn("HELLO");
        
        // Simulate multiple game sessions
        Model model1 = mock(Model.class);
        Model model2 = mock(Model.class);
        
        gameController.index("User1", model1);
        gameController.index("User2", model2);
        
        verify(model1).addAttribute("user", "User1");
        verify(model2).addAttribute("user", "User2");
        verify(wordSelectionService, times(2)).selectNewWord();
    }

    @Test
    void testGameFlowIntegration() {
        when(wordSelectionService.getWord()).thenReturn("HELLO");
        when(model.getAttribute("word")).thenReturn("HELLO");
        when(model.getAttribute("attempts")).thenReturn(0, 1, 2);
        
        // Start game
        String result1 = gameController.index("TestUser", model);
        assertEquals("game", result1);
        
        // Make incorrect guess
        String result2 = gameController.makeGuess("WORLD", model, "TestUser");
        assertEquals("game", result2);
        
        // Make correct guess
        String result3 = gameController.makeGuess("HELLO", model, "TestUser");
        assertEquals("game", result3);
        
        verify(model).addAttribute("status", GameStatus.SUCCESS);
    }

    @Test
    void testWordInfoGeneration() {
        when(model.getAttribute("word")).thenReturn("HELLO");
        when(model.getAttribute("attempts")).thenReturn(1);
        
        gameController.makeGuess("HELPS", model, "TestUser");
        
        // Verify that result is set (Word.getInfo is called)
        verify(model).addAttribute(eq("result"), anyString());
    }
}
