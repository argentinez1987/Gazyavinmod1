"""Генератор структуры «Бургер Кинг» для footballmod (NeoForge 1.21.1).

Запуск:  python3 make_burger_king.py [папка_мода]
Пишет:   src/main/resources/data/footballmod/structure/burger_king.nbt

Здание само — гигантский бургер: нижняя булка, котлета, сыр, салат, помидор,
сверху булка с кунжутом. Внутри зал, стойка, кухня с сундуками и босс-футболист.
Размер шаблона: 17 x 18 x 15 (X x Y x Z). Пол на y=4, под ним фундамент.
"""
import gzip
import math
import os
import struct
import sys

X, Y, Z = 17, 18, 15
FLOOR = 4          # y пола (ниже - фундамент)
DATA_VERSION = 3955  # 1.21.1

AIR = ("minecraft:air", ())


def B(name, **props):
    return ("minecraft:" + name, tuple(sorted((k, str(v).lower()) for k, v in props.items())))


def stairs(name, facing):
    return B(name, facing=facing, half="bottom", shape="straight", waterlogged="false")


def build():
    g = {}
    for x in range(X):
        for y in range(Y):
            for z in range(Z):
                g[(x, y, z)] = AIR

    def put(x, y, z, b):
        g[(x, y, z)] = b

    # --- фундамент ---
    for x in range(X):
        for z in range(Z):
            for y in range(0, FLOOR):
                mossy = (x * 7 + z * 11 + y * 5) % 9 == 0
                put(x, y, z, B("mossy_stone_bricks" if mossy else "stone_bricks"))

    # --- пол: шахматка белый/красный ---
    for x in range(X):
        for z in range(Z):
            put(x, FLOOR, z, B("white_concrete" if (x + z) % 2 == 0 else "red_concrete"))

    # --- стены-бургер (слои снаружи и внутри) ---
    layers = {5: "orange_terracotta",   # нижняя булка
              6: "brown_concrete",      # котлета
              7: "yellow_concrete",     # сыр
              8: "lime_concrete",       # салат
              9: "red_concrete"}        # помидор
    for y, name in layers.items():
        for x in range(X):
            for z in range(Z):
                if x in (0, X - 1) or z in (0, Z - 1):
                    put(x, y, z, B(name))

    # окна
    glass = B("glass")
    for y in (6, 7):
        for x in (2, 3, 4, 5, 11, 12, 13, 14):
            put(x, y, 0, glass)
        for z in (3, 4, 10, 11):
            put(0, y, z, glass)
            put(X - 1, y, z, glass)
    # вход 3x3 (по центру фасада)
    for x in (7, 8, 9):
        for y in (5, 6, 7):
            put(x, y, 0, AIR)

    # --- потолок ---
    for x in range(X):
        for z in range(Z):
            put(x, 10, z, B("white_concrete"))
    for (x, z) in ((4, 4), (12, 4), (4, 11), (12, 11), (8, 7), (8, 2)):
        put(x, 10, z, B("glowstone"))

    # --- верхняя булка (купол) + кунжут ---
    layers_roof = [(11, 9.2, 8.0), (12, 7.6, 6.6), (13, 5.4, 4.6), (14, 3.0, 2.4)]
    cx, cz = 8.0, 7.5
    for y, rx, rz in layers_roof:
        for x in range(X):
            for z in range(Z):
                if z >= 1 and ((x - cx) / rx) ** 2 + ((z - cz) / rz) ** 2 <= 1.0:
                    put(x, y, z, B("orange_terracotta"))
    for (x, y, z), b in list(g.items()):
        if y >= 11 and b[0] == "minecraft:orange_terracotta":
            above = g.get((x, y + 1, z), AIR)
            if above == AIR and (x * 7 + z * 13 + y * 3) % 5 == 0:
                put(x, y, z, B("white_terracotta"))

    # --- вывеска BK над входом (читается снаружи слева направо: x убывает) ---
    for x in range(2, 15):
        for y in range(11, 18):
            edge = x in (2, 14) or y in (11, 17)
            put(x, y, 0, B("orange_concrete" if edge else "red_concrete"))
    Bm = ["XXX.", "X..X", "XXX.", "X..X", "XXX."]
    Km = ["X..X", "X.X.", "XX..", "X.X.", "X..X"]
    for bitmap, xr in ((Bm, 12), (Km, 7)):
        for r, row in enumerate(bitmap):
            for c, ch in enumerate(row):
                if ch == "X":
                    put(xr - c, 16 - r, 0, B("yellow_concrete"))

    # --- ковровая дорожка (красная + жёлтые края) ---
    for z in range(1, 13):
        put(8, 5, z, B("red_carpet"))
        put(7, 5, z, B("yellow_carpet"))
        put(9, 5, z, B("yellow_carpet"))

    # --- столики и стулья ---
    def table(x, z, west_chair_x, east_chair_x):
        put(x, 5, z, B("spruce_fence", east=False, north=False, south=False, west=False, waterlogged=False))
        put(x, 6, z, B("spruce_pressure_plate", powered=False))
        put(west_chair_x, 5, z, stairs("spruce_stairs", "west"))
        put(east_chair_x, 5, z, stairs("spruce_stairs", "east"))

    for z in (2, 5, 8):
        table(3, z, 2, 4)
        table(13, z, 12, 14)

    # --- стойка + торты ---
    for x in range(3, 14):
        if x == 8:
            continue
        put(x, 5, 10, B("smooth_quartz"))
    put(5, 6, 10, B("cake", bites=0))
    put(11, 6, 10, B("cake", bites=0))

    # --- кухня: гриль (смокеры), фритюрницы (котлы), сундуки ---
    for x in (3, 4, 5):
        put(x, 5, 13, B("smoker", facing="north", lit=False))
    for x in (11, 12, 13):
        put(x, 5, 13, B("cauldron"))
    chests = []
    for x in (7, 9):
        put(x, 5, 13, B("chest", facing="north", type="single", waterlogged=False))
        chests.append((x, 5, 13))

    # --- меню-борд на задней стене ---
    for x in range(3, 14):
        for y in (7, 8):
            dot = (x * 5 + y * 3) % 4
            put(x, y, 13, B(["yellow_concrete", "red_concrete", "lime_concrete", "black_concrete"][dot]
                            if dot != 3 and (x + y) % 2 == 0 else "black_concrete"))
    return g, chests


