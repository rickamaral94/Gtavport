# Gtavport — GTA V (Xbox 360 TU27) no AYN Odin 2 Portal Pro

Fork fino de [andrewnakas/gtav-recomp](https://github.com/andrewnakas/gtav-recomp) (GPL-3.0) focado no
Snapdragon 8 Gen 2 / Adreno 740, com meta de compilar o jogo **no próprio aparelho** a partir dos discos do usuário.

**Nenhum dado do jogo neste repositório ou em qualquer APK** — ver as regras "Keeping it clean" do upstream.
Sem contorno de DRM. Sem modo online.

Estado: pré-releases de teste no GitHub; base do upstream `max-perf` (v0.5.0 do gtav-recomp), com a instalação e a compilação do jogo no aparelho do próprio upstream (as telas do Gtavport ficam por cima, `odin2/android`). Leia [`docs/plano-caminho-A.md`](docs/plano-caminho-A.md), [`docs/decisao-arquitetura.md`](docs/decisao-arquitetura.md) e
[`docs/baseline.md`](docs/baseline.md).

Suporte a drivers **Turnip** (importar, escolher, testar) via adrenotools: [`odin2/driver/README.md`](odin2/driver/README.md).
Menu "Video": anti-aliasing (FXAA/SMAA), upscaler (FSR 1 / Snapdragon GSR 1) e resolução interna: [`odin2/post/README.md`](odin2/post/README.md).
Seção "Performance" (gargalo, sensores, driver, gravação) e tela "Logs de desempenho": [`odin2/perf/README.md`](odin2/perf/README.md).

Layout previsto (após aprovação): `upstream/` (submódulo pinado), `odin2/` (patches e tuning), `android-ondevice/` (compilação no aparelho).
