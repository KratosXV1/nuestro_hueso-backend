package cl.nuestrohueso.ms_usuarios.service;

public class RunValidator {

    public static boolean isValid(String run) {
        if (run == null || run.isBlank()) return false;
        String clean = run.replace(".", "").replace("-", "").trim().toUpperCase();
        if (clean.length() < 8 || clean.length() > 9) return false;

        try {
            int cuerpo = Integer.parseInt(clean.substring(0, clean.length() - 1));
            char dvIngresado = clean.charAt(clean.length() - 1);

            int m = 0, s = 1;
            for (; cuerpo != 0; cuerpo /= 10) {
                s = (s + cuerpo % 10 * (9 - m++ % 6)) % 11;
            }
            char dvCalculado = (char) (s != 0 ? s + 47 : 75);
            return dvIngresado == dvCalculado;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}