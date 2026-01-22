package proyectoDeAula.MODELO;

import java.sql.Date;

public class BotiquinDetalle {

    // --- CAMPOS DE LA BASE DE DATOS (TABLA botiquindetalle) ---
    private int idBotiquinDetalle; // <--- CAMPO NUEVO (PRIMARY KEY)
    private int idBotiquinItem;    // FK del Insumo
    private int idBotiquinRegistro; // FK del Registro (Cabecera)
    
    private int cantidadAdquirida;
    private int consumo;           // COMUMOREALIZADO
    private int saldo;             // SALDOINVENTARIO
    private Date fechaExpiracion;

    // --- CAMPOS EXTRAS (Información visual del catálogo) ---
    private String nombreItem;     // INSUMOMEDICO
    private String presentacion;   // PRESENTACIONINSUMO
    private int cantidadRequerida; // CANTIDADREQUERIDAINSUMO
    
    // --- CAMPOS DE CONTROL (Para lógica del Servlet) ---
    private int idItemOriginal;    // Sirve para rastrear ediciones en el Servlet

    // ==========================================
    // GETTERS Y SETTERS
    // ==========================================

    // 1. ID ÚNICO DE LA FILA (Vital para tu corrección)
    public int getIdBotiquinDetalle() {
        return idBotiquinDetalle;
    }

    public void setIdBotiquinDetalle(int idBotiquinDetalle) {
        this.idBotiquinDetalle = idBotiquinDetalle;
    }

    // 2. FK DEL INSUMO
    public int getIdBotiquinItem() {
        return idBotiquinItem;
    }

    public void setIdBotiquinItem(int idBotiquinItem) {
        this.idBotiquinItem = idBotiquinItem;
    }

    // 3. FK DEL REGISTRO
    public int getIdBotiquinRegistro() {
        return idBotiquinRegistro;
    }

    public void setIdBotiquinRegistro(int idBotiquinRegistro) {
        this.idBotiquinRegistro = idBotiquinRegistro;
    }

    // 4. CANTIDADES Y FECHAS
    public int getCantidadAdquirida() {
        return cantidadAdquirida;
    }

    public void setCantidadAdquirida(int cantidadAdquirida) {
        this.cantidadAdquirida = cantidadAdquirida;
    }

    public int getConsumo() {
        return consumo;
    }

    public void setConsumo(int consumo) {
        this.consumo = consumo;
    }

    public int getSaldo() {
        return saldo;
    }

    public void setSaldo(int saldo) {
        this.saldo = saldo;
    }

    public Date getFechaExpiracion() {
        return fechaExpiracion;
    }

    public void setFechaExpiracion(Date fechaExpiracion) {
        this.fechaExpiracion = fechaExpiracion;
    }

    // 5. DATOS VISUALES (Nombre, presentación)
    public String getNombreItem() {
        return nombreItem;
    }

    public void setNombreItem(String nombreItem) {
        this.nombreItem = nombreItem;
    }

    public String getPresentacion() {
        return presentacion;
    }

    public void setPresentacion(String presentacion) {
        this.presentacion = presentacion;
    }

    public int getCantidadRequerida() {
        return cantidadRequerida;
    }

    public void setCantidadRequerida(int cantidadRequerida) {
        this.cantidadRequerida = cantidadRequerida;
    }

    // 6. CONTROL
    public int getIdItemOriginal() {
        return idItemOriginal;
    }

    public void setIdItemOriginal(int idItemOriginal) {
        this.idItemOriginal = idItemOriginal;
    }
}