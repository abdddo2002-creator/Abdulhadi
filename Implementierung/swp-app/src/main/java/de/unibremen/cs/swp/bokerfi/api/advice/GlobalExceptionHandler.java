package de.unibremen.cs.swp.bokerfi.api.advice;


import de.unibremen.cs.swp.bokerfi.api.response.BokerfiErrorResponseBody;
import de.unibremen.cs.swp.bokerfi.api.response.BokerfiException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BokerfiException.class)
    public ResponseEntity<BokerfiErrorResponseBody> handleBokerfiException(
            final BokerfiException ex) {

        final BokerfiErrorResponseBody errorResponse =
                new BokerfiErrorResponseBody(ex.getBokerfiErrorCode());

        return ResponseEntity.badRequest().body(errorResponse);
    }
}