package proyectoDeAula.MODELO;

import java.util.ArrayList;
import java.util.List;

public class BotiquinRegistro {
    private int idBotiquinRegistro;
    private int idUsuario;
    private String nombreUsuario; // Para mostrar en reportes sin hacer otro query
    private String cursoParalelo;
    private int aula;
    private String codigoBotiquin;
    private String recibeTutor;
    
    // Lista de archivos adjuntos (Evidencias)
    private List<BotiquinArchivo> listaArchivos;

    public BotiquinRegistro() {
        this.listaArchivos = new ArrayList<>();
    }

    // Getters y Setters
    public int getIdBotiquinRegistro() { return idBotiquinRegistro; }
    public void setIdBotiquinRegistro(int idBotiquinRegistro) { this.idBotiquinRegistro = idBotiquinRegistro; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    public String getCursoParalelo() { return cursoParalelo; }
    public void setCursoParalelo(String cursoParalelo) { this.cursoParalelo = cursoParalelo; }

    public int getAula() { return aula; }
    public void setAula(int aula) { this.aula = aula; }

    public String getCodigoBotiquin() { return codigoBotiquin; }
    public void setCodigoBotiquin(String codigoBotiquin) { this.codigoBotiquin = codigoBotiquin; }

    public String getRecibeTutor() { return recibeTutor; }
    public void setRecibeTutor(String recibeTutor) { this.recibeTutor = recibeTutor; }

    public List<BotiquinArchivo> getListaArchivos() { return listaArchivos; }
    public void setListaArchivos(List<BotiquinArchivo> listaArchivos) { this.listaArchivos = listaArchivos; }
    
    // Método auxiliar para agregar archivo
    public void agregarArchivo(BotiquinArchivo archivo) {
        this.listaArchivos.add(archivo);
    }
}