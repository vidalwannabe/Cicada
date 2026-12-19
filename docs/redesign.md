# Cicada · revisão visual

## Como retomar

O pacote ativo é `app/src/main/java/com/vidalwannabe/cicada`. A migração de pacote e alterações de outras sessões já estavam na árvore de trabalho. Preserve-as. A referência está em `referencias/apple-music-home-ios17-18.zip` e em `referencias/iphone`.

- [Mapa de arquivos](mapa.md) e [regras do design system](../app/src/main/java/com/vidalwannabe/cicada/designsystem/README.md). As telas em `ui/compose` usam os componentes de `designsystem`.
- `library/Collection.kt` define os atalhos da Biblioteca, incluindo Smart Playlists e Replay. Uma seleção explícita em Editar prevalece sobre o padrão. O menu geral não lista categorias.
- `player/PlayerHost.kt` controla o gesto entre miniatura e player. `FullPlayer.kt` troca a capa pelas letras ou fila. A lógica temporal fica em `ui/components/lyrics` e a apresentação em `ui/compose/player`.
- `CoverLoader.kt` divide miniaturas em 224, 448 e 768 px. A chave inclui a versão do arquivo. O cache de disco das miniaturas tem limite de 96 MiB. O player pode pedir resolução maior. O cache de catálogo é separado.
- `core/catalog` usa Deezer para imagens e TheAudioDB para textos e dados ausentes. O app preserva os arquivos, prioriza capas locais e permite desativar a consulta nas preferências. Foto de artista e capa do álbum são campos distintos. Sem correspondência confiável, o campo pode permanecer vazio.
- Fontes e origens dos ícones ficam em `app/src/main/assets/licenses`. Verificar as condições da Apple antes de redistribuir SF Symbols.

## Descoberta e reprodução

- A abertura mostra a navegação enquanto a biblioteca é lida. O scanner monta o índice de faixas, álbuns, gêneros e artistas fora da thread da interface.
- Em **Settings → Behavior**, as consultas de MusicBrainz e ListenBrainz e a análise local de áudio têm controles independentes. Ambos começam desativados. Ativar o enriquecimento pode enviar nomes de músicas, artistas, álbuns, IDs e tags aos serviços. O áudio permanece local.
- Em **Radio**, as estações usam os arquivos do dispositivo. **Create Station** também está nos menus de faixa, álbum e artista. O botão de infinito na fila controla a continuação. Tocar uma estação não altera a preferência geral.
- **Library → Smart Playlists** guarda os critérios e recalcula as músicas. **Library → Replay** reúne meses e anos com escutas qualificadas. A reprodução conta ao atingir 30 segundos ou metade da faixa, o que vier primeiro. Contagens legadas não são atribuídas a meses arbitrários.
- Em **Library → … → Edit Library**, toque para mostrar ou ocultar atalhos e arraste pela alça à direita para mudar a ordem. A seleção e a ordem são salvas separadamente. Os nove atalhos opcionais ficam ocultos até serem escolhidos. Ao ativar **Recently Added**, a grade passa a abrir pelo atalho. Ao desativá-lo, ela volta ao fim da Biblioteca.
- Na Home, **Made for You** e **Replay** usam cartões verticais com rodapé de artistas, conforme as capturas 07, 15 e 27 do ZIP. Os mixes usam gradientes sem fotos. Tocar em um cartão de Replay abre o período correspondente.

## Verificação

Rode `./gradlew --offline --max-workers=2 :app:testDebugUnitTest :app:lintRelease`. O script `build.sh` também instala o release por ADB quando há um aparelho conectado. Para gerar o APK assinado sem chamar o ADB, execute `./build.sh --no-install`. A variante `optimized` usa as otimizações de release e o identificador separado da biblioteca de testes.

Os testes visuais usaram o pacote separado `com.vidalwannabe.cicada.debug` com áudio de teste, capas e biblioteca de exemplo. O projeto de produção não inclui esses dados. Para conferir na biblioteca pessoal, priorize FLAC com capa embutida, álbum sem imagem, retorno entre abas, letras sincronizadas e modo offline. Mantenha essa verificação separada da versão de demonstração.
