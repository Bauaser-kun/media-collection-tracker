const test = require("node:test");
const assert = require("node:assert/strict");
const { moveEntry, archiveEntry, restoreEntry } = require("../prototype-model.js");

test("moving into untranslated always sets TAK and self", () => {
  for (const section of ["series", "standalone", "undecided"]) {
    const entry = { section, decision: "NIE", group: "other" };
    moveEntry(entry, "untranslated");
    assert.deepEqual(entry, { section: "untranslated", decision: "TAK", group: "self" });
  }
});

test("moving out of untranslated always sets TAK and self", () => {
  for (const destination of ["series", "standalone", "undecided"]) {
    const entry = { section: "untranslated", decision: "NIE", group: "other" };
    moveEntry(entry, destination);
    assert.deepEqual(entry, { section: destination, decision: "TAK", group: "self" });
  }
});

test("other moves preserve decisions and group without choosing 4ep", () => {
  for (const decision of ["", "NIE", "TAK", "4ep"]) {
    const entry = { section: "undecided", decision, group: "friends" };
    moveEntry(entry, "series");
    assert.deepEqual(entry, { section: "series", decision, group: "friends" });
  }
});

test("same-list moves and invalid destinations do not mutate entries", () => {
  const entry = { section: "untranslated", decision: "TAK", group: "self" };
  moveEntry(entry, "untranslated");
  assert.throws(() => moveEntry(entry, "archive"));
  assert.deepEqual(entry, { section: "untranslated", decision: "TAK", group: "self" });
});

test("archive and restore are explicit and preserve metadata and original section", () => {
  for (const section of ["series", "standalone", "undecided"]) {
    const entry = { section, decision: "NIE", group: "friends" };
    archiveEntry(entry);
    assert.equal(entry.section, "archive");
    assert.equal(entry.previousSection, section);
    restoreEntry(entry);
    assert.deepEqual(entry, { section, decision: "NIE", group: "friends" });
  }
});

test("archiving from untranslated also sets TAK and self", () => {
  const entry = { section: "untranslated", decision: "NIE", group: "other" };
  archiveEntry(entry);
  assert.deepEqual(entry, { section: "archive", previousSection: "untranslated", decision: "TAK", group: "self" });
  restoreEntry(entry);
  assert.deepEqual(entry, { section: "untranslated", decision: "TAK", group: "self" });
});
