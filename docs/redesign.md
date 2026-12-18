# Cicada · revisão visual

## Como retomar

O pacote ativo é `app/src/main/java/com/vidalwannabe/cicada`. A migração de pacote e alterações de outras sessões já estavam na árvore de trabalho. Preserve-as. A referência está em `referencias/apple-music-home-ios17-18.zip` e em `referencias/iphone`.

- `ui/compose` contém a tipografia Inter, componentes, apresentação de capas, navegação e vidro da barra inferior. As telas ficam em `library` e `player`.
- `library/Collection.kt` define as oito categorias da Biblioteca. Uma seleção explícita em Editar prevalece sobre o padrão. O menu geral não lista categorias.
- `player/PlayerHost.kt` controla o gesto entre miniatura e player. `FullPlayer.kt` troca a capa pelas letras ou fila. A lógica temporal fica em `ui/components/lyrics` e a apresentação em `ui/compose/player`.
- `CoverLoader.kt` divide miniaturas em 224, 448 e 768 px. A chave inclui a versão do arquivo. O cache de disco das miniaturas tem limite de 96 MiB. O player pode pedir resolução maior. O cache de catálogo é separado.
- `core/catalog` usa Deezer para imagens e TheAudioDB para textos e dados ausentes. O app preserva os arquivos, prioriza capas locais e permite desativar a consulta nas preferências. Foto de artista e capa do álbum são campos distintos. Sem correspondência confiável, o campo pode permanecer vazio.
- Fontes e origens dos ícones ficam em `app/src/main/assets/licenses`. Verificar as condições da Apple antes de redistribuir SF Symbols.

## Verificação

Rode `./gradlew --offline --max-workers=2 :app:testDebugUnitTest :app:lintRelease`. O script `build.sh` também instala o release por ADB quando há um aparelho conectado. Para gerar sem instalar, execute somente a etapa de compilação e assinatura.

Os testes visuais usaram o pacote separado `com.vidalwannabe.cicada.debug` com áudio de teste, capas e biblioteca de exemplo. O projeto de produção não inclui esses dados. Para conferir na biblioteca pessoal, priorize FLAC com capa embutida, álbum sem imagem, retorno entre abas, letras sincronizadas e modo offline. Mantenha essa verificação separada da versão de demonstração.
