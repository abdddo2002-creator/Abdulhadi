package de.unibremen.cs.swp.bokerfi.api.advice;


import de.unibremen.cs.swp.bokerfi.api.response.BokerfiErrorResponseBody;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import org.springframework.http.HttpStatus;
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

        if (ex.getBokerfiErrorCode() == BokerfiErrorCode.VERSION_CONFLICT) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse); // 409
        }

        return ResponseEntity.badRequest().body(errorResponse);
    }
}