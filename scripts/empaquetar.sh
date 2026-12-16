#!/usr/bin/env bash
# =====================================================================
#  Genera el paquete único para Windows, listo para usar:
#
#    dist/SistemaTutorias/
#      SistemaTutorias.exe      programa (doble clic)
#      Manual_de_Usuario.pdf
#      LEEME.txt
#      jre/                     Java 21 incluido
#      mysql/                   MySQL 8.4 incluido (se enciende y apaga solo)
#      codigo-fuente/           proyecto Maven para abrir en NetBeans
#    dist/SistemaTutorias-1.0.zip
#
#  Requisitos: JDK 17+, Maven, curl, unzip, zip, objdump (binutils),
#              python3-markdown y Google Chrome (para el manual PDF).
#  Uso:  ./scripts/empaquetar.sh
# =====================================================================
set -euo pipefail

RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
cd "$RAIZ"

DIST="$RAIZ/dist/SistemaTutorias"
CACHE="$RAIZ/.cache"
JRE_ZIP="$CACHE/jre21-windows-x64.zip"
JRE_URL="https://api.adoptium.net/v3/binary/latest/21/ga/windows/x64/jre/hotspot/normal/eclipse?project=jdk"
MYSQL_VER="8.4.13"
MYSQL_ZIP="$CACHE/mysql-$MYSQL_VER-winx64.zip"
MYSQL_URL="https://cdn.mysql.com/Downloads/MySQL-8.4/mysql-$MYSQL_VER-winx64.zip"

echo "1/5  Compilando, probando y generando el .exe…"
mvn -q -Pexe clean package

echo "2/5  Obteniendo Java 21 y MySQL $MYSQL_VER para Windows…"
mkdir -p "$CACHE"
[[ -f "$JRE_ZIP" ]]   || curl -sSL -o "$JRE_ZIP" "$JRE_URL"
[[ -f "$MYSQL_ZIP" ]] || curl -sSL -o "$MYSQL_ZIP" "$MYSQL_URL"

echo "3/5  Armando la carpeta dist/SistemaTutorias…"
rm -rf "$RAIZ/dist"
mkdir -p "$DIST/jre" "$DIST/mysql/bin" "$DIST/mysql/lib"
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT

# Java
unzip -q "$JRE_ZIP" -d "$TMP/jre"
cp -r "$TMP"/jre/*/. "$DIST/jre/"

# MySQL: solo el servidor, los clientes básicos y sus DLL (sin símbolos de depuración ni pruebas)
unzip -q "$MYSQL_ZIP" -d "$TMP/mysql" -x '*.pdb' '*.lib' '*/mecab/*' '*/debug/*' '*-debug.dll'
M="$(echo "$TMP"/mysql/*)"
cp "$M"/bin/{mysqld.exe,mysql.exe,mysqldump.exe,mysqladmin.exe} "$DIST/mysql/bin/"
cp -r "$M/share" "$DIST/mysql/"
cp -r "$M/lib/private" "$DIST/mysql/lib/"
cp "$M/LICENSE" "$DIST/mysql/LICENSE.txt"
for _ in 1 2 3; do   # dependencias DLL (recursivas)
    for f in "$DIST"/mysql/bin/*; do
        for dll in $(objdump -p "$f" 2>/dev/null | awk '/DLL Name/{print $3}'); do
            origen="$(ls "$M/bin" | grep -ix "$dll" || true)"
            if [[ -n "$origen" && ! -f "$DIST/mysql/bin/$origen" ]]; then
                cp "$M/bin/$origen" "$DIST/mysql/bin/"
            fi
        done
    done
done
# Runtime de Visual C++: se reutiliza el que trae Java, así no hay que instalar nada.
cp "$DIST"/jre/bin/{vcruntime140.dll,vcruntime140_1.dll,msvcp140.dll,ucrtbase.dll} "$DIST/mysql/bin/"
cp "$DIST"/jre/bin/api-ms-win-*.dll "$DIST/mysql/bin/"

# Programa y documentos
cp target/SistemaTutorias.exe "$DIST/"
python3 scripts/manual_pdf.py >/dev/null && cp docs/Manual_de_Usuario.pdf "$DIST/"
sed "s/\r\?$/\r/" docs/LEEME.txt > "$DIST/LEEME.txt"   # saltos de línea de Windows

echo "4/5  Copiando el código fuente…"
mkdir -p "$DIST/codigo-fuente"
cp -r src database docs scripts pom.xml README.md .gitignore "$DIST/codigo-fuente/"

echo "5/5  Comprimiendo…"
(cd "$RAIZ/dist" && zip -qr "SistemaTutorias-1.0.zip" SistemaTutorias)

echo "Listo:"
du -sh "$DIST" "$RAIZ/dist/SistemaTutorias-1.0.zip"
