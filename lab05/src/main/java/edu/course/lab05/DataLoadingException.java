package edu.course.lab05;

/**
 * Ошибка источника данных, не позволяющая начать обработку файла.
 */
public final class DataLoadingException extends RuntimeException {

    public DataLoadingException(String message, Throwable cause) {
        super(message, cause);
    }

    public DataLoadingException(String message) {
        super(message);
    }
}
