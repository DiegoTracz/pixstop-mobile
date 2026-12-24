"""Gráfico de destaque da Play Store (1024x500). Uso: python3 capa.py"""
import os
from PIL import Image, ImageDraw, ImageFilter, ImageFont

AQUI = os.path.dirname(os.path.abspath(__file__))
RENDER = os.path.join(AQUI, "..", "capturas", "3d", "render")
MARCA = os.path.expanduser("~/Projetos/pixstop/public/images/brand")
PIXEL = os.path.expanduser("~/Projetos/pixstop/resources/fonts/PressStart2P-Regular.ttf")
INTER = os.path.expanduser("~/StudioProjects/pixstop-mobile/composeApp/src/commonMain/composeResources/font/inter_regular.ttf")
L, A, K = 1024, 500, 2  # K = fator de desenho, reduzido no fim

def svg(nome, largura):
    saida = f"/tmp/capa-{nome}.png"
    os.system(f"rsvg-convert -w {largura} '{MARCA}/{nome}.svg' -o {saida}")
    return Image.open(saida).convert("RGBA")

def fundo(topo, base, brilhos):
    im = Image.new("RGB", (L * K, A * K))
    d = ImageDraw.Draw(im)
    for y in range(A * K):
        t = y / (A * K - 1)
        d.line([(0, y), (L * K, y)], fill=tuple(round(a + (b - a) * t) for a, b in zip(topo, base)))
    im = im.convert("RGBA")
    for (x, y, r, cor, alfa) in brilhos:
        c = Image.new("RGBA", im.size, (0, 0, 0, 0))
        ImageDraw.Draw(c).ellipse([(x - r) * K, (y - r) * K, (x + r) * K, (y + r) * K], fill=cor + (alfa,))
        im = Image.alpha_composite(im, c.filter(ImageFilter.GaussianBlur(90 * K)))
    return im

