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
MAX_TAPS = int(os.environ.get("TOUR_MAX_TAPS", "14"))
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
        out.append(dict(label=label, clickable=n.get("clickable") == "true", pkg=n.get("package"),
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


def tap_text(text, wait=3.0):
    dismiss_anr()
    for n in nodes(dump()):
        if n["label"] == text:
            tap(n["cx"], n["cy"], wait)
            return True
    return False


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
    open(f"{OUT}/requests.log", "w").write(adb("logcat", "-d", "-s", "MOVIQ_DEMO:I"))
    open(f"{OUT}/crashes.log", "w").write(adb("logcat", "-d", "-s", "AndroidRuntime:E"))
    print("tour done:", shot_n, "screens")


if __name__ == "__main__":
    main()
