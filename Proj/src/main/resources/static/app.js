// Film Storyboard - interfata web simpla (vanilla JS)

const state = {
    films: [],
    selectedId: null,
    film: null,
    summary: null,
    cost: "raw",
    showText: false,
};

// ---------- utilitare ----------

function h(tag, attrs = {}, ...children) {
    const el = document.createElement(tag);
    for (const [k, v] of Object.entries(attrs)) {
        if (k.startsWith("on")) el.addEventListener(k.slice(2), v);
        else if (k === "class") el.className = v;
        else if (v !== undefined && v !== null && v !== false) el.setAttribute(k, v);
    }
    for (const c of children.flat()) {
        if (c === null || c === undefined || c === false) continue;
        el.append(c instanceof Node ? c : document.createTextNode(String(c)));
    }
    return el;
}

async function api(method, url, body) {
    const res = await fetch(url, {
        method,
        headers: body ? { "Content-Type": "application/json" } : {},
        body: body ? JSON.stringify(body) : undefined,
    });
    if (!res.ok) {
        let msg = res.status + " " + res.statusText;
        try { msg = (await res.json()).error || msg; } catch (_) {}
        throw new Error(msg);
    }
    if (res.status === 204) return null;
    const type = res.headers.get("content-type") || "";
    return type.includes("json") ? res.json() : res.text();
}

function toast(msg, isError = false) {
    const t = document.getElementById("toast");
    t.textContent = msg;
    t.className = "toast show" + (isError ? " error" : "");
    clearTimeout(t._timer);
    t._timer = setTimeout(() => (t.className = "toast"), 2500);
}

function formData(form) {
    const data = {};
    for (const [k, v] of new FormData(form).entries()) {
        if (v !== "") data[k] = v;
    }
    return data;
}

async function run(action, okMsg) {
    try {
        await action();
        if (okMsg) toast(okMsg);
    } catch (e) {
        toast(e.message, true);
    }
}

const money = (v) => Number(v).toLocaleString("ro-RO", { minimumFractionDigits: 2, maximumFractionDigits: 2 }) + " €";

// ---------- incarcare date ----------

async function loadFilms() {
    state.films = await api("GET", "/api/films");
    if (state.selectedId && !state.films.some((f) => f.id === state.selectedId)) {
        state.selectedId = null;
        state.film = null;
        state.summary = null;
    }
    if (!state.selectedId && state.films.length) state.selectedId = state.films[0].id;
    renderFilmList();
    await loadFilm();
}

async function loadFilm() {
    if (!state.selectedId) {
        renderMain();
        renderSummary();
        return;
    }
    const id = state.selectedId;
    const [film, summary, text] = await Promise.all([
        api("GET", `/api/films/${id}`),
        api("GET", `/api/films/${id}/summary?cost=${state.cost}`),
        state.showText ? api("GET", `/api/films/${id}/render`) : Promise.resolve(null),
    ]);
    state.film = film;
    state.summary = summary;
    state.text = text;
    renderMain();
    renderSummary();
}

// ---------- randare ----------

function renderFilmList() {
    const list = document.getElementById("filmList");
    list.replaceChildren(
        ...state.films.map((f) =>
            h("li", {
                class: f.id === state.selectedId ? "active" : "",
                onclick: () => { state.selectedId = f.id; renderFilmList(); run(loadFilm); },
            },
                h("div", {}, f.title),
                h("div", { class: "meta" }, [f.genre, `${f.sceneCount} scene`].filter(Boolean).join(" · "))
            )
        )
    );
    if (!state.films.length) list.append(h("li", { class: "empty" }, "Niciun film încă."));
}

