import sys, zlib, struct

S = {}

S["EGG"] = [
"................",
"................",
"......oooo......",
".....oyyyyo.....",
"....oyywyyyo....",
"...oyywyyyyyo...",
"...oyyyyyyyyo...",
"..oyyyyyyyyyyo..",
"..oyyyyyyyyyyo..",
"..oyyyyyyyyyyo..",
"..oyyyyyyyyyyo..",
"..oyyyyyyyyydo..",
"...oyyyyyyydo...",
"...oyyyyyyddo...",
"....oooooooo....",
"................",
]

# ---------------- KUCING ----------------
S["KUCING_BAYI"] = [
"................",
"................",
"................",
"................",
"....o......o....",
"...obo....obo...",
"...obboooobbo...",
"...obbbbbbbbo...",
"..obbebbbbebbo..",
"..obbebbbbebbo..",
"..obpbbbbbbpbo..",
"..obbbboobbbbo..",
"..obbbllllbbbo..",
"...odbllllbdo...",
"....oooooooo....",
"................",
]
S["KUCING_ANAK"] = [
"................",
"................",
"...o........o...",
"..obo......obo..",
"..obpo....opbo..",
"..obbboooobbbo..",
"..obbbbbbbbbbo..",
".obbebbbbbbebbo.",
".obbebbbbbbebbo.",
".obpbbbbbbbbpbo.",
".obbbbbooobbbbo.",
"..obbbllllbbbo..",
"..obbllllllbbo.o",
"..obblllllldbobo",
"..obdo....obdoo.",
"...oo......oo...",
]
S["KUCING_REMAJA"] = [
"................",
"..o..........o..",
".obo........obo.",
".obpo......opbo.",
".obbbooooooobbo.",
".obbbbbbbbbbbbo.",
"obbbebbbbbbebbbo",
"obbbebbbbbbebbbo",
"obbpbbbbbbbbpbbo",
"obbbbbbooobbbbbo",
".obbbbbbbbbbbbo.",
"..obbllllllbbo.o",
"..obllllllllbobo",
"..obllllllllbobo",
"..obdoo..oodbo..",
"...oo......oo...",
]
S["KUCING_DEWASA"] = [
"................",
"................",
"..o..........o..",
".obo........obo.",
".obpoooooooopbo.",
".obbbbbbbbbbbbo.",
"obbbebbbbbbebbbo",
"obbbebbbbbbebbbo",
"obpbbbbbbbbbbpbo",
"obbbbbbooobbbbbo",
".obbbdbbbbdbbbo.",
"..obbllllllbbo.o",
".obbllllllllbbob",
".obbllllllllbbob",
".obbdoo..oodbbo.",
"..ooo......ooo..",
]
S["KUCING_GEMBUL"] = [
"................",
"................",
"..o..........o..",
".obo........obo.",
".obpoooooooopbo.",
".obbbbbbbbbbbbo.",
"obbbebbbbbbebbbo",
"obbbebbbbbbebbbo",
"obpbbbbbbbbbbpbo",
"obbbbbbooobbbbbo",
"obbbllllllllbbbo",
"obbllllllllllbbo",
"obbllllllllllbbo",
"obbllllllllllbbo",
".obbdoooooodbbo.",
"..oooo....oooo..",
]

