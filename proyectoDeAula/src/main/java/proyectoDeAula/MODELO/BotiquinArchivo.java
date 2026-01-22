package proyectoDeAula.MODELO;

public class BotiquinArchivo {
    private int idBotiquinArchivo;
    private int idBotiquinRegistro;
    private String nombreArchivo;
    private String rutaArchivo;
    private String tipoArchivo;
private int IdRegistroDestino;

    public void setIdRegistroDestino(int IdRegistroDestino) {
        this.IdRegistroDestino = IdRegistroDestino;
    }

    public int getIdRegistroDestino() {
        return IdRegistroDestino;
    }
    public BotiquinArchivo() {}

    public BotiquinArchivo(int id, String nombre, String ruta, String tipo) {
        this.idBotiquinArchivo = id;
        this.nombreArchivo = nombre;
        this.rutaArchivo = ruta;
        this.tipoArchivo = tipo;
    }

    // Getters y Setters
    public int getIdBotiquinArchivo() { return idBotiquinArchivo; }
    public void setIdBotiquinArchivo(int idBotiquinArchivo) { this.idBotiquinArchivo = idBotiquinArchivo; }

    public int getIdBotiquinRegistro() { return idBotiquinRegistro; }
    public void setIdBotiquinRegistro(int idBotiquinRegistro) { this.idBotiquinRegistro = idBotiquinRegistro; }

    public String getNombreArchivo() { return nombreArchivo; }
    public void setNombreArchivo(String nombreArchivo) { this.nombreArchivo = nombreArchivo; }

    public String getRutaArchivo() { return rutaArchivo; }
    public void setRutaArchivo(String rutaArchivo) { this.rutaArchivo = rutaArchivo; }

    public String getTipoArchivo() { return tipoArchivo; }
    public void setTipoArchivo(String tipoArchivo) { this.tipoArchivo = tipoArchivo; }
}