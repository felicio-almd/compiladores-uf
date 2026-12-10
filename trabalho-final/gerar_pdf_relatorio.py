#!/usr/bin/env python3
"""
Gera o PDF 'relatorio_entradas_saidas.pdf' executando o compilador, o Jasmin e a JVM
para um conjunto de programas de entrada e registrando:
  1. Entrada (codigo-fonte)
  2. Saida da execucao (java prog_destino)
  3. Codigo destino gerado (prog_destino.j)
"""

import os
import subprocess
import sys

BASE_DIR = os.path.dirname(os.path.abspath(__file__))

CASOS = [
    ("1. Estruturas de Controle e Numerais Romanos", "Entrada.txt"),
    ("2. Numeros Arabicos, Subtracao e Multiplicacao (Fatorial)", "testes/ok_17_fatorial_laco.txt"),
    ("3. Divisao, Modulo, Parenteses e Negativos", "testes/ok_23_divisao_parenteses_negativos.txt"),
    ("4. Operadores Booleanos (&&, ||, !) e Ternario (? :)", "testes/ok_20_booleanos_ternario.txt"),
    ("5. Condicional if sem else e else if", "testes/ok_21_if_sem_else_e_elseif.txt"),
    ("6. Tipos float e double com Promocao Numerica", "testes/ok_24_float_double.txt"),
    ("7. Tipo String, Concatenacao e Comparacao", "testes/ok_25_strings.txt"),
    ("8. Estrutura switch-case (break, fallthrough, default e String)", "testes/ok_26_switch_case.txt"),
    ("9. Comando continue em for, while e do-while", "testes/ok_27_continue_lacos.txt"),
    ("10. Comentarios (// e /* ... */)", "testes/ok_19_comentarios.txt"),
    ("11. Programa Completo Integrado", "testes/ok_28_completo_integrado.txt"),
]


def pdf_escape(text: str) -> bytes:
    """Converte string para bytes WinAnsi/Latin-1 escapando caracteres especiais PDF."""
    raw = text.encode("latin-1", errors="replace")
    out = bytearray()
    for b in raw:
        if b in (ord("\\"), ord("("), ord(")")):
            out.append(ord("\\"))
        out.append(b)
    return bytes(out)