# ---------------- RUBAH ----------------
S["RUBAH_BAYI"] = [
"................",
"................",
"................",
"...o........o...",
"...obo....obo...",
"...obpo..opbo...",
"...obbooooobo...",
"...obbbbbbbbo...",
"..obbebbbbebbo..",
"..obbebbbbebbo..",
"..oblllbblllbo..",
"..obllllolllbo..",
"..obbllllllbbo..",
"...odbbbbbbdo...",
"....oooooooo....",
"................",
]
S["RUBAH_ANAK"] = [
"................",
"..o..........o..",
"..obo......obo..",
"..obpo....opbo..",
"..obppo..oppbo..",
"..obbboooobbbo..",
"..obbbbbbbbbbo..",
".obbebbbbbbebbo.",
".obbebbbbbbebbo.",
".oblllbbbbbllbo.",
".obllllloolllbo.",
"..obbbllllbbbooo",
"..obbllllllbobbo",
"..obbllllllbobao",
"..obdo....obdoo.",
"...oo......oo...",
]
S["RUBAH_REMAJA"] = [
".o............o.",
".obo........obo.",
".obpo......opbo.",
".obppo....oppbo.",
".obbbooooooobbo.",
".obbbbbbbbbbbbo.",
"obbbebbbbbbebbbo",
"obbbebbbbbbebbbo",
"obllllbbbbllllbo",
"obllllllolllllbo",
".obbbllllllbbbo.",
"..obbllllllbbooo",
"..obllllllllobbo",
"..obllllllllobao",
"..obdoo..oodboo.",
"...oo......oo...",
]
S["RUBAH_DEWASA"] = [
".o............o.",
".obo........obo.",
".obpo......opbo.",
".obppooooooppbo.",
".obbbbbbbbbbbbo.",
"obbbbbbbbbbbbbbo",
"obbbebbbbbbebbbo",
"obbbebbbbbbebbbo",
"obllllbbbbllllbo",
"obllllllolllllbo",
".obbbllllllbbboo",
"..obbllllllbbobo",
".obbllllllllobbo",
".obbllllllllobao",
".obbdoo..oodboo.",
"..ooo......ooo..",
]
S["RUBAH_GEMBUL"] = [
".o............o.",
".obo........obo.",
".obpo......opbo.",
".obppooooooppbo.",
".obbbbbbbbbbbbo.",
"obbbbbbbbbbbbbbo",
"obbbebbbbbbebbbo",
"obbbebbbbbbebbbo",
"obllllbbbbllllbo",
"obllllllolllllbo",
"obbllllllllllbbo",
"obllllllllllllbo",
"obllllllllllllbo",
"obbllllllllllbbo",
".obbdoooooodbbo.",
"..oooo....oooo..",
]

# ---------------- NAGA ----------------
S["NAGA_BAYI"] = [
"................",
"................",
"................",
"................",
".....o....o.....",
"....oao..oao....",
"...obboooobbo...",
"...obbbbbbbbo...",
"..obbebbbbebbo..",
"..obbebbbbebbo..",
"..obpbbbbbbpbo..",
"..obbbboobbbbo..",
"..obbbllllbbbo..",
"...odbllllbdo...",
"....oooooooo....",
"................",
]
S["NAGA_ANAK"] = [
"................",
"................",
"...o........o...",
"..oao......oao..",
"..oaao....oaao..",
"..obbboooobbbo..",
"..obbbbbbbbbbo..",
".obbebbbbbbebbo.",
"oobbebbbbbbebboo",
"oaobpbbbbbbpboao",
"oaabbbbooobbbaao",
".ooobbllllbbooo.",
"..obbllllllbbo..",
"..obbllllllbboo.",
"..obdo....obdobo",
"...oo......oooo.",
]
S["NAGA_REMAJA"] = [
"................",
"..o..........o..",
".oao........oao.",
".oaao......oaao.",
".obbbooooooobbo.",
".obbbbbbbbbbbbo.",
"obbbebbbbbbebbbo",
"obbbebbbbbbebbbo",
"obpbbbbbbbbbbpbo",
"obbbbbbooobbbbbo",
"oaobbbbbbbbbboao",
"oaaobllllllboaao",
"oaaobllllllboaao",
".ooobllllllbooo.",
"..obdoo..oodbooo",
"...oo......oo.oo",
]
S["NAGA_DEWASA"] = [
"................",
"..o..........o..",
".oao........oao.",
".oaaoooooooooaao",
".obbbbbbbbbbbbo.",
"obbbbbbbbbbbbbbo",
"obbbebbbbbbebbbo",
"obbbebbbbbbebbbo",
"obpbbbbbbbbbbpbo",
"obbbbbbooobbbbbo",
"oaobbllllllbboao",
"oaaobllllllboaao",
"oaaobllllllboaao",
"oaobbllllllbbooo",
".obbdoo..oodbbob",
"..ooo......ooooo",
]
S["NAGA_GEMBUL"] = [
"................",
"..o..........o..",
".oao........oao.",
".oaaooooooooaaao",
".obbbbbbbbbbbbo.",
"obbbbbbbbbbbbbbo",
"obbbebbbbbbebbbo",
"obbbebbbbbbebbbo",
"obpbbbbbbbbbbpbo",
"obbbbbbooobbbbbo",
"obbbllllllllbbbo",
"obbllllllllllbbo",
"obbllllllllllbbo",
"obbllllllllllbbo",
".obbdoooooodbbo.",
"..oooo....oooo..",
]


