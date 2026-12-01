package gofish.vista;

import gofish.modelo.EstadoJuego;

public interface IVista {
    void iniciar();

    void mostrarEstado(EstadoJuego estado);

    void mostrarMensaje(String mensaje);

    void mostrarError(String error);
}
