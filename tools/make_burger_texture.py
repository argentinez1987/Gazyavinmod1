# Иконка бургера 16x16. Запуск из tools/: python3 make_burger_texture.py
from PIL import Image
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); p = img.load()
OUT=(70,40,18,255); BUN=(222,150,62,255); BUN_D=(190,120,44,255); SES=(250,232,180,255)
LET=(100,178,60,255); CHE=(246,206,54,255); PAT=(112,58,30,255); PAT_D=(86,42,22,255)

def r(x0,y0,x1,y1,c):
    for x in range(x0,x1):
        for y in range(y0,y1): p[x,y]=c

# контур (рисуем крупно, потом заливаем)
r(5,1,11,2,OUT); r(3,2,13,3,OUT); r(2,3,14,6,OUT); r(1,6,15,7,OUT)
r(2,7,14,8,OUT); r(2,8,14,10,OUT); r(2,10,14,13,OUT); r(3,13,13,14,OUT)
# верхняя булка
r(5,2,11,3,BUN); r(3,3,13,6,BUN); r(3,5,13,6,BUN_D)
for x,y in ((5,3),(8,3),(10,4),(4,4),(7,4)): p[x,y]=SES
# салат
r(2,6,14,7,LET)
for x in (3,6,9,12): p[x,7]=LET
# сыр
r(3,7,13,8,CHE); p[4,8]=CHE; p[10,8]=CHE; p[10,9]=CHE
# котлета
r(3,8,13,10,PAT); r(3,9,13,10,PAT_D)
# нижняя булка
r(3,10,13,12,BUN); r(4,12,12,13,BUN_D)
img.save("../src/main/resources/assets/footballmod/textures/item/burger.png")
print("ok")
