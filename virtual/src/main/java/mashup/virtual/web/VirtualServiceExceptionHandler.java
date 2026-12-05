package mashup.virtual.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import mashup.virtual.service.InvalidTitleException;
import mashup.virtual.service.TMDbServiceException;
import mashup.virtual.service.ThriftServiceUnavailableException;
import mashup.virtual.service.VirtualMovieNotFoundException;

@RestControllerAdvice
public class VirtualServiceExceptionHandler {

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProblemDetail handleMissingParameter(MissingServletRequestParameterException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Missing request parameter: " + e.getParameterName());
    }

    @ExceptionHandler(InvalidTitleException.class)
    public ProblemDetail handleInvalidTitle(InvalidTitleException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(VirtualMovieNotFoundException.class)
    public ProblemDetail handleMovieNotFound(VirtualMovieNotFoundException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(TMDbServiceException.class)
    public ProblemDetail handleTMDbFailure(TMDbServiceException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, e.getMessage());
    }

    @ExceptionHandler(ThriftServiceUnavailableException.class)
    public ProblemDetail handleThriftUnavailable(ThriftServiceUnavailableException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
    }
}
