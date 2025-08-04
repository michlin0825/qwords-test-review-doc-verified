package com.sample.qwords.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive unit tests for GameStatus enum using AAA pattern.
 */
public class GameStatusTest {

    @Test
    void testEnumValues() {
        // Arrange
        int expectedCount = 4;
        GameStatus expectedFirst = GameStatus.NOTSTARTED;
        GameStatus expectedSecond = GameStatus.INPROGRESS;
        GameStatus expectedThird = GameStatus.SUCCESS;
        GameStatus expectedFourth = GameStatus.FAILED;
        
        // Act
        GameStatus[] values = GameStatus.values();
        
        // Assert
        assertEquals(expectedCount, values.length, "GameStatus should have 4 values");
        assertEquals(expectedFirst, values[0], "First value should be NOTSTARTED");
        assertEquals(expectedSecond, values[1], "Second value should be INPROGRESS");
        assertEquals(expectedThird, values[2], "Third value should be SUCCESS");
        assertEquals(expectedFourth, values[3], "Fourth value should be FAILED");
    }

    @Test
    void testEnumValueOf() {
        // Arrange
        String notStartedName = "NOTSTARTED";
        String inProgressName = "INPROGRESS";
        String successName = "SUCCESS";
        String failedName = "FAILED";
        
        // Act
        GameStatus notStartedValue = GameStatus.valueOf(notStartedName);
        GameStatus inProgressValue = GameStatus.valueOf(inProgressName);
        GameStatus successValue = GameStatus.valueOf(successName);
        GameStatus failedValue = GameStatus.valueOf(failedName);
        
        // Assert
        assertEquals(GameStatus.NOTSTARTED, notStartedValue);
        assertEquals(GameStatus.INPROGRESS, inProgressValue);
        assertEquals(GameStatus.SUCCESS, successValue);
        assertEquals(GameStatus.FAILED, failedValue);
    }

