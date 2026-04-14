package moustapha.nfsgroup.demosecuriteiage.config;

import lombok.RequiredArgsConstructor;
import moustapha.nfsgroup.demosecuriteiage.entities.Customer;
import moustapha.nfsgroup.demosecuriteiage.repository.CustomerRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AppBankUserDetailsService implements UserDetailsService {

    private final CustomerRepository customerRepository;
    private final LoginAttemptService loginAttemptService;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Customer customer = customerRepository.findByEmail(username)
            .orElseThrow(() -> new UsernameNotFoundException(
                "Utilisateur non trouvé : " + username));

        // Déverrouillage automatique si la durée de blocage (30 min) est écoulée
        if (!customer.isAccountNonLocked() && loginAttemptService.isUnlockTimeReached(customer)) {
            customer.setAccountNonLocked(true);
            customer.setFailedLoginAttempts(0);
            customer.setLockTime(null);
            customerRepository.save(customer);
        }

        List<GrantedAuthority> authorities = List.of(
            new SimpleGrantedAuthority(customer.getRole()));

        return new User(
            customer.getEmail(),
            customer.getPwd(),
            true,                           // enabled
            true,                           // accountNonExpired
            true,                           // credentialsNonExpired
            customer.isAccountNonLocked(),  // accountNonLocked (verrouillage après 3 échecs)
            authorities
        );
    }
}