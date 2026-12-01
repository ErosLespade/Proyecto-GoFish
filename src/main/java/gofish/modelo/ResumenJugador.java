package gofish.modelo;

import java.util.Collections;
import java.util.List;

public class ResumenJugador {
    private final int id;
    private final String nombre;
    private final int cantidadCartas;
    private final List<Integer> sets;

    public ResumenJugador(int id, String nombre, int cantidadCartas, List<Integer> sets) {
        this.id = id;
        this.nombre = nombre;
        this.cantidadCartas = cantidadCartas;
        this.sets = Collections.unmodifiableList(sets);
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCantidadCartas() {
        return cantidadCartas;
    }

    public List<Integer> getSets() {
        return sets;
    }
}
