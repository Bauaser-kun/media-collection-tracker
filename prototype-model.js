(function (root) {
  "use strict";

  const sections = ["untranslated", "series", "standalone", "undecided"];

  function moveEntry(entry, destination) {
    if (!sections.includes(destination)) throw new Error("Unknown destination");
    // Both entering and leaving the untranslated list affirm the user's choice.
    if (entry.section !== destination &&
        (entry.section === "untranslated" || destination === "untranslated")) {
      entry.decision = "TAK";
      entry.group = "self";
    }
    entry.section = destination;
  }

  function archiveEntry(entry) {
    if (entry.section === "untranslated") {
      entry.decision = "TAK";
      entry.group = "self";
    }
    entry.previousSection = entry.section;
    entry.section = "archive";
  }

  function restoreEntry(entry) {
    if (entry.section !== "archive" || !sections.includes(entry.previousSection)) return;
    entry.section = entry.previousSection;
    delete entry.previousSection;
  }

  const api = { sections, moveEntry, archiveEntry, restoreEntry };
  if (typeof module !== "undefined" && module.exports) module.exports = api;
  else root.PrototypeModel = api;
})(typeof globalThis !== "undefined" ? globalThis : this);
