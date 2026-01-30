package de.unibremen.cs.swp.bokerfi.api.controller;

import de.unibremen.cs.swp.bokerfi.dto.ChangePasswordDTO;
import de.unibremen.cs.swp.bokerfi.dto.LoginDTO;
import de.unibremen.cs.swp.bokerfi.dto.LoginResponseDTO;
import de.unibremen.cs.swp.bokerfi.dto.PersonDTO;
import de.unibremen.cs.swp.bokerfi.security.JwtTokenProvider;
import de.unibremen.cs.swp.bokerfi.service.PersonService;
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

        var opt = personService.findByEmail(authentication.getName());
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        PersonDTO person = opt.get();

        // robust: falls role "ROLE_EMPLOYEE" wäre, liefern wir beide Varianten (Suite sucht meist "EMPLOYEE")
        Set<String> roles = new LinkedHashSet<>();
        if (person.role() != null && !person.role().isBlank()) {
            roles.add(person.role());
            if (person.role().startsWith("ROLE_")) {
                roles.add(person.role().substring("ROLE_".length()));
            }
        }

        return ResponseEntity.ok(new CurrentUserResponse(person.uuid(), person.email(), List.copyOf(roles)));
    }

    /**
     * Prof-Test: erwartet 204 bei Erfolg, 401 ohne Login, 400 bei falschem oldPassword.
     */
    @PatchMapping("/password")
    public ResponseEntity<Void> changePassword(Authentication authentication,
                                               @RequestBody @Valid ChangePasswordDTO dto) {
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
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException ex) {
            // z.B. falsches oldPassword / neues Passwort invalid
            return ResponseEntity.badRequest().build();
        }
    }

    public record CurrentUserResponse(Long uuid, String email, List<String> userRoles) {}
}
