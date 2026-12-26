#!/usr/bin/env python3
"""Genera el modelo Java, las texturas, los sonidos y la vista previa de Betfiender.
Requiere: numpy, Pillow y ffmpeg. Ejecutar desde cualquier sitio: python3 tools/generar_recursos.py
"""
import math, random, subprocess, tempfile, wave
from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/betfiender"
JAVA = ROOT / "src/main/java/com/betfiender/nutria/client"
random.seed(7)

PINK = (246, 143, 190); DARK = (214, 98, 154); LIGHT = (255, 214, 230)
NOSE = (112, 40, 78); EYE = (38, 20, 36); WHITE = (255, 255, 255); BLUSH = (255, 105, 140)

# ---------------- MODELO: una sola definicion para Java, textura y vista previa ------------
# nombre: (padre, pivote, [ (origen, tamaño, uv, estilo) ])
PARTS = [
  ("otter",   None,    (0, 19, 0),        []),
  ("body",    "otter", (0, 0, 0),         [((-4, -3, -6), (8, 6, 11), (0, 0), "body")]),
  ("head",    "otter", (0, -2, -6),       [((-4, -4, -5), (8, 7, 6), (0, 17), "head")]),
  ("muzzle",  "head",  (0, 0, -5),        [((-2.5, 0, -2), (5, 3, 2), (28, 17), "muzzle")]),
  ("nose",    "head",  (0, 0, -7),        [((-1, -0.4, -0.6), (2, 1, 1), (28, 22), "nose")]),
  ("left_ear",  "head", (3, -4, -2),      [((-1, -2, -0.5), (2, 2, 1), (42, 17), "ear")]),
  ("right_ear", "head", (-3, -4, -2),     [((-1, -2, -0.5), (2, 2, 1), (48, 17), "ear")]),
  ("tail",    "otter", (0, 0, 5),         [((-2, -1.5, 0), (4, 3, 6), (0, 30), "tail")]),
  ("tail_tip","tail",  (0, 0, 6),         [((-1.5, -1, 0), (3, 2, 5), (20, 30), "tail_tip")]),
  ("front_left_leg",  "otter", (2.75, 2, -3.75),  [((-1.5, 0, -2), (3, 3, 3), (0, 40), "leg")]),
  ("front_right_leg", "otter", (-2.75, 2, -3.75), [((-1.5, 0, -2), (3, 3, 3), (12, 40), "leg")]),
  ("back_left_leg",   "otter", (2.75, 2, 3.5), [((-1.5, 0, -2), (3, 3, 3), (24, 40), "leg")]),
  ("back_right_leg",  "otter", (-2.75, 2, 3.5),[((-1.5, 0, -2), (3, 3, 3), (36, 40), "leg")]),
]
TW = TH = 64

def faces(u, v, w, h, d):
    w, h, d = int(math.ceil(w)), int(math.ceil(h)), int(math.ceil(d))
    return {"top": (u+d, v, w, d), "bottom": (u+d+w, v, w, d), "right": (u, v+d, d, h),
            "front": (u+d, v+d, w, h), "left": (u+d+w, v+d, d, h), "back": (u+2*d+w, v+d, w, h)}

def jitter(c, a=6):
    n = random.randint(-a, a)
    return tuple(max(0, min(255, x+n)) for x in c) + (255,)

def make_texture():
    img = Image.new("RGBA", (TW, TH), (0, 0, 0, 0)); px = img.load()
    for _, _, _, cubes in PARTS:
        for _, size, uv, style in cubes:
            for face, (x0, y0, w, h) in faces(*uv, *size).items():
                for j in range(h):
                    for i in range(w):
                        c = PINK
                        if style in ("body", "tail") and face == "top": c = DARK if 0 < i < w-1 else PINK
                        if style == "body" and face == "bottom": c = LIGHT
                        if style == "body" and face == "front" and j >= 2: c = LIGHT
                        if style == "muzzle": c = LIGHT
                        if style in ("nose",): c = NOSE
                        if style == "tail_tip": c = DARK
                        if style == "leg" and (face == "bottom" or j == h-1): c = DARK
                        px[x0+i, y0+j] = jitter(c, 2 if style == "nose" else 6)
            f = faces(*uv, *size)
            fx, fy, fw, fh = f["front"]
            if style == "head":
                for ex in (1, fw-3):                      # ojos 2x2 con brillo
                    for i in range(2):
                        for j in range(2): px[fx+ex+i, fy+2+j] = EYE + (255,)
                    px[fx+ex, fy+2] = WHITE + (255,)
                for bx in (0, fw-1): px[fx+bx, fy+4] = BLUSH + (255,)
                for i in range(2, fw-2):
                    for j in (4, 5, 6): px[fx+i, fy+j] = jitter(LIGHT)
            if style == "muzzle":
                px[fx+2, fy+1] = NOSE + (255,); px[fx+1, fy+2] = DARK + (255,); px[fx+3, fy+2] = DARK + (255,)
            if style == "ear":
                for i in range(fw): px[fx+i, fy+fh-1] = LIGHT + (255,)
    out = ASSETS / "textures/entity"; out.mkdir(parents=True, exist_ok=True)
    img.save(out / "nutria_rosa.png")
    closed = img.copy(); cp = closed.load()              # textura con ojos cerrados (dormir)
    fx, fy, fw, _ = faces(0, 17, 8, 7, 6)["front"]
    for ex in (1, fw-3):
        for i in range(2):
            cp[fx+ex+i, fy+2] = jitter(PINK); cp[fx+ex+i, fy+3] = EYE + (255,)
    closed.save(out / "nutria_rosa_dormida.png")
    return img

