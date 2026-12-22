// static/js/search.js
// 1. elementet e faqes
const input = document.querySelector("#q");
const list = document.querySelector("#results");
const message = document.querySelector("#message");

// adresat i shkruan Thymeleaf-i me @{} te atributet data-
const api = input.dataset.api;                 // /api/quotes
const quotePage = input.dataset.quotePage;     // /pages/quotes
const authorPage = input.dataset.authorPage;   // /pages/authors

// GET /api/quotes/search?q=dija
async function search(text) {
    // API-ja kthen [] për më pak se 2 shkronja (SPEC §9): s'ka nevojë për kërkesë
    if (text.trim().length < 2) {
        list.replaceChildren();
        message.textContent = "Shkruani të paktën 2 shkronja.";
        return;
    }

    // 2. ?q=dija, me shkronjat e koduara (ë → %C3%AB)
    const params = new URLSearchParams({ q: text });

    // 3. kërkesa; faqja s'rifreskohet
    const response = await fetch(api + "/search?" + params);

    // 4. 4xx ose 5xx: s'ka listë
    if (!response.ok) {
        message.textContent = "Gabim: " + response.status;
        return;
    }

    // 5. JSON → listë objektesh
    const quotes = await response.json();
    show(quotes);
}

function show(quotes) {
    // 1. fshij rezultatet e vjetra
    list.replaceChildren();

    // 2. sa u gjetën
    message.textContent = quotes.length + " thënie";
    if (quotes.length === 0) {
        message.textContent = "Asnjë thënie";
    }

    // 3. një <li> për çdo thënie
    for (const quote of quotes) {
        const li = document.createElement("li");
        li.className = "result-list__item";

        // 4. sfida 1: teksti si link te faqja e thënies; textContent: teksti mbetet tekst
        const link = document.createElement("a");
        link.className = "cell-quote";
        link.href = quotePage + "/" + quote.id;
        link.textContent = quote.text;

        // autori, link te faqja e tij
        const author = document.createElement("a");
        author.href = authorPage + "/" + quote.authorId;
        author.textContent = quote.authorName;

        const meta = document.createElement("div");
        meta.className = "cell-meta";
        meta.append(author);
        // sfida 2: tag-et pas autorit, me #, vetëm kur ka
        if (quote.tags.length > 0) {
            meta.append(" · #" + quote.tags.join(" #"));
        }

        const body = document.createElement("div");
        body.append(link, meta);

        addEdit(body, quote)

        // 5. butoni, me id-në e thënies
        const button = document.createElement("button");
        button.type = "button";
        button.className = "btn btn--danger btn--sm";
        button.textContent = "Fshije";
        button.addEventListener("click", () => remove(quote.id, li));

        // 6. "Shpjego" dhe shpjegimi shkojnë poshtë thënies, te body
        addExplain(body, quote.id);

        li.append(body, button);
        list.append(li);
    }
}

// butoni "Shpjego" pas çdo thënieje
function addExplain(li, id) {
    const button = document.createElement("button");
    button.type = "button";
    button.className = "btn btn--ghost btn--sm";
    button.textContent = "Shpjego";
    button.addEventListener("click", () => explain(id, li, button));
    li.append(button);
}

// GET /api/quotes/1/explain
async function explain(id, li, button) {
    // 1. modeli do kohë: tregoje, dhe mos lejo klik të dytë
    button.disabled = true;
    button.textContent = "Duke menduar…";

    // 2. te endpoint-i ynë, jo te Groq: çelësi s'del në shfletues
    const response = await fetch(api + "/" + id + "/explain", {
        headers: {
            "X-Requested-With": "XMLHttpRequest"
        }
    });
    button.remove();

    // 3. 401, 500: mesazh, faqja mbetet
    if (!response.ok) {
        message.textContent = "S'u shpjegua: " + response.status;
        return;
    }

    // 4. shpjegimi poshtë thënies, si tekst
    const data = await response.json();
    const p = document.createElement("p");
    p.textContent = data.explanation;
    li.append(p);
}

// DELETE /api/quotes/3
async function remove(id, li) {
    // 1. DELETE; JSESSIONID shkon vetë
    const response = await fetch(api + "/" + id, {
        method: "DELETE",
        // 2. pa këtë: 401 hap dritaren e login-it
        headers: {
            "X-Requested-With": "XMLHttpRequest"
        }
    });

    // 3. 204: hiqe rreshtin nga faqja
    if (response.ok) {
        li.remove();
        return;
    }

    // 4. 401 ose 403: trego statusin
    message.textContent = "S'u fshi: " + response.status;
}

// 6. çdo shkronjë e re → kërkim, por vetëm kur ndalet shtypja
let timer;
input.addEventListener("input", () => {
    // 1. anulo kërkimin që po priste
    clearTimeout(timer);
    // 2. prit 300 ms pa shkronjë të re
    timer = setTimeout(() => search(input.value), 300);
});

// 7. faqja sapo u hap
search(input.value);
