import json, os, sys, threading, datetime, urllib.request, urllib.parse
import tkinter as tk
from pathlib import Path

NAME = "Lumen"          # название своей сборки
MC = "1.21.8"
MODS = ["fabric-api", "sodium", "modmenu"]   # имена модов с modrinth.com

if sys.platform == "win32":
    ROOT = Path(os.environ["APPDATA"]) / ".minecraft"
elif sys.platform == "darwin":
    ROOT = Path.home() / "Library/Application Support/minecraft"
else:
    ROOT = Path.home() / ".minecraft"
GAME = ROOT / "lumen"

def get(url):
    req = urllib.request.Request(url, headers={"User-Agent": "my-launcher/1.0"})
    with urllib.request.urlopen(req, timeout=30) as r:
        return r.read()

def install(say):
    profiles = ROOT / "launcher_profiles.json"
    if not profiles.exists():
        raise RuntimeError("Сначала открой официальный лаунчер Minecraft хотя бы раз")

    say("Ставлю Fabric...")
    meta = f"https://meta.fabricmc.net/v2/versions/loader/{MC}"
    loader = json.loads(get(meta))[0]["loader"]["version"]
    profile = json.loads(get(f"{meta}/{loader}/profile/json"))
    vid = profile["id"]
    vdir = ROOT / "versions" / vid
    vdir.mkdir(parents=True, exist_ok=True)
    (vdir / f"{vid}.json").write_text(json.dumps(profile), encoding="utf-8")

    mods = GAME / "mods"
    mods.mkdir(parents=True, exist_ok=True)
    for mod in MODS:
        say(f"Качаю {mod}...")
        q = urllib.parse.urlencode({"loaders": '["fabric"]', "game_versions": f'["{MC}"]'})
        found = json.loads(get(f"https://api.modrinth.com/v2/project/{mod}/version?{q}"))
        if not found:
            continue
        f = next((x for x in found[0]["files"] if x["primary"]), found[0]["files"][0])
        target = mods / f["filename"]
        if not target.exists():
            target.write_bytes(get(f["url"]))

    base = Path(sys.executable if getattr(sys, "frozen", False) else __file__).parent
    jar = base / "lumen-1.0.0.jar"
    if not jar.exists():
        raise RuntimeError("Положи lumen-1.0.0.jar рядом с лаунчером")
    (mods / jar.name).write_bytes(jar.read_bytes())

    say("Создаю профиль...")
    data = json.loads(profiles.read_text(encoding="utf-8"))
    now = datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%S.000Z")
    data.setdefault("profiles", {})["lumen"] = {
        "name": NAME, "type": "custom", "lastVersionId": vid,
        "gameDir": str(GAME), "created": now, "lastUsed": now, "icon": "Grass",
    }
    profiles.write_text(json.dumps(data, indent=2), encoding="utf-8")
    say("Готово! Перезапусти официальный лаунчер\nи выбери профиль " + NAME)

app = tk.Tk()
app.title(NAME)
app.geometry("360x220")
app.configure(bg="#16161e")
tk.Label(app, text=NAME, font=("Segoe UI", 20, "bold"), fg="white", bg="#16161e").pack(pady=20)
status = tk.Label(app, text=f"Fabric {MC}", fg="#aaaaaa", bg="#16161e")

def say(text):
    app.after(0, lambda: status.config(text=text))

def work():
    try:
        install(say)
    except Exception as e:
        say(f"Ошибка: {e}")
    app.after(0, lambda: button.config(state="normal"))

def start():
    button.config(state="disabled")
    threading.Thread(target=work, daemon=True).start()

button = tk.Button(app, text="УСТАНОВИТЬ", command=start, width=20, height=2)
button.pack()
status.pack(pady=15)
app.mainloop()
