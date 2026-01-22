package proyectoDeAula.MODELO;

import java.sql.Date;

public class Extintor {

    private int idUsuario;
    private int nroExtintor;
    private int capacidadLbs;
    private String codigoInventario;
    private Date fechaRecargaActual;
    private Date fechaProximaRecarga;
    private String ubicacionAula;
    // Estados: BUENO / MALO
    private String presion;
    private String sello;
    private String manometro;
    private String cilindro;
    private String manija;
    private String manguera;
    private String pintura;
    private Date fechaRecepcion;
    private String nombreCustodio;
    private int idExtintor; // <--- AÑADIR ESTO

    public Extintor() {
    }

    // GETTERS Y SETTERS
    public int getIdUsuario() {
        return idUsuario;
    }

    public int getIdExtintor() {
        return idExtintor;
    }

    public void setIdExtintor(int idExtintor) {
        this.idExtintor = idExtintor;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public int getNroExtintor() {
        return nroExtintor;
    }

    public void setNroExtintor(int nroExtintor) {
        this.nroExtintor = nroExtintor;
    }

    public int getCapacidadLbs() {
        return capacidadLbs;
    }

    public void setCapacidadLbs(int capacidadLbs) {
        this.capacidadLbs = capacidadLbs;
    }

    public String getCodigoInventario() {
        return codigoInventario;
    }

    public void setCodigoInventario(String codigoInventario) {
        this.codigoInventario = codigoInventario;
    }

    public Date getFechaRecargaActual() {
        return fechaRecargaActual;
    }

    public void setFechaRecargaActual(Date fechaRecargaActual) {
        this.fechaRecargaActual = fechaRecargaActual;
    }

    public Date getFechaProximaRecarga() {
        return fechaProximaRecarga;
    }

    public void setFechaProximaRecarga(Date fechaProximaRecarga) {
        this.fechaProximaRecarga = fechaProximaRecarga;
    }

    public String getUbicacionAula() {
        return ubicacionAula;
    }

    public void setUbicacionAula(String ubicacionAula) {
        this.ubicacionAula = ubicacionAula;
    }

    public String getPresion() {
        return presion;
    }

    public void setPresion(String presion) {
        this.presion = presion;
    }

    public String getSello() {
        return sello;
    }

    public void setSello(String sello) {
        this.sello = sello;
    }

    public String getManometro() {
        return manometro;
    }

    public void setManometro(String manometro) {
        this.manometro = manometro;
    }

    public String getCilindro() {
        return cilindro;
    }

    public void setCilindro(String cilindro) {
        this.cilindro = cilindro;
    }

    public String getManija() {
        return manija;
    }

    public void setManija(String manija) {
        this.manija = manija;
    }

    public String getManguera() {
        return manguera;
    }

    public void setManguera(String manguera) {
        this.manguera = manguera;
    }

    public String getPintura() {
        return pintura;
    }

    public void setPintura(String pintura) {
        this.pintura = pintura;
    }

    public Date getFechaRecepcion() {
        return fechaRecepcion;
    }

    public void setFechaRecepcion(Date fechaRecepcion) {
        this.fechaRecepcion = fechaRecepcion;
    }

    public String getNombreCustodio() {
        return nombreCustodio;
    }

    public void setNombreCustodio(String nombreCustodio) {
        this.nombreCustodio = nombreCustodio;
    }
}
