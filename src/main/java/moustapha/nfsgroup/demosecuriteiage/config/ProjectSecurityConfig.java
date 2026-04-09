package moustapha.nfsgroup.demosecuriteiage.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class ProjectSecurityConfig {

    @Bean
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) {
        http.csrf(csrfconfig->csrfconfig.disable())
                .authorizeHttpRequests(authorizeRequests -> authorizeRequests
                .requestMatchers("/myCards", "/myAccount", "/myBlance").authenticated()
                .requestMatchers("/contact").permitAll()
                .anyRequest().authenticated());

        http.formLogin(withDefaults());
        http.httpBasic(withDefaults());
        return http.build();
    }

    // InMemory Authentification
    // https://bcrypt-generator.com/
    // 12345 = {bcrypt}$2a$12$4HiO20HoKLeku3ka.epKGOoMIKOkHMURio80JBra9TARkxTVa1s4i
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


}