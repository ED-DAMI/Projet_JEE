package org.yolearn.feedback.exception;

public class FeedbackNotFoundException extends RuntimeException {
    public FeedbackNotFoundException(String message) {
        super(message);
    }

    public FeedbackNotFoundException(Long id) {
        super("Feedback non trouvé avec l'ID: " + id);
    }
}
