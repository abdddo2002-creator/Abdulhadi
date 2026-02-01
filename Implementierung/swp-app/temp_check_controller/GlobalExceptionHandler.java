package de.unibremen.cs.swp.bokerfi.api.advice;

import de.unibremen.cs.swp.bokerfi.api.response.BokerfiErrorResponseBody;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

        @ExceptionHandler(BokerfiException.class)
    public ResponseEntity<BokerfiErrorResponseBody> handleBokerfiException(
            final BokerfiException ex) {
        System.out.println("GlobalExceptionHandler: Caught BokerfiException " + ex.getBokerfiErrorCode());
        try {
            final BokerfiErrorResponseBody errorResponse = new BokerfiErrorResponseBody(ex.getBokerfiErrorCode());

            BokerfiErrorCode errorCode = ex.getBokerfiErrorCode();

            if (errorCode == BokerfiErrorCode.VERSION_CONFLICT
                    || errorCode == BokerfiErrorCode.EMAIL_ALREADY_EXISTS
                    || errorCode == BokerfiErrorCode.LOCATION_ALREADY_EXISTS
                    || errorCode == BokerfiErrorCode.ASSET_ALREADY_EXISTS
                    || errorCode == BokerfiErrorCode.ASSET_TYPE_ALREADY_EXISTS
                    || errorCode == BokerfiErrorCode.STATUS_CONFLICT
                    || errorCode == BokerfiErrorCode.RESERVATION_CONFLICT) {
                System.out.println("Returning 409 CONFLICT");
                return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse); // 409
            } else if (errorCode == BokerfiErrorCode.ENTITY_DOES_NOT_EXIST
                    || errorCode == BokerfiErrorCode.PERSON_NOT_FOUND) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse); // 404
            } else if (errorCode == BokerfiErrorCode.ACCESS_DENIED) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse); // 403
            } else if (errorCode == BokerfiErrorCode.LOGIN_FAILED) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse); // 401
            }

            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Throwable t) {
            System.out.println("GlobalExceptionHandler CRASHED:");
            t.printStackTrace();
            throw t;
        }
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Void> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGenericException(Exception ex) {
        System.out.println("CRITICAL EXCEPTION IN CONTROLLER (Generic):");
        ex.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getClass().getName() + ": " + ex.getMessage());
    }
}
