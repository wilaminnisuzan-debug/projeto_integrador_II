import java.util.ArrayList;
import java.util.List;

public class MenuController {
    private final List<Filme> filmes = new ArrayList<>();

    public MenuController() {
        filmes.add(new Filme(
            "Avatar: O Caminho da Água", "James Cameron",
            "Uma aventura no incrível mundo de Pandora.",
            "Ficção científica", 192, true
        ));
        filmes.add(new Filme(
            "Divertida Mente 2", "Kelsey Mann",
            "Riley enfrenta novas emoções durante a adolescência.",
            "Animação", 96, false
        ));
        filmes.add(new Filme(
            "Velozes e Furiosos 10", "Louis Leterrier",
            "Uma família encara novos desafios e muita ação.",
            "Ação", 141, false
        ));
    }

    public List<Filme> getFilmes() {
        return List.copyOf(filmes);
    }

    public Filme selecionarFilme(int indice) {
        if (indice < 0 || indice >= filmes.size()) {
            throw new IllegalArgumentException("Filme selecionado inválido.");
        }
        return filmes.get(indice);
    }

    public Ingresso criarIngresso(String tipo, Filme filme, String horario) {
        Ingresso ingresso;

        if ("VIP".equalsIgnoreCase(tipo)) {
            ingresso = new IngressoVIP();
        } else if ("COMUM".equalsIgnoreCase(tipo)) {
            ingresso = new Ingresso();
        } else {
            throw new IllegalArgumentException("Tipo de ingresso inválido.");
        }

        ingresso.setFilme(filme);
        ingresso.setHorarioSessao(horario);
        return ingresso;
    }

    public double calcularTotal(Ingresso ingresso, int inteiras, int meias) {
        if (inteiras < 0 || meias < 0 || inteiras + meias == 0) {
            throw new IllegalArgumentException(
                "Informe pelo menos um ingresso e quantidades não negativas."
            );
        }
        return inteiras * ingresso.getPrecoInteira()
             + meias * ingresso.getPrecoMeia();
    }
}
