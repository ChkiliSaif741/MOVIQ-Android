#!/usr/bin/env python3
"""Records a clickable replay of the demo app on an emulator (CI only).

It explores the real app: every tap it makes is stored as a transition (screen A + tapped rectangle -> screen B),
so a static web player can later let people tap through the real screens. Screens are identified by the text they
show, which is stable because the demo backend always starts from the same data.

Usage: replay_recorder.py OUT_DIR --tabs Home,Discover --flows all|none --minutes 35
Output: OUT_DIR/screens/<id>.webp and OUT_DIR/graph.json
"""
import argparse
import hashlib
import json
import os
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

from PIL import Image

PKG = "tn.esprit.MOVIQ"
TABS = ["Home", "Discover", "Community", "Games", "Profile"]
SKIP = re.compile(r"(?i)log ?out|déconnexion|delete|supprimer|close app|share|partager|camera|caméra|gallery|galerie|microphone|record|listen|tap to listen|google|facebook")
W_OUT = 432

ap = argparse.ArgumentParser()
ap.add_argument("out")
ap.add_argument("--tabs", default="")
ap.add_argument("--flows", default="none")
ap.add_argument("--minutes", type=float, default=35)
ap.add_argument("--depth", type=int, default=3)
args = ap.parse_args()
OUT = args.out
os.makedirs(f"{OUT}/screens", exist_ok=True)
DEADLINE = time.time() + args.minutes * 60

screens = {}       # id -> {"id", "title", "labels"}
transitions = []   # {"from", "to", "kind", "rect":[x,y,w,h] (fractions), "label", "text"}
explored = set()
W = H = None


# ---------------------------------------------------------------- device helpers
def adb(*a):
    return subprocess.run(["adb", *a], capture_output=True, text=True).stdout


def screen_size():
    m = re.search(r"(\d+)x(\d+)", adb("shell", "wm", "size"))
    return (int(m.group(1)), int(m.group(2))) if m else (1080, 2400)


def raw_dump():
    adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
    try:
        return ET.fromstring(adb("shell", "cat", "/sdcard/ui.xml"))
    except Exception:
        return None


