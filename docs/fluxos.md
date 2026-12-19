# Cicada · conexões entre arquivos

[Mapa](mapa.md) · [Fichas](indice/fichas.md) · [Regras visuais](../app/src/main/java/com/vidalwannabe/cicada/designsystem/README.md)

Cada ramo indica a próxima consulta conforme o sintoma. A seta mostra a passagem de uma responsabilidade para outra, inclusive quando há uma interface, estado observado ou callback no meio. Para localizar um símbolo use `python3 docs/indice/consultar.py Arquivo Simbolo`.

## Menus e configurações

- `CicadaApp` mantém `TrackMenuState` e apresenta `TrackMenu`. A âncora vem de `MediaRows` nas listas ou de `FullPlayer.TrackHeader` no player.
  - **Opção ausente** — `TrackMenu` decide pela faixa. Para álbum siga `AlbumMenu`, para playlist siga `PlaylistFavorites.PlaylistMenu` e para o menu geral siga `LibraryHost.GeneralMenu`.
  - **Divisória** — `CicadaMenu.MenuAction` controla a linha sob a ação. `MenuPreview` desenha a separação da prévia. `Colors` resolve a cor e `PressFeedback` responde ao toque.
  - **Descrição do álbum** — `Details.AlbumPage` prioriza texto embutido. `DetailHeader` omite a divisória de cima quando há descrição. `CatalogPresentation.AlbumDescription` limita a prévia a duas linhas e mostra o crédito online ao expandir.
  - **Importar Symfonium** — `Settings` → `SymfoniumImport` → `SymfoniumBackup`. A prévia compara o caminho dos arquivos e os nomes únicos de álbuns/artistas. Após confirmação, `LibraryViewModel` une favoritos de músicas, preferências guardam os demais favoritos e as contagens e `ListeningHistory.importEvents` insere sessões datadas. `TrackMenu` oferece a retomada opcional.
  - **Ajustes** — `LibraryHost` encaminha a abertura à raiz. `Settings` escolhe a página e usa `Preferences` para linhas e controles. `TagSettings` e `ListenBrainzSettings` tratam as opções específicas.

## Biblioteca e Home

- `MainActivity` verifica acesso ao áudio → `LibraryViewModel` inicia a atualização → `MediaStoreUtils` restaura `LibrarySnapshot` se compatível na abertura a frio e relê o MediaStore em segundo plano. Cada publicação inclui `LibraryIndex` e recarrega playlists locais pelo Room.
  - **Arquivos ausentes** — confira os caminhos em `MusicFolders`, a leitura local em `MediaStoreUtils` e os campos em `FlacCache`, `FlacTags` ou `Id3Tags`.
  - **Abertura vazia** — compare a publicação de faixas com `HomeFeed.isReady` e o estado de preparação em `Home`. Verifique restore, scan, tags, covers e index em CicadaScan. A barra de atualização pertence apenas ao cabeçalho de `Collection` e observa `LibraryScan`. O sinal de tela completa da atividade e a prontidão da Home usam condições diferentes.
  - **Seções e cartões** — `Home` escolhe a sequência → `HomeShelves` e `PersonalMixes` montam conteúdo → `SnappingShelf` mede as prateleiras e `PortraitCards` desenha os cartões.
  - **Busca** — `Search` mantém consulta e filtros. `SearchRanking` atribui prioridade e `MediaRows` adapta a resposta a `MediaRow`. Se o problema for a reseleção da aba, confira também `NavigationBar` e `CicadaApp`.
  - **Ordem** — `Collection.libraryOrder` restaura atalhos. `Browse.OrderedLibrary` trabalha com `Sorter` e `LibraryOrder` para ordenar mídia. Os testes de mesmo nome ficam em pacotes diferentes.

## Playlists e favoritos

