#!/usr/bin/env python3
"""Merges the replay recordings of several CI jobs into one replay (graph.json + screens/)."""
import json
import os
import shutil
import sys

out = sys.argv[1]
os.makedirs(f"{out}/screens", exist_ok=True)
screens, transitions, size = {}, [], None
for d in sys.argv[2:]:
    g_path = os.path.join(d, "graph.json")
    if not os.path.exists(g_path):
        print("skip", d)
        continue
    g = json.load(open(g_path))
    size = size or (g["width"], g["height"])
    for s in g["screens"]:
        img = os.path.join(d, "screens", s["id"] + ".webp")
        if s["id"] not in screens and os.path.exists(img):
            shutil.copy(img, f"{out}/screens/")
            screens[s["id"]] = s
        elif s["id"] in screens and s.get("root"):
            screens[s["id"]]["root"] = s["root"]
    transitions += g["transitions"]

# a screen with no app text at all is a blank loading frame
screens = {k: v for k, v in screens.items() if k != "da39a3ee5e6b"}
seen, merged = set(), []
for t in transitions:
    if t["from"] not in screens or t["to"] not in screens:
        continue
    key = (t["from"], t["kind"], tuple(t.get("rect") or []))
    if key in seen:
        continue
    seen.add(key)
    merged.append(t)

roots = {s["root"]: s["id"] for s in screens.values() if s.get("root")}
# bottom navigation: the same tab button leads to the tab root from any screen that shows the nav bar
nav = {}
for t in merged:
    if t["label"] in roots and t.get("rect") and t["to"] == roots[t["label"]]:
        nav[t["label"]] = t["rect"]
# tab buttons are evenly spaced: fill in any tab the recorder never tapped, then make the targets finger-sized
TABS = ["Home", "Discover", "Community", "Games", "Profile"]
known = [(TABS.index(k), r) for k, r in nav.items() if k in TABS]
if len(known) >= 2:
    (i1, r1), (i2, r2) = sorted(known)[:2]
    step = (r2[0] - r1[0]) / (i2 - i1)
    for i, tab in enumerate(TABS):
        if tab not in nav and tab in roots:
            nav[tab] = [round(r1[0] + (i - i1) * step, 4), r1[1], r1[2], r1[3]]
for tab, r in nav.items():
    cx, cy = r[0] + r[2] / 2, r[1] + r[3] / 2
    nav[tab] = [round(cx - 0.09, 4), round(cy - 0.03, 4), 0.18, 0.06]
json.dump({"width": size[0], "height": size[1], "start": roots.get("Home") or next(iter(screens)), "roots": roots, "nav": nav,
           "screens": list(screens.values()), "transitions": merged}, open(f"{out}/graph.json", "w"), ensure_ascii=False, separators=(",", ":"))
print(f"replay: {len(screens)} screens, {len(merged)} transitions, roots={list(roots)}")
