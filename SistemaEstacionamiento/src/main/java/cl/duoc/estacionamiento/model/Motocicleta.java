package cl.duoc.estacionamiento.model;

public class Motocicleta extends Vehiculo {

    public static final String TIPO = "Motocicleta";
    private static final double TARIFA_HORA = 1000;

    private int cilindrada;

    public Motocicleta(String patente, String marca, String modelo, int horasEstacionamiento, int cilindrada) {
        super(patente, marca, modelo, horasEstacionamiento);
        setCilindrada(cilindrada);
    }

    public int getCilindrada() {
        return cilindrada;
    }

    public void setCilindrada(int cilindrada) {
        if (cilindrada <= 0) {
            throw new IllegalArgumentException("La cilindrada debe ser mayor a 0");
        }
        this.cilindrada = cilindrada;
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
