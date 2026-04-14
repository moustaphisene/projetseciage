package moustapha.nfsgroup.demosecuriteiage.config;

import lombok.RequiredArgsConstructor;
import moustapha.nfsgroup.demosecuriteiage.entities.Customer;
import moustapha.nfsgroup.demosecuriteiage.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Gère le comptage des tentatives de connexion échouées et le verrouillage du compte.
 * - Blocage après 3 tentatives échouées.
 * - Déverrouillage automatique après 30 minutes.
 */
@Service
@RequiredArgsConstructor
public class LoginAttemptService {

    public static final int MAX_ATTEMPTS = 3;
    private static final long LOCK_DURATION_MINUTES = 30;

    private final CustomerRepository customerRepository;

    /** Incrémente le compteur ; verrouille le compte si MAX_ATTEMPTS atteint. */
    @Transactional
    public void loginFailed(String email) {
        customerRepository.findByEmail(email).ifPresent(customer -> {
            int attempts = customer.getFailedLoginAttempts() + 1;
            customer.setFailedLoginAttempts(attempts);
            if (attempts >= MAX_ATTEMPTS) {
                customer.setAccountNonLocked(false);
                customer.setLockTime(LocalDateTime.now());
            }
            customerRepository.save(customer);
        });
    }

    /** Remet à zéro le compteur après une connexion réussie. */
    @Transactional
    public void loginSucceeded(String email) {
        customerRepository.findByEmail(email).ifPresent(customer -> {
            customer.setFailedLoginAttempts(0);
            customer.setAccountNonLocked(true);
            customer.setLockTime(null);
            customerRepository.save(customer);
        });
    }

    /** Vérifie si la durée de blocage est écoulée (déverrouillage automatique). */
    public boolean isUnlockTimeReached(Customer customer) {
        if (customer.getLockTime() == null) return false;
        return LocalDateTime.now().isAfter(
            customer.getLockTime().plusMinutes(LOCK_DURATION_MINUTES));
    }
}