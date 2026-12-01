package gofish.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Jugador {
    private final int id;
    private final String nombre;
    private final List<Carta> mano = new ArrayList<>();
    private final List<Integer> sets = new ArrayList<>();

    public Jugador(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public int cantidadCartas() {
        return mano.size();
    }

    public int cantidadSets() {
        return sets.size();
    }

    public int cantidad(int valor) {
        int total = 0;
        for (Carta c : mano) {
            if (c.getValor() == valor) {
                total++;
            }
        }
        return total;
    }

    public void agregar(Carta carta) {
        mano.add(carta);
    }

    public void agregar(List<Carta> cartas) {
        mano.addAll(cartas);
    }

    public List<Carta> quitarTodas(int valor) {
        List<Carta> quitadas = new ArrayList<>();
        for (int i = mano.size() - 1; i >= 0; i--) {
            if (mano.get(i).getValor() == valor) {
                quitadas.add(mano.remove(i));
            }
        }
        return quitadas;
    }

    public List<Integer> formarSets() {
        List<Integer> nuevos = new ArrayList<>();
        for (int valor = 1; valor <= 13; valor++) {
            if (cantidad(valor) == 4) {
                quitarTodas(valor);
                sets.add(valor);
                nuevos.add(valor);
            }
        }
        return nuevos;
    }

    public void reiniciar() {
        mano.clear();
        sets.clear();
    }

    public List<Carta> getMano() {
        List<Carta> copia = new ArrayList<>(mano);
        Collections.sort(copia);
        return copia;
    }

    public ResumenJugador resumen() {
        return new ResumenJugador(id, nombre, mano.size(), new ArrayList<>(sets));
    }
}
