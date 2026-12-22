// static/js/authors.js
// 1. tabela dhe adresa e API-së
const table = document.querySelector("#authors");
const authorsApi = table.dataset.api;

// 2. një dëgjues për çdo buton "Thëniet"
for (const button of table.querySelectorAll("button")) {
    button.addEventListener("click", () => {
        // 3. <ul class="quotes"> në të njëjtin rresht
        const row = button.closest("tr");
        const quotesList = row.querySelector(".quotes");
        loadQuotes(button.dataset.id, quotesList);
    });
}

// GET /api/authors/1/quotes
async function loadQuotes(authorId, quotesList) {
    // 1. kërkesa, pa rifreskim
    const url = authorsApi + "/" + authorId + "/quotes";
    const response = await fetch(url);

    // 2. 404 ose 500: mesazh, jo listë
    if (!response.ok) {
        quotesList.textContent = "Gabim: " + response.status;
        return;
    }

    // 3. JSON → listë objektesh
    const quotes = await response.json();
    showQuotes(quotes, quotesList);
}

function showQuotes(quotes, quotesList) {
    // 1. fshij çka ishte aty
    quotesList.replaceChildren();

    // 2. autor pa thënie
    if (quotes.length === 0) {
        quotesList.textContent = "Asnjë thënie";
        return;
    }

    // 3. një <li> për çdo thënie, si tekst
    for (const quote of quotes) {
        const li = document.createElement("li");
        li.textContent = quote.text;
        quotesList.append(li);
    }
}
