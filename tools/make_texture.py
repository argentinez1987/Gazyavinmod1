# Текстура 128x128 для кастомной модели. Запуск: python3 make_texture.py
import random
from PIL import Image
random.seed(7)

img = Image.new("RGBA", (128, 128), (0, 0, 0, 0))
px = img.load()

SKIN = (150, 100, 62, 255);  SKIN_D = (124, 80, 48, 255);  SOLE = (186, 138, 98, 255)
NAIL = (196, 150, 112, 255)
HAIR = (18, 16, 16, 255);    HAIR_H = (48, 46, 50, 255)
STUB = (70, 48, 34, 255);    BEARD = (104, 68, 42, 255);   MUST = (40, 28, 24, 255)
JER = (108, 172, 228, 255);  JER_D = (70, 130, 195, 255);  WHITE = (250, 250, 250, 255)
EYE = (40, 25, 20, 255);     MOUTH = (96, 42, 40, 255);    FRAME = (15, 15, 20, 255)

def rect(x0, y0, x1, y1, c):
    for x in range(x0, x1):
        for y in range(y0, y1):
            px[x, y] = c

def faces(ox, oy, w, h, d):
    return {"top": (ox + d, oy, w, d), "bottom": (ox + d + w, oy, w, d),
            "right": (ox, oy + d, d, h), "front": (ox + d, oy + d, w, h),
            "left": (ox + d + w, oy + d, d, h), "back": (ox + 2 * d + w, oy + d, w, h)}

SIDES = ("right", "front", "left", "back")

def fill(f, c):
    x, y, w, h = f; rect(x, y, x + w, y + h, c)

def rows(f, r0, r1, c, c0=0, c1=None):
    x, y, w, h = f; c1 = w if c1 is None else c1
    rect(x + c0, y + r0, x + c1, y + r1, c)

def dots(f, r0, r1, c, n):
    x, y, w, h = f
    for _ in range(n):
        px[x + random.randrange(w), y + random.randrange(r0, r1)] = c

def pattern(f, col0, row0, lines, c):
    x, y, _, _ = f
    for j, line in enumerate(lines):
        for i, ch in enumerate(line):
            if ch == "#":
                px[x + col0 + i, y + row0 + j] = c

# ---------- Голова 10x9x9 ----------
H = faces(0, 0, 10, 9, 9)
for f in H.values(): fill(f, SKIN)
fill(H["top"], HAIR)                                      # макушка полностью закрыта волосами
fr = H["front"]   # чисто выбрит: ни бороды, ни щетины
rows(fr, 6, 7, MUST, 2, 8)                   # усы
rows(fr, 7, 8, MOUTH, 3, 7)                  # рот
rows(fr, 2, 3, HAIR, 1, 4); rows(fr, 2, 3, HAIR, 6, 9)   # густые брови
px[fr[0] + 1, fr[1] + 4] = WHITE; px[fr[0] + 2, fr[1] + 4] = EYE
px[fr[0] + 7, fr[1] + 4] = EYE;   px[fr[0] + 8, fr[1] + 4] = WHITE
rows(fr, 5, 6, SKIN_D, 1, 3); rows(fr, 5, 6, SKIN_D, 7, 9)  # мешки под глазами

# Волосы (слой hat): сверху длиннее, виски и затылок коротко
Hh = faces(0, 20, 10, 9, 9)
rows(Hh["top"], 0, 9, HAIR); dots(Hh["top"], 0, 9, HAIR_H, 14)
rows(Hh["front"], 0, 2, HAIR)                # ровная чёлка по всей ширине лба, без залысин
rows(Hh["right"], 0, 3, HAIR)                # полубокс: виски коротко, но без плешей
rows(Hh["left"], 0, 3, HAIR)
rows(Hh["back"], 0, 4, HAIR)

# Нос, уши, очки
N = faces(48, 0, 2, 2, 2)
for f in N.values(): fill(f, SKIN)
fill(N["bottom"], SKIN_D); rows(N["front"], 1, 2, SKIN_D)
E = faces(40, 0, 1, 3, 2)
for f in E.values(): fill(f, SKIN)
fill(E["left"], SKIN_D); fill(E["right"], SKIN_D)
G = faces(60, 0, 10, 3, 1)
for k in ("top", "bottom", "right", "left"): fill(G[k], FRAME)
pattern(G["front"], 0, 0, ["####..####", "#..####..#", "####..####"], FRAME)