function renderMain() {
    const main = document.getElementById("main");
    const film = state.film;
    if (!film) {
        main.replaceChildren(h("p", { class: "empty" }, "Selectează un film din stânga sau adaugă unul nou."));
        return;
    }

    const head = h("div", { class: "film-head" },
        h("div", {},
            h("h2", {}, film.title),
            h("div", { class: "meta" }, [film.director && "regia: " + film.director, film.genre].filter(Boolean).join(" · "))
        ),
        h("div", { class: "toolbar" },
            h("button", {
                class: "ghost small",
                onclick: () => { state.showText = !state.showText; run(loadFilm); },
            }, state.showText ? "Vezi arborele" : "Vezi ca text"),
            h("button", {
                class: "ghost small",
                onclick: () => {
                    if (confirm(`Ștergi filmul "${film.title}"?`))
                        run(async () => { await api("DELETE", `/api/films/${film.id}`); await loadFilms(); }, "Film șters");
                },
            }, "Șterge filmul")
        )
    );

    if (state.showText) {
        main.replaceChildren(head, h("pre", { class: "render" }, state.text || ""));
        return;
    }

    const sceneForm = h("form", { class: "card form inline" },
        h("input", { name: "title", placeholder: "Titlu scenă *", required: true }),
        h("input", { name: "location", placeholder: "Locație (ex: Interior - studio)" }),
        h("button", { type: "submit" }, "+ Scenă")
    );
    sceneForm.addEventListener("submit", (e) => {
        e.preventDefault();
        run(async () => { await api("POST", `/api/films/${film.id}/scenes`, formData(sceneForm)); sceneForm.reset(); await loadFilm(); }, "Scenă adăugată");
    });

    main.replaceChildren(
        head,
        ...film.scenes.map((scene, i) => renderScene(scene, i + 1)),
        ...(film.scenes.length ? [] : [h("p", { class: "empty" }, "Filmul nu are încă scene.")]),
        sceneForm
    );
}

function renderScene(scene, no) {
    const info = state.summary?.scenes.find((s) => s.id === scene.id);

    const shotForm = h("form", { class: "form inline" },
        h("input", { name: "title", placeholder: "Titlu cadru *", required: true }),
        h("select", { name: "shotType" },
            ...["WIDE", "MEDIUM", "CLOSE_UP", "TRACKING", "AERIAL", "POV"].map((t) => h("option", { value: t }, t))
        ),
        h("button", { type: "submit", class: "small" }, "Adaugă")
    );
    shotForm.addEventListener("submit", (e) => {
        e.preventDefault();
        run(async () => { await api("POST", `/api/scenes/${scene.id}/shots`, formData(shotForm)); await loadFilm(); }, "Cadru adăugat");
    });

    return h("div", { class: "card scene" },
        h("div", { class: "scene-head" },
            h("div", {},
                h("div", { class: "title" }, `Scena ${no}: ${scene.title}`),
                h("div", { class: "sub" }, [scene.location, info && `⏱ ${info.duration}`, info && money(info.budget)].filter(Boolean).join(" · "))
            ),
            h("button", {
                class: "danger", title: "Șterge scena",
                onclick: () => confirm("Ștergi scena și toate cadrele ei?") &&
                    run(async () => { await api("DELETE", `/api/scenes/${scene.id}`); await loadFilm(); }, "Scenă ștearsă"),
            }, "✕")
        ),
        ...scene.shots.map((shot, j) => renderShot(shot, `${no}.${j + 1}`)),
        h("details", {}, h("summary", {}, "+ Cadru"), shotForm)
    );
}

function renderShot(shot, no) {
    return h("div", { class: "shot" },
        h("div", { class: "shot-head" },
            h("div", {}, h("span", { class: "badge" }, shot.shotType || "SHOT"), h("span", { class: "title" }, `${no} ${shot.title}`)),
            h("button", {
                class: "danger", title: "Șterge cadrul",
                onclick: () => run(async () => { await api("DELETE", `/api/shots/${shot.id}`); await loadFilm(); }, "Cadru șters"),
            }, "✕")
        ),
        h("ul", { class: "elements" }, ...shot.elements.map(renderElement)),
        h("details", {}, h("summary", {}, "+ Element"), elementForm(shot))
    );
}

function renderElement(el) {
    let icon, body;
    switch (el.type) {
        case "script":
            icon = "💬";
            body = h("span", {}, h("b", {}, el.characterName + ": "), `„${el.text}”`);
            break;
        case "image":
            icon = "🖼️";
            body = h("span", { style: "display:flex;gap:10px;align-items:center" },
                h("img", { src: el.url, alt: el.caption || "storyboard", loading: "lazy" }),
                el.caption || el.url);
            break;
        case "budget":
            icon = "💶";
            body = h("span", {}, h("span", { class: "money" }, money(el.amount)), " – " + el.description);
            break;
        case "duration":
            icon = "⏱️";
            body = `${el.seconds} secunde`;
            break;
        default:
            icon = "?";
            body = JSON.stringify(el);
    }
    return h("li", { class: "el " + el.type },
        h("span", { class: "icon" }, icon),
        h("span", { class: "body" }, body),
        h("button", {
            class: "danger", title: "Șterge elementul",
            onclick: () => run(async () => { await api("DELETE", `/api/elements/${el.id}`); await loadFilm(); }),
        }, "✕")
    );
}