    @Test
    void testEnumValueOfInvalidValue() {
        // Arrange
        String invalidValue = "INVALID";
        
        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            GameStatus.valueOf(invalidValue);
        });
        
        // Additional Assert
        assertNotNull(exception, "Should throw IllegalArgumentException for invalid enum value");
    }

    @Test
    void testEnumValueOfNullValue() {
        // Arrange
        String nullValue = null;
        
        // Act & Assert
        NullPointerException exception = assertThrows(NullPointerException.class, () -> {
            GameStatus.valueOf(nullValue);
        });
        
        // Additional Assert
        assertNotNull(exception, "Should throw NullPointerException for null value");
    }

    @Test
    void testEnumEquality() {
        // Arrange
        GameStatus notStarted1 = GameStatus.NOTSTARTED;
        GameStatus notStarted2 = GameStatus.NOTSTARTED;
        GameStatus inProgress = GameStatus.INPROGRESS;
        GameStatus success = GameStatus.SUCCESS;
        GameStatus failed = GameStatus.FAILED;
        
        // Act
        boolean sameValuesEqual = notStarted1.equals(notStarted2);
        boolean differentValuesNotEqual1 = !notStarted1.equals(inProgress);
        boolean differentValuesNotEqual2 = !success.equals(failed);
        
        // Assert
        assertTrue(sameValuesEqual, "Same enum values should be equal");
        assertTrue(differentValuesNotEqual1, "Different enum values should not be equal");
        assertTrue(differentValuesNotEqual2, "Different enum values should not be equal");
    }

    @Test
    void testEnumToString() {
        // Arrange
        String expectedNotStarted = "NOTSTARTED";
        String expectedInProgress = "INPROGRESS";
        String expectedSuccess = "SUCCESS";
        String expectedFailed = "FAILED";
        
        // Act
        String actualNotStarted = GameStatus.NOTSTARTED.toString();
        String actualInProgress = GameStatus.INPROGRESS.toString();
        String actualSuccess = GameStatus.SUCCESS.toString();
        String actualFailed = GameStatus.FAILED.toString();
        
        // Assert
        assertEquals(expectedNotStarted, actualNotStarted);
        assertEquals(expectedInProgress, actualInProgress);
        assertEquals(expectedSuccess, actualSuccess);
        assertEquals(expectedFailed, actualFailed);
    }

    @Test
    void testEnumName() {
        // Arrange
        String expectedNotStarted = "NOTSTARTED";
        String expectedInProgress = "INPROGRESS";
        String expectedSuccess = "SUCCESS";
        String expectedFailed = "FAILED";
        
        // Act
        String actualNotStarted = GameStatus.NOTSTARTED.name();
        String actualInProgress = GameStatus.INPROGRESS.name();
        String actualSuccess = GameStatus.SUCCESS.name();
        String actualFailed = GameStatus.FAILED.name();
        
        // Assert
        assertEquals(expectedNotStarted, actualNotStarted);
        assertEquals(expectedInProgress, actualInProgress);
        assertEquals(expectedSuccess, actualSuccess);
        assertEquals(expectedFailed, actualFailed);
    }

    @Test
    void testEnumOrdinal() {
        // Arrange
        int expectedNotStartedOrdinal = 0;
        int expectedInProgressOrdinal = 1;
        int expectedSuccessOrdinal = 2;
        int expectedFailedOrdinal = 3;
        
        // Act
        int actualNotStartedOrdinal = GameStatus.NOTSTARTED.ordinal();
        int actualInProgressOrdinal = GameStatus.INPROGRESS.ordinal();
        int actualSuccessOrdinal = GameStatus.SUCCESS.ordinal();
        int actualFailedOrdinal = GameStatus.FAILED.ordinal();
        
        // Assert
        assertEquals(expectedNotStartedOrdinal, actualNotStartedOrdinal);
        assertEquals(expectedInProgressOrdinal, actualInProgressOrdinal);
        assertEquals(expectedSuccessOrdinal, actualSuccessOrdinal);
        assertEquals(expectedFailedOrdinal, actualFailedOrdinal);
    }

    @Test
    void testEnumCompareTo() {
        // Arrange
        GameStatus notStarted = GameStatus.NOTSTARTED;
        GameStatus inProgress = GameStatus.INPROGRESS;
        GameStatus success = GameStatus.SUCCESS;
        GameStatus failed = GameStatus.FAILED;
        
        // Act
        int notStartedVsInProgress = notStarted.compareTo(inProgress);
        int inProgressVsSuccess = inProgress.compareTo(success);
        int successVsFailed = success.compareTo(failed);
        int failedVsSuccess = failed.compareTo(success);
        int notStartedVsSelf = notStarted.compareTo(notStarted);
        
        // Assert
        assertTrue(notStartedVsInProgress < 0, "NOTSTARTED should be less than INPROGRESS");
        assertTrue(inProgressVsSuccess < 0, "INPROGRESS should be less than SUCCESS");
        assertTrue(successVsFailed < 0, "SUCCESS should be less than FAILED");
        assertTrue(failedVsSuccess > 0, "FAILED should be greater than SUCCESS");
        assertEquals(0, notStartedVsSelf, "Enum should equal itself");
    }

    @Test
    void testEnumHashCode() {
        // Arrange
        GameStatus notStarted1 = GameStatus.NOTSTARTED;
        GameStatus notStarted2 = GameStatus.NOTSTARTED;
        GameStatus inProgress = GameStatus.INPROGRESS;
        
        // Act
        int hashCode1 = notStarted1.hashCode();
        int hashCode2 = notStarted2.hashCode();
        int hashCode3 = inProgress.hashCode();
        
        // Assert
        assertEquals(hashCode1, hashCode2, "Same enum values should have same hash code");
        assertNotEquals(hashCode1, hashCode3, "Different enum values should have different hash codes");
    }

    @Test
    void testEnumInSwitchStatement() {
        // Arrange
        GameStatus[] allStatuses = GameStatus.values();
        
        // Act & Assert
        for (GameStatus status : allStatuses) {
            String result = getStatusDescription(status);
            assertNotNull(result, "Status description should not be null");
            assertFalse(result.isEmpty(), "Status description should not be empty");
        }
    }

    @Test
    void testEnumSerialization() {
        // Arrange
        GameStatus originalStatus = GameStatus.SUCCESS;
        String statusName = originalStatus.name();
        
        // Act
        GameStatus deserializedStatus = GameStatus.valueOf(statusName);
        
        // Assert
        assertSame(originalStatus, deserializedStatus, "Enum values should be the same instance");
    }

    @Test
    void testEnumInCollections() {
        // Arrange
        int expectedSize = 4;
        
        // Act
        java.util.Set<GameStatus> statusSet = java.util.EnumSet.allOf(GameStatus.class);
        
        // Assert
        assertEquals(expectedSize, statusSet.size(), "EnumSet should contain all 4 values");
        assertTrue(statusSet.contains(GameStatus.NOTSTARTED));
        assertTrue(statusSet.contains(GameStatus.INPROGRESS));
        assertTrue(statusSet.contains(GameStatus.SUCCESS));
        assertTrue(statusSet.contains(GameStatus.FAILED));
    }

    @Test
    void testEnumConstantSpecificMethods() {
        // Arrange
        GameStatus notStarted = GameStatus.NOTSTARTED;
        GameStatus inProgress = GameStatus.INPROGRESS;
        GameStatus success = GameStatus.SUCCESS;
        GameStatus failed = GameStatus.FAILED;
        
        // Act
        boolean allNotNull = notStarted != null && inProgress != null && 
                           success != null && failed != null;
        boolean allInstancesOfGameStatus = notStarted instanceof GameStatus &&
                                         inProgress instanceof GameStatus &&
                                         success instanceof GameStatus &&
                                         failed instanceof GameStatus;
        
        // Assert
        assertTrue(allNotNull, "All enum constants should not be null");
        assertTrue(allInstancesOfGameStatus, "All constants should be instances of GameStatus");
    }

    @Test
    void testEnumClass() {
        // Arrange
        Class<GameStatus> enumClass = GameStatus.class;
        String expectedSimpleName = "GameStatus";
        String expectedFullName = "com.sample.qwords.model.GameStatus";
        
        // Act
        boolean isEnum = enumClass.isEnum();
        String simpleName = enumClass.getSimpleName();
        String fullName = enumClass.getName();
        
        // Assert
        assertTrue(isEnum, "GameStatus should be an enum");
        assertEquals(expectedSimpleName, simpleName);
        assertEquals(expectedFullName, fullName);
    }

    @Test
    void testEnumDeclaringClass() {
        // Arrange
        Class<GameStatus> expectedClass = GameStatus.class;
        
        // Act
        Class<?> notStartedClass = GameStatus.NOTSTARTED.getDeclaringClass();
        Class<?> inProgressClass = GameStatus.INPROGRESS.getDeclaringClass();
        Class<?> successClass = GameStatus.SUCCESS.getDeclaringClass();
        Class<?> failedClass = GameStatus.FAILED.getDeclaringClass();
        
        // Assert
        assertEquals(expectedClass, notStartedClass);
        assertEquals(expectedClass, inProgressClass);
        assertEquals(expectedClass, successClass);
        assertEquals(expectedClass, failedClass);
    }

    /**
     * Helper method to test enum in switch statements
     */
    private String getStatusDescription(GameStatus status) {
        switch (status) {
            case NOTSTARTED:
                return "Game has not been started yet";
            case INPROGRESS:
                return "Game is currently in progress";
            case SUCCESS:
                return "Game completed successfully";
            case FAILED:
                return "Game failed";
            default:
                return "Unknown status";
        }
    }
}
