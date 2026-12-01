package gofish.modelo;

import java.util.List;

public abstract class Evento {

    public abstract String describir();

    public static class JugadorUnido extends Evento {
        private final String nombre;

        public JugadorUnido(String nombre) {
            this.nombre = nombre;
        }

        @Override
        public String describir() {
            return nombre + " se sentó a la mesa";
        }
    }

    public static class PartidaIniciada extends Evento {
        @Override
        public String describir() {
            return "Empezó la partida: se reparten " + Partida.CARTAS_INICIALES + " cartas a cada uno";
        }
    }

    public static class CartasPedidas extends Evento {
        private final String pedidor;
        private final String objetivo;
        private final int valor;
        private final int cantidad;

        public CartasPedidas(String pedidor, String objetivo, int valor, int cantidad) {
            this.pedidor = pedidor;
            this.objetivo = objetivo;
            this.valor = valor;
            this.cantidad = cantidad;
        }

        @Override
        public String describir() {
            return pedidor + " le pidió " + Carta.nombreValor(valor) + " a " + objetivo
                    + " y se llevó " + cantidad + (cantidad == 1 ? " carta" : " cartas");
        }
    }

    public static class GoFish extends Evento {
        private final String pedidor;
        private final String objetivo;
        private final int valor;
        private final boolean pescoLoPedido;

        public GoFish(String pedidor, String objetivo, int valor, boolean pescoLoPedido) {
            this.pedidor = pedidor;
            this.objetivo = objetivo;
            this.valor = valor;
            this.pescoLoPedido = pescoLoPedido;
        }

        @Override
        public String describir() {
            String texto = pedidor + " le pidió " + Carta.nombreValor(valor) + " a " + objetivo + ": ¡Go Fish!";
            return pescoLoPedido ? texto + " Pescó justo lo que pedía y sigue" : texto;
        }
    }

    public static class SetFormado extends Evento {
        private final String jugador;
        private final int valor;

        public SetFormado(String jugador, int valor) {
            this.jugador = jugador;
            this.valor = valor;
        }

        @Override
        public String describir() {
            return jugador + " armó un set de " + Carta.nombreValor(valor);
        }
    }

    public static class PartidaTerminada extends Evento {
        private final List<String> ganadores;
        private final int sets;

        public PartidaTerminada(List<String> ganadores, int sets) {
            this.ganadores = ganadores;
            this.sets = sets;
        }

        @Override
        public String describir() {
            String quien = ganadores.size() == 1 ? "Ganó " : "Empate entre ";
            return "Terminó la partida. " + quien + String.join(", ", ganadores)
                    + " con " + sets + (sets == 1 ? " set" : " sets");
        }
    }

    public static class NuevaPartida extends Evento {
        @Override
        public String describir() {
            return "Nueva partida: esperando que alguien la inicie";
        }
    }

    public static class EstadoActualizado extends Evento {
        @Override
        public String describir() {
            return "";
        }
    }
}
