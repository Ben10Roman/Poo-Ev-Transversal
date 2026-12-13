package cl.duoc.rentadeequipos.model;

public abstract class Arriendo {
    private String codigoArriendo;
    private Cliente clienteAsociado;
    private String fechaInicio;
    private String fechaTermino;
    private String estado;
    private String marca;
    private String modelo;
    private String valor;

    public Arriendo() {
    }

    public Arriendo(String codigoArriendo, Cliente clienteAsociado, String fechaInicio, String fechaTermino, String estado, String marca, String modelo, String valor) {
        this.codigoArriendo = codigoArriendo;
        this.clienteAsociado = clienteAsociado;
        this.fechaInicio = fechaInicio;
        this.fechaTermino = fechaTermino;
        this.estado = estado;
        this.marca = marca;
        this.modelo = modelo;
        this.valor = valor;
    }

    public String getCodigoArriendo() {
        return codigoArriendo;
    }

    public void setCodigoArriendo(String codigoArriendo) {
        this.codigoArriendo = codigoArriendo;
    }

    public Cliente getClienteAsociado() {
        return clienteAsociado;
    }

    public void setClienteAsociado(Cliente clienteAsociado) {
        this.clienteAsociado = clienteAsociado;
    }

    public String getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(String fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public String getFechaTermino() {
        return fechaTermino;
    }

    public void setFechaTermino(String fechaTermino) {
        this.fechaTermino = fechaTermino;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public String getValor() {
        return valor;
    }

    public void setValor(String valor) {
        this.valor = valor;
    }

    @Override
    public String toString() {
        return "Arriendo{" +
                "codigoArriendo='" + codigoArriendo + '\'' +
                ", clienteAsociado=" + clienteAsociado +
                ", fechaInicio='" + fechaInicio + '\'' +
                ", fechaTermino='" + fechaTermino + '\'' +
                ", estado='" + estado + '\'' +
                ", marca='" + marca + '\'' +
                ", modelo='" + modelo + '\'' +
                ", valor='" + valor + '\'' +
                '}';
    }
}
