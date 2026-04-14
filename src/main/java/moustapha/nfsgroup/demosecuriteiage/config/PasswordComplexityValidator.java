package moustapha.nfsgroup.demosecuriteiage.config;

import java.util.regex.Pattern;

/**
 * Valide la complexité d'un mot de passe selon les critères :
 *  - Au moins 12 caractères
 *  - Au moins une lettre majuscule
 *  - Au moins une lettre minuscule
 *  - Au moins un chiffre
 *  - Au moins un caractère spécial (non alphanumérique)
 */
public final class PasswordComplexityValidator {

    private static final int MIN_LENGTH = 12;
    private static final Pattern UPPERCASE = Pattern.compile("[A-Z]");
    private static final Pattern LOWERCASE = Pattern.compile("[a-z]");
    private static final Pattern DIGIT     = Pattern.compile("[0-9]");
    private static final Pattern SPECIAL   = Pattern.compile("[^A-Za-z0-9]");

    private PasswordComplexityValidator() {}

    public static boolean isValid(String password) {
        if (password == null || password.length() < MIN_LENGTH) return false;
        return UPPERCASE.matcher(password).find()
            && LOWERCASE.matcher(password).find()
            && DIGIT.matcher(password).find()
            && SPECIAL.matcher(password).find();
    }

    public static String getValidationMessage() {
        return "Le mot de passe doit contenir au moins " + MIN_LENGTH + " caractères "
            + "incluant une majuscule, une minuscule, un chiffre et un caractère spécial.";
    }
}