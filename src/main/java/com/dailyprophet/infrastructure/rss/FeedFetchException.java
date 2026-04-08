package com.dailyprophet.infrastructure.rss;

/**
 * Eccezione lanciata quando il download di un feed RSS fallisce.
 */
public class FeedFetchException extends RuntimeException {

    public FeedFetchException(String message) {
        super(message);
    }

    public FeedFetchException(String message, Throwable cause) {
        super(message, cause);
    }
}
