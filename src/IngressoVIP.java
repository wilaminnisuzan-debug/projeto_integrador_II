public class IngressoVIP extends Ingresso {

    // VIP pode receber filmes 2D ou 3D.
    @Override
    public void setFilme(Filme filme) {
        definirFilme(filme);
    }

    @Override
    public double getPrecoInteira() { return 48.00; }

    @Override
    public double getPrecoMeia() { return 24.00; }

    @Override
    public String getTipoIngresso() { return "VIP"; }

    @Override
    public String acessoLanchonete() {
        return "Lanchonete do cinema liberada";
    }
}
