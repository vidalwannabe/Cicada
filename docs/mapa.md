# Cicada · mapa de arquivos

Comece pelo índice ou consulte uma ficha com `python3 docs/indice/consultar.py NomeDoArquivo`. Para seguir conexões, use os [fluxos](fluxos.md). Cada seção aponta para os arquivos do pacote. Confira o símbolo e os usos relevantes antes de editar. Se a função mudou de lugar, corrija a entrada correspondente.

| Pedido | Seção | Onde começar |
|---|---|---|
| Atalhos, busca, álbuns, playlists, seleção | [Biblioteca](#biblioteca) | Collection, Search, Details, SongSelection |
| Home, mixes, Replay e rádio | [Descoberta](#descoberta) | Home para composição, HomeFeed para dados, Stations para iniciar rádio |
| Ajustes, editor, menus, carregamento de capa | [Telas](#telas) | Settings, PlaylistEditor, TrackMenu, CoverLoader |
| Mini, expansão, botões, progresso, fila e letra | [Player](#player) | PlayerHost, FullPlayer, PlayerButtons, AudioOutput, PlayerControls, Queue, Lyrics |
| Linha visual e valores compartilhados | [Guia visual](../app/src/main/java/com/vidalwannabe/cicada/designsystem/README.md) | Tema, medidas, referências e contratos |
| Popup, linha, cartão, painel, campo | [Componentes](#componentes) | CicadaMenu, MediaRow, PortraitCards, CicadaSheet, MusicField |
| Blur, sombras, navegação, toque, animação | [Design](#design) | Glass, PlayerEffects, MusicHeader, PressFeedback, PlayerMotion |
| Inicialização, atualização, índice, favoritos | [Estado](#estado) | MainActivity, LibraryViewModel, LibraryIndex, LibraryPlaylists |
| Ordenação, sincronização, índices da fila | [Apresentação](#apresentação) | Sorter, LyricsSynchronizer, QueueSnapshot |
| Leitura local, tags, pastas, letras e contagem | [Arquivos](#arquivos) | MediaStoreUtils, FlacTags, LocalLyrics, PlayCounts |
| Imagens online, MusicBrainz e ListenBrainz | [Catálogo](#catálogo) | CatalogRepository, BrainzCatalog, [perfil](#arquivos), [seções](#descoberta) |
| Mixes, humor, rankings e histórico | [Recomendações](#recomendações) | MusicSelector, MusicProfile, Recommendations, ListeningHistory |
| Sessão, tocar a seguir, shuffle e restauração | [Reprodução](#reprodução) | PlaybackController, QueueStart, AutoQueue, QueueStorage |
| Serviço, notificação e ExoPlayer | [Serviço](#serviço) | CicadaPlaybackService |
| Playlists persistidas e Room | [Banco](#banco) | PlaylistDao, MediaItemDao, DatabaseUtils |
| Validação local | [Testes](#testes) e [galeria](#galeria) | Procure pela função ou nome do arquivo |
| Build, recursos e documentação | [Projeto](#projeto) | Variantes, manifestos, textos e referências |

## Consulta

[Árvore de fluxos](fluxos.md) · [Fichas por arquivo](indice/fichas.md)

Para localizar uma função, consulte a ficha pelo nome do arquivo. Use parte do caminho para distinguir homônimos. O modo resumido retorna a descrição. O modo completo inclui linhas, parâmetros e relações. Se houver alerta de mudança, confira a fonte antes de usar as linhas.

```sh
python3 docs/indice/consultar.py Stations
python3 docs/indice/consultar.py --resumo ui/adapters/LibraryOrderTest
python3 docs/indice/consultar.py FullPlayer TrackHeader
```

Depois de incluir, remover ou mudar responsabilidades, revise a descrição aqui e o fluxo afetado. Para atualizar linhas e relações, execute `python3 docs/indice/gerar.py` na raiz com JDK 17 e os JARs Kotlin do cache Gradle local. O gerador lê a sintaxe e não executa o app. As fichas omitem funções locais, parâmetros de construtor como entradas individuais e detalhes de expressões. Referências prováveis podem incluir homônimos ou omitir chamadas indiretas.

Caminhos relativos a `app/src/main/java/com/vidalwannabe/cicada/`, exceto onde indicado. A partir da raiz, uma busca por nome retorna a descrição. Para um assunto, extraia uma única seção.

```sh
grep -F 'PlaylistMenu' docs/mapa.md | grep '^- '
awk '/^## / {mostrar = ($0 == "## Player")} mostrar' docs/mapa.md
```

## Projeto

- [contexto.md](../contexto.md) registra decisões, pendências e o estado da versão. Busque pelo código da tarefa.
- [redesign.md](redesign.md) descreve fluxos e referências do Apple Music. [player.md](player.md) detalha contratos e regressões. [release-1.0.md](release-1.0.md) descreve a versão 1.0, que pode divergir do build local.
- [settings.gradle.kts](../settings.gradle.kts) inclui o módulo ativo. [build.gradle.kts](../build.gradle.kts) configura o projeto e [app/build.gradle.kts](../app/build.gradle.kts) define variantes, versões e dependências.
- [build.sh](../build.sh) gera o release assinado incremental sem R8 com `./build.sh --no-install`. A saída fica em `app/build/outputs/apk/release/`. O script sem opções também tenta instalar.
- [Manifesto principal](../app/src/main/AndroidManifest.xml) declara permissões, atividades e serviço. O [manifesto debug](../app/src/debug/AndroidManifest.xml) acrescenta a galeria.
- Em `app/src/main/res/`, procure textos por chave em `values/*.xml` e traduções em `values-*/`. Consulte `drawable/` para ícones e artes, `font/` para fontes e `app/src/main/assets/licenses/` para origens e licenças.

## Biblioteca

- `ui/compose/library/AlbumFavorites.kt` — Identifica álbuns favoritos por chave, observa as preferências e resolve quais ainda existem na biblioteca. favoriteKey determina a identidade salva. favoriteAlbums reconcilia as chaves com o catálogo e setAlbumFavorite altera a preferência.
- `ui/compose/library/AlbumMenu.kt` — Monta ações do álbum e destinos para os artistas creditados, inclusive quando há vários nomes. creditedArtists resolve os nomes que podem abrir páginas de artista. A disponibilidade das ações também depende das faixas do álbum.
- `ui/compose/library/ArtistPage.kt` — Compõe a página do artista com faixas e álbuns e trata a lista de artistas favoritos. starredArtists recupera a seleção salva. Para o destino aberto por um crédito, siga openArtist em LibraryHost.
- `ui/compose/library/Browse.kt` — Abre uma categoria da biblioteca e organiza cabeçalho, grupos, listas e playlists disponíveis. CategoryPage escolhe o navegador de pastas, grupos ou músicas. OrderedLibrary aplica a ordem e LibrarySortMenu expõe os critérios.
- `ui/compose/library/BrowseCategories.kt` — Compõe a exploração por categorias e escolhe imagens distintas para gêneros que compartilham artistas. selectUniqueGenreArt evita repetir o mesmo artista em vários gêneros. PhotoTile e CategoryTile desenham os destinos.
- `ui/compose/library/Collection.kt` — Monta a Biblioteca, exibe LibraryUpdate durante a leitura, restaura visibilidade e ordem dos atalhos e posiciona Adicionados recentemente. libraryOrder restaura a ordem salva e completa atalhos ausentes. LinkEditor cuida da edição e AddedAlbums exibe a grade de recentes.
- `ui/compose/library/DetailSort.kt` — Define ordenação visual de faixas em playlists e de lançamentos na página do artista sem alterar a ordem persistida no banco. sortPlaylistTracks e sortArtistAlbums delegam às funções puras sortByPlaylistOrder e sortByArtistAlbumOrder.
- `ui/compose/library/Details.kt` — Renderiza detalhes de álbum e playlist, descrição expansível, ações de reprodução e lista de faixas. DetailPage resolve rotas e ausência de itens. AlbumPage ordena faixas, PlaylistPage abre o editor e TrackDetails apresenta metadados. GenrePage e AboutSection atendem outros blocos.
- `ui/compose/library/LibraryHost.kt` — Define páginas e rotas, resolve itens pelo índice e compartilha dados e ações entre telas da biblioteca. navigate encaminha rotas e previousTitle calcula o texto de retorno. LibraryPage compõe o cabeçalho e GeneralMenu oferece ações da página.
- `ui/compose/library/MediaRows.kt` — Liga grupos e faixas a favoritos, mídia atual e menus. Para alinhamento da linha, consulte MediaRow. GroupRow escolhe comportamento de cada coleção. TrackRow fornece os dados de faixa e a âncora do menu. AlbumGridCard atende a grade.
- `ui/compose/library/PlaylistArtwork.kt` — Escolhe e apresenta a arte da playlist conforme a capa salva e a preferência da lista. artworkKey identifica a escolha persistida. savePlaylistArtwork grava a personalização e PlaylistCover resolve como exibi-la.
- `ui/compose/library/PlaylistFavorites.kt` — Gerencia playlists favoritas e a lista especial de faixas favoritas. PlaylistMenu define as ações da playlist. favoritePlaylists enumera listas marcadas. smartFavorites monta a coleção de faixas favoritas. setPlaylistFavorite altera a marca da lista.
- `ui/compose/library/Search.kt` — Mantém a consulta e exibe resultados de artistas, álbuns e faixas. A prioridade vem de SearchRanking. rememberSearch mantém a consulta. SearchCandidates e rank resolvem o conjunto e a prioridade, enquanto Search apresenta os filtros e resultados.
- `ui/compose/library/SmartPlaylistsPage.kt` — Exibe e edita regras de playlists inteligentes, verifica nomes duplicados e mostra as faixas resultantes. SmartPage usa um editor de critérios próprio com ChoiceField. A edição de uma lista de músicas escolhidas manualmente fica em outro arquivo.
- `ui/compose/library/SongSelection.kt` — Controla entrada na seleção múltipla, itens marcados, selecionar tudo e ações em lote. SelectionHost fornece estado compartilhado. SelectionHeader controla a apresentação do modo ativo e SelectionActions executa operações com os itens marcados.
- `ui/fragments/SearchRanking.kt` — Classifica resultados por correspondência e tipo de mídia. A busca em Compose usa esta lógica. Os resultados são separados por qualidade da correspondência. SearchCandidates recebe os grupos pesquisáveis e rank estabelece a ordem final.

## Descoberta

- `ui/compose/library/BrainzShelves.kt` — Associa resultados do ListenBrainz a faixas locais por gravação ou nome e monta as seções sem duplicatas. matchTrack resolve a gravação, matchTracks elimina duplicatas e matchProfile agrupa os resultados mantendo a ordem remota.
- `ui/compose/library/Discovery.kt` — Monta Novidades, Recentes e Rádio, incluindo exploração de estações, cartões e ilustrações por humor. StationBrowser permite navegar por humor. tune inicia a reprodução. StationArtwork e drawMood cuidam da aparência das estações.
- `ui/compose/library/Home.kt` — Ordena as seções da Home e controla quando o conteúdo aparece e como a rolagem é mantida. topPicks, savedArtists e savedPlaylists selecionam o conteúdo que será apresentado. Exibe preparação ou nova tentativa enquanto aguarda feed.isReady.
- `ui/compose/library/HomeCards.kt` — Desenha cartões específicos da Home para artistas e álbuns cuja reprodução ficou incompleta. HomeArtistCard adapta a arte e o estado de favorito. HomeUnfinishedCard representa um álbum que pode ser retomado.
- `ui/compose/library/HomeFeed.kt` — Prepara coleções e sugestões da Home e indica quando os dados locais estão prontos para exibição. rankCatalog organiza álbuns e artistas. rankListening usa as contagens e mergedHistory combina histórico. isReady exige dados locais e catálogo classificado.
- `ui/compose/library/HomeShelves.kt` — Constrói seções horizontais de álbuns, artistas e faixas e conecta cartões aos destinos. homeSection cria o bloco da lista. HomeAlbumShelf, ArtistShelf e HomeTrackCards especializam a composição por tipo de mídia.
- `ui/compose/library/PersonalMixes.kt` — Seleciona mixes pessoais e apresenta os cartões de Top Picks e Made for You com seus rótulos e artistas. personalMixes combina as fontes disponíveis. PickCard e MixCard adaptam o resultado ao cartão, incluindo artistas e estilo da arte.
- `ui/compose/library/RelatedMusic.kt` — Resolve artistas e álbuns relacionados a partir das recomendações e do índice local. relatedMusic traduz a saída do motor em itens locais navegáveis. Para alterar o ranking consulte MusicSelector.
- `ui/compose/library/ReplayPage.kt` — Apresenta cartões e períodos de Replay, rankings e navegação para os itens classificados. ReplayShelf seleciona cartões por período e Ranking monta as linhas de destinos. A agregação de escutas pertence a Recommendations.
- `ui/compose/library/Stations.kt` — Inicia Create Station com uma sequência local. A consulta Brainz opcional influencia as próximas reposições. playStation invalida a geração anterior, calcula a seleção inicial, chama playAll e inicia RadioSession. A geração impede que uma resposta antiga substitua uma estação mais nova.

## Telas

- `ui/compose/CatalogPresentation.kt` — Adapta mídia a chaves de catálogo e fontes de capa. Liga metadados e disponibilidade online à apresentação. coverModel e portrait escolhem modelos visuais. catalogInfo e embeddedNote fornecem texto para AlbumDescription nos álbuns e EditorialText nos demais detalhes.
- `ui/compose/CicadaApp.kt` — Compõe biblioteca, player, menus e editor na raiz e conecta navegação, preferências e provedores compartilhados. Mantém o estado das abas e fornece LocalTrackMenu e LocalPlaylistEditor. navigateTrack resolve o salto do player para a biblioteca.
- `ui/compose/ComposeResources.kt` — Adapta LiveData a valores observáveis em Compose com a extensão observeValue. observeValue retorna o valor atual ou nulo. A decisão sobre carregamento, ausência e estado vazio pertence ao chamador.
- `ui/compose/CoverLoader.kt` — Escolhe a origem da imagem, agrupa resoluções de miniatura e controla a chave e o cache em disco. resolveCover tenta origem principal, alternativa, arte embutida e catálogo nessa ordem. thumbnailEdge agrupa resoluções e storeThumbnail persiste a miniatura.
- `ui/compose/CrashReport.kt` — Renderiza a tela de relatório de falha com o conteúdo recebido da atividade. A atividade fornece os dados. O composable concentra a apresentação e a rolagem do relatório.
- `ui/compose/ListenBrainzSettings.kt` — Exibe perfil, estado de sincronização e controles da integração ListenBrainz. A tela recebe o estado do serviço e encaminha ações de perfil. Confira ListenBrainz para cache, conexão e atualização de dados.
- `ui/compose/PlaylistEditor.kt` — Abre a escolha de destino ou criação de playlist e encaminha as músicas selecionadas para gravação. create, choose e addTo preparam pedidos diferentes. PlaylistSheet usa MusicPicker e PickerFilters e salva pelo repositório de listas locais.
- `ui/compose/Settings.kt` — Organiza telas e grupos de ajustes, observa preferências e trata a saída após mudanças. Os grupos incluem tema, comportamento, duração, pastas de áudio e letras, permissões de capa e exclusões. As telas especializadas cuidam de Brainz, tags e importação.
- `ui/compose/SymfoniumImport.kt` — Mostra a prévia do backup e as seleções em Ajustes. SymfoniumImport coordena a união de favoritos, histórico, contadores e retomadas opcionais.
- `ui/compose/TagSettings.kt` — Edita separadores de artistas e gêneros e mostra a prévia com uma amostra. SeparatorOptions monta as opções por campo. Para o efeito sobre nomes indexados, confira TagSeparators e a atualização da biblioteca.
- `ui/compose/TrackMenu.kt` — Monta ações da faixa e destinos de navegação a partir dos créditos e do contexto de abertura. trackMenuAnchor registra a origem do toque. TrackMenuState abre e fecha o menu. trackGroupLinks resolve destinos e TrackMenu escolhe as ações disponíveis.

## Player

- `ui/compose/player/ArtworkBackdrop.kt` — Carrega a imagem do fundo e desenha a composição animada atrás do player expandido. rememberBackdrop associa a imagem à mídia atual. ArtworkBackdrop controla a apresentação e o movimento de fundo.
- `ui/compose/player/AudioOutput.kt` — Observa a saída de música, identifica o ícone e obtém o nome para PlayerButtons. Usa AudioManager e MediaRouter durante a exibição do player.
- `ui/compose/player/FullPlayer.kt` — Organiza capa, letras, fila e controles em retrato ou paisagem. Gerencia foco e visibilidade dos controles. PlayerStage organiza a área visual. TrackHeader contém ações como favorito e menu. Para toques com letras abertas confira também os gestos em Lyrics.
- `ui/compose/player/LyricMotion.kt` — Acompanha relógio, pausa e saltos do player e anima a mudança entre versos. SyncLyricPosition atualiza o relógio. verseMotion e trailingOffset tratam o acompanhamento e o deslocamento de linhas adjacentes.
- `ui/compose/player/LyricRendering.kt` — Calcula regiões de realce no texto e desenha palavras, respeitando quebras e escrita da direita para a esquerda. runs resolve as regiões do texto e reveal calcula a parte iluminada. Verse e Instrumental desenham conteúdos distintos.
- `ui/compose/player/LyricWordProgress.kt` — Interpola o avanço dentro das palavras e do verso e calcula a defasagem da transição entre linhas. lyricWordProgress interpola entre marcas consecutivas. verseProgress calcula o avanço visual do verso em transição.
- `ui/compose/player/Lyrics.kt` — Apresenta a letra, acompanha o verso ativo e trata toque para buscar posição e rolagem manual. A tela liga SyncLyricPosition à LyricTimeline e ao desenho dos versos. otherSpeaker diferencia a apresentação da outra voz.
- `ui/compose/player/PlayerButtons.kt` — Define a função PlayerControls com botões de transporte, letras, fila e estados dos modos de reprodução. PlayerControls monta transporte e alternância de painéis. ModeBadge exibe o modo e showAudioOutput inicia a escolha de saída.
- `ui/compose/player/PlayerControls.kt` — Implementa Progress e Volume, incluindo posição, duração, arraste, qualidade e alterações de volume do sistema. playbackPosition lê o estado da sessão. ProgressLabels formata os tempos e Volume acompanha mudanças do sistema.
- `ui/compose/player/PlayerHost.kt` — Coordena sessão, miniplayer, expansão por arraste e troca de painel conforme eventos de reprodução. PlayerSessionListener encaminha comandos e eventos. MiniPlayer usa a camada de vidro, enquanto PlayerHost controla a abertura do FullPlayer.
- `ui/compose/player/Queue.kt` — Monta a fila visível, modos de reprodução e gestos para mover, remover e desfazer. queueState reúne ordem e modos ativos. QueueRow trata a linha, QueueDrag acompanha movimentos e restore reverte a remoção.
- `ui/compose/player/SleepTimer.kt` — Apresenta o diálogo do temporizador com escolha de horas e minutos e retorno tátil. TimerWheel apresenta os valores selecionáveis. TimerDialog combina horas e minutos antes de enviar a escolha.

## Componentes

- `designsystem/components/artwork/Artwork.kt` — Resolve a origem visual da capa e desenha imagens e recursos Android com o provedor da tela. LocalArtworkResolver permite que o app forneça o modelo de imagem. drawablePainter adapta o recurso Android ao desenho Compose.
- `designsystem/components/badges/QualityBadge.kt` — Mostra o selo de qualidade e determina a qualidade comum a um conjunto de faixas. Para um álbum, confira commonQuality antes de alterar o texto do selo. Para uma faixa, confira primeiro AudioQuality.
- `designsystem/components/buttons/MusicButtons.kt` — Oferece botões de ícone e texto e o par Play e Shuffle com aparência e toque compartilhados. MusicIconButton e MusicTextButton fornecem os controles isolados. PlayActions coordena aparência e ações do par de reprodução.
- `designsystem/components/buttons/MusicSwitch.kt` — Desenha o interruptor e anima o preenchimento e a posição do seletor conforme o estado. O chamador mantém o valor ligado ou desligado. Consulte Controls para geometria do trilho e do polegar.
- `designsystem/components/cards/GridCard.kt` — Monta a capa de grade e as legendas de título e artista. Ajuste aqui a apresentação dos cartões comuns. GridCoverShape define contorno, CardLabelStyle seleciona a legenda e ArtistCaption trata o caso de artista.
- `designsystem/components/cards/PortraitCards.kt` — Desenha cartões verticais de álbuns e mixes, incluindo tipografia sobre a arte e formato da capa. AlbumPortrait organiza imagem e Caption. MixPortrait divide a chamada em linhas com MixLine para compor a arte tipográfica.
- `designsystem/components/dialogs/CicadaDialog.kt` — Centraliza o contêiner de diálogo Compose usado para conteúdo modal. O chamador fornece o conteúdo e trata o fechamento. Confira o uso em SmartPlaylistsPage antes de mudar um comportamento compartilhado.
- `designsystem/components/indicators/EmptyState.kt` — Apresenta a mensagem de estado vazio para páginas sem resultados ou conteúdo. MusicEmpty recebe o conteúdo da tela. Para decidir se faltam dados ou se a lista terminou de carregar, siga o estado da tela chamadora.
- `designsystem/components/indicators/PlaybackIndicator.kt` — Anima as barras da faixa ativa e expõe o estado de reprodução à acessibilidade. LocalPlaybackActive informa se a reprodução está ativa. O componente calcula o movimento local das barras sem controlar o áudio.
- `designsystem/components/inputs/MusicField.kt` — Estiliza o campo de texto, com contorno, cores de foco e conteúdo secundário. A tela controla o valor, a alteração de texto e o foco solicitado. O componente resolve o desenho do estado atual.
- `designsystem/components/inputs/SegmentedPicker.kt` — Mede o maior rótulo e distribui os filtros segmentados em colunas conforme largura e fonte. segmentColumns calcula quantas opções cabem. SegmentedPicker mede os textos e indica a opção ativa com o estilo do controle.
- `designsystem/components/menus/CicadaMenu.kt` — Define a superfície do popup, prévia, ação, marca de seleção e tempo de saída. A tela fornece as ações. MenuPreview separa a prévia do corpo. MenuAction aplica musicTap e decide se desenha a divisória com showDivider.
- `designsystem/components/player/PlayerComponents.kt` — Desenha botões do player, alternância da fila e controle deslizante reutilizado pelos controles de áudio. PlayerButton trata pressão e cor, QueueToggle representa modos da fila e PlayerSlider desenha o valor recebido do player.
- `designsystem/components/player/PlayerLayout.kt` — Calcula dimensões e folgas do miniplayer para altura disponível, escala de fonte e áreas reservadas. miniClearance calcula a reserva de espaço. transportTarget e transportGlyph separam alvo e ícone. verseSize ajusta a letra.
- `designsystem/components/preferences/Preferences.kt` — Agrupa linhas de preferência, interruptores e sliders. Os valores e eventos vêm da tela de ajustes. PreferenceGroup organiza o bloco. SwitchRow e PreferenceSlider repassam mudanças ao chamador, que decide a persistência.
- `designsystem/components/rows/MediaRow.kt` — Posiciona capa, textos, seleção e ações da linha de mídia conforme a variante de lista ou artista. A presença de número ou capa muda o recuo da divisória. Em edição, o estado marcado muda a semântica e o gesto disponível.
- `designsystem/components/rows/Sections.kt` — Fornece títulos de seção e prateleira, divisórias de lista e indicador de navegação para detalhes. Use ListDivider para recuos na lista e ShelfHeading para títulos de prateleira. O menu possui divisórias próprias.
- `designsystem/components/rows/Selection.kt` — Define marca, recuo, dimensões da barra e animações de entrada e saída da seleção múltipla. SelectionStyle fixa espaço e temporização. SelectionMark desenha o indicador enquanto SongSelection mantém os itens selecionados.
- `designsystem/components/sheets/CicadaSheet.kt` — Hospeda painéis compactos e expandidos na janela do app. Coordena teclado, Voltar, arraste e rolagem interna. SheetVariant controla tamanho e saída. SheetDrag concilia rolagem e arraste. O host impede interação acessível com a tela de fundo enquanto aberto.
- `designsystem/components/text/FadingText.kt` — Mede texto longo e suaviza as bordas durante o deslocamento horizontal. FadingMarqueeText mede o conteúdo e fadingScrollEdges aplica a máscara nas extremidades da área rolável.

## Design

- `designsystem/effects/Blur.kt` — Prepara a camada de amostragem para desfoque e aplica o efeito às capas. blurBuffer prepara a redução de resolução e coverBlur aplica o tratamento à capa. O recorte das barras fica em Glass.
- `designsystem/effects/Glass.kt` — Registra o fundo da página e calcula a área de vidro por superfície, incluindo as máscaras das barras. recordBackdrop captura o conteúdo, extendSample amplia a amostra nas bordas e BarGlass aplica a máscara conforme GlassSurface.
- `designsystem/effects/PlayerEffects.kt` — Define sombra externa do miniplayer, contraste do fundo e esmaecimento das letras. miniPlayerShadow afeta o contorno externo. contrast e shade atuam no fundo expandido. lyricFade mascara as bordas do texto.
- `designsystem/foundation/Colors.kt` — Organiza cores por função visual, incluindo campos, menus, separadores, grupos e barra inferior. Os valores vêm dos recursos Android conforme a configuração atual. menu, outline e separator são papéis distintos mesmo quando parecem próximos.
- `designsystem/foundation/Controls.kt` — Centraliza área de toque, círculo e ícone, medidas de Play e Shuffle e dimensões do interruptor. touch, circle e glyph controlam partes diferentes do botão. As medidas do interruptor e do par de reprodução também partem daqui.
- `designsystem/foundation/Theme.kt` — Monta o tema Material 3 com recursos Android de contraste, superfícies e tipografia do Cicada. CicadaTheme escolhe o esquema claro ou escuro, mapeia as cores de superfície e instala musicTypography na raiz.
- `designsystem/foundation/Typography.kt` — Define a família Inter e a escala de estilos de texto aplicada pelo tema. type combina tamanho, altura de linha, peso e espaçamento sem preenchimento de fonte da plataforma.
- `designsystem/interaction/Haptics.kt` — Converte eventos de interação em retorno tátil para o componente ativo. HapticCue identifica o evento. rememberHaptic associa a resposta à superfície Android que hospeda o componente.
- `designsystem/interaction/SystemBars.kt` — Controla o contraste dos ícones de status e navegação e as substituições locais de aparência. SystemBarOverrides permite ajustar o contraste por superfície. setBarIcons aplica a decisão à janela.
- `designsystem/layouts/DetailHeader.kt` — Organiza a capa e o conteúdo do cabeçalho das páginas de detalhes. A tela fornece conteúdo, arte e comandos. hasDescription controla o espaço e a divisória após as ações. Para a descrição e a ordem das músicas, siga a página de detalhes.
- `designsystem/layouts/LibraryFastScroll.kt` — Converte a posição do arraste lateral em índice de lista e mostra a etiqueta correspondente. A posição proporcional aponta para a linha inicial da grade ou lista. Confira o rótulo durante o gesto e os extremos da rolagem.
- `designsystem/layouts/LibraryLayout.kt` — Define margem da página, intervalos de grade e prateleira, modos de lista e colunas por orientação. Layout distingue grade, lista comum, compacta e de artistas. libraryGridColumns escolhe o número de colunas.
- `designsystem/layouts/PageScaffold.kt` — Conecta rolagem da página, cabeçalho fixo ou recolhível e camada capturada para o vidro. PageScaffold passa a rolagem ao MusicHeader e registra a camada do conteúdo. Confira pinned quando o título não recolhe.
- `designsystem/layouts/SnappingShelf.kt` — Calcula largura, prévia da próxima capa e alinhamento ao soltar a rolagem de prateleiras horizontais. shelfLayout calcula largura e alinhamento. HomePortraitShelf escolhe o formato vertical e ArtistCardShelf trata artistas.
- `designsystem/motion/ControlMotion.kt` — Centraliza curvas, duração e escala de pressão, favorito e alternância de controles. MusicEase e os parâmetros de escala coordenam entrada e saída do toque com favorito, seleção e alternância.
- `designsystem/motion/PlayerMotion.kt` — Define expansão e recolhimento do player, limiar do gesto e opacidade relativa dos dois painéis. miniAlpha e panelAlpha controlam a troca visual. panelExpansion e artworkTravel definem crescimento do painel e trajeto da arte.
- `designsystem/motion/PressFeedback.kt` — Aplica resposta visual ao pressionar e soltar e integra os gestos de toque dos componentes. musicTap liga entrada de toque à ação. TapFeedback controla a pressão desenhada localmente.
- `designsystem/navigation/MusicHeader.kt` — Posiciona título, ação de voltar e botões do topo conforme a rolagem e os recuos da janela. LocalBackLabel e LocalHeaderInset compartilham informações do topo. A condição de BarGlass depende da camada e do estado visual do título.
- `designsystem/navigation/NavigationBar.kt` — Desenha as abas inferiores, ícones, estado ativo e resposta visual ao toque. BottomNavigation recebe a aba ativa e repassa o índice selecionado. O destino e o estado de cada aba pertencem à raiz.
- `designsystem/navigation/PageTransition.kt` — Coordena entrada e saída das páginas, deslocamento lateral, escurecimento e borda durante a navegação. NavigationPages interpreta a direção da navegação. pageEdge trata a borda que aparece ao deslocar as páginas.

## Estado

- `ui/BugHandlerActivity.kt` — Reúne contexto da exceção e informações do dispositivo para a tela de relatório de falhas. onCreate prepara dados de contexto e entrega a exibição ao CrashReport. O tratamento global começa em CicadaApplication.
- `ui/CicadaActivity.kt` — Aplica a escolha de modo noturno ao contexto base das atividades. attachBaseContext aplica a configuração antes da composição. Para cores específicas dos controles, siga Theme e Colors.
- `ui/LibraryIndex.kt` — Indexa faixas por artista, artista do álbum, gênero e álbum para localizar entidades da biblioteca. Faixas e álbuns usam IDs. Artistas e gêneros usam nomes em minúsculas. album encontra o agrupamento da faixa e evita depender só do título.
- `ui/LibraryPlaylists.kt` — Combina listas locais e externas e coordena leitura e gravação das playlists locais em ordem. refresh usa as listas lidas e o índice atual. save recebe nome, identificador opcional e IDs de faixa e grava sob exclusão mútua.
- `ui/LibraryViewModel.kt` — Expõe listas e índice observáveis, atualização da biblioteca, favoritos e progresso de análise para as telas. indexInitially evita repetir uma carga já ativa. refreshLibrary serializa leituras e publica LibraryScan, separado do progresso de análise. addFavorites e setFavorite diferenciam lote e faixa.
- `ui/MainActivity.kt` — Coordena permissões, entrada no Compose, conexão de reprodução e sinalização da primeira tela completa. hasAudioAccess condiciona a leitura inicial. reportFullyDrawn acompanha a publicação de faixas e consumeAutoPlay trata a reprodução solicitada na entrada.

## Apresentação

- `ui/adapters/LibraryOrder.kt` — Calcula a ordenação com itens fixados e preserva a sequência dos modos de ordem nativa. orderForLibrary separa itens fixados e demais grupos. Para ordenar atalhos da Biblioteca, a função correta é libraryOrder em Collection.
- `ui/adapters/Sorter.kt` — Define os critérios e auxiliares de comparação para ordenar diferentes tipos de mídia. Helper expõe valores e quais chaves cada tipo suporta. O navegador fornece título, artista, tamanho e datas conforme a categoria.
- `ui/components/background/BlendArtwork.kt` — Processa a imagem da capa e prepara as cores e o fundo misturado do player. loadBlendArtwork prepara a imagem e regiões de cor. ArtworkBackdrop decide quando usar o resultado na tela.
- `ui/components/controls/PlaybackProgress.kt` — Calcula posição limitada à duração e rótulos de tempo decorrido e restante. at calcula os valores de apresentação a partir da posição e duração. O gesto e a leitura do controlador ficam em PlayerControls.
- `ui/components/lyrics/LyricPresentation.kt` — Prepara a linha do tempo de letras e localiza o intervalo visual ativo para a posição do áudio. interval localiza mudanças e nextChange indica a próxima. O relógio interpola entre amostras com velocidade e pausa.
- `ui/components/lyrics/LyricsSynchronizer.kt` — Determina versos simultaneamente ativos e qual deles deve guiar a rolagem, inclusive em pausas. activeLines permite sobreposição. scrollTarget escolhe um alvo mesmo quando existe uma pausa instrumental entre versos.
- `ui/components/queue/QueueSnapshot.kt` — Traduz linhas visíveis em índices reais do player e atualiza a ordem após remover ou mover itens. indexAt e rowOf fazem o caminho de ida e volta. move e remove atualizam a projeção sem usar o ID da música como posição única.
- `logic/comparators/AlphaNumericComparator.kt` — Compara textos por partes numéricas e alfabéticas para ordenar nomes como Faixa 2 antes de Faixa 10. slice separa trechos do nome. compareDigits trata sequências numéricas e compareCollatedStrings compara os demais trechos.
- `logic/comparators/SupportComparator.kt` — Compõe comparações por chave, conversão de valor e inversão da ordem. As fábricas escolhem comparação neutra, inversão ou ordem alfanumérica. Confira a direção em quem solicita o comparador.

## Arquivos

- `logic/utils/CalculationUtils.kt` — Formata duração e data e fornece cálculos de transparência, limites e interpolação. lerp e lerpInv fazem a conversão entre fração e intervalo. saturate e lerpInvSat limitam a saída.
- `logic/utils/ColorUtils.kt` — Ajusta componentes HSL e resolve variações de cor pelos utilitários Android. manipulateHsl altera a cor de entrada. Para papéis semânticos da interface Compose consulte CicadaColors.
- `logic/utils/EmbeddedArtwork.kt` — Lê a imagem embutida no arquivo local, controla acessos simultâneos e mantém capas em memória. read consulta a imagem pela identidade do arquivo e extract faz a extração. A política de prioridade está em CoverLoader.
- `logic/utils/EmbeddedCredits.kt` — Indexa presença de textos longos, selo, humor, IDs Brainz, ano e BPM. Recupera créditos extensos sob demanda. indexCredits grava no Bundle os sinalizadores de texto e campos compactos. Note separa informações de faixa, artista e álbum.
- `logic/utils/EnvUtils.kt` — Consulta o modo escuro da configuração Android para chamadas fora do Compose. isDarkMode atende código baseado em configuração. CicadaTheme faz a escolha do esquema no Compose.
- `logic/utils/FileOpUtils.kt` — Lê e grava mapas de pares chave e valor nas preferências compartilhadas. Os dois métodos usam o mesmo formato em preferências. Ao mudar a gravação confira a leitura dos registros antigos.
- `logic/utils/FlacCache.kt` — Reaproveita os campos FLAC indexados enquanto a assinatura do arquivo permanece válida. read compara a assinatura atual com os campos armazenados. O scanner limita a vida do cache ao ciclo de leitura.
- `logic/utils/FlacTags.kt` — Interpreta comentários FLAC, campos repetidos, números, datas e tipos de lançamento. FlacReader decodifica os comentários. FlacTags expõe acesso simples, repetido e numérico, além de identificadores e tipo de lançamento.
- `logic/utils/Id3Tags.kt` — Lê quadros ID3 e extrai campos de descoberta e identificadores sem carregar imagens desnecessárias. syncSafe interpreta tamanhos codificados. field relaciona os nomes dos quadros aos campos consumidos pela descoberta.
- `logic/utils/ListenBrainz.kt` — Baixa e armazena o perfil ListenBrainz, histórico e sugestões por usuário. Controla atualização e desconexão. refresh controla a atualização por usuário. download busca as seções, encode e decode preservam as linhas. A associação local pertence a BrainzShelves.
- `logic/utils/LocalLyrics.kt` — Procura arquivos de letra correspondentes ao áudio, inclusive na pasta escolhida pelo usuário. findDocuments localiza candidatos por nome. O leitor tenta TTML e depois LRC se o primeiro não produzir versos.
- `logic/utils/LrcUtils.kt` — Extrai e interpreta letras LRC, metadados e marcações de tempo. parseLrcString interpreta a marcação temporal, parseSpeakerLabel separa vozes e os auxiliares de decodificação tratam texto embutido.
- `logic/utils/FolderCover.kt` — Valida a data da pasta e prioriza imagens locais para a capa do álbum.
- `logic/utils/LibrarySnapshot.kt` — Cache privado da biblioteca local para abertura a frio. Restaura faixas e coleções com os mesmos filtros e salva a leitura concluída de forma atômica. Não contém imagens, favoritos ou playlists locais do Room.
- `logic/utils/MediaStoreUtils.kt` — Lê o MediaStore, reúne faixas e coleções, constrói o índice e publica a biblioteca atualizada. readLibrary monta itens e pastas. updateLibraryWithInCoroutine publica o cache na abertura e constrói LibraryIndex para cada leitura. CicadaScan registra tempos por fase. deleteSong é uma operação separada.
- `logic/utils/MusicFolders.kt` — Decide quais caminhos de áudio entram na biblioteca conforme raízes e busca recursiva. includes diferencia inclusão direta e recursiva e respeita fronteiras de diretório. Uma seleção vazia inclui todas as pastas.
- `logic/utils/PlayCounts.kt` — Observa eventos do player e registra duração e mudança de faixa para contabilizar as escutas. transition troca a faixa observada. schedule e checkpoint registram avanços e pause encerra o trecho de escuta ativo.
- `logic/utils/TagSeparators.kt` — Separa nomes de artistas e gêneros conforme os delimitadores independentes de cada preferência. split aplica a preferência do campo selecionado. Sem delimitadores definidos, conserva o nome completo.
- `logic/utils/TtmlLyrics.kt` — Interpreta letras TTML, tempos dos elementos, versos e palavras sincronizadas. time interpreta a escala temporal. start e end delimitam o elemento e readLine monta a letra com as palavras.

## Catálogo

- `core/catalog/Brainz.kt` — Normaliza MBIDs, monta consultas, identifica gravações e lançamentos e interpreta tags e respostas de rádio. Para nomes ambíguos, siga searchPath, creditMatches e identify. Para estações, radioPath monta a consulta e radioResult coleta as gravações.
- `core/catalog/BrainzCache.kt` — Serializa entradas Brainz e mantém resultados por faixa ou estação com data para avaliar validade. pack e unpackBrainz cuidam da representação gravada. Separe a validade por data da versão da faixa e da chave usada para rádio.
- `core/catalog/BrainzCatalog.kt` — Orquestra atualização dos metadados e consulta de rádios. Publica resultados conforme a preferência e o cache. O fluxo de update divide as consultas em lotes e resolve música e lançamento. radio recebe artista ou tags e pode aproveitar o resultado persistido.
- `core/catalog/BrainzClient.kt` — Executa consultas HTTP em série, calcula espera por cota e distingue ausência de dados de erros de verificação. O cliente distingue respostas ausentes e falhas de verificação. quotaDelay calcula a espera com base no saldo e na renovação da cota.
- `core/catalog/Catalog.kt` — Define chaves de artista e álbum, consultas e critérios de correspondência para imagens, gênero e biografia. canonical e matches comparam nomes. deezerArt escolhe a imagem, audioInfo extrai o texto e trustedImage filtra as URLs de imagem.
- `core/catalog/CatalogRepository.kt` — Busca informações no Deezer e TheAudioDB, coordena downloads simultâneos e limpa o cache remoto. info fornece descrição e artwork recupera arte. Em repetição de requisições, confira cached, acquire e backOff antes de mexer no carregador Compose.

## Recomendações

- `core/recommendation/AudioAnalysis.kt` — Decodifica amostras de áudio local e estima ritmo e potência. Investigue aqui medições ausentes ou instáveis. RhythmProbe recebe amostras e produz Acoustics quando há sinal suficiente. analyzeAudio faz a leitura e entrega o resultado com a versão do áudio.
- `core/recommendation/ListeningHistory.kt` — Grava escutas, recupera o perfil e coordena análise acústica com progresso e identificação da versão do áudio. record persiste mudanças de escuta. snapshot recompõe o perfil, enquanto analyze usa audioStamp para decidir se o áudio precisa de nova leitura.
- `core/recommendation/ListeningProfile.kt` — Acumula tempo, pulos e escutas qualificadas por período. Evita contar a mesma sessão a cada atualização. threshold usa metade da duração ou 30 segundos, o menor valor. checkpoint aplica o avanço desde a amostra anterior e localStart define o dia.
- `core/recommendation/MusicProfile.kt` — Define faixa, mix e categorias de humor. Combina tags e características acústicas para classificar músicas. classify transforma sinais em um conjunto de categorias. has verifica a presença de uma categoria usada pelo seletor.
- `core/recommendation/MusicSelector.kt` — Pontua e ordena candidatas para o feed, playlists inteligentes e músicas relacionadas. preference e jitter influenciam a pontuação. spaced distribui resultados e personalStation organiza a sequência. Separe filtros de playlist da seleção do feed.
- `core/recommendation/Recommendations.kt` — Monta o catálogo de recomendações e converte os resultados em faixas, estações e rankings do Replay. build reúne os dados usados pelo seletor. replay agrega o período, station aceita uma ou várias sementes e genre limita por gênero.
- `core/recommendation/SymfoniumBackup.kt` — Lê apenas user_data.json no arquivo Symfonium, associa itens locais e separa histórico e totais. matchSymfonium ignora conflitos de identificação.
- `core/recommendation/SmartPlaylists.kt` — Normaliza, salva e exclui regras de playlists inteligentes em JSON. A seleção de faixas fica em MusicSelector. SmartPlaylist descreve critérios e limite. normalized e read tratam a entrada, enquanto SmartPlaylists mantém as regras observáveis e persistidas.

## Reprodução

- `core/playback/AudioQuality.kt` — Traduz formato e propriedades do áudio em classificação de qualidade para a interface. qualityOf concentra a classificação. A extensão quality adapta o MediaItem, enquanto o selo compartilhado resolve a exibição.
- `core/playback/AutoQueue.kt` — Controla a sessão de rádio e escolhe a continuação da fila considerando faixas recentes, repetidas e a atual. RadioSession controla a geração da estação. continuation filtra a próxima sequência e AutoQueue.update trata a reposição junto ao serviço.
- `core/playback/PlaybackConnection.kt` — Liga o ciclo de vida do app à sessão Media3 e publica o controlador ativo e seu estado. onStart conecta, onEvents publica mudanças e onStop libera a conexão. playFrom e playAll convergem em start, que redefine a lista no player. enqueueNext tem caminho próprio.
- `core/playback/PlaybackController.kt` — Expõe comandos de reprodução, pausa, avanço, início de lista e tocar a seguir para a interface. PlaybackState reúne o estado visível. Para mudar o efeito real de um comando, confira a implementação em PlaybackConnection.
- `core/playback/QueueStart.kt` — Define índice inicial, embaralhamento e repetição conforme a origem do toque individual ou Play All. selection trata o índice escolhido e preserva os modos individuais. all decide o plano de reprodução integral e se a repetição deve ser reiniciada.
- `core/playback/QueueStorage.kt` — Codifica e restaura a sequência da fila, inclusive repetições e formatos antigos. dump gera a representação persistida e parse restaura posições. Use QueueStorageTest para casos de colisão, repetição e compatibilidade.
- `core/playback/SessionDetails.kt` — Conecta letras e temporizador à sessão. Recebe comandos e atualiza o estado quando o controlador muda. attach e detach delimitam a sessão válida. query envia pedidos e os métodos refresh atualizam letras e tempo restante.
- `logic/utils/CircularShuffleOrder.kt` — Constrói a ordem aleatória circular a partir da faixa inicial e mantém o índice inverso. Os métodos de navegação retornam os índices seguinte e anterior. cloneAndInsert e cloneAndRemove adaptam a sequência às mudanças da fila.
- `logic/utils/LastPlayedManager.kt` — Salva e recupera a reprodução anterior, incluindo posição, fila e sequência embaralhada. save e restore tratam o estado persistido. eraseShuffleOrder descarta a ordem aleatória e os leitores internos decodificam valores e URIs.

## Serviço

- `logic/CicadaApplication.kt` — Inicializa o processo, canais de notificação, carregador de imagens e tratamento de falhas não capturadas. newImageLoader monta o carregador global. uncaughtException é a entrada para diagnóstico de uma falha fatal.
- `logic/CicadaExtensions.kt` — Reúne extensões para controlar o player, acessar arquivo e URI, converter dimensões e ajustar o temporizador. Também há auxiliares de cursor, fila do Handler e apresentação de ponta a ponta. Busque pelo nome da extensão para distinguir os usos.
- `logic/CicadaPlaybackService.kt` — Gerencia ExoPlayer e sessão Media3 em segundo plano, ações de notificação, fila e ciclo do serviço. onConnect e onCustomCommand tratam clientes. onPlaybackResumption restaura a sessão, loadLyrics resolve letras e onTimelineChanged reage à fila.
- `logic/utils/exoplayer/CicadaExtractorsFactory.kt` — Define a ordem de extratores de mídia e a disponibilidade de extensões de formato. Os métodos de configuração ajustam flags por contêiner e busca por taxa constante antes da criação dos extratores.
- `logic/utils/exoplayer/CicadaMediaSourceFactory.kt` — Cria fontes para reprodução e delega a leitura conforme o tipo de mídia e a configuração do player. A fábrica concentra configuração de fontes, transmissão ao vivo e imagens externas. Para ordem da fila, siga o controlador.
- `logic/utils/exoplayer/CicadaRenderFactory.kt` — Personaliza os renderizadores usados pelo ExoPlayer, incluindo os tipos de saída que o app dispensa. Confira as implementações de texto, vídeo, imagem e movimento de câmera ao investigar quais saídas o app cria.
- `logic/utils/exoplayer/EndedWorkaroundPlayer.kt` — Adapta o estado de fim da reprodução e mantém a ordem embaralhada ao mover itens. getPlaybackState adapta a leitura de estado. setShuffleOrder e moveMediaItems mantêm a ordem ao reposicionar faixas.

## Banco

- `logic/data/db/AppDatabase.kt` — Declara a base Room e fornece a instância compartilhada e os DAOs de faixas e playlists. getInstance controla o acesso compartilhado. As consultas de associação e a ordem das faixas são definidas nos DAOs.
- `logic/data/db/dao/MediaItemDao.kt` — Insere e remove referências de faixa, registra associações e consulta playlists por música. addMediaItems e addMemberships distinguem cadastro da faixa de inclusão em listas. Remover uma associação tem efeito diferente de excluir o registro.
- `logic/data/db/dao/PlaylistDao.kt` — Consulta e altera playlists locais, seus itens em ordem e listas internas. Confira aqui as operações Room. localPlaylists enumera listas do app. orderedTracks consulta seus IDs em ordem e getBuiltInPlaylists recupera listas internas.
- `logic/data/db/entity/MediaItem.kt` — Representa a identidade de uma faixa no banco usado pelas playlists. O identificador vincula a linha do banco à faixa encontrada no índice. O objeto de reprodução pertence ao Media3.
- `logic/data/db/entity/MediaItemWithPlaylist.kt` — Projeta uma faixa com as playlists relacionadas para leitura pelo Room. Use esta direção da relação ao partir de uma música para descobrir em quais listas ela aparece.
- `logic/data/db/entity/Playlist.kt` — Declara os campos persistidos de playlist, incluindo identificador, nome e capa. A composição da lista está na tabela de associação. O registro da playlist pode existir sem músicas.
- `logic/data/db/entity/PlaylistMediaItemCrossRef.kt` — Representa o vínculo entre os identificadores de faixa e playlist nas consultas de associação. Cada par liga uma lista a uma faixa. Confira a inserção de vínculos no MediaItemDao e a recuperação em PlaylistDao.
- `logic/data/db/entity/PlaylistWithMediaItem.kt` — Projeta uma playlist e suas faixas relacionadas para leitura pelo Room. Use esta projeção para consultar a lista com seus itens. Para ordem explícita de uma lista local, confira orderedTracks.
- `logic/utils/DatabaseUtils.kt` — Localiza ou cria listas internas e aplica operações de favoritos sobre os DAOs. getPrivatePlaylist encontra a lista interna. favouriteSong e removeFavouriteSong alteram um item, addFavorites atende a seleção em lote.

## Testes

Base em `app/src/test/java/com/vidalwannabe/cicada/`.

- `FlacReaderTest.kt` — Confere créditos em ordem, artista do álbum e tipos de lançamento em arquivos FLAC.
- `LocalLyricsTest.kt` — Verifica associação do arquivo de letra e prioridade de TTML com alternativa LRC.
- `LrcUtilsTest.kt` — Cobre a entrada vazia no interpretador de LRC.
- `core/catalog/BrainzTest.kt` — Testa identificação Brainz, consultas com caracteres especiais e correspondências ambíguas.
- `core/catalog/CatalogTest.kt` — Confere rejeição de homônimos e imagens inválidas e escolha do idioma da biografia.
- `core/playback/AutoQueueTest.kt` — Garante que a continuação evita duplicatas, faixas recentes e repetição imediata da música atual.
- `core/playback/QueueStartTest.kt` — Distingue o início individual de Play All e cobre posições inválidas e modos de reprodução.
- `core/playback/QueueInsertTest.kt` — Verifica o plano de inserção de Tocar a seguir e Tocar por último preservando a ordem do lote.
- `core/playback/QueueStorageTest.kt` — Verifica restauração de filas antigas, repetidas, vazias ou grandes e colisões de identificadores.
- `core/recommendation/AudioAnalysisTest.kt` — Compara amostras PCM de ritmo conhecido com silêncio e trechos curtos.
- `core/recommendation/ListeningProfileTest.kt` — Confere limite de escuta e contagem única após pausas e atualizações da sessão.
- `core/recommendation/SymfoniumBackupTest.kt` — Verifica leitura seletiva, recusa de dados protegidos, correspondência e reimportação de contagens.
- `core/recommendation/MusicSelectorTest.kt` — Exercita seleção e classificação de músicas com perfis de uso e datas controladas.
- `designsystem/DesignSystemTest.kt` — Cobre adaptação dos filtros à largura e critérios de gesto e fechamento dos painéis.
- `logic/utils/DiscoveryTagsTest.kt` — Verifica IDs, datas, tempo musical e campos Picard em FLAC e ID3.
- `logic/utils/LibrarySnapshotTest.kt` — Verifica a compatibilidade dos filtros e as regras de cache e prioridade de capas.
- `logic/utils/MusicFoldersTest.kt` — Distingue pastas explícitas, subpastas recursivas e limites de caminho.
- `logic/utils/TagSeparatorsTest.kt` — Confere separadores independentes de gêneros e artistas e nomes sem preferência definida.
- `ui/adapters/LibraryOrderTest.kt` — Testa itens fixados, grupos e direção da ordem nativa nas listas de mídia.
- `ui/components/controls/PlaybackProgressTest.kt` — Cobre duração desconhecida, mudança de faixa e arredondamento dos rótulos de tempo.
- `ui/components/lyrics/LyricPresentationTest.kt` — Compara a linha do tempo com varredura completa durante pausa, busca, sobreposição e mudança de velocidade.
- `ui/components/lyrics/LyricsSynchronizerTest.kt` — Confere realce e destino da rolagem em intervalos instrumentais e versos simultâneos.
- `ui/components/queue/QueueSnapshotTest.kt` — Verifica se reordenar a fila embaralhada preserva a correspondência com os índices do player.
- `ui/compose/CoverLoaderTest.kt` — Testa prioridade da arte local sobre a remota e reutilização dos tamanhos de miniatura.
- `ui/compose/library/BrowseCategoriesTest.kt` — Confere alternativas de capa quando gêneros compartilham o mesmo artista principal.
- `ui/compose/library/DetailSortTest.kt` — Verifica ordenação visual de faixas de playlist e de álbuns do artista em ambas as direções e com datas ausentes.
- `ui/compose/library/HomeFeedTest.kt` — Verifica conteúdo local enquanto faltam rankings e álbuns remotos.
- `ui/compose/library/HomeSuggestionsTest.kt` — Testa unicidade e estabilidade da ordem das sugestões ao adicionar favoritos.
- `ui/compose/library/LibraryNavigationTest.kt` — Cobre resolução de rotas após mudar a ordem do índice ou o título de uma playlist.
- `ui/compose/library/LibraryOrderTest.kt` — Verifica restauração da ordem dos atalhos e tratamento de entradas ausentes ou duplicadas.
- `ui/compose/library/ListenBrainzTest.kt` — Confere ordem remota, remoção de duplicatas e ausência de substituições para músicas indisponíveis.
- `ui/compose/library/PersonalMixesTest.kt` — Testa mixes locais em biblioteca nova e quando faltam correspondências do ListenBrainz.
- `ui/compose/library/SnappingShelfTest.kt` — Verifica prévia do próximo cartão e alinhamento da última página em diferentes larguras.
- `ui/compose/player/AudioOutputTest.kt` — Verifica ícone e nome da saída interna, fones e caixas Bluetooth.
- `ui/compose/player/LyricWordProgressTest.kt` — Cobre interpolação, palavras sem duração e transição escalonada de versos.
- `ui/fragments/SearchRankingTest.kt` — Verifica precedência de nomes exatos de artistas e álbuns sobre correspondências parciais.

## Galeria

Base em `app/src/debug/java/com/vidalwannabe/cicada/`.

- `gallery/CicadaGalleryActivity.kt` — Galeria debug com dados locais para comparar componentes, filtros, escala de fonte e painéis sem iniciar reprodução. Gallery alterna Controls, LibraryPreview e PlaybackPreview. SampleSheet e LyricsPreview isolam painel e letra com exemplos.
