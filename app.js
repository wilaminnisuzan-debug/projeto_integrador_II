const listaFilmes = document.getElementById("listaFilmes");
const contadorFilmes = document.getElementById("contadorFilmes");
const formCompra = document.getElementById("formCompra");
const mensagem = document.getElementById("mensagem");
const resultado = document.getElementById("resultado");
const detalhesCompra = document.getElementById("detalhesCompra");
const totalFinal = document.getElementById("totalFinal");

let filmes = [];
let filmeSelecionado = null;

const moeda = valor => Number(valor).toLocaleString("pt-BR", {
    style: "currency", currency: "BRL"
});

async function carregarFilmes() {
    try {
        const resposta = await fetch("/api/filmes");
        if (!resposta.ok) throw new Error("Não foi possível carregar os filmes.");
        filmes = await resposta.json();
        contadorFilmes.textContent = `${filmes.length} filmes disponíveis`;
        listaFilmes.innerHTML = "";

        filmes.forEach(filme => {
            const card = document.createElement("label");
            card.className = "filme-card";
            card.innerHTML = `
                <input type="radio" name="filme" value="${filme.id}">
                <span class="etiqueta ${filme.filme3D ? "" : "doisd"}">${filme.filme3D ? "3D" : "2D"}</span>
                <h3>${escaparHtml(filme.nome)}</h3>
                <p>${escaparHtml(filme.genero)} · ${filme.duracao} min</p>
                <p>${escaparHtml(filme.descricao)}</p>
            `;
            card.addEventListener("click", () => {
                filmeSelecionado = filme.id;
                document.querySelectorAll(".filme-card").forEach(item => item.classList.remove("selecionado"));
                card.classList.add("selecionado");
                atualizarEstimativa();
                mensagem.textContent = "";
            });
            listaFilmes.appendChild(card);
        });
    } catch (erro) {
        listaFilmes.innerHTML = `<p class="carregando">${escaparHtml(erro.message)} Inicie o servidor Java e atualize a página.</p>`;
    }
}

function escaparHtml(texto) {
    return String(texto).replace(/[&<>"']/g, caractere => ({
        "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#039;"
    })[caractere]);
}

function tipoSelecionado() {
    return document.querySelector('input[name="tipo"]:checked').value;
}

function atualizarEstimativa() {
    const vip = tipoSelecionado() === "VIP";
    const inteira = Number(document.getElementById("inteiras").value) || 0;
    const meia = Number(document.getElementById("meias").value) || 0;
    const total = inteira * (vip ? 48 : 24) + meia * (vip ? 24 : 12);
    document.getElementById("estimativa").textContent = moeda(total);
}

["inteiras", "meias"].forEach(id => {
    document.getElementById(id).addEventListener("input", atualizarEstimativa);
});
document.querySelectorAll('input[name="tipo"]').forEach(input => {
    input.addEventListener("change", atualizarEstimativa);
});

formCompra.addEventListener("submit", async evento => {
    evento.preventDefault();
    mensagem.textContent = "";
    resultado.hidden = true;

    if (filmeSelecionado === null) {
        mensagem.textContent = "Selecione um filme para continuar.";
        return;
    }

    const dados = new URLSearchParams({
        filmeId: filmeSelecionado,
        tipo: tipoSelecionado(),
        horario: document.getElementById("horario").value,
        inteiras: document.getElementById("inteiras").value,
        meias: document.getElementById("meias").value
    });

    if (!dados.get("horario")) {
        mensagem.textContent = "Selecione o horário da sessão.";
        return;
    }

    try {
        const resposta = await fetch("/api/compra", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: dados
        });
        const compra = await resposta.json();

        if (!resposta.ok || !compra.sucesso) {
            throw new Error(compra.erro || "Não foi possível concluir a compra.");
        }

        mostrarResultado(compra);
    } catch (erro) {
        mensagem.textContent = erro.message;
    }
});

function mostrarResultado(compra) {
    const itens = [
        ["Filme", compra.filme],
        ["Diretor", compra.diretor],
        ["Gênero", compra.genero],
        ["Duração", `${compra.duracao} minutos`],
        ["Formato", compra.filme3D ? "3D" : "2D"],
        ["Tipo de ingresso", compra.tipo],
        ["Sessão", compra.horario],
        ["Ingressos inteiros", compra.inteiras],
        ["Meias-entradas", compra.meias],
        ["Acesso à lanchonete", compra.lanchonete]
    ];

    detalhesCompra.innerHTML = itens.map(([rotulo, valor]) => `
        <div class="detalhe">
            <span>${escaparHtml(rotulo)}</span>
            <strong>${escaparHtml(valor)}</strong>
        </div>
    `).join("");

    totalFinal.textContent = moeda(compra.total);
    resultado.hidden = false;
    resultado.scrollIntoView({ behavior: "smooth", block: "center" });
}

document.getElementById("novaCompra").addEventListener("click", () => {
    formCompra.reset();
    filmeSelecionado = null;
    document.querySelectorAll(".filme-card").forEach(item => item.classList.remove("selecionado"));
    document.getElementById("horario").value = "";
    document.getElementById("inteiras").value = 1;
    document.getElementById("meias").value = 0;
    resultado.hidden = true;
    mensagem.textContent = "";
    atualizarEstimativa();
    window.scrollTo({ top: 0, behavior: "smooth" });
});

carregarFilmes();
atualizarEstimativa();
