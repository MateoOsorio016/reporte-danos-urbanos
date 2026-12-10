package co.edu.reportes.escritorio.modelos;

public class Reporte {

    private int id;
    private String ciudadano;
    private String categoriaNombre;
    private String descripcion;
    private String estado;
    private String prioridad;

    public Reporte(
            int id,
            String ciudadano,
            String categoriaNombre,
            String descripcion,
            String estado,
            String prioridad) {

        this.id = id;
        this.ciudadano = ciudadano;
        this.categoriaNombre = categoriaNombre;
        this.descripcion = descripcion;
        this.estado = estado;
        this.prioridad = prioridad;
    }

    public int getId() {
        return id;
    }

    public String getCiudadano() {
        return ciudadano;
    }

    public String getCategoriaNombre() {
        return categoriaNombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getEstado() {
        return estado;
    }

    public String getPrioridad() {
        return prioridad;
    }
}