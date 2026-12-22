// 1. forma dhe vendi për mesazhin
const form = document.querySelector("#new-quote");
const formMessage = document.querySelector("#form-message");

let editingId = null;
const saveButton = form.querySelector("button");

function addEdit(body, quote) {
    const button = document.createElement("button");
    button.type = "button";
    button.className = "btn btn--ghost btn--sm";
    button.textContent = "Ndrysho";
    button.addEventListener("click", () => startEditing(quote));
    body.append(button);
}

function startEditing(quote) {
    // 1. thënia hyn në formë
    form.text.value = quote.text;
    form.authorId.value = quote.authorId;
    // 2. mbaje mend cilën po e ndryshojmë
    editingId = quote.id;
    saveButton.textContent = "Ruaj ndryshimin";
    // 3. gabimet e vjetra jashtë
    clearErrors();
}

form.addEventListener("submit", async (event) => {
    // 2. pa rifreskim: e dërgojmë vetë
    event.preventDefault();

    clearErrors();

    // 3. fushat e formës → objekt JS
    const quote = {
        text: form.text.value,
        authorId: form.authorId.value
    };

    let method = "POST";
    let url = form.dataset.api;
    if (editingId !== null) {
        method = "PUT";
        url = form.dataset.api + "/" + editingId;
    }

    // 4. POST, me trup JSON
    const response = await fetch(url, {
        method: method,
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(quote)
    });

    // 5. 201 (u shtua) ose 200 (u ndryshua)
    if (response.status === 201 ||
        response.status === 200) {
        const saved = await response.json();
        formMessage.textContent = "U ruajt thënia " + saved.id;

        stopEditing();

        // lista: thëniet e këtij autori, e reja e para
        input.value = saved.authorName;
        search(input.value);
        return;
    }

    // 6. 400: gabimet, pranë fushave
    if (response.status === 400) {
        const problem = await response.json();
        showErrors(problem.errors);
        return;
    }

    // 7. çdo status tjetër (403: s'është e jotja)
    formMessage.textContent = "S'u ruajt: " + response.status;
});

function stopEditing() {
    // 1. asnjë thënie në ndryshim
    editingId = null;
    // 2. forma bosh, butoni si në fillim
    form.reset();
    saveButton.textContent = "Shto";
}

// errors = {"text": "...", "authorId": "..."}
function showErrors(errors) {
    for (const field in errors) {
        // 1. <span> me data-field të njëjtë
        const span = form.querySelector(`[data-field="${field}"]`);
        // 2. si tekst, si gjithmonë
        span.textContent = errors[field];
    }
}


function clearErrors() {
    formMessage.textContent = "";
    for (const span of form.querySelectorAll("[data-field]")) {
        span.textContent = "";
    }
}


const counter = document.querySelector("#counter");
form.text.addEventListener("input", () => {
    const length = form.text.value.length;
    counter.textContent = length + " / 300";
    counter.style.color = length > 300 ? 'crimson' : '';
});

// "Anulo" e kthen formën në "Shto"
const cancelButton = document.querySelector("#cancel");
cancelButton.addEventListener("click", () => {
    // 1. forma si në fillim
    stopEditing();
    // 2. pa gabime të vjetra
    clearErrors();
});
