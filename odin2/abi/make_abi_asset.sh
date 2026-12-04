#!/bin/bash
# Grava assets/gtavport-game-abi.txt no APK (chamado pelo build_apk.sh do upstream com ODIN2_ABI, depois do kit.zip):
#   odin2/abi/make_abi_asset.sh <pasta assets> <raiz da árvore do jogo (work/gtav)>
# "abi <chave>" (game_abi.sh) e as linhas "compat" de compat-shells.txt com a mesma chave. O app (Odin2Game) só pede
# outra compilação do jogo quando a chave muda.
set -euo pipefail
A=$1 G=$2
HERE=$(cd "$(dirname "$0")" && pwd)
# O conteúdo do kit, não o zip (as datas dos arquivos mudam a cada build).
python3 -I - "$A/kit.zip" > "$A/gtavport-kit.version" <<'PY'
import hashlib, sys, zipfile
z = zipfile.ZipFile(sys.argv[1]); h = hashlib.sha256()
for n in sorted(i.filename for i in z.infolist() if not i.is_dir()):
    h.update(n.encode() + b"\0" + hashlib.sha256(z.read(n)).digest())
print(h.hexdigest()[:16])
PY
LIB=$G/rexglue-sdk/out/install/android-arm64/lib
ABI=$("$HERE/game_abi.sh" "$A/gtavport-kit.version" "$G/build/android-dll/libgtav_fast.so" "$LIB/librexruntime.so")
{ echo "abi $ABI"; awk -v k="$ABI" '$1 == k { print "compat " $2 }' "$HERE/compat-shells.txt"; } > "$A/gtavport-game-abi.txt"
rm -f "$A/gtavport-kit.version"
echo "game abi: $(tr '\n' ' ' < "$A/gtavport-game-abi.txt")"