def fl(x): return f"{float(x)}F"

def make_java():
    lines, var = [], {None: "root"}
    for name, parent, pivot, cubes in PARTS:
        v = "".join(p if i == 0 else p.capitalize() for i, p in enumerate(name.split("_")))
        var[name] = v
        b = "CubeListBuilder.create()"
        for (o, s, uv, _) in cubes:
            b += f".texOffs({uv[0]}, {uv[1]}).addBox({', '.join(map(fl, o))}, {', '.join(map(fl, s))})"
        decl = f"PartDefinition {v} = " if any(p[1] == name for p in PARTS) else ""
        lines.append(f'        {decl}{var[parent]}.addOrReplaceChild("{name}", {b},\n                PartPose.offset({", ".join(map(fl, pivot))}));')
    tpl = (ROOT / "tools/NutriaRosaModel.java.tpl").read_text(encoding="utf-8")
    JAVA.mkdir(parents=True, exist_ok=True)
    (JAVA / "NutriaRosaModel.java").write_text(tpl.replace("@@PARTS@@", "\n".join(lines)), encoding="utf-8")

# ---------------- VISTA PREVIA (renderizador simple) ------------
def preview(tex):
    pos = {}
    for name, parent, pivot, _ in PARTS:
        base = pos.get(parent, (0, 0, 0)); pos[name] = tuple(a+b for a, b in zip(base, pivot))
    t = np.array(tex)
    def view(yaw, pitch, size=360, scale=12):
        img = np.zeros((size, size, 4), np.uint8); img[:] = (178, 222, 240, 255)
        zb = np.full((size, size), 1e9)
        cy, sy, cp, sp = math.cos(yaw), math.sin(yaw), math.cos(pitch), math.sin(pitch)
        for name, _, _, cubes in PARTS:
            px_, py_, pz_ = pos[name]
            for o, s, uv, _ in cubes:
                x0, y0, z0 = px_+o[0], py_+o[1], pz_+o[2]; w, h, d = s
                F = faces(*uv, *s)
                defs = {"front": (lambda a,b: (x0+a*w, y0+b*h, z0), 1.0), "back": (lambda a,b: (x0+w-a*w, y0+b*h, z0+d), .75),
                        "right": (lambda a,b: (x0, y0+b*h, z0+d-a*d), .85), "left": (lambda a,b: (x0+w, y0+b*h, z0+a*d), .85),
                        "top": (lambda a,b: (x0+a*w, y0, z0+d-b*d), 1.08), "bottom": (lambda a,b: (x0+a*w, y0+h, z0+b*d), .6)}
                for fname, (fn, shade) in defs.items():
                    u, v, fw, fh = F[fname]; n = 180
                    for i in range(n):
                        for j in range(n):
                            a, b = (i+.5)/n, (j+.5)/n
                            x, y, z = fn(a, b); y -= 19
                            x, z = x*cy - z*sy, x*sy + z*cy
                            y, z = y*cp + z*sp, -y*sp + z*cp
                            X, Y = int(size/2 + x*scale), int(size/2 + y*scale)
                            if 0 <= X < size and 0 <= Y < size and z < zb[Y, X]:
                                c = t[v+int(b*fh), u+int(a*fw)]
                                if c[3]:
                                    zb[Y, X] = z; img[Y, X] = (*np.clip(c[:3]*shade, 0, 255), 255)
        return Image.fromarray(img)
    sheet = Image.new("RGBA", (1080, 360))
    for k, (yaw, pitch) in enumerate([(0.0, 0.15), (-0.75, 0.4), (-math.pi/2, 0.05)]):
        sheet.paste(view(yaw, pitch), (360*k, 0))
    (ROOT / "docs").mkdir(exist_ok=True); sheet.save(ROOT / "docs/vista_previa.png")

