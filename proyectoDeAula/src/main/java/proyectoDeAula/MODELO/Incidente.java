package proyectoDeAula.MODELO;

import java.sql.Date;
import java.sql.Time;
import java.util.List;

public class Incidente {

    private int idIncidente;
    private int idUsuario; // Changed from idDatosDocente to match DB foreign key
    private String tipoIncidente;
    private Date fecha;
    private Time hora;
    private String lugar;
    private String cargo; // Added to match DB column

    // --- Fields matching database columns ---
    private String actividadRealizada;
    private String descripcion;
    private String huboTestigos;
    private String nombreTestigo;
    private String huboLesiones;
    private String parteCuerpoAfec;
    private String requirioAtencion;
    private String descripAtencion;
    private String factoresContribuyentes;
    private String pudoEvitar;
    private String causaPrincipal;
    private String medidas;
    private String reportoCoordina;
    private String nombreCoordinador;

    // Relationships
    private users usuarioObj; // To store user details for display
    private List<Evidencia> listaEvidencias;

    public Incidente() {
    }

    // --- GETTERS AND SETTERS ---
    public int getIdIncidente() {
        return idIncidente;
    }

    public void setIdIncidente(int idIncidente) {
        this.idIncidente = idIncidente;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getTipoIncidente() {
        return tipoIncidente;
    }

    public void setTipoIncidente(String tipoIncidente) {
        this.tipoIncidente = tipoIncidente;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public Time getHora() {
        return hora;
    }

    public void setHora(Time hora) {
        this.hora = hora;
    }

    public String getLugar() {
        return lugar;
    }

    public void setLugar(String lugar) {
        this.lugar = lugar;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public String getActividadRealizada() {
        return actividadRealizada;
    }

    public void setActividadRealizada(String actividadRealizada) {
        this.actividadRealizada = actividadRealizada;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getHuboTestigos() {
        return huboTestigos;
    }

    public void setHuboTestigos(String huboTestigos) {
        this.huboTestigos = huboTestigos;
    }

    public String getNombreTestigo() {
        return nombreTestigo;
    }

    public void setNombreTestigo(String nombreTestigo) {
        this.nombreTestigo = nombreTestigo;
    }

    public String getHuboLesiones() {
        return huboLesiones;
    }

    public void setHuboLesiones(String huboLesiones) {
        this.huboLesiones = huboLesiones;
    }

    public String getParteCuerpoAfec() {
        return parteCuerpoAfec;
    }

    public void setParteCuerpoAfec(String parteCuerpoAfec) {
        this.parteCuerpoAfec = parteCuerpoAfec;
    }

    public String getRequirioAtencion() {
        return requirioAtencion;
    }

    public void setRequirioAtencion(String requirioAtencion) {
        this.requirioAtencion = requirioAtencion;
    }

    public String getDescripAtencion() {
        return descripAtencion;
    }

    public void setDescripAtencion(String descripAtencion) {
        this.descripAtencion = descripAtencion;
    }

    public String getFactoresContribuyentes() {
        return factoresContribuyentes;
    }

    public void setFactoresContribuyentes(String factoresContribuyentes) {
        this.factoresContribuyentes = factoresContribuyentes;
    }

    public String getPudoEvitar() {
        return pudoEvitar;
    }

    public void setPudoEvitar(String pudoEvitar) {
        this.pudoEvitar = pudoEvitar;
    }

    public String getCausaPrincipal() {
        return causaPrincipal;
    }

    public void setCausaPrincipal(String causaPrincipal) {
        this.causaPrincipal = causaPrincipal;
    }

    public String getMedidas() {
        return medidas;
    }

    public void setMedidas(String medidas) {
        this.medidas = medidas;
    }

    public String getReportoCoordina() {
        return reportoCoordina;
    }

    public void setReportoCoordina(String reportoCoordina) {
        this.reportoCoordina = reportoCoordina;
    }

    public String getNombreCoordinador() {
        return nombreCoordinador;
    }

    public void setNombreCoordinador(String nombreCoordinador) {
        this.nombreCoordinador = nombreCoordinador;
    }

    public users getUsuarioObj() {
        return usuarioObj;
    }

    public void setUsuarioObj(users usuarioObj) {
        this.usuarioObj = usuarioObj;
    }

    public List<Evidencia> getListaEvidencias() {
        return listaEvidencias;
    }

    public void setListaEvidencias(List<Evidencia> listaEvidencias) {
        this.listaEvidencias = listaEvidencias;
    }
    // Este método permite que el JSP encuentre la propiedad "usuario"
    public users getUsuario() {
        return this.usuarioObj;
    }
}
