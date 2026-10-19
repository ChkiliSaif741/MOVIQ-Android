#!/usr/bin/env python3
"""Drives the demo APK on an emulator (CI only): visits each tab, taps every visible control one level deep,
and saves downscaled screenshots, UI dumps and the mock-API request log into tour/."""
import os, re, subprocess, sys, time, xml.etree.ElementTree as ET
try:
    from PIL import Image
except Exception:  # screenshots stay full size
    Image = None

PKG = "tn.esprit.MOVIQ"
OUT = sys.argv[1] if len(sys.argv) > 1 else "tour"
TABS = ["Home", "Discover", "Community", "Games", "Profile"]
MAX_TAPS = int(os.environ.get("TOUR_MAX_TAPS", "0"))
os.makedirs(OUT, exist_ok=True)
shot_n = 0


def adb(*a, check=False):
    return subprocess.run(["adb", *a], capture_output=True, text=True, check=check).stdout


def shot(name):
    global shot_n
    dismiss_anr()
    shot_n += 1
    safe = re.sub(r"[^A-Za-z0-9_-]+", "_", name)[:50]
    path = f"{OUT}/{shot_n:03d}_{safe}.png"
    subprocess.run(f"adb exec-out screencap -p > {path}", shell=True)
    try:
        if Image is None:
            return path
        im = Image.open(path).convert("RGB")
        im.thumbnail((360, 800))
        im.save(path, optimize=True)
    except Exception as e:
        print("screenshot failed", e)
    return path