# ---------------- KELINCI ----------------
S["KELINCI_BAYI"] = [
"................",
"................",
"....oo....oo....",
"...obpo..opbo...",
"...obpo..opbo...",
"...obbo..obbo...",
"...obboooobbo...",
"...obbbbbbbbo...",
"..obbebbbbebbo..",
"..obbebbbbebbo..",
"..obpbbbbbbpbo..",
"..obbbbppbbbbo..",
"..obbbllllbbbo..",
"...odbllllbdo...",
"....oooooooo....",
"................",
]
S["KELINCI_ANAK"] = [
"...oo......oo...",
"..obpo....opbo..",
"..obpo....opbo..",
"..obpo....opbo..",
"..obbo....obbo..",
"..obbboooobbbo..",
"..obbbbbbbbbbo..",
".obbebbbbbbebbo.",
".obbebbbbbbebbo.",
".obpbbbbbbbbpbo.",
".obbbbbppbbbbbo.",
"..obbbllllbbbo..",
"..obbllllllbbow.",
"..obbllllllbbo..",
"..obdo....obdo..",
"...oo......oo...",
]
S["KELINCI_REMAJA"] = [
"..oo........oo..",
".obpo......opbo.",
".obpo......opbo.",
".obpo......opbo.",
".obboooooooobbo.",
".obbbbbbbbbbbbo.",
"obbbebbbbbbebbbo",
"obbbebbbbbbebbbo",
"obbpbbbbbbbbpbbo",
"obbbbbbppbbbbbbo",
".obbbbbbbbbbbbo.",
"..obbllllllbbo..",
"..obllllllllbow.",
"..obllllllllbo..",
"..obdoo..oodbo..",
"...oo......oo...",
]
S["KELINCI_DEWASA"] = [
"..oo........oo..",
".obpo......opbo.",
".obpo......opbo.",
".obpoooooooopbo.",
".obbbbbbbbbbbbo.",
"obbbbbbbbbbbbbbo",
"obbbebbbbbbebbbo",
"obbbebbbbbbebbbo",
"obpbbbbbbbbbbpbo",
"obbbbbbppbbbbbbo",
".obbbdbbbbdbbbo.",
"..obbllllllbbo..",
".obbllllllllbbow",
".obbllllllllbbo.",
".obbdoo..oodbbo.",
"..ooo......ooo..",
]
S["KELINCI_GEMBUL"] = S["KELINCI_DEWASA"][:10] + [
"obbbllllllllbbbo",
"obbllllllllllbbo",
"obbllllllllllbbw",
"obbllllllllllbbo",
".obbdoooooodbbo.",
"..oooo....oooo..",
]

# ---------------- PINGUIN ----------------
S["PINGUIN_BAYI"] = [
"................",
"................",
"................",
"................",
".....oooooo.....",
"....obbbbbbo....",
"...obbbbbbbbo...",
"...obllllllbo...",
"..oblellllelbo..",
"..oblellllelbo..",
"..oblllaalllbo..",
"..obbllllllbbo..",
"..obbllllllbbo..",
"...obllllllbo...",
"....oaaooaao....",
"....oooooooo....",
]
S["PINGUIN_ANAK"] = [
"................",
"................",
".....oooooo.....",
"....obbbbbbo....",
"...obbbbbbbbo...",
"..obbbbbbbbbbo..",
"..obllllllllbo..",
"..oblellllelbo..",
"..oblellllelbo..",
"..obllpaapllbo..",
".obbllllllllbbo.",
"obbbllllllllbbbo",
"obobllllllllbobo",
"o.obllllllllbo.o",
"...obbllllbbo...",
"...oaao..oaao...",
]
S["PINGUIN_REMAJA"] = [
"................",
".....oooooo.....",
"....obbbbbbo....",
"...obbbbbbbbo...",
"..obbbbbbbbbbo..",
".obbllllllllbbo.",
".obllellllellbo.",
".obllellllellbo.",
".oblpllaallplbo.",
"obbbllllllllbbbo",
"obobllllllllbobo",
"obobllllllllbobo",
"o.obllllllllbo.o",
"..obllllllllbo..",
"..obbbllllbbbo..",
"..oaaao..oaaao..",
]
S["PINGUIN_DEWASA"] = ["......oaao......"] + S["PINGUIN_REMAJA"][1:]
S["PINGUIN_GEMBUL"] = S["PINGUIN_DEWASA"][:9] + [
"obbllllllllllbbo",
"obllllllllllllbo",
"obllllllllllllbo",
"obllllllllllllbo",
"obbllllllllllbbo",
".obboooooooobbo.",
"..oaaao..oaaao..",
]