def sombra(camada, desloc=(0, 14), raio=18, alfa=90):
    a = camada.split()[3].point(lambda v: v * alfa // 255)
    s = Image.new("RGBA", camada.size, (10, 20, 60, 0)); s.putalpha(a)
    s = s.filter(ImageFilter.GaussianBlur(raio * K))
    fora = Image.new("RGBA", camada.size, (0, 0, 0, 0))
    fora.paste(s, (desloc[0] * K, desloc[1] * K), s)
    return fora

def montar(nome, escuro):
    if escuro:
        im = fundo((1, 93, 250), (0, 52, 170), [(820, 250, 260, (90, 170, 255), 150), (120, 480, 200, (250, 0, 251), 70)])
    else:
        im = fundo((246, 248, 255), (214, 226, 252), [(820, 300, 260, (1, 93, 250), 120), (150, 520, 200, (250, 0, 251), 45)])
    camada = Image.new("RGBA", im.size, (0, 0, 0, 0))

    cel = Image.open(os.path.join(RENDER, "01-inicio.png")).convert("RGBA")
    h = 690 * K; cel = cel.resize((round(cel.width * h / cel.height), h), Image.LANCZOS)
    camada.alpha_composite(cel, (560 * K, -8 * K))

    led = Image.open(os.path.join(RENDER, "led.png")).convert("RGBA")
    led = led.crop(led.getbbox())
    h = 300 * K; led = led.resize((round(led.width * h / led.height), h), Image.LANCZOS)
    camada.alpha_composite(led, (538 * K, 268 * K))
    im = Image.alpha_composite(im, sombra(camada))
    im = Image.alpha_composite(im, camada)

    d = ImageDraw.Draw(im)
    x0 = 64 * K
    palavra = svg("wordmark-light" if escuro else "wordmark", 372 * K)
    bandeira = svg("mark-light" if escuro else "mark", 78 * K)
    im.alpha_composite(bandeira, (x0, 92 * K))
    im.alpha_composite(palavra, (x0 + bandeira.width + 14 * K, 92 * K + (bandeira.height - palavra.height) // 2 + 4 * K))

    f = ImageFont.truetype(PIXEL, 31 * K)
    cor = (255, 255, 255) if escuro else (1, 93, 250)
    for i, linha in enumerate(["Sua geladeira", "virou um jogo"]):
        y = (226 + i * 50) * K
        d.text((x0 + 3 * K, y + 3 * K), linha, font=f, fill=(255, 0, 230))
        d.text((x0, y), linha, font=f, fill=cor)
    f2 = ImageFont.truetype(INTER, 22 * K)
    d.text((x0, 346 * K), "Compre, ganhe pixels e suba de nível.", font=f2, fill=(225, 235, 255) if escuro else (70, 80, 105))

    im.convert("RGB").resize((L, A), Image.LANCZOS).save(os.path.join(AQUI, nome), optimize=True)

montar("destaque-1024x500.png", False)
montar("destaque-1024x500-azul.png", True)


def montar_geladeira(nome, quadro="geladeira/larga/quadro-00.png", com_celular=True, celular="celular-sem-led.png"):
    """Capa escura com a geladeira 3D da página inicial (capturar-geladeira.mjs)."""
    cena = Image.open(os.path.join(AQUI, quadro)).convert("RGB")
    centro = 660 if com_celular else 760  # onde a geladeira fica na capa
    x = cena.width // 2 - centro * 2
    im = cena.crop((x, 0, x + L * 2, A * 2)).resize((L * K, A * K), Image.LANCZOS).convert("RGBA")

    # Escurece a esquerda para o texto, e um pouco o piso inteiro.
    veu = Image.new("L", (L * K, A * K), 0)
    dv = ImageDraw.Draw(veu)
    for px in range(L * K):
        t = min(1.0, max(0.0, 1 - (px / K - 380) / 190))
        dv.line([(px, 0), (px, A * K)], fill=round(235 * t))
    im = Image.composite(Image.new("RGBA", im.size, (4, 6, 14, 255)), im, veu)
    brilho = Image.new("RGBA", im.size, (0, 0, 0, 0))
    ImageDraw.Draw(brilho).ellipse([(-120) * K, 330 * K, 420 * K, 700 * K], fill=(1, 93, 250, 120))
    ImageDraw.Draw(brilho).ellipse([820 * K, -220 * K, 1200 * K, 160 * K], fill=(250, 0, 251, 70))
    im = Image.alpha_composite(im, brilho.filter(ImageFilter.GaussianBlur(90 * K)))

    if com_celular:
        camada = Image.new("RGBA", im.size, (0, 0, 0, 0))
        # Celular sem o mascote (cena.py com "sem_mascote"): o LED entra inteiro, por cima.
        cel = Image.open(os.path.join(AQUI, celular)).convert("RGBA")
        h = 560 * K; cel = cel.resize((round(cel.width * h / cel.height), h), Image.LANCZOS)
        camada.alpha_composite(cel, (700 * K, 28 * K))
        led = Image.open(os.path.join(RENDER, "led.png")).convert("RGBA")
        led = led.crop(led.getbbox()).transpose(Image.FLIP_LEFT_RIGHT)  # virado para a geladeira
        h = 206 * K; led = led.resize((round(led.width * h / led.height), h), Image.LANCZOS)
        chao = Image.new("RGBA", im.size, (0, 0, 0, 0))
        ImageDraw.Draw(chao).ellipse([40 * K, 468 * K, 170 * K, 498 * K], fill=(1, 93, 250, 150))
        im = Image.alpha_composite(im, chao.filter(ImageFilter.GaussianBlur(10 * K)))
        camada.alpha_composite(led, (62 * K, 282 * K))
        im = Image.alpha_composite(im, sombra(camada, alfa=140))
        im = Image.alpha_composite(im, camada)

    d = ImageDraw.Draw(im)
    x0 = 56 * K
    palavra = svg("wordmark", 330 * K)
    bandeira = svg("mark", 70 * K)
    im.alpha_composite(bandeira, (x0, 44 * K))
    im.alpha_composite(palavra, (x0 + bandeira.width + 12 * K, 44 * K + (bandeira.height - palavra.height) // 2 + 4 * K))
    f = ImageFont.truetype(PIXEL, 28 * K)
    for i, linha in enumerate(["Sua geladeira", "virou um jogo"]):
        y = (160 + i * 46) * K
        d.text((x0 + 3 * K, y + 3 * K), linha, font=f, fill=(255, 0, 230))
        d.text((x0, y), linha, font=f, fill=(255, 255, 255))
    # A frase é a fala do mascote: balão de pixel com a ponta virada para ele.
    bx, by, bl, ba, q = 176 * K, 296 * K, 292 * K, 78 * K, 4 * K
    for dx, dy, cor in ((q, q, (255, 0, 230)), (0, 0, (255, 255, 255))):
        d.rectangle([bx + q + dx, by + dy, bx + bl - q + dx, by + ba + dy], fill=cor)
        d.rectangle([bx + dx, by + q + dy, bx + bl + dx, by + ba - q + dy], fill=cor)
        for n in range(4):  # ponta em degraus
            d.rectangle([bx - (n + 1) * q + dx, by + 30 * K + n * q + dy, bx + dx, by + 30 * K + (n + 1) * q + q + dy], fill=cor)
    f2 = ImageFont.truetype(PIXEL, 12 * K)
    for n, linha in enumerate(["Compre, ganhe pixels", "e suba de nível!"]):
        d.text((bx + 20 * K, by + (20 + n * 26) * K), linha, font=f2, fill=(1, 93, 250) if n == 0 else (11, 16, 32))
    im.convert("RGB").resize((L, A), Image.LANCZOS).save(os.path.join(AQUI, nome), optimize=True)

montar_geladeira("destaque-geladeira-1024x500.png")
montar_geladeira("destaque-geladeira-sem-celular-1024x500.png", com_celular=False)
montar_geladeira("destaque-geladeira-app-escuro-1024x500.png", celular="celular-escuro-sem-led.png")
