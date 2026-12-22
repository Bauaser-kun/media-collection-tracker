/* A standalone, in-memory prototype. No provider calls or storage. */
(function () {
  "use strict";

  const { sections, moveEntry, archiveEntry, restoreEntry } = window.PrototypeModel;
  const text = {
    pl: {
      appTitle: "Moja kolekcja", language: "Język", workspace: "PRZEGLĄD KOLEKCJI",
      notice: "Prototyp z przykładowymi danymi. Zmiany istnieją tylko w tej karcie i znikną po odświeżeniu. Brak bazy danych i połączenia z serwisami.",
      heading: "Twoja lista", instructions: "Przeciągnij tytuł między listami lub użyj opcji „Przenieś do”. Archiwizowanie jest zawsze ręczne.",
      newTitle: "Nowy tytuł", season: "Sezon", add: "Dodaj do niezdecydowanych",
      untranslated: "Nieprzetłumaczone", series: "Serie", standalone: "Pojedyncze tytuły", undecided: "Niezdecydowane",
      untranslatedDesc: "Ręcznie aktualizowany postęp tłumaczenia.", seriesDesc: "Serie przeniesione z innych list.",
      standaloneDesc: "Tytuły poza seriami.", undecidedDesc: "Tytuły pogrupowane według sezonu.",
      title: "Tytuł", translated: "Przetłumaczono", outOf: "Z", decision: "Decyzja", group: "Grupa",
      actions: "Akcje", archiveAction: "Archiwizuj", move: "Przenieś do…", empty: "Brak pozycji. Upuść tytuł tutaj.",
      archive: "Archiwum (tylko ta sesja)", archiveNote: "Zarchiwizowane ręcznie pozycje można przywrócić. Widok i kontrole archiwum są jeszcze nieukończone.",
      restore: "Przywróć", noArchive: "Brak zarchiwizowanych pozycji.", noSeason: "Bez sezonu",
      yes: "TAK", no: "NIE", blank: "—", moveLabel: "Przenieś", archiveLabel: "Archiwizuj", restoreLabel: "Przywróć",
      moved: "Przeniesiono:", archived: "Zarchiwizowano:", restored: "Przywrócono:", dropHint: "Upuść tytuł w tej sekcji"
    },
    en: {
      appTitle: "My collection", language: "Language", workspace: "COLLECTION OVERVIEW",
      notice: "Prototype with example data. Changes exist only in this tab and disappear on refresh. No database or provider connection.",
      heading: "Your watchlist", instructions: "Drag a title between lists or use “Move to”. Archiving is always manual.",
      newTitle: "New title", season: "Season", add: "Add to undecided",
      untranslated: "Untranslated", series: "Series", standalone: "Standalone titles", undecided: "Undecided",
      untranslatedDesc: "Manually updated translation progress.", seriesDesc: "Series moved from other lists.",
      standaloneDesc: "Titles outside a series.", undecidedDesc: "Titles grouped by season.",
      title: "Title", translated: "Translated", outOf: "Out of", decision: "Decision", group: "Group",
      actions: "Actions", archiveAction: "Archive", move: "Move to…", empty: "No entries. Drop a title here.",
      archive: "Archive (this session only)", archiveNote: "Manually archived entries can be restored. The archive view and controls are not yet complete.",
      restore: "Restore", noArchive: "No archived entries.", noSeason: "No season",
      yes: "YES", no: "NO", blank: "—", moveLabel: "Move", archiveLabel: "Archive", restoreLabel: "Restore",
      moved: "Moved:", archived: "Archived:", restored: "Restored:", dropHint: "Drop a title in this section"
    }
  };
  const sample = [
    { title: "Example series: Aurora", section: "untranslated", translated: "4", outOf: "12", decision: "TAK", group: "self" },
    { title: "Example series: Horizon", section: "untranslated", translated: "8", outOf: "24", decision: "TAK", group: "self" },
    { title: "Example series: Comet", section: "series", one: "12", two: "—", three: "—", decision: "TAK", group: "self" },
    { title: "Example series: Harbor", section: "series", one: "10", two: "12", three: "—", decision: "", group: "" },
    { title: "Example film: Starlight", section: "standalone", decision: "", group: "" },
    { title: "Example title: Garden", section: "undecided", season: "2026 · Spring", decision: "", group: "" },
    { title: "Example title: Rain", section: "undecided", season: "2026 · Spring", decision: "", group: "" },
    { title: "Example title: Lantern", section: "undecided", season: "2026 · Summer", decision: "", group: "" }
  ];
  let nextId = 1;
  const entries = sample.map(entry => ({ ...entry, id: nextId++ }));
  let lang = "pl";
  let draggingId = null;
  const lists = document.getElementById("lists");
  const announcement = document.getElementById("announcement");

  function t(key) { return text[lang][key]; }
  function element(tag, className, value) {
    const node = document.createElement(tag);
    if (className) node.className = className;
    if (value !== undefined) node.textContent = value;
    return node;
  }
  function announce(message, entry) { announcement.textContent = `${message} ${entry.title}`; }
  function move(entry, destination, season) {
    if (entry.section === destination &&
        (season === undefined || (entry.season || "") === season)) return;
    moveEntry(entry, destination);
    if (season !== undefined) entry.season = season;
    render();
    announce(t("moved"), entry);
  }
  function actionButton(label, title, action) {
    const button = element("button", "button-quiet", label);
    button.type = "button";
    button.setAttribute("aria-label", `${label}: ${title}`);
    button.addEventListener("click", action);
    return button;
  }
  function inputCell(entry, field, label) {
    const cell = document.createElement("td");
    const input = document.createElement("input");
    input.type = "text";
    input.value = entry[field] || "";
    input.maxLength = field === "group" ? 120 : 40;
    input.setAttribute("aria-label", `${label}: ${entry.title}`);
    input.addEventListener("change", () => { entry[field] = input.value; });
    cell.append(input);
    return cell;
  }
  function decisionCell(entry) {
    const cell = document.createElement("td");
    const select = document.createElement("select");
    select.setAttribute("aria-label", `${t("decision")}: ${entry.title}`);
    [["", t("blank")], ["TAK", t("yes")], ["NIE", t("no")], ["4ep", "4ep"]].forEach(([value, label]) => {
      const option = element("option", "", label);
      option.value = value;
      select.append(option);
    });
    select.value = entry.decision || "";
    select.addEventListener("change", () => { entry.decision = select.value; });
    cell.append(select);
    return cell;
  }
  function actionsCell(entry) {
    const cell = element("td", "actions");
    const select = document.createElement("select");
    select.setAttribute("aria-label", `${t("moveLabel")}: ${entry.title}`);
    const placeholder = element("option", "", t("move"));
    placeholder.value = "";
    select.append(placeholder);
    sections.filter(section => section !== entry.section).forEach(section => {
      const option = element("option", "", t(section));
      option.value = section;
      select.append(option);
    });
    select.addEventListener("change", () => { if (select.value) move(entry, select.value); });
    cell.append(select, actionButton(t("archiveAction"), entry.title, () => {
      archiveEntry(entry);
      render();
      announce(t("archived"), entry);
    }));
    return cell;
  }
  function makeRow(entry, section) {
    const row = document.createElement("tr");
    row.draggable = true;
    row.addEventListener("dragstart", event => {
      // Editing controls remain usable; dragging starts on the row or title.
      if (event.target.closest("input, select, button")) { event.preventDefault(); return; }
      draggingId = entry.id;
      event.dataTransfer.effectAllowed = "move";
      event.dataTransfer.setData("text/plain", String(entry.id));
      row.classList.add("dragging");
    });
    row.addEventListener("dragend", () => {
      draggingId = null;
      row.classList.remove("dragging");
      document.querySelectorAll(".drop-active").forEach(node => node.classList.remove("drop-active"));
    });
    const title = element("td", "entry-title", entry.title);
    title.prepend(element("span", "drag-handle", "⋮⋮"));
    row.append(title);
    if (section === "untranslated") {
      row.append(inputCell(entry, "translated", t("translated")), inputCell(entry, "outOf", t("outOf")));
    }
    if (section === "series") {
      ["one", "two", "three"].forEach((field, index) => row.append(inputCell(entry, field, String(index + 1))));
    }
    if (section === "series" || section === "standalone") {
      row.append(decisionCell(entry), inputCell(entry, "group", t("group")));
    }
    row.append(actionsCell(entry));
    return row;
  }
  function tableFor(section, rows) {
    const wrapper = element("div", "table-wrap");
    const table = document.createElement("table");
    const headers = [t("title")];
    if (section === "untranslated") headers.push(t("translated"), t("outOf"));
    if (section === "series") headers.push("1", "2", "3");
    if (section === "series" || section === "standalone") headers.push(t("decision"), t("group"));
    headers.push(t("actions"));
    const head = document.createElement("thead");
    const headerRow = document.createElement("tr");
    headers.forEach(label => {
      const th = element("th", "", label);
      th.scope = "col";
      headerRow.append(th);
    });
    head.append(headerRow);
    const body = document.createElement("tbody");
    rows.forEach(entry => body.append(makeRow(entry, section)));
    table.append(head, body);
    wrapper.append(table);
    return wrapper;
  }
  function renderSection(section) {
    const rows = entries.filter(entry => entry.section === section);
    const panel = element("section", `panel panel-${section}`);
    panel.setAttribute("aria-label", t(section));
    panel.addEventListener("dragover", event => {
      if (draggingId === null) return;
      event.preventDefault();
      event.dataTransfer.dropEffect = "move";
      panel.classList.add("drop-active");
    });
    panel.addEventListener("dragleave", event => {
      if (!panel.contains(event.relatedTarget)) panel.classList.remove("drop-active");
    });
    panel.addEventListener("drop", event => {
      event.preventDefault();
      panel.classList.remove("drop-active");
      const entry = entries.find(item => item.id === draggingId);
      draggingId = null;
      const seasonGroup = section === "undecided" ? event.target.closest(".season-group") : null;
      if (entry && sections.includes(entry.section)) {
        move(entry, section, seasonGroup ? seasonGroup.dataset.season : undefined);
      }
    });
    const header = element("div", "panel-header");
    const title = element("div");
    const heading = element("h3", "", t(section));
    heading.append(" ", element("span", "count", String(rows.length)));
    title.append(heading, element("p", "", t(`${section}Desc`)));
    header.append(title, element("span", "drop-label", t("dropHint")));
    panel.append(header);
    if (!rows.length) panel.append(element("p", "empty", t("empty")));
    else if (section === "undecided") {
      const seasons = [...new Set(rows.map(entry => entry.season || ""))];
      seasons.forEach(season => {
        const group = element("div", "season-group");
        group.dataset.season = season;
        group.append(element("h4", "", season || t("noSeason")));
        group.append(tableFor(section, rows.filter(entry => (entry.season || "") === season)));
        panel.append(group);
      });
    } else panel.append(tableFor(section, rows));
    return panel;
  }
  function render() {
    document.documentElement.lang = lang;
    document.querySelectorAll("[data-i18n]").forEach(node => { node.textContent = t(node.dataset.i18n); });
    lists.replaceChildren(...sections.map(renderSection));
    const archived = entries.filter(entry => entry.section === "archive");
    document.getElementById("archive-count").textContent = String(archived.length);
    const container = document.getElementById("archived");
    container.replaceChildren();
    if (!archived.length) container.append(element("p", "empty", t("noArchive")));
    archived.forEach(entry => {
      const row = element("div", "archive-row");
      row.append(element("span", "", entry.title), actionButton(t("restore"), entry.title, () => {
        restoreEntry(entry);
        render();
        announce(t("restored"), entry);
      }));
      container.append(row);
    });
  }
  document.getElementById("language").addEventListener("change", event => {
    lang = event.target.value;
    render();
  });
  document.getElementById("add-form").addEventListener("submit", event => {
    event.preventDefault();
    const titleInput = document.getElementById("new-title");
    const seasonInput = document.getElementById("new-season");
    const title = titleInput.value.trim();
    if (!title) { titleInput.focus(); return; }
    entries.push({ id: nextId++, title, season: seasonInput.value.trim(), section: "undecided", decision: "", group: "" });
    titleInput.value = "";
    seasonInput.value = "";
    render();
    titleInput.focus();
  });
  render();
})();
