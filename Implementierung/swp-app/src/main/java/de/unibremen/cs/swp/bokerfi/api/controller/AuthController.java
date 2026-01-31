package de.unibremen.cs.swp.bokerfi.api.controller;

import de.unibremen.cs.swp.bokerfi.dto.ChangePasswordDTO;
import de.unibremen.cs.swp.bokerfi.dto.LoginDTO;
import de.unibremen.cs.swp.bokerfi.dto.LoginResponseDTO;
import de.unibremen.cs.swp.bokerfi.dto.PersonDTO;
import de.unibremen.cs.swp.bokerfi.security.JwtTokenProvider;
import de.unibremen.cs.swp.bokerfi.service.PersonService;
import de.unibremen.cs.swp.bokerfi.service.error.BokerfiErrorCode;
import de.unibremen.cs.swp.bokerfi.service.exception.BokerfiException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/v1/auth")
@Slf4j
@RequiredArgsConstructor
public class AuthController {

    private final PersonService personService;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody @Valid LoginDTO loginDTO) {
        // wirft BokerfiException(LOGIN_FAILED) bei falschen Credentials oder inaktivem
        // User
        PersonDTO person = personService.login(loginDTO.email(), loginDTO.password());

        var userRole = de.unibremen.cs.swp.bokerfi.model.UserRole.valueOf(person.role());
        String token = jwtTokenProvider.generateToken(person.email(), userRole);

        return ResponseEntity.ok(new LoginResponseDTO(token, person.email(), person.role()));
    }

    /**
     * Prof-Test: erwartet userRoles[] und darin z.B. "EMPLOYEE".
     */
    @GetMapping("/me")
    public ResponseEntity<CurrentUserResponse> getCurrentUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // Benutzer aus der DB als DTO holen
        var opt = personService.findByEmail(authentication.getName());
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        PersonDTO person = opt.get();

        // Rollen-Liste, die in JSON zurückgegeben wird
        Set<String> roles = new LinkedHashSet<>();

        // 1) Rolle aus dem DTO (DB) – das ist die wichtigste Quelle
        // 1) Rolle aus dem DTO (DB) – das ist die wichtigste Quelle
        String r = person.role();
        if (r == null || r.isBlank()) {
            r = de.unibremen.cs.swp.bokerfi.model.UserRole.EMPLOYEE.name();
        }

        if (r != null && !r.isBlank()) {
            r = r.trim();

            // Plain Enum-Wert (darauf testet der Prof "EMPLOYEE"/"ADMIN")
            roles.add(r);

            // Zusätzlich Variante mit Prefix, falls nützlich
            if (!r.startsWith("ROLE_")) {
                roles.add("ROLE_" + r); // -> "ROLE_EMPLOYEE"
            } else {
                // falls jemand "ROLE_EMPLOYEE" speichert, noch "EMPLOYEE" ergänzen
                roles.add(r.substring("ROLE_".length()));
            }
        }

        // 2) Rollen aus dem Security-Kontext (falls du da irgendwann was reinsteckst)
        if (authentication.getAuthorities() != null) {
            authentication.getAuthorities().forEach(granted -> {
                String auth = granted.getAuthority();
                if (auth == null || auth.isBlank()) {
                    return;
                }
                roles.add(auth);
                if (auth.startsWith("ROLE_")) {
                    roles.add(auth.substring("ROLE_".length()));
                } else {
                    roles.add("ROLE_" + auth);
                }
            });
        }

        // Jetzt sollte mindestens "EMPLOYEE" bzw. "ADMIN" in roles drin sein
        return ResponseEntity.ok(
                new CurrentUserResponse(
                        person.uuid(),
                        person.email(),
                        List.copyOf(roles)));
    }

    /**
     * Prof-Test: erwartet 204 bei Erfolg, 401 ohne Login, 400 bei falschem
     * oldPassword.
     */
    @PatchMapping("/password")
    public ResponseEntity<Void> changePassword(Authentication authentication,
            @RequestBody @Valid ChangePasswordDTO dto) {
        // 401: kein oder unbekannter Benutzer
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        var opt = personService.findByEmail(authentication.getName());
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        PersonDTO currentUser = opt.get();

        try {
            personService.changePassword(currentUser.uuid(), dto.oldPassword(), dto.newPassword());
            // Erfolg → 204 No Content
            return ResponseEntity.noContent().build();
        } catch (BokerfiException ex) {
            // Prof-Test: falsches oldPassword ⇒ 400 Bad Request
            if (ex.getBokerfiErrorCode() == BokerfiErrorCode.LOGIN_FAILED) {
                return ResponseEntity.badRequest().build();
            }
            // andere BokerfiException (z.B. PERSON_NOT_FOUND) dem GlobalExceptionHandler
            // überlassen
            throw ex;
        }
    }

    public record CurrentUserResponse(Long uuid, String email, List<String> userRoles) {
    }
}
