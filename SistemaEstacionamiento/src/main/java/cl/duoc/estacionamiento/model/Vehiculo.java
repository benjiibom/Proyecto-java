package cl.duoc.estacionamiento.model;

public abstract class Vehiculo implements CalculableTarifa {

    private int id;
    private String patente;
    private String marca;
    private String modelo;
    private int horasEstacionamiento;

    protected Vehiculo(String patente, String marca, String modelo, int horasEstacionamiento) {
        setPatente(patente);
        setMarca(marca);
        setModelo(modelo);
        setHorasEstacionamiento(horasEstacionamiento);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo");
        }
        this.id = id;
    }

    public String getPatente() {
        return patente;
    }

    public void setPatente(String patente) {
        if (patente == null || patente.isBlank()) {
            throw new IllegalArgumentException("La patente no puede estar vacía");
        }
        this.patente = patente.trim();
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca no puede estar vacía");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("El modelo no puede estar vacío");
        }
        this.modelo = modelo.trim();
    }

    public int getHorasEstacionamiento() {
        return horasEstacionamiento;
    }

    public void setHorasEstacionamiento(int horasEstacionamiento) {
        if (horasEstacionamiento <= 0) {
            throw new IllegalArgumentException("Las horas de estacionamiento deben ser mayores a 0");
        }
        this.horasEstacionamiento = horasEstacionamiento;
    }

    public abstract String getTipo();
}
