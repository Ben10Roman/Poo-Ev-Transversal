package cl.duoc.rentadeequipos.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class ArriendoBicicleta extends Arriendo implements Calculable{

    private String tallaMarco;
    private String tipoBicicleta;

    public ArriendoBicicleta() {
    }

    public ArriendoBicicleta(String codigoArriendo, Cliente clienteAsociado, String fechaInicio, String fechaTermino, String estado, String marca, String modelo, String valor, String tallaMarco, String tipoBicicleta) {
        super(codigoArriendo, clienteAsociado, fechaInicio, fechaTermino, estado, marca, modelo, valor);
        this.tallaMarco = tallaMarco;
        this.tipoBicicleta = tipoBicicleta;
    }

    public String getTallaMarco() {
        return tallaMarco;
    }

    public void setTallaMarco(String tallaMarco) {
        this.tallaMarco = tallaMarco;
    }

    public String getTipoBicicleta() {
        return tipoBicicleta;
    }

    public void setTipoBicicleta(String tipoBicicleta) {
        this.tipoBicicleta = tipoBicicleta;
    }

    @Override
    public double calcularValor() {
        LocalDate inicio = LocalDate.parse(getFechaInicio());
        LocalDate termino = LocalDate.parse(getFechaTermino());

        long dias = ChronoUnit.DAYS.between(inicio,termino) + 1;
        return dias * 15000;
    }

    @Override
    public String toString() {
        return super.toString() +"ArriendoBicicleta{" +
                "tallaMarco='" + tallaMarco + '\'' +
                ", tipoBicicleta='" + tipoBicicleta + '\'' +
                '}';
    }
}
