package gofish.modelo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import gofish.observer.Observable;

public class Partida extends Observable implements IJuego {
    public static final int CARTAS_INICIALES = 5;
    public static final int MIN_JUGADORES = 2;
    public static final int MAX_JUGADORES = 6;

    private final List<Jugador> jugadores = new ArrayList<>();
    private final Map<String, Integer> victorias = new HashMap<>();
    private Mazo mazo = new Mazo();
    private Fase fase = Fase.ESPERANDO;
    private int turno;
    private int proximoId = 1;

    @Override
    public void unirse(String nombre) throws JuegoException {
        nombre = nombre == null ? "" : nombre.trim();
        if (nombre.isEmpty()) {
            throw new JuegoException("Tenés que poner un nombre");
        }
        if (fase != Fase.ESPERANDO) {
            throw new JuegoException("La partida ya empezó");
        }
        if (jugadores.size() >= MAX_JUGADORES) {
            throw new JuegoException("La mesa está llena (máximo " + MAX_JUGADORES + ")");
        }
        for (Jugador j : jugadores) {
            if (j.getNombre().equalsIgnoreCase(nombre)) {
                throw new JuegoException("Ya hay alguien con ese nombre");
            }
        }
        jugadores.add(new Jugador(proximoId++, nombre));
        notificarObservadores(new Evento.JugadorUnido(nombre));
        actualizado();
    }

    @Override
    public void iniciar() throws JuegoException {
        if (fase != Fase.ESPERANDO) {
            throw new JuegoException("La partida ya empezó");
        }
        if (jugadores.size() < MIN_JUGADORES) {
            throw new JuegoException("Hacen falta al menos " + MIN_JUGADORES + " jugadores");
        }
        mazo = new Mazo();
        for (Jugador j : jugadores) {
            j.reiniciar();
            for (int i = 0; i < CARTAS_INICIALES; i++) {
                j.agregar(mazo.sacar());
            }
        }
        fase = Fase.EN_JUEGO;
        turno = 0;
        notificarObservadores(new Evento.PartidaIniciada());
        for (Jugador j : jugadores) {
            revisarSets(j);
        }
        prepararTurno();
        comprobarFin();
        actualizado();
    }

    @Override
    public void pedir(int idObjetivo, int valor) throws JuegoException {
        if (fase != Fase.EN_JUEGO) {
            throw new JuegoException("La partida no está en juego");
        }
        Jugador yo = jugadores.get(turno);
        Jugador otro = buscar(idObjetivo);
        if (otro == yo) {
            throw new JuegoException("No podés pedirte cartas a vos mismo");
        }
        if (yo.cantidad(valor) == 0) {
            throw new JuegoException("Tenés que tener al menos una carta de ese valor");
        }
        boolean sigue;
        List<Carta> recibidas = otro.quitarTodas(valor);
        if (!recibidas.isEmpty()) {
            yo.agregar(recibidas);
            sigue = true;
            notificarObservadores(new Evento.CartasPedidas(yo.getNombre(), otro.getNombre(), valor, recibidas.size()));
        } else {
            Carta pescada = mazo.sacar();
            if (pescada != null) {
                yo.agregar(pescada);
            }
            sigue = pescada != null && pescada.getValor() == valor;
            notificarObservadores(new Evento.GoFish(yo.getNombre(), otro.getNombre(), valor, sigue));
        }
        revisarSets(yo);
        if (!comprobarFin()) {
            if (!sigue) {
                turno = (turno + 1) % jugadores.size();
            }
            prepararTurno();
            comprobarFin();
        }
        actualizado();
    }

    @Override
    public void nuevaPartida() throws JuegoException {
        if (fase != Fase.TERMINADA) {
            throw new JuegoException("La partida todavía no terminó");
        }
        for (Jugador j : jugadores) {
            j.reiniciar();
        }
        fase = Fase.ESPERANDO;
        notificarObservadores(new Evento.NuevaPartida());
        actualizado();
    }

    @Override
    public EstadoJuego getEstado() {
        List<ResumenJugador> resumenes = new ArrayList<>();
        for (Jugador j : jugadores) {
            resumenes.add(j.resumen());
        }
        boolean enJuego = fase == Fase.EN_JUEGO;
        List<Carta> mano = enJuego ? jugadores.get(turno).getMano() : new ArrayList<>();
        int idTurno = enJuego ? jugadores.get(turno).getId() : -1;
        return new EstadoJuego(fase, resumenes, mano, idTurno, mazo.cantidad(), new HashMap<>(victorias));
    }

    private Jugador buscar(int id) throws JuegoException {
        for (Jugador j : jugadores) {
            if (j.getId() == id) {
                return j;
            }
        }
        throw new JuegoException("Jugador inexistente");
    }

    private void actualizado() {
        notificarObservadores(new Evento.EstadoActualizado());
    }

    private void revisarSets(Jugador j) {
        for (int valor : j.formarSets()) {
            notificarObservadores(new Evento.SetFormado(j.getNombre(), valor));
        }
    }

    private void prepararTurno() {
        for (int i = 0; i < jugadores.size(); i++) {
            Jugador j = jugadores.get(turno);
            if (j.cantidadCartas() == 0) {
                for (int k = 0; k < CARTAS_INICIALES && !mazo.estaVacio(); k++) {
                    j.agregar(mazo.sacar());
                }
                revisarSets(j);
            }
            if (j.cantidadCartas() > 0) {
                return;
            }
            turno = (turno + 1) % jugadores.size();
        }
    }

    private boolean comprobarFin() {
        if (fase != Fase.EN_JUEGO) {
            return fase == Fase.TERMINADA;
        }
        if (!mazo.estaVacio()) {
            return false;
        }
        for (Jugador j : jugadores) {
            if (j.cantidadCartas() > 0) {
                return false;
            }
        }
        terminar();
        return true;
    }

    private void terminar() {
        fase = Fase.TERMINADA;
        int maximo = 0;
        for (Jugador j : jugadores) {
            maximo = Math.max(maximo, j.cantidadSets());
        }
        List<String> ganadores = new ArrayList<>();
        for (Jugador j : jugadores) {
            if (j.cantidadSets() == maximo) {
                ganadores.add(j.getNombre());
                victorias.merge(j.getNombre(), 1, Integer::sum);
            }
        }
        notificarObservadores(new Evento.PartidaTerminada(ganadores, maximo));
    }
}
