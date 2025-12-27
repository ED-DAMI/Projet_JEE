package org.yolearn.feedback.exception;

public class FeedbackAlreadyRespondedException extends RuntimeException {
    public FeedbackAlreadyRespondedException(String message) {
        super(message);
    }

    public FeedbackAlreadyRespondedException() {
        super("Ce feedback a déjà reçu des réponses et ne peut plus être modifié");
    }
}
