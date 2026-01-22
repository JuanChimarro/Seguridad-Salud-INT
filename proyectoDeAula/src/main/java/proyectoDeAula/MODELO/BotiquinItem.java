package proyectoDeAula.MODELO;

public class BotiquinItem {
    private int idBotiquinItem;
    private String insumoMedico;
    private String presentacion;
    private int cantidadRequerida;

    public BotiquinItem() {
    }

    public BotiquinItem(int idBotiquinItem, String insumoMedico, String presentacion, int cantidadRequerida) {
        this.idBotiquinItem = idBotiquinItem;
        this.insumoMedico = insumoMedico;
        this.presentacion = presentacion;
        this.cantidadRequerida = cantidadRequerida;
    }

    // Getters y Setters
    public int getIdBotiquinItem() { return idBotiquinItem; }
    public void setIdBotiquinItem(int idBotiquinItem) { this.idBotiquinItem = idBotiquinItem; }
    
    public String getInsumoMedico() { return insumoMedico; }
    public void setInsumoMedico(String insumoMedico) { this.insumoMedico = insumoMedico; }
    
    public String getPresentacion() { return presentacion; }
    public void setPresentacion(String presentacion) { this.presentacion = presentacion; }
    
    public int getCantidadRequerida() { return cantidadRequerida; }
    public void setCantidadRequerida(int cantidadRequerida) { this.cantidadRequerida = cantidadRequerida; }
}