# ----------------------------- NBT -----------------------------
IDS = {"byte": 1, "int": 3, "float": 5, "double": 6, "string": 8, "list": 9, "compound": 10}


def w_str(s):
    b = s.encode("utf-8")
    return struct.pack(">H", len(b)) + b


def enc(t, v):
    if t == "byte":
        return struct.pack(">b", v)
    if t == "int":
        return struct.pack(">i", v)
    if t == "float":
        return struct.pack(">f", v)
    if t == "double":
        return struct.pack(">d", v)
    if t == "string":
        return w_str(v)
    if t == "list":
        et, items = v
        return bytes([IDS[et]]) + struct.pack(">i", len(items)) + b"".join(enc(et, i) for i in items)
    if t == "compound":
        out = b""
        for k, (tt, vv) in v.items():
            out += bytes([IDS[tt]]) + w_str(k) + enc(tt, vv)
        return out + b"\x00"
    raise ValueError(t)


def make_nbt(g, chests):
    palette, index = [], {}
    for b in g.values():
        if b not in index:
            index[b] = len(palette)
            palette.append(b)
    pal_tags = []
    for name, props in palette:
        c = {"Name": ("string", name)}
        if props:
            c["Properties"] = ("compound", {k: ("string", v) for k, v in props})
        pal_tags.append(c)

    blocks = []
    for (x, y, z), b in g.items():
        c = {"pos": ("list", ("int", [x, y, z])), "state": ("int", index[b])}
        if (x, y, z) in chests:
            c["nbt"] = ("compound", {"id": ("string", "minecraft:chest"),
                                      "LootTable": ("string", "minecraft:chests/simple_dungeon")})
        blocks.append(c)

    # босс-футболист посередине зала, лицом ко входу
    boss = {
        "pos": ("list", ("double", [8.0, 5.0, 5.5])),
        "blockPos": ("list", ("int", [8, 5, 5])),
        "nbt": ("compound", {
            "id": ("string", "footballmod:footballer"),
            "PersistenceRequired": ("byte", 1),
            "Rotation": ("list", ("float", [180.0, 0.0])),
        }),
    }
    root = {
        "DataVersion": ("int", DATA_VERSION),
        "size": ("list", ("int", [X, Y, Z])),
        "palette": ("list", ("compound", pal_tags)),
        "blocks": ("list", ("compound", blocks)),
        "entities": ("list", ("compound", [boss])),
    }
    raw = bytes([10]) + w_str("") + enc("compound", root)
    return gzip.compress(raw, 9)


if __name__ == "__main__":
    mod = sys.argv[1] if len(sys.argv) > 1 else "."
    grid, chest_pos = build()
    out = os.path.join(mod, "src/main/resources/data/footballmod/structure/burger_king.nbt")
    os.makedirs(os.path.dirname(out), exist_ok=True)
    with open(out, "wb") as f:
        f.write(make_nbt(grid, chest_pos))
    print("OK", out, len(set(grid.values())), "block states")