def dump(name=None):
    adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
    xml = adb("shell", "cat", "/sdcard/ui.xml")
    if name:
        open(f"{OUT}/{shot_n:03d}_{name}.xml", "w").write(xml)
    try:
        return ET.fromstring(xml)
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
        label = (n.get("text") or n.get("content-desc") or "").strip()
        out.append(dict(label=label, clickable=n.get("clickable") == "true", pkg=n.get("package"), cls=n.get("class") or "",
                        cx=(x1 + x2) // 2, cy=(y1 + y2) // 2, w=x2 - x1, h=y2 - y1, y1=y1, y2=y2))
    return out


def label_of(root, node):
    """Best text for a clickable container: its own label or the first text inside it."""
    if node["label"]:
        return node["label"]
    for n in nodes(root):
        if not n["clickable"] and n["label"] and abs(n["cx"] - node["cx"]) < node["w"] / 2 and abs(n["cy"] - node["cy"]) < node["h"] / 2:
            return n["label"]
    return f"at_{node['cx']}_{node['cy']}"


def dismiss_anr():
    """The CI emulator is slow; close 'isn't responding' system dialogs by choosing Wait."""
    for _ in range(3):
        root = dump()
        ns = nodes(root)
        if not any("isn't responding" in n["label"] or "keeps stopping" in n["label"] for n in ns):
            return
        for n in ns:
            if n["label"] in ("Wait", "Close app" if any("keeps stopping" in m["label"] for m in ns) else "Wait"):
                adb("shell", "input", "tap", str(n["cx"]), str(n["cy"]))
                time.sleep(2)
                break


def tap(x, y, wait=3.0):
    dismiss_anr()
    adb("shell", "input", "tap", str(x), str(y))
    time.sleep(wait)


def tap_text(text, wait=3.0, partial=False, scroll=True):
    for attempt in range(4 if scroll else 1):
        dismiss_anr()
        ns = nodes(dump())
        hit = [n for n in ns if n["label"] == text] or ([n for n in ns if text.lower() in n["label"].lower()] if partial else [])
        if hit:
            n = hit[0]
            tap(n["cx"], n["cy"], wait)
            return True
        if scroll:
            swipe_up()
    print("  ! not found:", text)
    return False


def swipe_up():
    H = screen_h()
    adb("shell", "input", "swipe", "540", str(int(H * .70)), "540", str(int(H * .35)), "350")
    time.sleep(1.5)


def type_into(index, text, enter=False):
    """Tap the n-th text field on screen and type."""
    fields = [n for n in nodes(dump()) if "EditText" in n["cls"]]
    if len(fields) <= index:
        print("  ! no text field", index)
        return False
    f = fields[index]
    hide_keyboard()
    tap(f["cx"], f["cy"], 1.0)
    adb("shell", "input", "text", text.replace(" ", "%s").replace("'", ""))
    time.sleep(1)
    if enter:
        adb("shell", "input", "keyevent", "66")
        time.sleep(3)
    return True


def hide_keyboard():
    if "mInputShown=true" in adb("shell", "dumpsys", "input_method"):
        adb("shell", "input", "keyevent", "4")
        time.sleep(1.5)


def swipe(direction):
    H = screen_h()
    y = int(H * .45)
    if direction == "right":
        adb("shell", "input", "swipe", "250", str(y), "950", str(y), "300")
    else:
        adb("shell", "input", "swipe", "950", str(y), "250", str(y), "300")
    time.sleep(3)


def relaunch():
    adb("shell", "am", "force-stop", PKG)
    adb("shell", "monkey", "-p", PKG, "-c", "android.intent.category.LAUNCHER", "1")
    time.sleep(14)
    dismiss_anr()


# Scripted flows: each starts from a fresh launch so one failure cannot derail the next.
FLOWS = [
    ("watchlist", [("tap", "Interstellar"), ("shot", "detail"), ("tap", "My List"), ("shot", "my_list"), ("tap_p", "Watch Later"), ("shot", "added"),
                   ("back",), ("tap", "Cast"), ("shot", "cast"), ("tap", "Where to Watch"), ("shot", "where_to_watch")]),
    ("suggestion", [("tab", "Discover"), ("tap", "Suggestion"), ("tap", "Happy"), ("tap", "Relaxed"), ("tap", "Get Suggestion"), ("wait", 4), ("shot", "result"), ("scroll",), ("shot", "result_more")]),
    ("roulette", [("tab", "Discover"), ("tap", "Roulette"), ("scroll",), ("tap_p", "Start"), ("wait", 4), ("shot", "card1"), ("swipe", "right"), ("shot", "card2"),
                  ("swipe", "left"), ("shot", "card3"), ("swipe", "right"), ("shot", "card4")]),
    ("search", [("tab", "Discover"), ("tap", "Search"), ("type", 0, "dune"), ("wait", 3), ("tap", "Dune: Part Two"), ("wait", 4), ("hide",), ("shot", "dune"), ("back",), ("wait", 2), ("shot", "results")]),
    ("watchlists", [("tab", "Discover"), ("tap", "Watchlist"), ("shot", "lists")]),
    ("statistics", [("tab", "Discover"), ("tap", "Statistics"), ("shot", "stats"), ("scroll",), ("shot", "stats_more")]),
    ("events", [("tab", "Discover"), ("tap", "Events"), ("wait", 3), ("shot", "list"), ("tap_p", "Academy"), ("wait", 3), ("shot", "event"), ("scroll",), ("shot", "event_more")]),
    ("followed_actors", [("tab", "Discover"), ("tap", "Followed Actors"), ("wait", 3), ("shot", "actors")]),
    ("quote", [("tab", "Community"), ("tap", "Quote Detector"), ("type", 0, "why so serious"), ("tap_send", 1), ("wait", 5), ("hide",), ("shot", "result")]),
    ("whatif", [("tab", "Community"), ("tap", "What If?"), ("type", 0, "Breaking Bad"), ("hide",), ("type", 1, "What if Walter never got sick"), ("hide",),
                ("tap", "Generate What-If Scenario"), ("wait", 6), ("shot", "scene1"), ("scroll",), ("shot", "choices")]),
    ("feed_post", [("tab", "Community"), ("tap", "Feed"), ("wait", 2), ("shot", "feed"), ("tap_desc_plus",), ("wait", 2), ("shot", "composer"),
                   ("type", 1, "Rewatching Interstellar tonight, that docking scene!"), ("hide",), ("tap", "Post"), ("wait", 3), ("shot", "after_post")]),
    ("post_detail", [("tab", "Community"), ("tap", "Feed"), ("wait", 2), ("tap_p", "Spirited Away tonight"), ("wait", 3), ("shot", "detail"), ("scroll",), ("shot", "comments")]),
    ("ai_character", [("tab", "Community"), ("tap", "AI Characters"), ("tap", "Dom Cobb"), ("wait", 3), ("shot", "chat"), ("type", 0, "hello who are you"), ("tap_send",), ("wait", 4), ("hide",), ("shot", "reply")]),
    ("memes", [("tab", "Community"), ("tap", "Memes"), ("tap_desc_plus",), ("wait", 3), ("shot", "create")]),
    ("recaps", [("tab", "Community"), ("tap", "Series Recaps"), ("type", 0, "Breaking Bad"), ("wait", 3), ("tap_p", "Breaking Bad"), ("wait", 4), ("hide",), ("shot", "results")]),
    ("reviews", [("tab", "Community"), ("tap", "Movie Reviews"), ("type", 0, "Dune"), ("wait", 3), ("tap", "Dune: Part Two"), ("wait", 5), ("hide",), ("shot", "results")]),
    ("news", [("tab", "Community"), ("tap", "News"), ("tap", "Read More"), ("wait", 3), ("shot", "article")]),
    ("emoji_game", [("tab", "Games"), ("tap", "Emoji Movie"), ("tap", "10"), ("tap", "Start Game"), ("wait", 6), ("shot", "q1"), ("type", 0, "The Godfather"), ("hide",), ("tap", "Check Answer"), ("wait", 3), ("shot", "answered"), ("wait", 3), ("type", 0, "Dune"), ("hide",), ("tap", "Check Answer"), ("wait", 3), ("shot", "answered2")]),
    ("solo_quiz", [("tab", "Games"), ("tap", "Mini Games"), ("tap", "Solo Quiz"), ("wait", 3), ("shot", "setup"), ("tap_p", "Start"), ("wait", 5), ("shot", "question")]),
    ("unscramble", [("tab", "Games"), ("tap", "Mini Games"), ("tap", "Unscramble Title"), ("wait", 3), ("tap_p", "Start"), ("wait", 5), ("shot", "question")]),
    ("replay_scene", [("tab", "Games"), ("tap", "Mini Games"), ("tap", "Replay Scene"), ("wait", 3), ("tap_p", "Start"), ("wait", 5), ("shot", "question")]),
    ("online_match", [("tab", "Games"), ("tap", "Multiplayer"), ("tap", "Online"), ("wait", 3), ("tap", "5"), ("tap", "Find Match"), ("wait", 3), ("shot", "waiting"), ("wait", 8), ("shot", "match"), ("type", 0, "The Godfather"), ("hide",), ("tap", "Submit Answer"), ("wait", 6), ("shot", "after_answer")]),
    ("visual_quiz", [("tab", "Games"), ("tap", "Visual Quiz"), ("tap", "5"), ("tap", "Start Quiz"), ("wait", 8), ("shot", "question")]),
    ("profile", [("tab", "Profile"), ("scroll",), ("shot", "more"), ("scroll",), ("shot", "more2")]),
]


def run_flow(name, steps):
    print("flow", name)
    relaunch()
    for st in steps:
        op = st[0]
        try:
            if op == "tab":
                tap_text(st[1], 3, scroll=False)
            elif op == "tap":
                tap_text(st[1], 3)
            elif op == "tap_p":
                tap_text(st[1], 3, partial=True)
            elif op == "shot":
                shot(f"{name}_{st[1]}")
                dump(f"{name}_{st[1]}")
            elif op == "wait":
                time.sleep(st[1])
            elif op == "scroll":
                swipe_up()
            elif op == "back":
                adb("shell", "input", "keyevent", "4")
                time.sleep(2)
            elif op == "type":
                type_into(st[1], st[2], st[3] if len(st) > 3 else False)
            elif op == "hide":
                hide_keyboard()
            elif op == "swipe":
                swipe(st[1])
            elif op in ("tap_desc_plus", "tap_send"):
                # icon-only buttons: floating "+" (bottom right) / send (right of the text field)
                ns = [n for n in nodes(dump()) if n["clickable"] and n["pkg"] == PKG]
                H = screen_h()
                if op == "tap_desc_plus":
                    cand = [n for n in ns if n["cx"] > 800 and H * 0.6 < n["cy"] < H * 0.9 and n["w"] < 300]
                else:
                    fields = [n for n in nodes(dump()) if "EditText" in n["cls"]]
                    fy = fields[0]["cy"] if fields else H
                    cand = [n for n in ns if n["cx"] > 800 and n["w"] < 300 and abs(n["cy"] - fy) < 120]
                    cand.sort(key=lambda n: -n["cx"])
                    if op == "tap_send" and len(st) > 1:  # skip icons to the right (e.g. a mic button)
                        cand = cand[st[1]:]
                if cand:
                    tap(cand[-1]["cx"] if op == "tap_desc_plus" else cand[0]["cx"], cand[-1]["cy"] if op == "tap_desc_plus" else cand[0]["cy"], 3)
                else:
                    print("  ! icon button not found", op)
        except Exception as e:
            print("  ! step failed", st, e)



def in_app():
    return PKG in adb("shell", "dumpsys", "window", "displays") or PKG in adb("shell", "dumpsys", "activity", "activities")[:4000]


def screen_h():
    m = re.search(r"(\d+)x(\d+)", adb("shell", "wm", "size"))
    return int(m.group(2)) if m else 2400


def ensure_tab(tab):
    if not tap_text(tab, 3):
        adb("shell", "am", "force-stop", PKG)
        adb("shell", "monkey", "-p", PKG, "-c", "android.intent.category.LAUNCHER", "1")
        time.sleep(10)
        tap_text(tab, 3)


def main():
    H = screen_h()
    time.sleep(60)  # let the freshly booted system settle before driving the app
    dismiss_anr()
    adb("logcat", "-c")
    adb("shell", "monkey", "-p", PKG, "-c", "android.intent.category.LAUNCHER", "1")
    time.sleep(14)
    shot("launch")
    dump("launch")
    for tab in TABS:
        ensure_tab(tab)
        time.sleep(2)
        shot(f"{tab}")
        root = dump(f"{tab}")
        adb("shell", "input", "swipe", "540", str(int(H * .75)), "540", str(int(H * .25)), "400")
        time.sleep(2)
        shot(f"{tab}_scrolled")
        adb("shell", "input", "swipe", "540", str(int(H * .25)), "540", str(int(H * .75)), "400")
        time.sleep(1)
        root = dump()
        seen, taps = set(), 0
        cands = [n for n in nodes(root) if n["clickable"] and n["pkg"] == PKG and n["y2"] < H * 0.90 and n["y1"] > H * 0.04]
        for n in cands:
            lab = label_of(root, n)
            key = (lab, n["cx"] // 40, n["cy"] // 40)
            if lab in TABS or key in seen:
                continue
            seen.add(key)
            taps += 1
            if taps > MAX_TAPS:
                break
            tap(n["cx"], n["cy"], 4)
            shot(f"{tab}__{lab}")
            dump(f"{tab}__{lab}")
            adb("shell", "input", "keyevent", "4")
            time.sleep(2)
            ensure_tab(tab)
    for name, steps in FLOWS:
        run_flow(name, steps)
    open(f"{OUT}/requests.log", "w").write(adb("logcat", "-d", "-s", "MOVIQ_DEMO:I"))
    open(f"{OUT}/crashes.log", "w").write(adb("logcat", "-d", "-s", "AndroidRuntime:E"))
    print("tour done:", shot_n, "screens")


if __name__ == "__main__":
    main()