class SimplePDF:
    """Gerador PDF 1.4 leve sem dependencias externas (A4: 595 x 842 pt)."""

    def __init__(self):
        self.width = 595.0
        self.height = 842.0
        self.margin_x = 42.0
        self.margin_top = 48.0
        self.margin_bottom = 44.0
        self.pages = []
        self.current = []
        self.y = self.height - self.margin_top
        self.new_page()

    def new_page(self):
        if self.current:
            self.pages.append(b"".join(self.current))
        self.current = []
        self.y = self.height - self.margin_top

    def ensure_space(self, needed: float):
        if self.y - needed < self.margin_bottom:
            self.new_page()

    def draw_rect(self, x, y_bottom, w, h, fill_rgb=None, stroke_rgb=None):
        cmds = []
        if fill_rgb:
            cmds.append(f"{fill_rgb[0]:.3f} {fill_rgb[1]:.3f} {fill_rgb[2]:.3f} rg\n".encode())
        if stroke_rgb:
            cmds.append(f"{stroke_rgb[0]:.3f} {stroke_rgb[1]:.3f} {stroke_rgb[2]:.3f} RG 0.5 w\n".encode())
        op = "B" if (fill_rgb and stroke_rgb) else ("f" if fill_rgb else "S")
        cmds.append(f"{x:.2f} {y_bottom:.2f} {w:.2f} {h:.2f} re {op}\n".encode())
        cmds.append(b"0 0 0 rg\n")
        self.current.extend(cmds)

    def draw_text(self, x, y, text, font="F1", size=10, rgb=(0, 0, 0)):
        esc = pdf_escape(text)
        cmd = (
            f"BT /{font} {size:.1f} Tf "
            f"{rgb[0]:.3f} {rgb[1]:.3f} {rgb[2]:.3f} rg "
            f"{x:.2f} {y:.2f} Td ("
        ).encode() + esc + b") Tj ET\n"
        self.current.append(cmd)

    def add_heading(self, title: str, subtitle: str = None):
        self.ensure_space(42)
        self.draw_rect(
            self.margin_x,
            self.y - 22,
            self.width - 2 * self.margin_x,
            24,
            fill_rgb=(0.12, 0.22, 0.38),
        )
        self.draw_text(self.margin_x + 8, self.y - 15, title, font="F2", size=11, rgb=(1, 1, 1))
        self.y -= 28
        if subtitle:
            self.draw_text(self.margin_x + 2, self.y - 8, subtitle, font="F1", size=8.5, rgb=(0.35, 0.35, 0.35))
            self.y -= 14

    def add_section_label(self, label: str):
        self.ensure_space(20)
        self.draw_text(self.margin_x, self.y - 10, label, font="F2", size=9.5, rgb=(0.12, 0.22, 0.38))
        self.y -= 14

    def add_code_block(self, text: str, font_size: float = 7.5, bg_rgb=(0.96, 0.97, 0.98), max_chars: int = 98):
        raw_lines = text.replace("\r\n", "\n").replace("\r", "\n").split("\n")
        while raw_lines and raw_lines[-1] == "":
            raw_lines.pop()
        if not raw_lines:
            raw_lines = ["(vazio)"]

        wrapped = []
        for line in raw_lines:
            line = line.replace("\t", "    ")
            if len(line) <= max_chars:
                wrapped.append(line)
            else:
                for i in range(0, len(line), max_chars):
                    wrapped.append(line[i : i + max_chars])

        line_h = font_size + 2.4
        pad = 5.0
        idx = 0
        while idx < len(wrapped):
            avail = self.y - self.margin_bottom - 2 * pad
            max_lines = max(1, int(avail // line_h))
            if max_lines < 3 and self.y < self.height - self.margin_top - 40:
                self.new_page()
                avail = self.y - self.margin_bottom - 2 * pad
                max_lines = max(1, int(avail // line_h))
            chunk = wrapped[idx : idx + max_lines]
            idx += len(chunk)
            box_h = len(chunk) * line_h + 2 * pad
            self.draw_rect(
                self.margin_x,
                self.y - box_h,
                self.width - 2 * self.margin_x,
                box_h,
                fill_rgb=bg_rgb,
                stroke_rgb=(0.82, 0.85, 0.89),
            )
            ty = self.y - pad - font_size
            for ln in chunk:
                self.draw_text(self.margin_x + 6, ty, ln, font="F3", size=font_size, rgb=(0.1, 0.1, 0.1))
                ty -= line_h
            self.y -= box_h + 6

    def save(self, path: str):
        if self.current:
            self.pages.append(b"".join(self.current))
            self.current = []

        total = len(self.pages)
        # Adiciona rodape com numero da pagina
        final_pages = []
        for i, content in enumerate(self.pages, start=1):
            footer = (
                f"BT /F1 8 Tf 0.45 0.45 0.45 rg "
                f"{self.margin_x:.2f} 22 Td (UFES - Compiladores 2026/2 - Relatorio Trabalho Final) Tj ET\n"
                f"BT /F1 8 Tf 0.45 0.45 0.45 rg "
                f"{self.width - self.margin_x - 65:.2f} 22 Td (Pagina {i} de {total}) Tj ET\n"
            ).encode()
            final_pages.append(content + footer)

        objects = []
        # 1: Catalog, 2: Pages, 3: F1 Helvetica, 4: F2 Helvetica-Bold, 5: F3 Courier
        page_ids = []
        for idx in range(total):
            page_ids.append(6 + idx * 2)

        kids = " ".join(f"{pid} 0 R" for pid in page_ids)
        objects.append(b"<< /Type /Catalog /Pages 2 0 R >>")
        objects.append(f"<< /Type /Pages /Kids [ {kids} ] /Count {total} >>".encode())
        objects.append(b"<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>")
        objects.append(b"<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>")
        objects.append(b"<< /Type /Font /Subtype /Type1 /BaseFont /Courier /Encoding /WinAnsiEncoding >>")

        for idx, stream in enumerate(final_pages):
            page_obj_id = 6 + idx * 2
            content_obj_id = page_obj_id + 1
            page_dict = (
                f"<< /Type /Page /Parent 2 0 R "
                f"/MediaBox [0 0 {self.width:.0f} {self.height:.0f}] "
                f"/Resources << /Font << /F1 3 0 R /F2 4 0 R /F3 5 0 R >> >> "
                f"/Contents {content_obj_id} 0 R >>"
            ).encode()
            content_obj = (
                f"<< /Length {len(stream)} >>\nstream\n".encode()
                + stream
                + b"\nendstream"
            )
            objects.append(page_dict)
            objects.append(content_obj)

        out = bytearray(b"%PDF-1.4\n%\xe2\xe3\xcf\xd3\n")
        offsets = [0]
        for i, obj in enumerate(objects, start=1):
            offsets.append(len(out))
            out.extend(f"{i} 0 obj\n".encode())
            out.extend(obj)
            out.extend(b"\nendobj\n")

        xref_pos = len(out)
        out.extend(f"xref\n0 {len(objects) + 1}\n".encode())
        out.extend(b"0000000000 65535 f \n")
        for off in offsets[1:]:
            out.extend(f"{off:010d} 00000 n \n".encode())

        out.extend(
            f"trailer\n<< /Size {len(objects) + 1} /Root 1 0 R >>\nstartxref\n{xref_pos}\n%%EOF\n".encode()
        )
        with open(path, "wb") as f:
            f.write(out)


def executa_caso(rel_path: str):
    full_path = os.path.join(BASE_DIR, rel_path)
    with open(full_path, "r", encoding="utf-8") as f:
        fonte = f.read()

    for tmp in ("prog_destino.j", "prog_destino.class"):
        p = os.path.join(BASE_DIR, tmp)
        if os.path.exists(p):
            os.remove(p)

    r1 = subprocess.run(
        ["java", "CompiladorExemploIntermediarioTotal"],
        input=fonte,
        text=True,
        capture_output=True,
        cwd=BASE_DIR,
        check=True,
    )
    if "Compilado...." not in r1.stdout:
        raise RuntimeError(f"Falha ao compilar {rel_path}:\n{r1.stdout}\n{r1.stderr}")

    jasmin_path = os.path.join(BASE_DIR, "prog_destino.j")
    with open(jasmin_path, "r", encoding="utf-8") as f:
        jasmin_code = f.read()

    subprocess.run(
        ["java", "-jar", "jasmin.jar", "prog_destino.j"],
        capture_output=True,
        text=True,
        cwd=BASE_DIR,
        check=True,
    )
    r3 = subprocess.run(
        ["java", "prog_destino"],
        capture_output=True,
        text=True,
        cwd=BASE_DIR,
        check=True,
    )
    return fonte, jasmin_code, r3.stdout


def main():
    pdf = SimplePDF()

    # Capa / Cabecalho
    pdf.draw_rect(pdf.margin_x, pdf.y - 64, pdf.width - 2 * pdf.margin_x, 66, fill_rgb=(0.08, 0.16, 0.30))
    pdf.draw_text(pdf.margin_x + 14, pdf.y - 24, "UFES - Compiladores (2026/2)", font="F2", size=15, rgb=(1, 1, 1))
    pdf.draw_text(
        pdf.margin_x + 14,
        pdf.y - 42,
        "Trabalho Final: Relatorio de Entradas, Codigo Destino (prog_destino.j) e Saidas",
        font="F1",
        size=10.5,
        rgb=(0.88, 0.92, 0.98),
    )
    pdf.draw_text(
        pdf.margin_x + 14,
        pdf.y - 56,
        "Pipeline: Fonte -> JavaCC -> Intermediario -> GeradorCodigoDestino -> Jasmin (.j) -> JVM (.class)",
        font="F3",
        size=8.0,
        rgb=(0.78, 0.85, 0.95),
    )
    pdf.y -= 78

    resumo = (
        "Recursos suportados pelo compilador:\n"
        "- Tipos: inteiros (arabicos e romanos O..XXXIX), float, double, String e boolean.\n"
        "- Expressoes: +, -, *, /, %, unarios (-, +, !), parenteses, concatenacao de Strings.\n"
        "- Relacionais e Booleanos: ==, !=, <, <=, >, >=, &&, ||, ! e operador ternario (? :).\n"
        "- Controle de fluxo: if / if-else / else if, switch-case-default, while, do-while, for, break, continue.\n"
        "- Sintaxe auxiliar: declaracao tipada opcional, blocos vazios {}, comentarios // e /* ... */."
    )
    pdf.add_section_label("Resumo dos Recursos Implementados")
    pdf.add_code_block(resumo, font_size=8.2, bg_rgb=(0.94, 0.96, 0.99), max_chars=95)

    for idx, (titulo, arq) in enumerate(CASOS):
        fonte, jasmin_code, saida = executa_caso(arq)
        if idx > 0:
            pdf.new_page()
        pdf.add_heading(titulo, f"Arquivo de entrada: trabalho-final/{arq}")
        pdf.add_section_label("Entrada (Codigo-Fonte)")
        pdf.add_code_block(fonte, font_size=8.0, bg_rgb=(0.97, 0.98, 0.99), max_chars=96)
        pdf.add_section_label("Saida da Execucao (java prog_destino)")
        pdf.add_code_block(saida, font_size=8.5, bg_rgb=(0.93, 0.98, 0.94), max_chars=96)
        pdf.add_section_label("Codigo Destino Gerado (prog_destino.j)")
        pdf.add_code_block(jasmin_code, font_size=6.8, bg_rgb=(0.98, 0.97, 0.95), max_chars=110)

    out_pdf = os.path.join(BASE_DIR, "relatorio_entradas_saidas.pdf")
    pdf.save(out_pdf)
    print(f"PDF gerado com sucesso: {out_pdf} ({len(pdf.pages)} paginas)")


if __name__ == "__main__":
    main()
