package proyectoDeAula.MODELO;

import java.util.HashMap;
import java.util.Map;

public class usuValido {

    // Almacena: <Correo, NúmeroDeFallos>
    private static Map<String, Integer> intentosPorUsuario = new HashMap<>();
    private static final int LIMITE_INTENTOS = 3;

    // --- MÉTODOS ESTÁTICOS PARA GESTIÓN DE INTENTOS ---

    // 1. Verificar si ya está bloqueado antes de intentar nada
    public static boolean estaBloqueado(String correo) {
        if (correo == null) return false;
        return intentosPorUsuario.getOrDefault(correo, 0) >= LIMITE_INTENTOS;
    }

    // 2. Registrar un fallo y devolver cuántos intentos le quedan
    // Retorna -1 si ya se bloqueó en este intento
    public static int registrarFallo(String correo) {
        if (correo == null) return 0;
        
        int actuales = intentosPorUsuario.getOrDefault(correo, 0);
        actuales++;
        intentosPorUsuario.put(correo, actuales);

        if (actuales >= LIMITE_INTENTOS) {
            return -1; // Código para indicar bloqueo
        } else {
            return LIMITE_INTENTOS - actuales; // Retorna intentos restantes (2 o 1)
        }
    }

    // 3. Limpiar historial (cuando loguea con éxito)
    public static void limpiarFallos(String correo) {
        if (correo != null) {
            intentosPorUsuario.remove(correo);
        }
    }
}