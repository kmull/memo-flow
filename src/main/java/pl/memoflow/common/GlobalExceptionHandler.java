package pl.memoflow.common;

import lombok.extern.slf4j.Slf4j;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.List;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    /**
     * Jeden błąd walidacji pola w odpowiedzi 400.
     */
    record FieldErrorResponse(String field, String message) {
    }

    /** Nazwa indeksu unikalnego → komunikat dla użytkownika (SPEC, sekcje 5 i 11). */
    private static final Map<String, String> UNIQUE_CONSTRAINT_MESSAGES = Map.of(
            "uq_users_email_lower", "Ten e-mail jest już zajęty"
    );

    @ExceptionHandler(ConflictException.class)
    public ProblemDetail handleConflict(ConflictException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Konflikt");
        return problem;
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleBadCredentials(BadCredentialsException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
        problem.setTitle("Nieudane logowanie");
        return problem;
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthentication(AuthenticationException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED, "Zaloguj się, aby kontynuować."
        );
        problem.setTitle("Wymagane logowanie");
        return problem;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex) {
        String constraint = ex.getCause() instanceof ConstraintViolationException cve
                ? cve.getConstraintName()
                : null;

        String message = constraint != null ? UNIQUE_CONSTRAINT_MESSAGES.get(constraint) : null;

        if (message != null) {
            // Znane ograniczenie: sprawdzenie w serwisie przegrało wyścig, to normalna sytuacja.
            ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, message);
            problem.setTitle("Konflikt");
            return problem;
        }

        // Nieznane naruszenie: błąd w kodzie, który powinna złapać walidacja.
        log.error("Nieobsłużone naruszenie ograniczenia bazy: {}", constraint, ex);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "Wystąpił błąd serwera. Spróbuj ponownie później.");
        problem.setTitle("Błąd serwera");
        return problem;
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        List<FieldErrorResponse> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldErrorResponse(error.getField(), error.getDefaultMessage()))
                .toList();

        ProblemDetail problem = ex.getBody();
        problem.setTitle("Niepoprawne dane");
        problem.setDetail("Popraw zaznaczone pola.");
        problem.setProperty("errors", errors);

        return super.handleMethodArgumentNotValid(ex, headers, status, request);
    }
}
