package moustapha.nfsgroup.demosecuriteiage.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.session.HttpSessionEventPublisher;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class ProjectSecurityConfig {

    /**
     * Chaîne de filtres de sécurité principale.
     *
     * Exigences implémentées :
     *  1. Autorisation basée sur les rôles (ROLE_USER / ROLE_ADMIN)
     *  2. Connexion HTTPS obligatoire (requiresChannel)
     *  3. Limite de 3 tentatives de connexion (via handlers personnalisés)
     *  4. Max 2 sessions concurrentes par utilisateur
     *  5. Durée de session de 5 minutes (application.properties)
     *  6. Protection contre la fixation de session (newSession après login)
     *  7. Protection contre le détournement de session (cookie HttpOnly+Secure)
     *  8. En-têtes HSTS pour forcer HTTPS côté navigateur
     */
    @Bean
    SecurityFilterChain defaultSecurityFilterChain(
            HttpSecurity http,
            CustomAuthenticationFailureHandler failureHandler,
            CustomAuthenticationSuccessHandler successHandler,
            SessionRegistry sessionRegistry) throws Exception {

        http
            // ── 1. Forcer HTTPS sur tous les endpoints ──────────────────────
            .requiresChannel(channel -> channel
                .anyRequest().requiresSecure())

            // ── CSRF : désactivé pour API REST ───────────────────────────────
            .csrf(csrf -> csrf.disable())

            // ── 2. Autorisation basée sur les rôles ──────────────────────────
            .authorizeHttpRequests(auth -> auth
                // Réservé aux administrateurs
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // Accessible aux utilisateurs et administrateurs authentifiés
                .requestMatchers("/myCards", "/myAccount", "/myBlance").hasAnyRole("USER", "ADMIN")
                // Endpoints publics (contact + inscription)
                .requestMatchers("/contact", "/register").permitAll()
                // Tout autre endpoint requiert une authentification
                .anyRequest().authenticated())

            // ── 3. Formulaire de connexion avec handlers personnalisés ────────
            //        (les handlers gèrent le comptage des tentatives)
            .formLogin(form -> form
                .failureHandler(failureHandler)   // échec → incrémente compteur
                .successHandler(successHandler)   // succès → remet à zéro
                .permitAll())

            // HTTP Basic (pour tests API)
            .httpBasic(withDefaults())

            // ── 4 & 6 & 7. Gestion des sessions ──────────────────────────────
            .sessionManagement(session -> {
                // Protection contre la FIXATION de session :
                // Un nouvel ID de session est créé après chaque authentification réussie.
                session.sessionFixation(fixation -> fixation.newSession());

                // Limite à 2 sessions concurrentes par utilisateur.
                // Si dépassé, la session la plus ancienne est invalidée.
                session.maximumSessions(2)
                    .sessionRegistry(sessionRegistry)
                    .expiredUrl("/login?expired");
            })

            // ── En-têtes de sécurité ─────────────────────────────────────────
            .headers(headers -> headers
                // HSTS : force le navigateur à utiliser HTTPS pendant 1 an
                .httpStrictTransportSecurity(hsts -> hsts
                    .includeSubDomains(true)
                    .maxAgeInSeconds(31_536_000))
                // Interdit l'affichage dans des iframes (clickjacking)
                .frameOptions(frame -> frame.deny()));

        return http.build();
    }

    // ── Registre des sessions actives (nécessaire pour maximumSessions) ──────
    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    // ── Publie les événements d'expiration de session vers Spring Security ───
    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    // ── Encodeur de mot de passe BCrypt ──────────────────────────────────────
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}