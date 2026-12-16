#!/usr/bin/env python3
"""Convierte docs/MANUAL.md en docs/Manual_de_Usuario.pdf (requiere python-markdown y Google Chrome)."""
import pathlib, shutil, subprocess, sys, markdown

raiz = pathlib.Path(__file__).resolve().parent.parent
docs = raiz / "docs"
md = (docs / "MANUAL.md").read_text(encoding="utf-8")
cuerpo = markdown.markdown(md, extensions=["tables", "sane_lists"])

# La portada sustituye al título y al subtítulo del Markdown.
cuerpo_sin_titulo = cuerpo.split("</h1>", 1)[1] if "</h1>" in cuerpo else cuerpo
if cuerpo_sin_titulo.lstrip().startswith("<p>"):
    cuerpo_sin_titulo = cuerpo_sin_titulo.split("</p>", 1)[1]

html = f"""<!DOCTYPE html><html lang="es"><head><meta charset="utf-8">
<title>Manual de usuario - Sistema de Tutorías</title>
<style>
@page {{ size: Letter; margin: 18mm 17mm 18mm 17mm; }}
body {{ font-family: "Segoe UI", "Noto Sans", "Liberation Sans", Arial, sans-serif; font-size: 10.5pt;
       color: #1f2937; line-height: 1.5; }}
.portada {{ height: 230mm; display: flex; flex-direction: column; justify-content: center; page-break-after: always;
           border-left: 8px solid #1e3a6e; padding-left: 14mm; }}
.portada .esc {{ color: #6b7280; font-size: 12pt; letter-spacing: .04em; text-transform: uppercase; }}
.portada h1 {{ font-size: 30pt; color: #1e3a6e; margin: 6mm 0 3mm; border: 0; line-height: 1.15; }}
.portada .sub {{ font-size: 16pt; color: #374151; }}
.portada .ver {{ margin-top: 30mm; color: #6b7280; font-size: 10.5pt; }}
h1 {{ font-size: 18pt; color: #1e3a6e; }}
h2 {{ font-size: 15pt; color: #1e3a6e; border-bottom: 2px solid #dbe4f0; padding-bottom: 2mm;
      margin: 9mm 0 3mm; break-after: avoid; }}
h2.nueva-pagina, h3.nueva-pagina {{ break-before: page; margin-top: 0; }}
h3 {{ font-size: 12pt; color: #111827; margin: 5mm 0 2mm; break-after: avoid; }}
p, li {{ orphans: 3; widows: 3; }}
p:has(> img) {{ margin: 2mm 0; break-inside: avoid; break-after: avoid; }}
img {{ max-width: 100%; max-height: 98mm; display: block; margin: 0 auto; border: 1px solid #d1d5db;
       border-radius: 4px; break-inside: avoid; }}
img[alt^="Conexión"] {{ max-height: 66mm; }}
img[alt^="Informe en PDF"] {{ max-height: 95mm; }}
ul, ol {{ margin-top: 2mm; }}
blockquote {{ background: #fff7e6; border-left: 4px solid #b45309; margin: 4mm 0; padding: 2mm 5mm; color: #78350f;
              break-inside: avoid; }}
blockquote p {{ margin: 1mm 0; }}
code {{ background: #f3f4f6; padding: 0 3px; border-radius: 3px; font-size: 9.5pt; overflow-wrap: anywhere; }}
table {{ border-collapse: collapse; width: 100%; margin: 3mm 0; }}
th, td {{ border: 1px solid #d1d5db; padding: 1.5mm 3mm; text-align: left; }}
th {{ background: #eef2f8; }}
hr {{ display: none; }}
li {{ margin: 1mm 0; }}
</style></head><body>
<div class="portada">
  <div class="esc">Escuela Secundaria General Salina Cruz No. 3</div>
  <h1>Sistema de Gestión y Control de Tutorías</h1>
  <div class="sub">Manual de usuario</div>
  <div class="ver">Versión 1.0</div>
</div>
{cuerpo_sin_titulo}
</body></html>"""

for titulo in ("1. Ingreso", "2. Servicios", "3. Coordinador", "4. Tutor", "5. Historial", "6. Informes"):
    html = html.replace(f"<h2>{titulo}", f'<h2 class="nueva-pagina">{titulo}', 1)
# Subtemas con captura grande: cada uno en su propia hoja, para que nada quede partido.
for titulo in ("Usuarios", "Seguimiento", "Ejemplo de informe"):
    html = html.replace(f"<h3>{titulo}", f'<h3 class="nueva-pagina">{titulo}', 1)

tmp = docs / "_manual.html"
tmp.write_text(html, encoding="utf-8")
chrome = next((c for c in ("google-chrome-stable", "google-chrome", "chromium", "chromium-browser") if shutil.which(c)), None)
if not chrome:
    sys.exit("No se encontró Google Chrome/Chromium para generar el PDF.")
salida = docs / "Manual_de_Usuario.pdf"
subprocess.run([chrome, "--headless=new", "--disable-gpu", "--no-pdf-header-footer",
                f"--print-to-pdf={salida}", tmp.as_uri()], check=True,
               stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
tmp.unlink()
print(salida)
