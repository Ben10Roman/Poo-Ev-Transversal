package cl.duoc.rentadeequipos.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class ArriendoKayak extends Arriendo implements Calculable{
    private int capacidad;
    private String tipoKayak;

    public ArriendoKayak() {
    }

    public ArriendoKayak(String codigoArriendo, Cliente clienteAsociado, String fechaInicio, String fechaTermino, String estado, String marca, String modelo, String valor, int capacidad, String tipoKayak) {
        super(codigoArriendo, clienteAsociado, fechaInicio, fechaTermino, estado, marca, modelo, valor);
        this.capacidad = capacidad;
        this.tipoKayak = tipoKayak;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(int capacidad) {
        this.capacidad = capacidad;
    }

    public String getTipoKayak() {
        return tipoKayak;
    }

    public void setTipoKayak(String tipoKayak) {
        this.tipoKayak = tipoKayak;
    }

    @Override
    public double calcularValor() {

        LocalDate inicio = LocalDate.parse(getFechaInicio());
        LocalDate termino = LocalDate.parse(getFechaTermino());

        long dias = ChronoUnit.DAYS.between(inicio, termino) + 1;
        return dias * 25000;
    }

    @Override
    public String toString() {
        return super.toString() + "ArriendoKayak{" +
                "capacidad=" + capacidad +
                ", tipoKayak='" + tipoKayak + '\'' +
                '}';
    }
}