# ---------- Тело 12x12x8 ----------
B = faces(0, 40, 12, 12, 8)
for f in B.values(): fill(f, JER)
fill(B["bottom"], WHITE)
for s in SIDES: rows(B[s], 11, 12, JER_D)
fb = B["front"]
rows(fb, 0, 1, SKIN, 4, 8); rows(fb, 1, 2, SKIN, 5, 7)            # вырез
rows(fb, 0, 1, WHITE, 3, 4); rows(fb, 0, 1, WHITE, 8, 9)          # воротник
rows(fb, 1, 2, WHITE, 4, 5); rows(fb, 1, 2, WHITE, 7, 8); rows(fb, 2, 3, WHITE, 5, 7)
rows(fb, 3, 6, WHITE, 2, 5); px[fb[0] + 3, fb[1] + 4] = JER_D     # эмблема клуба
rows(B["right"], 0, 11, JER_D, 3, 5); rows(B["left"], 0, 11, JER_D, 3, 5)   # боковые полосы
pattern(B["back"], 3, 1, ["#####", "#...#", "#...#", "#...#", "#####",
                          "....#", "....#", "....#", "#####"], WHITE)  # номер 9

# ---------- Живот 11x7x4 (футболка задралась) ----------
Bl = faces(44, 40, 11, 7, 4)
for f in Bl.values(): fill(f, JER)
rows(Bl["front"], 3, 4, JER_D)
rows(Bl["front"], 4, 7, SKIN)
rows(Bl["right"], 5, 7, SKIN); rows(Bl["left"], 5, 7, SKIN); fill(Bl["bottom"], SKIN)
px[Bl["front"][0] + 5, Bl["front"][1] + 5] = SKIN_D                # пупок
dots(Bl["front"], 4, 7, SKIN_D, 5)

# ---------- Руки 5x12x5 ----------
A = faces(0, 64, 5, 12, 5)
for f in A.values(): fill(f, SKIN)
fill(A["top"], JER)
for s in SIDES:
    rows(A[s], 0, 4, JER); rows(A[s], 4, 5, WHITE)     # короткий рукав с манжетой
    rows(A[s], 9, 10, WHITE)                            # напульсник
    dots(A[s], 5, 9, SKIN_D, 3)

# ---------- Ноги 5x10x5: очень короткие шорты ----------
L = faces(44, 64, 5, 10, 5)
for f in L.values(): fill(f, SKIN)
fill(L["top"], WHITE)
for s in SIDES:
    rows(L[s], 0, 2, WHITE); rows(L[s], 2, 3, JER_D)   # шорты 2 px + кант
    dots(L[s], 3, 5, SKIN_D, 2)
    rows(L[s], 5, 6, WHITE); rows(L[s], 6, 10, JER)    # гетры
rows(L["right"], 0, 2, JER_D, 2, 3); rows(L["left"], 0, 2, JER_D, 2, 3)

# ---------- Стопы 5x2x7 (босые) ----------
F = faces(70, 64, 5, 2, 7)
for f in F.values(): fill(f, SKIN)
fill(F["bottom"], SOLE)
rows(F["top"], 5, 6, NAIL)                              # ногти
rows(F["top"], 6, 7, SKIN_D, 1, 2); rows(F["top"], 6, 7, SKIN_D, 3, 4)  # промежутки между пальцами
px[F["front"][0] + 1, F["front"][1] + 1] = SKIN_D; px[F["front"][0] + 3, F["front"][1] + 1] = SKIN_D
rows(F["top"], 0, 1, SKIN_D)                            # пятка

# ---------- Рука из живота (3x3x10) и кисть (4x4x4) ----------
ARMC = (168, 112, 70, 255)
AR = faces(96, 0, 3, 3, 10)
for f in AR.values(): fill(f, ARMC)
for s in SIDES: dots(AR[s], 0, 10, SKIN_D, 5)

img.save("../src/main/resources/assets/footballmod/textures/entity/footballer.png")
print("ok")

# ---------- Светящиеся красные глаза (слой, виден когда моб разозлён) ----------
eyes = Image.new("RGBA", (128, 128), (0, 0, 0, 0))
ep = eyes.load()
fx, fy = H["front"][0], H["front"][1]
for col in (1, 2, 7, 8):
    ep[fx + col, fy + 4] = (255, 20, 20, 255)
eyes.save("../src/main/resources/assets/footballmod/textures/entity/footballer_eyes.png")
