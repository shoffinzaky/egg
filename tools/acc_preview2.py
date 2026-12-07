"""Preview of the v5 accessories on a few pets: python tools/acc_preview2.py out.png"""
import sys
from sprites import S, PAL, COMMON, png

ACC = {
    "BERET": (["......o.", "..ooooo.", ".orrrrro", "orrrrrro", "oooooooo"], {"r": "C0392B"}),
    "SANTA": (["......ww", ".....oww", "....orro", "...orrro", "..orrrro", "wwwwwwww", "wwwwwwww"], {"r": "E84A5F", "w": "FFFFFF"}),
    "COWBOY": (["...oooo...", "..obbbbo..", "..obbbbo..", "..oyyyyo..", "oobbbbbboo", "obbbbbbbbo", ".oooooooo."], {"b": "B0703C", "y": "FFD23F"}),
    "GOLD": (["y..yy..y", "yy.yy.yy", "yyyyyyyy", "ybyryyby", "dddddddd"], {"y": "FFD23F", "d": "E0B13A", "b": "7FC8F8", "r": "E84A5F"}),
    "PHONES": (["...oooooo...", "..o......o..", ".o........o.", "oo........oo", "pp........pp", "pp........pp", "oo........oo"], {"p": "9B7BFF"}),
    "FLOWER": ([".p.", "pyp", ".p."], {"p": "FF8FA3", "y": "FFD23F"}),
    "TIE": (["pp.pp", "ppopp", "pp.pp"], {"p": "4A5D9E"}),
    "BELL": ([".y.", "yyy", "yoy"], {"y": "FFD23F"}),
}
def h(c): return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4))
sc = 8; cell = 22
pets = ["KUCING_BAYI", "RUBAH_REMAJA", "NAGA_DEWASA", "KELINCI_ANAK", "PINGUIN_GEMBUL"]
accs = list(ACC)
W = len(accs) * cell * sc; H = len(pets) * cell * sc
px = [[(200, 230, 220)] * W for _ in range(H)]
def dot(gx, gy, x, y, rgb):
    for yy in range(sc):
        for xx in range(sc):
            Y = (gy * cell + 5 + y) * sc + yy; X = int((gx * cell + 3 + x) * sc) + xx
            if 0 <= Y < H and 0 <= X < W: px[Y][X] = rgb
for gy, p in enumerate(pets):
    rows = S[p]; pal = dict(COMMON); pal.update(PAL[p.split("_")[0]])
    headTop = next(i for i, r in enumerate(rows) if any(r[c] != '.' for c in range(6, 10)))
    eyeRow = next(i for i, r in enumerate(rows) if 'e' in r)
    neck = eyeRow + 4
    for gx, a in enumerate(accs):
        for y, r in enumerate(rows):
            for x, c in enumerate(r):
                if c != '.': dot(gx, gy, x, y, h(pal[c]))
        art, ap = ACC[a]
        def put(x0, y0):
            for y, r in enumerate(art):
                for x, c in enumerate(r):
                    if c != '.': dot(gx, gy, x0 + x, y0 + y, h("3B2A4A" if c == 'o' else ap[c]))
        if a in ("BERET", "SANTA", "GOLD"): put(4, headTop - len(art) + 1)
        if a == "COWBOY": put(3, headTop - len(art) + 1)
        if a == "PHONES": put(2, headTop - 1)
        if a == "FLOWER": put(2, headTop)
        if a == "TIE": put(5.5, neck)
        if a == "BELL":
            row = rows[neck]
            first = next(i for i, c in enumerate(row) if c != '.')
            last = max(i for i, c in enumerate(row) if c not in '.a')
            for x in range(first + 1, last): dot(gx, gy, x, neck, h("E84A5F"))
            put((first + last) / 2 - 1, neck)
png(sys.argv[1], W, H, px)
print("ok")