const ELEMENT_FIELDS = {
    script: [["characterName", "Personaj *"], ["text", "Replica *"]],
    image: [["url", "URL imagine *"], ["caption", "Descriere"]],
    budget: [["description", "Descriere cost *"], ["amount", "Sumă (€) *", "number"]],
    duration: [["seconds", "Secunde *", "number"]],
};

function elementForm(shot) {
    const fields = h("span", { style: "display:contents" });
    const select = h("select", { name: "type" },
        h("option", { value: "script" }, "Replică"),
        h("option", { value: "image" }, "Imagine"),
        h("option", { value: "budget" }, "Buget"),
        h("option", { value: "duration" }, "Durată")
    );
    const drawFields = () => fields.replaceChildren(
        ...ELEMENT_FIELDS[select.value].map(([name, ph, type]) =>
            h("input", { name, placeholder: ph, type: type || "text", min: type ? "0" : null, step: type ? "any" : null, required: ph.endsWith("*") }))
    );
    select.addEventListener("change", drawFields);
    drawFields();

    const form = h("form", { class: "form inline" }, select, fields, h("button", { type: "submit", class: "small" }, "Adaugă"));
    form.addEventListener("submit", (e) => {
        e.preventDefault();
        const data = formData(form);
        if (data.amount) data.amount = Number(data.amount);
        if (data.seconds) data.seconds = parseInt(data.seconds, 10);
        run(async () => { await api("POST", `/api/shots/${shot.id}/elements`, data); await loadFilm(); }, "Element adăugat");
    });
    return form;
}

function renderSummary() {
    const box = document.getElementById("summary");
    const s = state.summary;
    if (!s) {
        box.replaceChildren();
        return;
    }
    const stat = (v, l, wide) => h("div", { class: "stat" + (wide ? " wide" : "") }, h("div", { class: "v" }, v), h("div", { class: "l" }, l));
    const strategyBtn = (name, label) => h("button", {
        class: "small" + (state.cost === name ? " on" : ""),
        onclick: () => { state.cost = name; run(loadFilm); },
    }, label);

    box.replaceChildren(
        h("h2", {}, "Summary"),
        h("div", { class: "strategy" }, strategyBtn("raw", "Buget brut"), strategyBtn("contingency", "+10% rezervă")),
        h("div", { class: "stats" },
            stat(money(s.totalBudget), s.costStrategy === "raw" ? "buget total" : `buget total (brut ${money(s.rawBudget)})`, true),
            stat(s.totalDuration, "durată (min:sec)"),
            stat(s.sceneCount, "scene"),
            stat(s.shotCount, "cadre"),
            stat(s.scriptLineCount, "replici"),
            stat(s.imageCount, "imagini"),
            stat(s.characters.length, "personaje")
        ),
        h("div", { class: "card" },
            h("h3", {}, "Pe scene"),
            h("table", {},
                h("thead", {}, h("tr", {}, h("th", {}, "Scena"), h("th", { class: "num" }, "Cadre"), h("th", { class: "num" }, "Durată"), h("th", { class: "num" }, "Buget"))),
                h("tbody", {}, ...s.scenes.map((sc) =>
                    h("tr", {}, h("td", {}, sc.title), h("td", { class: "num" }, sc.shotCount), h("td", { class: "num" }, sc.duration), h("td", { class: "num" }, money(sc.budget)))
                ))
            ),
            ...(s.characters.length ? [h("p", { class: "empty" }, "Personaje: " + s.characters.join(", "))] : [])
        )
    );
}

// ---------- evenimente ----------

document.getElementById("filmForm").addEventListener("submit", (e) => {
    e.preventDefault();
    const form = e.target;
    run(async () => {
        const film = await api("POST", "/api/films", formData(form));
        form.reset();
        state.selectedId = film.id;
        await loadFilms();
    }, "Film adăugat");
});

// Observer pe partea de client: serverul trimite un eveniment la fiecare modificare
function connectEvents() {
    const live = document.getElementById("live");
    const source = new EventSource("/api/events");
    source.onopen = () => live.classList.remove("off");
    source.onerror = () => live.classList.add("off");
    let pending = null;
    source.addEventListener("storyboard", (e) => {
        const ev = JSON.parse(e.data);
        // grupam evenimentele apropiate intr-un singur refresh
        clearTimeout(pending);
        pending = setTimeout(() => {
            run(async () => {
                state.films = await api("GET", "/api/films");
                if (ev.entity === "film" && ev.action === "deleted" && ev.filmId === state.selectedId) {
                    await loadFilms();
                    return;
                }
                renderFilmList();
                if (ev.filmId === state.selectedId) await loadFilm();
            });
        }, 150);
    });
}

run(loadFilms);
connectEvents();
