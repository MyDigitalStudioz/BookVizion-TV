window.__bvIdx = window.__bvIdx || 0;
window.__bvAct = function (act) {
  var shelf = document.getElementById("shelf");
  var shelfOpen = !!(shelf && !shelf.hidden);
  if (act === "painted") {
    if (!shelfOpen) return "no";
    var row = document.querySelector("#shelfRows .shelfRow");
    if (!row) return "no";
    var box = row.getBoundingClientRect();
    if (box.height < 8 || box.width < 8) return "no";
    return "yes";
  }
  if (window.__bvShelfSpatial && (act === "up" || act === "down" || act === "paint" || (shelfOpen && (act === "left" || act === "right" || act === "select")))) {
    return window.__bvShelfSpatial(act);
  }
  function tiles() {
    return Array.prototype.slice.call(document.querySelectorAll("#shelfRows .sbookOpen"));
  }
  function paint() {
    var list = tiles();
    if (!list.length) return;
    if (window.__bvIdx >= list.length) window.__bvIdx = list.length - 1;
    if (window.__bvIdx < 0) window.__bvIdx = 0;
    for (var i = 0; i < list.length; i++) {
      list[i].style.outline = i === window.__bvIdx ? "3px solid #e8b34b" : "";
      list[i].style.outlineOffset = i === window.__bvIdx ? "4px" : "";
    }
    if (list[window.__bvIdx].scrollIntoView) {
      list[window.__bvIdx].scrollIntoView({ block: "nearest", inline: "nearest" });
    }
  }
  if (act === "left" || act === "right") {
    if (!shelfOpen) {
      var btn = document.getElementById(act === "right" ? "next" : "prev");
      if (btn) { btn.click(); return "turn"; }
      return "no-turn";
    }
    var list = tiles();
    if (!list.length) return "empty";
    window.__bvIdx += act === "right" ? 1 : -1;
    paint();
    return "move";
  }
  if (act === "select") {
    if (!shelfOpen) return "reader";
    var openList = tiles();
    var el = openList[window.__bvIdx] || openList[0];
    if (el) { el.click(); return "open"; }
    return "no-open";
  }
  if (act === "back") {
    if (!shelfOpen) {
      var opener = document.getElementById("shelfBtn");
      if (opener) { opener.click(); return "shelf"; }
      return "no-shelf";
    }
    return "at-shelf";
  }
  if (act === "mode") {
    var pick = document.getElementById("turnPick");
    var label = document.getElementById("qmMode");
    var book = document.getElementById("book");
    var persp = "";
    try { persp = book ? getComputedStyle(book).perspective : ""; } catch (err) {}
    var sheets = document.querySelectorAll("#sheetStack .sheet").length;
    return (pick ? pick.value : "") + "|" + (label ? label.textContent : "") + "|sheets=" + sheets + "|perspective=" + persp;
  }
  if (act === "up") return "edge-up";
  return "noop";
};
