from PIL import Image, ImageDraw, ImageOps
tex = Image.open("../src/main/resources/assets/footballmod/textures/entity/footballer.png").convert("RGBA")
def C(x, y, w, h, flip=False):
    c = tex.crop((x, y, x + w, y + h)); return ImageOps.mirror(c) if flip else c
def build(view):
    m = Image.new("RGBA", (22, 33), (0, 0, 0, 0))
    def P(im, x, y): m.alpha_composite(im, (x, y))
    if view == "front":
        leg, foot, body = C(49, 69, 5, 10), C(77, 71, 5, 2), C(8, 48, 12, 12)
        arm, head, hat = C(5, 69, 5, 12), C(9, 9, 10, 9), C(9, 29, 10, 9)
        belly, nose, ear, gl = C(48, 44, 11, 7), C(50, 2, 2, 2), C(42, 2, 1, 3), C(61, 1, 10, 3)
    else:
        leg, foot, body = C(59, 69, 5, 10), C(89, 71, 5, 2), C(28, 48, 12, 12)  # back
        arm, head, hat = C(15, 69, 5, 12), C(28, 9, 10, 9), C(28, 29, 10, 9)
        belly = nose = gl = None; ear = None
    # ноги и стопы
    for im, x in ((leg, 6), (ImageOps.mirror(leg), 11)):
        P(im, x, 21)
    for im, x in ((foot, 6), (ImageOps.mirror(foot), 11)):
        P(im, x, 31)
    P(body, 5, 9)
    if belly is not None: P(belly, 5, 13)     # ближе к зрителю
    P(arm, 0, 9); P(ImageOps.mirror(arm), 17, 9)
    if ear is not None: P(ear, 5, 4); P(ear, 16, 4)
    P(head, 6, 0)
    if nose is not None: P(nose, 10, 5)
    if gl is not None: P(gl, 6, 3)
    P(hat, 6, 0)
    return m
def feet_top():
    r = C(77, 64, 5, 7); l = ImageOps.mirror(r)
    s = 14
    r = r.resize((5 * s, 7 * s), Image.NEAREST).rotate(-45, expand=True, resample=Image.NEAREST)
    l = l.resize((5 * s, 7 * s), Image.NEAREST).rotate(45, expand=True, resample=Image.NEAREST)
    cv = Image.new("RGBA", (260, 300), (0, 0, 0, 0))
    cv.alpha_composite(r, (130 - 3 * s - r.width // 2, 90)); cv.alpha_composite(l, (130 + 3 * s - l.width // 2, 90))
    return cv
S = 14
W, H = 308 * 2 + 260 + 5 * 30, 33 * S + 100
bg = Image.new("RGBA", (W, H), (135, 190, 235, 255)); d = ImageDraw.Draw(bg)
d.rectangle((0, H - 55, W, H), fill=(95, 160, 70, 255))
for i, v in enumerate(("front", "back")):
    bg.alpha_composite(build(v).resize((22 * S, 33 * S), Image.NEAREST), (30 + i * (308 + 30), 30))
ft = feet_top(); d.rectangle((30 + 2 * 338, 30, W - 30, 30 + 300), fill=(110, 170, 85, 255))
bg.alpha_composite(ft, (30 + 2 * 338, 30))
bg.save("/mnt/user-data/outputs/footballer_preview.png")
