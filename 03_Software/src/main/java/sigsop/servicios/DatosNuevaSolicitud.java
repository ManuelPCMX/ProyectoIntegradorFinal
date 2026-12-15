package sigsop.servicios;

/**
 * Objeto de transferencia de datos (DTO) con los valores capturados en el formulario
 * «Nueva solicitud», tal como llegan de la interfaz (texto). El servicio los valida
 * contra RN-01 y los convierte a tipos del dominio.
 *
 * @param laboratorio identificador del laboratorio
 * @param equipo      identificador del equipo o {@value #SIN_EQUIPO}
 * @param tipoFalla   identificador del tipo de falla
 * @param descripcion descripción de la falla
 * @param impacto     «si» o «no» (¿afecta una clase o deja el laboratorio sin servicio?)
 */
public record DatosNuevaSolicitud(String laboratorio, String equipo, String tipoFalla, String descripcion,
                                  String impacto) {

    /** Valor del campo equipo cuando la falla no corresponde a un equipo específico. */
    public static final String SIN_EQUIPO = "sin-equipo";

    /** Longitud mínima de la descripción. */
    public static final int DESCRIPCION_MINIMA = 10;

    /** Longitud máxima de la descripción. */
    public static final int DESCRIPCION_MAXIMA = 1000;
}
