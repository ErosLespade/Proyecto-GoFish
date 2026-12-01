package gofish.modelo;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class EstadoJuego {
    private final Fase fase;
    private final List<ResumenJugador> jugadores;
    private final List<Carta> manoDelTurno;
    private final int idTurno;
    private final int cartasEnPozo;
    private final Map<String, Integer> ranking;

    public EstadoJuego(Fase fase, List<ResumenJugador> jugadores, List<Carta> manoDelTurno, int idTurno,
                       int cartasEnPozo, Map<String, Integer> ranking) {
        this.fase = fase;
        this.jugadores = Collections.unmodifiableList(jugadores);
        this.manoDelTurno = Collections.unmodifiableList(manoDelTurno);
        this.idTurno = idTurno;
        this.cartasEnPozo = cartasEnPozo;
        this.ranking = Collections.unmodifiableMap(ranking);
    }

    public Fase getFase() {
        return fase;
    }

    public List<ResumenJugador> getJugadores() {
        return jugadores;
    }

    public List<Carta> getManoDelTurno() {
        return manoDelTurno;
    }

    public int getIdTurno() {
        return idTurno;
    }

    public int getCartasEnPozo() {
        return cartasEnPozo;
    }

    public Map<String, Integer> getRanking() {
        return ranking;
    }
}
