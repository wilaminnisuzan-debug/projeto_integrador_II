public class Ingresso {
    private Filme filme;
    private String horarioSessao;

    // Ingresso comum aceita somente filmes que não sejam 3D.
    public void setFilme(Filme filme) {
        if (filme == null) {
            throw new IllegalArgumentException("Selecione um filme.");
        }
        if (filme.isFilme3D()) {
            throw new IllegalArgumentException(
                "Ingresso comum não permite filmes 3D. Escolha um filme 2D ou um ingresso VIP."
            );
        }
        this.filme = filme;
    }

    // Método protegido para a classe VIP aplicar sua própria regra.
    protected void definirFilme(Filme filme) {
        if (filme == null) {
            throw new IllegalArgumentException("Selecione um filme.");
        }
        this.filme = filme;
    }

    public Filme getFilme() { return filme; }

    public void setHorarioSessao(String horarioSessao) {
        if (horarioSessao == null || horarioSessao.isBlank()) {
            throw new IllegalArgumentException("Selecione um horário.");
        }
        this.horarioSessao = horarioSessao;
    }

    public String getHorarioSessao() { return horarioSessao; }
    public double getPrecoInteira() { return 24.00; }
    public double getPrecoMeia() { return 12.00; }
    public String getTipoIngresso() { return "Comum"; }

    public String acessoLanchonete() {
        return "Compre um ingresso VIP";
    }
}