# ---------------- ICONOS DE OBJETOS ------------
def icon(name, draw_fn):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); draw_fn(ImageDraw.Draw(img))
    out = ASSETS / "textures/item"; out.mkdir(parents=True, exist_ok=True); img.save(out / f"{name}.png")

def make_items():
    def treat(d):
        d.polygon([(10, 8), (15, 3), (15, 13)], fill=DARK, outline=NOSE)
        d.ellipse([1, 4, 11, 12], fill=PINK, outline=NOSE); d.point((4, 7), fill=EYE); d.line([(7, 6), (7, 10)], fill=LIGHT)
    def shell(d):
        d.pieslice([1, 2, 15, 18], 180, 360, fill=PINK, outline=NOSE)
        for x in (3, 6, 8, 10, 13): d.line([(8, 11), (x, 4 if x in (6, 8, 10) else 6)], fill=LIGHT)
        d.rectangle([5, 10, 11, 13], fill=DARK, outline=NOSE)
    def whistle(d):
        d.rectangle([1, 6, 9, 9], fill=LIGHT, outline=NOSE); d.ellipse([6, 5, 14, 13], fill=PINK, outline=NOSE)
        d.rectangle([9, 8, 11, 10], fill=NOSE); d.line([(11, 5), (13, 1), (15, 3)], fill=DARK)
    icon("golosina_pescado", treat); icon("concha_rosa", shell); icon("silbato_nutria", whistle)
    logo = Image.open(ROOT / "docs/vista_previa.png").crop((360, 0, 720, 360)).resize((128, 128))
    logo.save(ROOT / "src/main/resources/logo.png")

# ---------------- SONIDOS SINTETIZADOS ------------
SR = 44100
def tone(f0, f1, dur, vol=0.6, vib=0.0, vibf=30, noise=0.0):
    n = int(SR*dur); t = np.arange(n)/SR
    f = np.linspace(f0, f1, n) * (1 + vib*np.sin(2*np.pi*vibf*t))
    ph = 2*np.pi*np.cumsum(f)/SR
    s = np.sin(ph) + 0.35*np.sin(2*ph) + 0.12*np.sin(3*ph)
    s += noise*np.random.default_rng(3).uniform(-1, 1, n)
    env = np.minimum(1, t/0.012) * np.minimum(1, (dur-t)/(dur*0.45))
    return vol*env*s/1.5

def gap(d): return np.zeros(int(SR*d))

def make_sounds():
    S = {
      "ambient1": [tone(900, 1500, .12, vib=.04), gap(.05), tone(1100, 1700, .14, vib=.04)],
      "ambient2": [tone(1300, 1000, .22, vib=.09)],
      "ambient3": [tone(800, 1200, .08), gap(.04), tone(800, 1200, .08), gap(.04), tone(900, 1400, .1)],
      "hurt":     [tone(1900, 900, .2, vib=.06, noise=.15)],
      "death":    [tone(1300, 500, .35, vib=.08), gap(.08), tone(800, 350, .4, .4, vib=.1)],
      "sleep":    [tone(260, 330, .5, .25, noise=.08), gap(.2), tone(900, 750, .25, .15)],
      "eat":      [x for _ in range(4) for x in (tone(350, 180, .05, .5, noise=.7), gap(.07))],
      "attack":   [tone(500, 1100, .09, noise=.4), tone(1100, 700, .12, noise=.3)],
      "whistle":  [tone(1800, 2400, .2, .5), gap(.06), tone(2400, 2000, .35, .5, vib=.02)],
    }
    out = ASSETS / "sounds/nutria"; out.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory() as tmp:
        for name, chunks in S.items():
            data = (np.clip(np.concatenate(chunks), -1, 1)*32767).astype("<i2")
            wav = Path(tmp)/f"{name}.wav"
            with wave.open(str(wav), "wb") as w:
                w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR); w.writeframes(data.tobytes())
            subprocess.run(["ffmpeg", "-loglevel", "error", "-y", "-i", str(wav), "-c:a", "libvorbis", "-q:a", "4", str(out/f"{name}.ogg")], check=True)

if __name__ == "__main__":
    tex = make_texture(); make_java(); preview(tex); make_items(); make_sounds()
    print("Recursos generados.")
