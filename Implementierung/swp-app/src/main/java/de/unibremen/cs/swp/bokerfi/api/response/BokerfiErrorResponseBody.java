package de.unibremen.cs.swp.bokerfi.api.response;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;

import lombok.Getter;
@Getter
public class BokerfiErrorResponseBody extends AbstractErrorResponseBody {
    /**
     * Der Fehlercode aus der Anwendung.
     */
    private final BokerfiErrorCode errorCode;
    /**
     * Erzeugt eine neue Instanz mit dem gegebenen Fehlercode.
     *
     * @param pErrorCode Der Fehlercode aus der Service-Schicht.
     */
    public BokerfiErrorResponseBody(BokerfiErrorCode pErrorCode) {
        errorCode = pErrorCode;
    }
}