CROWN = [
"....c.c..c.c....",
"....cccccccc....",
]

PAL = {
 "KUCING": {"b":"F7A34B","d":"D9782E","l":"FFE2B8","a":"FFFFFF","p":"FF8FA3"},
 "RUBAH":  {"b":"F26B3A","d":"C24A22","l":"FFF4E6","a":"FFFFFF","p":"FFB3A1"},
 "NAGA":   {"b":"6BCB77","d":"3E9A52","l":"F9E07F","a":"9B7BFF","p":"FF8FA3"},
 "KELINCI": {"b":"F4EDF7","d":"C9BBD6","l":"FFD6E0","a":"FFFFFF","p":"FF8FA3","w":"FFFFFF"},
 "PINGUIN": {"b":"4A5D9E","d":"34437A","l":"FFFFFF","a":"FFA640","p":"FF8FA3"},
 "EGG":    {"y":"FFF3C4","d":"E8D39A","w":"FFFFFF"},
}
COMMON = {"o":"3B2A4A","e":"2A1E33","w":"FFFFFF","c":"FFD23F"}

def check():
    ok = True
    for k, rows in S.items():
        if len(rows) != 16: print(k, "rows", len(rows)); ok = False
        for i, r in enumerate(rows):
            if len(r) != 16: print(k, i, len(r), r); ok = False
    return ok

def png(path, w, h, px):
    raw = b"".join(b"\x00" + bytes(sum((px[y][x] for x in range(w)), ())) for y in range(h))
    def chunk(t, d): return struct.pack(">I", len(d)) + t + d + struct.pack(">I", zlib.crc32(t + d) & 0xffffffff)
    data = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 2, 0, 0, 0)) + chunk(b"IDAT", zlib.compress(raw)) + chunk(b"IEND", b"")
    open(path, "wb").write(data)

def render(path):
    order = ["EGG"] + [f"{s}_{t}" for s in ["KUCING","RUBAH","NAGA","KELINCI","PINGUIN"] for t in ["BAYI","ANAK","REMAJA","DEWASA","GEMBUL"]]
    sc = 10; cols = 6; cell = 18
    rowsN = 5
    W = cols*cell*sc; H = rowsN*cell*sc
    px = [[(200,230,220)]*W for _ in range(H)]
    for idx, k in enumerate(order):
        cx = (idx % cols) if idx else 0
        if idx == 0: gx, gy = 0, 0
        else:
            sp = (idx-1)//5; t = (idx-1)%5
            gx, gy = t+1, sp
        if idx == 0: gx, gy = 0, 0
        pal = dict(COMMON); pal.update(PAL[k.split("_")[0]])
        rows = S[k]
        if k.endswith("DEWASA") and k.startswith("KUCING"):
            pass
        for y, r in enumerate(rows):
            for x, c in enumerate(r):
                if c == ".": continue
                col = pal[c]
                rgb = tuple(int(col[i:i+2],16) for i in (0,2,4))
                for yy in range(sc):
                    for xx in range(sc):
                        px[(gy*cell+1+y)*sc+yy][(gx*cell+1+x)*sc+xx] = rgb
    png(path, W, H, px)

def kotlin(path):
    out = ["package com.telurku.app.game", "", "// Generated pixel art (16x16). Keys: o outline, b body, d shade, l belly,",
           "// e eye, p pink, a accent, w white, y shell, c crown, '.' empty.", "object SpriteData {"]
    for k, rows in S.items():
        out.append(f"    val {k} = listOf(")
        for r in rows: out.append(f'        "{r}",')
        out.append("    )")
    out.append("    val CROWN = listOf(")
    for r in CROWN: out.append(f'        "{r}",')
    out.append("    )")
    keys = [k for k in S if k != "EGG"]
    out.append("    val ALL: Map<String, List<String>> = mapOf(")
    for k in keys: out.append(f'        "{k}" to {k},')
    out.append("    )")
    out.append("}")
    open(path, "w").write("\n".join(out) + "\n")

if __name__ == "__main__":
    if check():
        render(sys.argv[1])
        if len(sys.argv) > 2: kotlin(sys.argv[2])
        print("ok")
