# Atualização para o upstream max-perf (v0.5.0 do gtav-recomp)

Base anterior: `e0999ca` (v0.4.0). Base nova: `b19aee5` (branch `max-perf`, release v0.5.0 do gtav-recomp:
perf-linux, mt-record e android-cpu). Os pins do rexglue-sdk, plume e XenosRecomp não mudaram; mudaram os patches do
upstream sobre eles (o do SDK cresceu ~1200 linhas).

## O que vem do upstream

- Correção de CPU no SDK (+7–10 % no S23 FE), registradores como variáveis locais no código gerado, esperas que dormem.
- Política de threads por papel (`android_threads.cpp`): nice por papel, a thread de gravação do renderer no núcleo prime
  e a principal do jogo nos médios (`gtav_android_record_cores=3`).
- Gravação do quadro em paralelo (`gtav_native_record_workers`, desligada: no S23 FE gravar ficou mais rápido mas o
  quadro não, o limite é a thread principal do jogo).
- Pares de listas de comando por slot, resetadas noutra thread; o fim das listas na thread de submissão.
- Instalação e compilação do jogo no aparelho (SetupActivity + BuildService, `assets/kit.zip`, ferramentas
  `lib*_exe.so`), tradução de shaders do Adreno dentro do processo (UboConstants/LowerInt64).
- Mesmos caminhos de dados que o Gtavport usava (`getExternalFilesDir`, `files/libgtav_game.so`, marcador
  `gtav-recomp data 1` em `data/data_installed.txt`): os dados instalados continuam valendo.

## A série (65 -> 56 patches)

Removidos (o upstream já tem ou substitui):

| Patch | Por quê |
|---|---|
| 0010, 0011, 0012 | instalação, tradução de shaders e app de compilação no aparelho: os do upstream |
| 0025 | espera alertável sem giro: `posix_alertable_sleep` do upstream |
| 0026 | threads do jogo fora do prime: política de threads do upstream |
| 0031 | Sleep(0) cede a CPU e o caminho rápido do xobject: já no upstream |
| 0039 | ShaderSourceInfo público: embutido no 0036 rebaseado |
| 0049 | o renderer do perf-linux: já no upstream |
| 0051 | conversor sem lock (nx2): já no upstream |

Reescritos à mão:

| Patch | Como |
|---|---|
| 0007 | o tempo ocioso do renderer já existe no upstream (`last_idle_ms_`) |
| 0024 | a SetupActivity do upstream abre o menu do Gtavport quando o jogo está pronto, aceita a biblioteca do jogo de outra versão pela chave abi (`Odin2Game`) e grava a chave depois de compilar |
| 0029 | luzes a 2x2 no par DrawFront/DrawBack (o draw é gravado depois, talvez noutra thread). Corrigido: o `rate_restore = {...}` criava um temporário cujo destrutor voltava a taxa antes do draw, então a opção nunca teve efeito |
| 0036 | ShaderSourceInfo fora do namespace anônimo (onde o `Compile` do upstream fica agora) |
| 0048 | versão 0.6.0 (versionCode 20) |
| 0057 | o censo `[vtx]` e a opção dos formatos antigos em `InternLayout` (layouts guardados para sempre: a opção entra na chave) |
| 0058, 0061 | listas e `LoadSettings` do menu do upstream |
| 0059 | recoloca nos núcleos a thread principal **e** a de gravação quando o Android muda a máscara (o upstream fixa uma vez só) |
| 0060 | viés de profundidade na escala sobre `rec.bias` |
| 0063 | geração de quadros no present com os pares de listas do upstream |
| 0064 | classes de pipeline no `Pipeline` do upstream |

O `0004` ganhou `ODIN2_ASSETS` e `ODIN2_ABI` no `build_apk.sh` do upstream.

## App

- Saíram `Odin2DeviceBuild`, `Odin2BuildService`, `Odin2DeviceBuildActivity` e `android-ondevice/device` (o toolroot).
- `Odin2Game`: o jogo está pronto? Dados (marcador do upstream) e `files/game.txt` com o mesmo hash da
  `libgtav_fast.so` (critério do upstream) **ou** a mesma chave abi (`odin2/abi/make_abi_asset.sh`, sobre o conteúdo do
  `kit.zip` e os nomes da interface do jogo). Sem isso, toda versão nova do app pediria outra compilação.
- O menu "Reinstalar / recompilar" abre a tela do upstream ("Run setup again").
- Primeira vez na v0.6.0: o `game.txt` não existe (a nossa instalação gravava `pack/pack.txt`), então o jogo é
  compilado de novo uma vez; os discos não são pedidos.

## Padrões do Odin

Continuam os da tela de configurações (`Odin2SettingsActivity`): 30 fps e VSync (o upstream deixa sem limite e sem
VSync).
