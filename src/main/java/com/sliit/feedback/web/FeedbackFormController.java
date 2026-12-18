package com.sliit.feedback.web;

import com.sliit.feedback.domain.question.Question;
import com.sliit.feedback.domain.session.FeedbackSession;
import com.sliit.feedback.domain.session.SessionStatus;
import com.sliit.feedback.exception.DuplicateSubmissionException;
import com.sliit.feedback.exception.InvalidAccessCodeException;
import com.sliit.feedback.exception.QuestionNotFoundException;
import com.sliit.feedback.exception.SessionClosedException;
import com.sliit.feedback.exception.SessionNotFoundException;
import com.sliit.feedback.exception.ValidationException;
import com.sliit.feedback.service.AccessCodeService;
import com.sliit.feedback.service.QuestionService;
import com.sliit.feedback.service.ResponseService;
import com.sliit.feedback.service.SessionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Public student pages for opening and submitting one anonymous feedback form. */
@RequestMapping("/feedback/{sessionId}")
@Controller
public class FeedbackFormController {
    private static final Pattern ANSWER_FIELD = Pattern.compile("^answers\\[(\\d+)]$");
    private final SessionService sessions;
    private final QuestionService questions;
    private final AccessCodeService accessCodes;
    private final ResponseService responses;

    /** Creates the student form controller with session, question, code, and response services.
     * @param sessions service that loads feedback sessions
     * @param questions service that loads the selected questions
     * @param accessCodes service that checks one-use codes
     * @param responses service that validates and stores anonymous answers
     */
    public FeedbackFormController(SessionService sessions, QuestionService questions,
                                  AccessCodeService accessCodes, ResponseService responses) {
        this.sessions = sessions;
        this.questions = questions;
        this.accessCodes = accessCodes;
        this.responses = responses;
    }

    /** Opens the form when its session and one-use link code are valid.
     * @param sessionId id of the feedback session
     * @param code one-use access code from the link
     * @param model values displayed by the form or unavailable page
     * @return the feedback form or an unavailable page
     */
    @GetMapping
    public String form(@PathVariable long sessionId, @RequestParam(required = false) String code, Model model) {
        try {
            FeedbackSession session = sessions.getById(sessionId);
            if (session.getStatus() != SessionStatus.OPEN || LocalDateTime.now().isBefore(session.getOpenAt())
                    || !LocalDateTime.now().isBefore(session.getCloseAt())
                    || !accessCodes.isUsable(code, sessionId)) {
                return unavailable(model);
            }
            addFormData(model, session, code, null, Map.of());
            return "feedback/form";
        } catch (SessionNotFoundException exception) {
            return unavailable(model);
        }
    }

    /** Validates and stores an anonymous response without logging the code or answers.
     * @param sessionId id of the feedback session
     * @param code one-use access code for this submission
     * @param formFields submitted form fields containing answers
     * @param model values used to redisplay the form after validation errors
     * @return the confirmation page, feedback form, or unavailable page
     */
    @PostMapping
    public String submit(@PathVariable long sessionId, @RequestParam(required = false) String code,
                         @RequestParam Map<String, String> formFields, Model model) {
        try {
            Map<Long, String> submittedAnswers = parseAnswers(formFields);
            responses.submit(sessionId, code, submittedAnswers);
            return "feedback/confirmation";
        } catch (ValidationException | InvalidAccessCodeException | DuplicateSubmissionException
                 | SessionClosedException | QuestionNotFoundException | SessionNotFoundException exception) {
            if (exception instanceof InvalidAccessCodeException || exception instanceof DuplicateSubmissionException
                    || exception instanceof SessionClosedException || exception instanceof SessionNotFoundException) {
                return unavailable(model);
            }
            try {
                FeedbackSession session = sessions.getById(sessionId);
                addFormData(model, session, code, exception.getMessage(), extractAnswerValues(formFields));
                return "feedback/form";
            } catch (SessionNotFoundException missingSession) {
                return unavailable(model);
            }
        }
    }

    private Map<Long, String> parseAnswers(Map<String, String> fields) {
        Map<Long, String> result = new HashMap<>();
        for (Map.Entry<String, String> field : fields.entrySet()) {
            if (!field.getKey().startsWith("answers[")) continue;
            Matcher matcher = ANSWER_FIELD.matcher(field.getKey());
            if (!matcher.matches()) throw new ValidationException("The form contains an invalid question field");
            try {
                long questionId = Long.parseLong(matcher.group(1));
                if (result.containsKey(questionId)) {
                    throw new ValidationException("The form contains a duplicate answer");
                }
                result.put(questionId, field.getValue());
            } catch (NumberFormatException exception) {
                throw new ValidationException("The form contains an invalid question field");
            }
        }
        return result;
    }

    private Map<Long, String> extractAnswerValues(Map<String, String> fields) {
        Map<Long, String> result = new HashMap<>();
        for (Map.Entry<String, String> field : fields.entrySet()) {
            Matcher matcher = ANSWER_FIELD.matcher(field.getKey());
            if (matcher.matches()) {
                try { result.put(Long.parseLong(matcher.group(1)), field.getValue()); }
                catch (NumberFormatException ignored) { /* validation message is already shown */ }
            }
        }
        return result;
    }

    private void addFormData(Model model, FeedbackSession session, String code, String error,
                             Map<Long, String> values) {
        List<Question> selected = new ArrayList<>();
        for (Long questionId : session.getQuestionIds()) selected.add(questions.getById(questionId));
        model.addAttribute("feedbackSession", session);
        model.addAttribute("questions", selected);
        model.addAttribute("code", code);
        model.addAttribute("answers", values);
        model.addAttribute("error", error);
    }

    private String unavailable(Model model) {
        model.addAttribute("message", "This feedback link is invalid, already used, or no longer open.");
        return "feedback/unavailable";
    }
}
