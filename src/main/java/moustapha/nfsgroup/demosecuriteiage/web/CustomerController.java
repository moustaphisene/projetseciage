package moustapha.nfsgroup.demosecuriteiage.web;

import lombok.RequiredArgsConstructor;
import moustapha.nfsgroup.demosecuriteiage.config.PasswordComplexityValidator;
import moustapha.nfsgroup.demosecuriteiage.entities.Customer;
import moustapha.nfsgroup.demosecuriteiage.repository.CustomerRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint d'inscription des nouveaux utilisateurs.
 * Valide la complexité du mot de passe avant de créer le compte.
 */
@RestController
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * POST /register
     * Corps JSON attendu :
     * {
     *   "name": "Alice Dupont",
     *   "email": "alice@example.com",
     *   "mobileNumber": "771234567",
     *   "pwd": "MonMotDePasse@12"
     * }
     */
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody CustomerRegistrationRequest request) {

        // Validation de la complexité du mot de passe (min 12 caractères,
        // majuscule, minuscule, chiffre, caractère spécial)
        if (!PasswordComplexityValidator.isValid(request.pwd())) {
            return ResponseEntity.badRequest()
                .body(PasswordComplexityValidator.getValidationMessage());
        }

        Customer customer = new Customer();
        customer.setName(request.name());
        customer.setEmail(request.email());
        customer.setMobileNumber(request.mobileNumber());
        customer.setPwd(passwordEncoder.encode(request.pwd()));
        customer.setRole("ROLE_USER");          // rôle par défaut
        customer.setAccountNonLocked(true);
        customer.setFailedLoginAttempts(0);

        customerRepository.save(customer);
        return ResponseEntity.ok("Utilisateur enregistré avec succès.");
    }

    public record CustomerRegistrationRequest(
        String name,
        String email,
        String mobileNumber,
        String pwd
    ) {}
}