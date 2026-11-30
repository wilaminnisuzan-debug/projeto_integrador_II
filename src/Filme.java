public class Filme {
    private final String nome;
    private final String diretor;
    private final String descricao;
    private final String genero;
    private final int duracao;
    private final boolean filme3D;

    public Filme(String nome, String diretor, String descricao,
                 String genero, int duracao, boolean filme3D) {
        this.nome = nome;
        this.diretor = diretor;
        this.descricao = descricao;
        this.genero = genero;
        this.duracao = duracao;
        this.filme3D = filme3D;
    }

    public String getNome() { return nome; }
    public String getDiretor() { return diretor; }
    public String getDescricao() { return descricao; }
    public String getGenero() { return genero; }
    public int getDuracao() { return duracao; }
    public boolean isFilme3D() { return filme3D; }
}
