package models;

public class Productos {
    private Long id;
    private String nombre;
    private String tipo;
    private double precio;

    public Productos() {
    }

    public Productos(Long id, String nombre, String tipo, double precio) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.precio = precio;
    }

    public Long getId() {
        return id;
    }
    ///id= 3 tengo acceso al 3

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public Productos getCategoria() {
        return null;
    }

    public String getDescripcion() {
        return null;
    }
}
