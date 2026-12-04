from sprites import S, PAL, COMMON, png
ACC = {
 "PARTY": ["...yy...","...pp...","..pyyp..","..yppy..",".pyyyyp.","oooooooo"],
 "WIZARD": [".....oo.","....obo.","...obbo.","...obyo.","..obbbbo","..obybbo",".obbbbbo","oooooooo"],
 "FLOWERS": ["p..y..p.","gggggggg"],
 "BOW": ["pp.pp","ppopp","pp.pp"],
}
AP = {"y":"FFD23F","p":"FF8FA3","o":"3B2A4A","b":"6A4FC9","g":"6BCB77"}
def h(c): return tuple(int(c[i:i+2],16) for i in (0,2,4))
sc=8; cell=24
pets=["KUCING_BAYI","RUBAH_REMAJA","NAGA_DEWASA","KUCING_GEMBUL"]
accs=["PARTY","WIZARD","FLOWERS","BOW","GLASSES","SCARF"]
W=len(accs)*cell*sc; H=len(pets)*cell*sc
px=[[(200,230,220)]*W for _ in range(H)]
def dot(gx,gy,x,y,rgb):
    for yy in range(sc):
        for xx in range(sc):
            Y=(gy*cell+6+y)*sc+yy; X=(gx*cell+4+x)*sc+xx
            if 0<=Y<H and 0<=X<W: px[Y][X]=rgb
for gy,p in enumerate(pets):
    rows=S[p]; pal=dict(COMMON); pal.update(PAL[p.split("_")[0]])
    headTop=next(i for i,r in enumerate(rows) if any(r[c]!='.' for c in range(6,10)))
    eyeRow=next(i for i,r in enumerate(rows) if 'e' in r)
    eyes=[i for i,c in enumerate(rows[eyeRow]) if c=='e']
    for gx,a in enumerate(accs):
        for y,r in enumerate(rows):
            for x,c in enumerate(r):
                if c!='.': dot(gx,gy,x,y,h(pal[c]))
        def put(art,x0,y0):
            for y,r in enumerate(art):
                for x,c in enumerate(r):
                    if c!='.': dot(gx,gy,x0+x,y0+y,h(AP[c] if a!="BOW" or c!='p' else "E84A5F"))
        if a=="PARTY": put(ACC[a],4,headTop-len(ACC[a])+1)
        if a=="WIZARD": put(ACC[a],4,headTop-len(ACC[a])+1)
        if a=="FLOWERS": put(ACC[a],4,headTop-1)
        if a=="BOW": put(ACC[a],10,headTop-1)
        if a=="GLASSES":
            l,r=eyes[0],eyes[-1]
            for cx in (l,r):
                for x in range(cx-1,cx+2): dot(gx,gy,x,eyeRow-1,(42,30,51)); dot(gx,gy,x,eyeRow+2,(42,30,51))
                for y in (eyeRow,eyeRow+1): dot(gx,gy,cx-2,y,(42,30,51)); dot(gx,gy,cx+2,y,(42,30,51))
            for x in range(l+2,r-1): dot(gx,gy,x,eyeRow,(42,30,51))
        if a=="SCARF":
            y=eyeRow+4; row=rows[y]
            f=next(i for i,c in enumerate(row) if c!='.'); L=max(i for i,c in enumerate(row) if c not in '.a')
            for x in range(f+1,L):
                col=(255,246,224) if x%3==0 else (232,74,95)
                dot(gx,gy,x,y,col); dot(gx,gy,x,y+1,col)
            for x in (f+2,f+3):
                for yy in (y+2,y+3): dot(gx,gy,x,yy,(232,74,95))
png("acc.png",W,H,px); print("ok")
