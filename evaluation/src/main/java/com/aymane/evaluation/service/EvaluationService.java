package com.aymane.evaluation.service;

import java.time.Instant;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import com.aymane.evaluation.dto.CreateEvaluationRequest;
import com.aymane.evaluation.dto.DashboardStats;
import com.aymane.evaluation.dto.SaveAnswerRequest;
import com.aymane.evaluation.model.*;

import com.aymane.evaluation.repository.EvaluationAttemptRepository;
import com.aymane.evaluation.repository.EvaluationRepository;
import com.aymane.evaluation.repository.EvaluationResultRepository;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class EvaluationService {

    private static final String DEMO_USER_ID = "demo-user";

    private final EvaluationRepository evaluationRepository;
    private final EvaluationAttemptRepository attemptRepository;
    private final EvaluationResultRepository resultRepository;

    public EvaluationService(EvaluationRepository evaluationRepository,
                             EvaluationAttemptRepository attemptRepository,
                             EvaluationResultRepository resultRepository) {
        this.evaluationRepository = evaluationRepository;
        this.attemptRepository = attemptRepository;
        this.resultRepository = resultRepository;
    }

    public List<Evaluation> getEvaluations() {
        List<Evaluation> evaluations = new ArrayList<>();
        evaluationRepository.findAll().forEach(evaluations::add);
        return evaluations;
    }

    public DashboardStats getDashboardStats() {
        List<Evaluation> evaluations = getEvaluations();
        long total = evaluations.size();
        long completed = evaluations.stream()
                .filter(e -> e.getStatus() == EvaluationStatus.COMPLETED)
                .count();
        long pending = total - completed;

        List<Integer> scores = new ArrayList<>();
        for (Evaluation e : evaluations) {
            if (e.getScore() != null) {
                scores.add(e.getScore());
            }
        }
        int averageScore = scores.isEmpty() ? 0 :
                Math.round((float) scores.stream().mapToInt(Integer::intValue).sum() / scores.size());

        return new DashboardStats(total, completed, pending, averageScore);
    }

    public Evaluation getEvaluation(Long id) {
        return evaluationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Evaluation not found"));
    }

    public List<EvaluationQuestion> getQuestions(Long evaluationId) {
        Evaluation evaluation = getEvaluation(evaluationId);
        if (evaluation.getQuestions() == null) return List.of();
        return evaluation.getQuestions();
    }

    public Evaluation createEvaluation(CreateEvaluationRequest request) {
        long nextId = evaluationRepository.findTopByOrderByIdDesc()
                .map(Evaluation::getId)
                .orElse(0L) + 1;

        List<EvaluationQuestion> questions = new ArrayList<>();
        if (request.questions() != null) questions.addAll(request.questions());
        assignQuestionIds(questions);

        Instant now = Instant.now();
        Evaluation evaluation = new Evaluation();
        evaluation.setId(nextId);
        evaluation.setTitle(request.title());
        evaluation.setDescription(request.description());
        evaluation.setCourse(request.course());
        evaluation.setType(request.type());
        evaluation.setStatus(EvaluationStatus.NOT_STARTED);
        evaluation.setDurationMinutes(request.durationMinutes());
        evaluation.setPassingScore(request.passingScore());
        evaluation.setQuestionCount(questions.size());
        evaluation.setQuestions(questions);
        evaluation.setCreatedAt(now);
        evaluation.setUpdatedAt(now);

        return evaluationRepository.save(evaluation);
    }

    public EvaluationAttempt saveAnswer(Long evaluationId, SaveAnswerRequest request) {
        Evaluation evaluation = getEvaluation(evaluationId);
        EvaluationAttempt attempt = attemptRepository.findByEvaluationIdAndUserId(evaluationId, DEMO_USER_ID)
                .orElseGet(() -> {
                    EvaluationAttempt a = new EvaluationAttempt();
                    a.setEvaluationId(evaluationId);
                    a.setUserId(DEMO_USER_ID);
                    a.setAnswers(new HashMap<>());
                    a.setStartedAt(Instant.now());
                    return a;
                });

        attempt.getAnswers().put(String.valueOf(request.questionId()), request.answer());
        attempt.setUpdatedAt(Instant.now());
        EvaluationAttempt saved = attemptRepository.save(attempt);

        if (evaluation.getStatus() == EvaluationStatus.NOT_STARTED) {
            evaluation.setStatus(EvaluationStatus.IN_PROGRESS);
            evaluation.setUpdatedAt(Instant.now());
            evaluationRepository.save(evaluation);
        }

        return saved;
    }

    public EvaluationAttempt getAttempt(Long evaluationId) {
        return attemptRepository.findByEvaluationIdAndUserId(evaluationId, DEMO_USER_ID)
                .orElse(null);
    }

    public EvaluationResult submitEvaluation(Long evaluationId) {
        Evaluation evaluation = getEvaluation(evaluationId);
        EvaluationAttempt attempt = attemptRepository.findByEvaluationIdAndUserId(evaluationId, DEMO_USER_ID)
                .orElseGet(() -> {
                    EvaluationAttempt a = new EvaluationAttempt();
                    a.setEvaluationId(evaluationId);
                    a.setUserId(DEMO_USER_ID);
                    a.setAnswers(new HashMap<>());
                    a.setStartedAt(Instant.now());
                    a.setUpdatedAt(Instant.now());
                    return a;
                });

        EvaluationResult result = evaluate(evaluation, attempt);
        EvaluationResult saved = resultRepository.save(result);

        evaluation.setStatus(EvaluationStatus.COMPLETED);
        evaluation.setScore(result.getScore());
        evaluation.setUpdatedAt(Instant.now());
        evaluationRepository.save(evaluation);

        return saved;
    }

    public EvaluationResult getResult(Long evaluationId) {
        Evaluation evaluation = getEvaluation(evaluationId);
        return resultRepository.findByEvaluationIdAndUserId(evaluationId, DEMO_USER_ID)
                .orElseGet(() -> {
                    EvaluationAttempt attempt = attemptRepository.findByEvaluationIdAndUserId(evaluationId, DEMO_USER_ID)
                            .orElseGet(() -> {
                                EvaluationAttempt a = new EvaluationAttempt();
                                a.setEvaluationId(evaluationId);
                                a.setUserId(DEMO_USER_ID);
                                a.setAnswers(new HashMap<>());
                                a.setStartedAt(Instant.now());
                                a.setUpdatedAt(Instant.now());
                                return a;
                            });
                    EvaluationResult result = evaluate(evaluation, attempt);
                    return resultRepository.save(result);
                });
    }

    private EvaluationResult evaluate(Evaluation evaluation, EvaluationAttempt attempt) {
        List<EvaluationQuestion> questions = Optional.ofNullable(evaluation.getQuestions()).orElseGet(List::of);
        Map<String, Object> answers = Optional.ofNullable(attempt.getAnswers()).orElseGet(Map::of);

        List<QuestionReview> reviews = new ArrayList<>();
        for (EvaluationQuestion q : questions) {
            reviews.add(buildReview(q, answers.get(String.valueOf(q.getId()))));
        }

        int correctCount = (int) reviews.stream().filter(QuestionReview::isCorrect).count();
        int totalQuestions = questions.size();
        int score = totalQuestions == 0 ? 0 : Math.round((float) correctCount / totalQuestions * 100);

        EvaluationResult result = new EvaluationResult();
        result.setEvaluationId(evaluation.getId());
        result.setUserId(DEMO_USER_ID);
        result.setScore(score);
        result.setPassingScore(evaluation.getPassingScore());
        result.setPassed(score >= evaluation.getPassingScore());
        result.setTotalQuestions(totalQuestions);
        result.setCorrectCount(correctCount);
        result.setReviews(reviews);
        result.setCreatedAt(Instant.now());

        return result;
    }

    private QuestionReview buildReview(EvaluationQuestion question, Object userAnswer) {
        Object correctAnswer = question.getCorrectAnswer();
        boolean isCorrect = compareAnswer(userAnswer, correctAnswer, question.getType());

        QuestionReview review = new QuestionReview();
        review.setQuestionId(question.getId());
        review.setPrompt(question.getPrompt());
        review.setType(question.getType());
        review.setOptions(question.getOptions());
        review.setUserAnswer(userAnswer);
        review.setCorrectAnswer(correctAnswer);
        review.setCorrect(isCorrect);
        if (question.getType() == QuestionType.SHORT_ANSWER) {
            review.setExplanation("Responses are matched loosely for quick feedback.");
        }
        return review;
    }

    private boolean compareAnswer(Object userAnswer, Object correctAnswer, QuestionType type) {
        if (userAnswer == null || correctAnswer == null) return false;

        switch (type) {
            case SHORT_ANSWER:
                return String.valueOf(userAnswer).trim().toLowerCase()
                        .contains(String.valueOf(correctAnswer).trim().toLowerCase());
            case TRUE_FALSE:
                return Boolean.parseBoolean(String.valueOf(userAnswer))
                        == Boolean.parseBoolean(String.valueOf(correctAnswer));
            case MCQ:
                return String.valueOf(userAnswer).trim()
                        .equalsIgnoreCase(String.valueOf(correctAnswer).trim());
            default:
                return false;
        }
    }

    private void assignQuestionIds(List<EvaluationQuestion> questions) {
        long nextId = questions.stream()
                .map(EvaluationQuestion::getId)
                .filter(Objects::nonNull)
                .max(Long::compare)
                .orElse(0L) + 1;

        for (EvaluationQuestion question : questions) {
            if (question.getId() == null) {
                question.setId(nextId++);
            }

            if (question.getType() == QuestionType.MCQ && question.getOptions() != null) {
                for (var option : question.getOptions()) {
                    if (option.getId() == null) {
                        option.setId(String.valueOf(option.getText()));
                    }
                }
            }

            if (question.getType() == QuestionType.SHORT_ANSWER && question.getCorrectAnswer() != null) {
                String normalized = String.valueOf(question.getCorrectAnswer()).trim();
                if (!StringUtils.hasText(normalized)) {
                    question.setCorrectAnswer(null);
                }
            }
        }
    }
}
