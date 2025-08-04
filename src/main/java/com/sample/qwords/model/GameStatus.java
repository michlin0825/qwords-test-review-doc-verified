package com.sample.qwords.model;

/**
 * Enumeration representing the different states of the word guessing game.
 */
public enum GameStatus {
    /** Game has not been started yet */
    NOTSTARTED,
    
    /** Game is currently in progress */
    INPROGRESS,
    
    /** Game completed successfully (word was guessed) */
    SUCCESS,
    
    /** Game failed (ran out of attempts without guessing the word) */
    FAILED,
}
