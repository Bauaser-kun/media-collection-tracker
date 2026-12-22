const test = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const vm = require("node:vm");
const model = require("../prototype-model.js");

// Minimal DOM with bubbling, so tests exercise the actual drop and render handlers.
class Element {
  constructor(tag) {
    this.tag = tag;
    this.children = [];
    this.parent = null;
    this.dataset = {};
    this.listeners = {};
    this.className = "";
    this.value = "";
    this._text = "";
    this.classList = {
      add: name => { this.className += ` ${name}`; },
      remove: name => { this.className = this.className.split(" ").filter(part => part !== name).join(" "); }
    };
  }
  set textContent(value) { this._text = value; this.children = []; }
  get textContent() { return this._text + this.children.map(child => child.textContent).join(""); }
  append(...children) {
    for (let child of children) {
      if (typeof child === "string") {
        const text = new Element("#text");
        text.textContent = child;
        child = text;
      }
      child.parent = this;
      this.children.push(child);
    }
  }
  prepend(child) { child.parent = this; this.children.unshift(child); }
  replaceChildren(...children) { this.children = []; this._text = ""; this.append(...children); }
  setAttribute(name, value) { this[name] = value; }
  addEventListener(type, handler) { (this.listeners[type] ||= []).push(handler); }
  contains(other) { return this === other || this.children.some(child => child.contains(other)); }
  closest(selector) {
    for (let node = this; node; node = node.parent) {
      if (selector.startsWith(".") && node.className.split(" ").includes(selector.slice(1))) return node;
      if (selector.split(", ").includes(node.tag)) return node;
    }
    return null;
  }
  focus() {}
  dispatch(type, options = {}) {
    const event = { target: this, preventDefault() {}, ...options };
    for (let node = this; node; node = node.parent) {
      for (const handler of node.listeners[type] || []) handler(event);
    }
  }
}

function setup() {
  const ids = Object.fromEntries(
    ["lists", "announcement", "archive-count", "archived", "language", "add-form", "new-title", "new-season"]
      .map(id => [id, new Element("div")])
  );
  const document = {
    documentElement: {},
    createElement: tag => new Element(tag),
    getElementById: id => ids[id],
    querySelectorAll: () => []
  };
  vm.runInNewContext(fs.readFileSync(require.resolve("../prototype.js"), "utf8"), {
    window: { PrototypeModel: model }, document
  });
  const descendants = node => [node, ...node.children.flatMap(descendants)];
  const all = () => descendants(ids.lists);
  const row = title => all().find(node => node.tag === "tr" && node.textContent.includes(title));
  const panel = section => all().find(node => node.className.split(" ").includes(`panel-${section}`));
  const group = season => all().find(node => node.className === "season-group" && node.dataset.season === season);
  const drag = (title, target) => {
    const dataTransfer = { setData() {} };
    row(title).dispatch("dragstart", { dataTransfer });
    target.dispatch("dragover", { dataTransfer });
    target.dispatch("drop", { dataTransfer });
  };
  const moveWithSelector = (title, destination) => {
    const select = descendants(row(title)).find(node => node.tag === "select" && node["aria-label"].startsWith("Przenieś:"));
    select.value = destination;
    select.dispatch("change");
  };
  return { ids, row, panel, group, drag, moveWithSelector, descendants };
}

test("dropping onto a season moves within and into that group", () => {
  const ui = setup();
  ui.drag("Garden", ui.group("2026 · Summer").children[0]);
  assert.ok(ui.group("2026 · Summer").contains(ui.row("Garden")));
  assert.ok(!ui.group("2026 · Spring").contains(ui.row("Garden")));
  ui.drag("Starlight", ui.group("2026 · Spring").children[1]);
  assert.ok(ui.group("2026 · Spring").contains(ui.row("Starlight")));
  assert.equal(ui.group(""), undefined);
  assert.equal(ui.row("Starlight").children.length, 2);
});

test("dropping onto no season clears the season; panel and selector moves still work", () => {
  const ui = setup();
  ui.ids["new-title"].value = "No season example";
  ui.ids["add-form"].dispatch("submit");
  ui.drag("Garden", ui.group("").children[0]);
  assert.ok(ui.group("").contains(ui.row("Garden")));
  ui.drag("Starlight", ui.panel("undecided").children[0]);
  assert.ok(ui.group("").contains(ui.row("Starlight")));
  ui.moveWithSelector("Starlight", "standalone");
  assert.ok(ui.panel("standalone").contains(ui.row("Starlight")));
});

test("season drops out of untranslated and drops into it retain TAK/self behavior", () => {
  const ui = setup();
  ui.drag("Starlight", ui.panel("untranslated").children[0]);
  assert.ok(ui.panel("untranslated").contains(ui.row("Starlight")));
  ui.drag("Starlight", ui.group("2026 · Spring").children[0]);
  assert.ok(ui.group("2026 · Spring").contains(ui.row("Starlight")));
  ui.moveWithSelector("Starlight", "standalone");
  const controls = ui.descendants(ui.row("Starlight"));
  assert.equal(controls.find(node => node["aria-label"] === "Decyzja: Example film: Starlight").value, "TAK");
  assert.equal(controls.find(node => node["aria-label"] === "Grupa: Example film: Starlight").value, "self");
});
