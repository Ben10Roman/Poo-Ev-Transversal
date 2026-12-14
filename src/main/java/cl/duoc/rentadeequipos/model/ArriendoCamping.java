package cl.duoc.rentadeequipos.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class ArriendoCamping extends Arriendo implements Calculable{
    private int capacidadCarpas;
    private int cantidadSacos;
    private String clasificacion;

    public ArriendoCamping() {
    }

    public ArriendoCamping(String codigoArriendo, Cliente clienteAsociado, String fechaInicio, String fechaTermino, String estado, String marca, String modelo, String valor, int capacidadCarpas, int cantidadSacos, String clasificacion) {
        super(codigoArriendo, clienteAsociado, fechaInicio, fechaTermino, estado, marca, modelo, valor);
        this.capacidadCarpas = capacidadCarpas;
        this.cantidadSacos = cantidadSacos;
        this.clasificacion = clasificacion;
    }

    public int getCapacidadCarpas() {
        return capacidadCarpas;
    }

    public void setCapacidadCarpas(int capacidadCarpas) {
        this.capacidadCarpas = capacidadCarpas;
    }

    public int getCantidadSacos() {
        return cantidadSacos;
    }

    public void setCantidadSacos(int cantidadSacos) {
        this.cantidadSacos = cantidadSacos;
    }

    public String getClasificacion() {
        return clasificacion;
    }

    public void setClasificacion(String clasificacion) {
        this.clasificacion = clasificacion;
    }

    @Override
    public double calcularValor() {

        LocalDate inicio = LocalDate.parse(getFechaInicio());
        LocalDate termino = LocalDate.parse(getFechaTermino());

        long dias = ChronoUnit.DAYS.between(inicio, termino) + 1;
        return dias * 20000;
    }

    @Override
    public String toString() {
        return super.toString() + "ArriendoCamping{" +
                "capacidadCarpas=" + capacidadCarpas +
                ", cantidadSacos=" + cantidadSacos +
                ", clasificacion='" + clasificacion + '\'' +
                '}';
    }
}
