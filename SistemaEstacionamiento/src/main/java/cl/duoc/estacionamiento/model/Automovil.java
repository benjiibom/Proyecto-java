package cl.duoc.estacionamiento.model;

public class Automovil extends Vehiculo {

    public static final String TIPO = "Automovil";
    private static final double TARIFA_HORA = 1500;

    private int cantidadPuertas;

    public Automovil(String patente, String marca, String modelo, int horasEstacionamiento, int cantidadPuertas) {
        super(patente, marca, modelo, horasEstacionamiento);
        setCantidadPuertas(cantidadPuertas);
    }

    public int getCantidadPuertas() {
        return cantidadPuertas;
    }

    public void setCantidadPuertas(int cantidadPuertas) {
        if (cantidadPuertas <= 0) {
            throw new IllegalArgumentException("La cantidad de puertas debe ser mayor a 0");
        }
        this.cantidadPuertas = cantidadPuertas;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularTarifa() {
        return getHorasEstacionamiento() * TARIFA_HORA;
    }
}