def nodes(root):
    out = []
    if root is None:
        return out
    for n in root.iter("node"):
        b = re.findall(r"\d+", n.get("bounds", ""))
        if len(b) != 4:
            continue
        x1, y1, x2, y2 = map(int, b)
        out.append(dict(label=(n.get("text") or n.get("content-desc") or "").strip(), clickable=n.get("clickable") == "true",
                        scrollable=n.get("scrollable") == "true", pkg=n.get("package") or "", cls=n.get("class") or "",
                        x1=x1, y1=y1, x2=x2, y2=y2, cx=(x1 + x2) // 2, cy=(y1 + y2) // 2, w=x2 - x1, h=y2 - y1))
    return out


def foreign(ns):
    pk = {n["pkg"] for n in ns if n["pkg"]}
    return bool(pk - {PKG, "com.android.systemui"})


def handle_system_dialogs(ns):
    """ANR / permission / chooser dialogs: dismiss them. Returns True if something was dismissed."""
    labels = {n["label"]: n for n in ns}
    for key in ("Wait", "DENY", "Deny", "Don’t allow", "Don't allow", "Cancel", "CANCEL"):
        if key in labels and foreign(ns) or (key == "Wait" and any("isn't responding" in l for l in labels)):
            if key in labels:
                n = labels[key]
                adb("shell", "input", "tap", str(n["cx"]), str(n["cy"]))
                time.sleep(2)
                return True
    if foreign(ns) and not any(n["pkg"] == PKG for n in ns):
        adb("shell", "input", "keyevent", "4")  # left the app (browser, YouTube, share sheet...)
        time.sleep(2)
        return True
    return False


def settle_dump():
    for _ in range(4):
        root = raw_dump()
        ns = nodes(root)
        if not handle_system_dialogs(ns):
            return root, ns
    return root, ns


def keyboard_shown():
    return "mInputShown=true" in adb("shell", "dumpsys", "input_method")


def hide_keyboard():
    if keyboard_shown():
        adb("shell", "input", "keyevent", "4")
        time.sleep(1.5)


def label_of(ns, node):
    if node["label"]:
        return node["label"]
    inside = [n for n in ns if n["label"] and node["x1"] <= n["cx"] <= node["x2"] and node["y1"] <= n["cy"] <= node["y2"]]
    return inside[0]["label"] if inside else ""


# ---------------------------------------------------------------- screens
def signature(ns):
    labels = [n["label"] for n in ns if n["pkg"] == PKG and n["label"] and not re.fullmatch(r"[\d:\s.%/]+|\d+[smhd] ago|Time Left: \d+s", n["label"])]
    return labels


def capture(wait=2.5):
    """Wait for the UI, identify the screen, store a screenshot the first time it is seen."""
    time.sleep(wait)
    root, ns = settle_dump()
    labels = signature(ns)
    if keyboard_shown():
        labels.append("#keyboard")
    sid = hashlib.sha1("\n".join(sorted(set(labels))).encode()).hexdigest()[:12]
    if sid not in screens:
        path = f"{OUT}/screens/{sid}.webp"
        subprocess.run(f"adb exec-out screencap -p > {OUT}/_s.png", shell=True)
        try:
            im = Image.open(f"{OUT}/_s.png").convert("RGB")
            im = im.resize((W_OUT, round(im.height * W_OUT / im.width)), Image.LANCZOS)
            im.save(path, "WEBP", quality=72, method=5)
        except Exception as e:
            print("screenshot failed", e)
        title = next((l for l in labels if len(l) > 2 and not l.startswith("#")), "screen")
        screens[sid] = {"id": sid, "title": title[:60], "nav": all(t in labels for t in TABS)}
        # the app's own back arrow / close button, so the player can map it even on leaf screens
        bk = next((n for n in ns if n["clickable"] and n["pkg"] == PKG and re.fullmatch(r"(?i)back|retour|close|close sheet|fermer|exit|navigate up", label_of(ns, n) or "")), None)
        if bk is not None:
            screens[sid]["backRect"] = rect(bk)
        print(f"  + screen {sid} {title[:40]!r} ({len(screens)} total)")
    return sid, ns


def rect(n):
    return [round(n["x1"] / W, 4), round(n["y1"] / H, 4), round(n["w"] / W, 4), round(n["h"] / H, 4)]


def record(frm, to, kind, n=None, label="", text=None):
    if frm == to and kind != "type":
        return
    t = {"from": frm, "to": to, "kind": kind, "label": label}
    if n is not None:
        t["rect"] = rect(n)
    if text:
        t["text"] = text
    if not any(x["from"] == frm and x["kind"] == kind and x.get("rect") == t.get("rect") for x in transitions):
        transitions.append(t)


def tap_node(n, cur):
    adb("shell", "input", "tap", str(n["cx"]), str(n["cy"]))
    to, ns = capture()
    record(cur, to, "tap", n, n.get("_label", n["label"]))
    return to, ns


def back(cur):
    if keyboard_shown():
        hide_keyboard()
    adb("shell", "input", "keyevent", "4")
    to, ns = capture()
    record(cur, to, "back")
    return to, ns


def swipe(cur, up=True):
    a, b = (0.72, 0.32) if up else (0.32, 0.72)
    adb("shell", "input", "swipe", str(W // 2), str(int(H * a)), str(W // 2), str(int(H * b)), "450")
    to, ns = capture(2)
    record(cur, to, "swipe_up" if up else "swipe_down")
    return to, ns


def relaunch():
    adb("shell", "am", "force-stop", PKG)
    adb("shell", "monkey", "-p", PKG, "-c", "android.intent.category.LAUNCHER", "1")
    time.sleep(15)
    return capture()


def find(ns, label, partial=False):
    for n in ns:
        if n["label"] == label or (partial and label.lower() in n["label"].lower()):
            return n
    return None


def go_tab(tab, cur, ns):
    n = find(ns, tab)
    if n is None:
        cur, ns = relaunch()
        n = find(ns, tab)
        if n is None:
            return cur, ns
    n["_label"] = tab
    return tap_node(n, cur)


# ---------------------------------------------------------------- exploration
def candidates(ns):
    out, seen = [], set()
    for n in ns:
        if not n["clickable"] or n["pkg"] != PKG or "EditText" in n["cls"]:
            continue
        if n["y1"] < H * 0.035 or n["w"] * n["h"] > W * H * 0.6 or n["w"] < 20 or n["h"] < 20:
            continue
        lab = label_of(ns, n)
        if lab in TABS or SKIP.search(lab or ""):
            continue
        key = (lab, n["cx"] // 60, n["cy"] // 60)
        if key in seen:
            continue
        seen.add(key)
        n["_label"] = lab
        out.append(n)
    return out


def path_to(path, tab):
    """Re-navigate from a fresh tab root by replaying taps (list of (x, y))."""
    cur, ns = relaunch()
    cur, ns = go_tab(tab, cur, ns)
    for (x, y) in path:
        adb("shell", "input", "tap", str(x), str(y))
        cur, ns = capture()
    return cur, ns


def explore(sid, ns, depth, path, tab):
    if sid in explored or time.time() > DEADLINE:
        return
    explored.add(sid)
    limit = 18 if depth == 0 else (10 if depth == 1 else 6)
    cands = candidates(ns)[:limit]
    print(f"explore {sid} depth={depth} candidates={len(cands)}")
    for c in cands:
        if time.time() > DEADLINE:
            return
        cur, cns = capture(0.5)
        if cur != sid:
            cur, cns = back(cur)
            if cur != sid:
                cur, cns = path_to(path, tab)
                if cur != sid:
                    print("  ! lost the way back to", sid)
                    return
        # tap the same element as seen on this screen now (positions may shift slightly)
        match = next((n for n in candidates(cns) if n["_label"] == c["_label"] and abs(n["cx"] - c["cx"]) < 80 and abs(n["cy"] - c["cy"]) < 80), c)
        to, tns = tap_node(match, sid)
        if to != sid and depth < args.depth:
            explore(to, tns, depth + 1, path + [(match["cx"], match["cy"])], tab)
    # scrolled content of this screen
    if time.time() < DEADLINE:
        cur, cns = capture(0.5)
        if cur == sid and any(n["scrollable"] for n in cns):
            to, tns = swipe(sid, True)
            if to != sid:
                if to not in explored and depth < args.depth:
                    explored.add(to)
                    for c in [n for n in candidates(tns) if n["_label"] not in {x["_label"] for x in cands}][:limit // 2]:
                        if time.time() > DEADLINE:
                            break
                        cur2, _ = capture(0.5)
                        if cur2 != to:
                            break
                        t2, t2ns = tap_node(c, to)
                        if t2 != to:
                            explored.add(t2) if depth + 1 >= args.depth else None
                            back(t2)
                swipe(to, False)


# ---------------------------------------------------------------- scripted flows (typing, games)
def run_flows():
    sys.path.insert(0, os.path.dirname(__file__))
    from demo_tour import FLOWS  # same steps as the CI tour
    for name, steps in FLOWS:
        if time.time() > DEADLINE:
            break
        print("flow", name)
        cur, ns = relaunch()
        for st in steps:
            op = st[0]
            try:
                if op in ("tab", "tap", "tap_p"):
                    n = find(ns, st[1], partial=(op == "tap_p"))
                    tries = 0
                    while n is None and op != "tab" and tries < 3:
                        cur, ns = swipe(cur, True)
                        n = find(ns, st[1], partial=(op == "tap_p"))
                        tries += 1
                    if n is None:
                        print("  ! not found", st[1])
                        continue
                    n["_label"] = st[1]
                    cur, ns = tap_node(n, cur)
                elif op == "type":
                    fields = [n for n in ns if "EditText" in n["cls"]]
                    if len(fields) <= st[1]:
                        hide_keyboard()
                        cur, ns = capture(1)
                        fields = [n for n in ns if "EditText" in n["cls"]]
                    if len(fields) <= st[1]:
                        print("  ! no field", st[1])
                        continue
                    f = fields[st[1]]
                    adb("shell", "input", "tap", str(f["cx"]), str(f["cy"]))
                    time.sleep(1)
                    adb("shell", "input", "text", st[2].replace(" ", "%s").replace("'", ""))
                    if len(st) > 3 and st[3]:
                        adb("shell", "input", "keyevent", "66")
                    to, ns = capture(2)
                    record(cur, to, "type", f, "text field", st[2])
                    cur = to
                elif op == "hide":
                    if keyboard_shown():
                        adb("shell", "input", "keyevent", "4")
                        to, ns = capture(1.5)
                        record(cur, to, "back")
                        cur = to
                elif op == "wait":
                    time.sleep(st[1])
                    to, ns = capture(0.5)
                    record(cur, to, "auto")  # the screen changed by itself (loading, timers)
                    cur = to
                elif op == "scroll":
                    cur, ns = swipe(cur, True)
                elif op == "back":
                    cur, ns = back(cur)
                elif op == "swipe":
                    y = int(H * .45)
                    a, b = (250, 950) if st[1] == "right" else (950, 250)
                    adb("shell", "input", "swipe", str(a), str(y), str(b), str(y), "300")
                    to, ns = capture(3)
                    record(cur, to, "swipe_" + st[1])
                    cur = to
                elif op in ("tap_desc_plus", "tap_send"):
                    cl = [n for n in ns if n["clickable"] and n["pkg"] == PKG]
                    if op == "tap_desc_plus":
                        cand = [n for n in cl if n["cx"] > W * 0.74 and H * 0.6 < n["cy"] < H * 0.9 and n["w"] < 300]
                        n = cand[-1] if cand else None
                    else:
                        fields = [n for n in ns if "EditText" in n["cls"]]
                        fy = fields[0]["cy"] if fields else H
                        cand = sorted([n for n in cl if n["cx"] > W * 0.74 and n["w"] < 300 and abs(n["cy"] - fy) < 120], key=lambda n: -n["cx"])
                        if len(st) > 1:
                            cand = cand[st[1]:]
                        n = cand[0] if cand else None
                    if n is None:
                        print("  ! icon button not found")
                        continue
                    n["_label"] = "button"
                    cur, ns = tap_node(n, cur)
            except Exception as e:
                print("  ! step failed", st, e)


def main():
    global W, H
    W, H = screen_size()
    time.sleep(45)
    cur, ns = relaunch()
    for tab in [t for t in args.tabs.split(",") if t]:
        if time.time() > DEADLINE:
            break
        cur, ns = relaunch()
        cur, ns = go_tab(tab, cur, ns)
        screens.setdefault(cur, {"id": cur, "title": tab})["root"] = tab
        explore(cur, ns, 0, [], tab)
    if args.flows != "none":
        run_flows()
    json.dump({"width": W, "height": H, "screens": list(screens.values()), "transitions": transitions},
              open(f"{OUT}/graph.json", "w"), indent=1, ensure_ascii=False)
    print("recorded", len(screens), "screens,", len(transitions), "transitions")


if __name__ == "__main__":
    main()
