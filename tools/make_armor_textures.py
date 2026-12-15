# Текстуры штанов: слой на игроке (64x32) и иконка предмета (16x16)
from PIL import Image

BLACK = (20, 20, 24, 255); GRAY = (62, 62, 68, 255); BUCKLE = (200, 170, 60, 255)
BUN = (214, 142, 58, 255); SESAME = (245, 225, 170, 255); LETTUCE = (96, 176, 64, 255)
CHEESE = (244, 204, 52, 255); PATTY = (122, 62, 32, 255)

# ---- слой брюк (layer_2, 64x32) ----
img = Image.new("RGBA", (64, 32), (0, 0, 0, 0)); px = img.load()

def faces(ox, oy, w, h, d):
    return {"top": (ox + d, oy, w, d), "bottom": (ox + d + w, oy, w, d),
            "right": (ox, oy + d, d, h), "front": (ox + d, oy + d, w, h),
            "left": (ox + d + w, oy + d, d, h), "back": (ox + 2 * d + w, oy + d, w, h)}

def rect(x0, y0, x1, y1, c):
    for x in range(x0, x1):
        for y in range(y0, y1):
            px[x, y] = c

# 5x4 бургер: верхняя булка, салат, сыр, котлета, нижняя булка
BURGER = [[BUN, SESAME, BUN, BUN], [LETTUCE] * 4, [CHEESE] * 4, [PATTY] * 4, [BUN] * 4]

# тело (пояс) - верхние 4 строки области
for k, (x, y, w, h) in faces(16, 16, 8, 12, 4).items():
    if k in ("top", "bottom"):
        continue
    rect(x, y + 8, x + w, y + 12, BLACK)   # пояс на бёдрах (нижние 4 строки корпуса)
    rect(x, y + 9, x + w, y + 10, GRAY)
rect(20 + 3, 29, 20 + 5, 30, BUCKLE)  # пряжка спереди

# нога (0,16): чёрная, бургеры на всех гранях
for k, (x, y, w, h) in faces(0, 16, 4, 12, 4).items():
    rect(x, y, x + w, y + h, BLACK)
    if k in ("top", "bottom"):
        continue
    for top in (1, 7):  # два бургера по высоте
        for j, row in enumerate(BURGER):
            if top + j >= h:
                continue
            for i, c in enumerate(row):
                px[x + i, y + top + j] = c
    rect(x, y, x + w, y + 1, GRAY)  # резинка у пояса
img.save("../src/main/resources/assets/footballmod/textures/models/armor/burger_pants_layer_2.png")

# ---- иконка (16x16) ----
ic = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); ip = ic.load()
OUT = (50, 50, 56, 255)
def irect(x0, y0, x1, y1, c):
    for x in range(x0, x1):
        for y in range(y0, y1):
            ip[x, y] = c
irect(2, 1, 14, 15, OUT)                # контур
irect(3, 2, 13, 5, BLACK)               # пояс
irect(3, 3, 13, 4, GRAY)
irect(3, 5, 13, 7, BLACK)               # таз
irect(3, 7, 7, 14, BLACK); irect(9, 7, 13, 14, BLACK)   # штанины
irect(7, 7, 9, 15, (0, 0, 0, 0))        # зазор между ногами
irect(7, 5, 9, 7, BLACK)
for ox in (4, 10):                      # бургеры на штанинах
    for j, row in enumerate([BUN, LETTUCE, PATTY, BUN]):
        irect(ox, 8 + j, ox + 2, 9 + j, row)
ic.save("../src/main/resources/assets/footballmod/textures/item/burger_pants.png")
print("ok")
