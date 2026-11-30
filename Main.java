import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class Main {
    private static final MenuController controller = new MenuController();
    private static final Path WEB_DIR = Path.of("web").toAbsolutePath().normalize();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/api/filmes", exchange -> {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                responder(exchange, 405, "Método não permitido", "text/plain; charset=UTF-8");
                return;
            }
            StringBuilder json = new StringBuilder("[");
            var filmes = controller.getFilmes();
            for (int i = 0; i < filmes.size(); i++) {
                Filme f = filmes.get(i);
                if (i > 0) json.append(",");
                json.append("{")
                    .append("\"id\":").append(i).append(",")
                    .append("\"nome\":\"").append(escapar(f.getNome())).append("\",")
                    .append("\"diretor\":\"").append(escapar(f.getDiretor())).append("\",")
                    .append("\"descricao\":\"").append(escapar(f.getDescricao())).append("\",")
                    .append("\"genero\":\"").append(escapar(f.getGenero())).append("\",")
                    .append("\"duracao\":").append(f.getDuracao()).append(",")
                    .append("\"filme3D\":").append(f.isFilme3D())
                    .append("}");
            }
            json.append("]");
            responder(exchange, 200, json.toString(), "application/json; charset=UTF-8");
        });

        server.createContext("/api/compra", exchange -> processarCompra(exchange));
        server.createContext("/", exchange -> servirArquivo(exchange));

        server.start();
        System.out.println("Sistema de Cinema iniciado!");
        System.out.println("Acesse: http://localhost:8080");
    }

    private static void processarCompra(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            responder(exchange, 405, "Método não permitido", "text/plain; charset=UTF-8");
            return;
        }

        try {
            String corpo = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            Map<String, String> dados = parseForm(corpo);

            int filmeId = Integer.parseInt(dados.getOrDefault("filmeId", "-1"));
            String tipo = dados.getOrDefault("tipo", "");
            String horario = dados.getOrDefault("horario", "");
            int inteiras = Integer.parseInt(dados.getOrDefault("inteiras", "0"));
            int meias = Integer.parseInt(dados.getOrDefault("meias", "0"));

            Filme filme = controller.selecionarFilme(filmeId);
            Ingresso ingresso = controller.criarIngresso(tipo, filme, horario);
            double total = controller.calcularTotal(ingresso, inteiras, meias);

            String json = "{"
                + "\"sucesso\":true,"
                + "\"filme\":\"" + escapar(filme.getNome()) + "\","
                + "\"diretor\":\"" + escapar(filme.getDiretor()) + "\","
                + "\"genero\":\"" + escapar(filme.getGenero()) + "\","
                + "\"duracao\":" + filme.getDuracao() + ","
                + "\"filme3D\":" + filme.isFilme3D() + ","
                + "\"tipo\":\"" + ingresso.getTipoIngresso() + "\","
                + "\"horario\":\"" + escapar(ingresso.getHorarioSessao()) + "\","
                + "\"inteiras\":" + inteiras + ","
                + "\"meias\":" + meias + ","
                + "\"precoInteira\":" + ingresso.getPrecoInteira() + ","
                + "\"precoMeia\":" + ingresso.getPrecoMeia() + ","
                + "\"total\":" + String.format(java.util.Locale.US, "%.2f", total) + ","
                + "\"lanchonete\":\"" + escapar(ingresso.acessoLanchonete()) + "\""
                + "}";

            responder(exchange, 200, json, "application/json; charset=UTF-8");
        } catch (Exception e) {
            String mensagem = e.getMessage() == null ? "Não foi possível concluir a compra." : e.getMessage();
            responder(exchange, 400,
                "{\"sucesso\":false,\"erro\":\"" + escapar(mensagem) + "\"}",
                "application/json; charset=UTF-8");
        }
    }

    private static void servirArquivo(HttpExchange exchange) throws IOException {
        String caminho = exchange.getRequestURI().getPath();
        if ("/".equals(caminho)) caminho = "/index.html";

        Path arquivo = WEB_DIR.resolve(caminho.substring(1)).normalize();
        if (!arquivo.startsWith(WEB_DIR) || !Files.exists(arquivo) || Files.isDirectory(arquivo)) {
            responder(exchange, 404, "Arquivo não encontrado", "text/plain; charset=UTF-8");
            return;
        }

        String nome = arquivo.getFileName().toString();
        String tipo = nome.endsWith(".css") ? "text/css; charset=UTF-8"
                    : nome.endsWith(".js") ? "application/javascript; charset=UTF-8"
                    : "text/html; charset=UTF-8";

        byte[] conteudo = Files.readAllBytes(arquivo);
        exchange.getResponseHeaders().set("Content-Type", tipo);
        exchange.sendResponseHeaders(200, conteudo.length);
        exchange.getResponseBody().write(conteudo);
        exchange.close();
    }

    private static Map<String, String> parseForm(String corpo) {
        Map<String, String> dados = new HashMap<>();
        for (String parte : corpo.split("&")) {
            String[] item = parte.split("=", 2);
            String chave = URLDecoder.decode(item[0], StandardCharsets.UTF_8);
            String valor = item.length > 1
                ? URLDecoder.decode(item[1], StandardCharsets.UTF_8) : "";
            dados.put(chave, valor);
        }
        return dados;
    }

    private static String escapar(String texto) {
        return texto.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "");
    }

    private static void responder(HttpExchange exchange, int status,
                                  String resposta, String contentType) throws IOException {
        byte[] bytes = resposta.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