- `Details`, menus e seleção múltipla encaminham pedidos ao `PlaylistEditor`. A raiz mantém `SheetHost` na janela do app.
  - **Teclado, arraste ou Voltar** — `CicadaSheet` coordena o fechamento. `PlaylistEditor` escolhe variante, conteúdo e filtros. `SegmentedPicker` mede os rótulos.
  - **Salvar** — `PlaylistSheet` → `LibraryPlaylists.save` → `AppDatabase`. Confira criação e ordem em `PlaylistDao` e associações em `MediaItemDao`. Listas externas são somente leitura.
  - **Favoritar** — para uma música, siga `LibraryViewModel.setFavorite` e `DatabaseUtils`. Para a lista inteira consulte `PlaylistFavorites`. Para álbum consulte `AlbumFavorites`.
  - **Regra automática** — `SmartPlaylistsPage` edita critérios → `SmartPlaylists` persiste regras → `Recommendations` usa `MusicSelector` para obter as faixas.

## Rádio, histórico e fila

- `TrackMenu` → `Stations.playStation` → `Recommendations.station` resolve a sequência inicial para músicas relacionadas.
  - **Faixa reinicia** — `PlaybackController` declara playAll. `PlaybackConnection.playAll` usa `QueueStart.all` e chama start, que substitui a lista do player. Confira esse ponto antes de investigar a reposição.
  - **Repetições depois do início** — `Stations` inicia `RadioSession` em `AutoQueue`. O serviço acompanha a fila e a consulta opcional a `BrainzCatalog` pode influenciar próximas faixas.
  - **Ordem visual** — `Queue` aplica as ações de linha. `QueueSnapshot` converte posição visível em índice real. A fila preserva a rolagem ao reordenar e volta à próxima faixa ao trocar de música ou alternar o shuffle. Para restauração após encerrar, siga `LastPlayedManager` e `QueueStorage`.
  - **Replay** — `CicadaPlaybackService` observa eventos com `PlayCounts` → `ListeningHistory` registra avanços → `ListeningProfile` acumula por período → `Recommendations` calcula rankings → `ReplayPage` abre os destinos.
  - **Mixes** — `MusicProfile` classifica humor e `MusicSelector` ordena candidatas. Para sugestões externas, confira o download em `ListenBrainz` e a correspondência local em `BrainzShelves`.

## Player e letras

- `PlayerHost` alterna entre a miniatura e `FullPlayer`. `PlayerMotion` controla a transição e `PlayerLayout` calcula as medidas.
  - **Saída de áudio** — `AudioOutput` consulta a rota de música ao retomar e nas mudanças de dispositivos e rotas. `PlayerButtons` exibe o nome e abre o seletor do Android. Em A2DP, o nome ajuda a distinguir caixas de fones.
  - **Toque com letra aberta** — com controles ocultos, `FullPlayer` intercepta o primeiro toque apenas na letra para exibir os controles sem buscar o verso. `TrackHeader` continua recebendo os toques diretamente. O favorito segue para `LibraryViewModel` e os três pontos para `TrackMenu`.
  - **Transporte** — a função PlayerControls fica em `PlayerButtons`. A barra de progresso e o volume ficam no arquivo `PlayerControls`, que usa os controles visuais compartilhados de `PlayerComponents`.
  - **Letra ausente** — `CicadaPlaybackService.loadLyrics` consulta arquivos e letras embutidas. `LocalLyrics` procura TTML e LRC. `SessionDetails` atualiza os dados da sessão na interface.
  - **Verso errado** — `LyricMotion` acompanha o relógio → `LyricPresentation` calcula o intervalo → `LyricsSynchronizer` seleciona versos e alvo. Para realce dentro da palavra, siga `LyricRendering` e `LyricWordProgress`.

## Capas e vidro

- **Imagem ausente** — `CatalogPresentation` monta o modelo → `CoverLoader.resolveCover` tenta a imagem principal, alternativa, `EmbeddedArtwork` e por fim `CatalogRepository` quando permitido.
- **Fundo expandido** — `ArtworkBackdrop` usa a imagem preparada por `BlendArtwork`. Consulte `PlayerEffects` para contraste, sombra e máscara das letras.
- **Desfoque das barras** — `PageScaffold` registra o fundo com `Glass.recordBackdrop`. Em álbuns e playlists, `MediaDetailPage` usa `canScrollBackward` para manter o cabeçalho transparente no início e ativar o vidro ao rolar. `MusicHeader` e `PlayerHost` usam BarGlass com recortes próprios. Confira `Blur` se a amostragem estiver incorreta e `PlayerMotion` se o defeito surgir só durante a expansão.
