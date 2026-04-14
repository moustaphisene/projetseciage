package moustapha.nfsgroup.demosecuriteiage.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Appelé par Spring Security à chaque échec d'authentification.
 * Incrémente le compteur de tentatives et redirige vers /login?error.
 */
@Component
@RequiredArgsConstructor
public class CustomAuthenticationFailureHandler implements AuthenticationFailureHandler {

    private final LoginAttemptService loginAttemptService;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {
        String email = request.getParameter("username");
        if (email != null && !email.isBlank()) {
            loginAttemptService.loginFailed(email);
        }
        response.sendRedirect(request.getContextPath() + "/login?error");
    }
}