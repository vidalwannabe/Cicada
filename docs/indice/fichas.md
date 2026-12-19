# Fichas Kotlin do Cicada

Geradas por `python3 docs/indice/gerar.py` na raiz. [Índice](../mapa.md) · [Fluxos](../fluxos.md).
Cada faixa de linhas cobre uma declaração, incluindo anotações. As referências são pistas sintáticas, sem resolução de tipos. Consulte o código para confirmar a execução.

<a id="debug-gallery-cicadagalleryactivity"></a>
## debug/gallery/CicadaGalleryActivity.kt

Galeria debug com dados locais para comparar componentes, filtros, escala de fonte e painéis sem iniciar reprodução. Gallery alterna Controls, LibraryPreview e PlaybackPreview. SampleSheet e LyricsPreview isolam painel e letra com exemplos.

[Fonte](../../app/src/debug/java/com/vidalwannabe/cicada/gallery/CicadaGalleryActivity.kt) · `100d09c3f42b`

- 70–77 `CicadaGalleryActivity`
- 72–76 `CicadaGalleryActivity.onCreate(savedInstanceState)`
- 79 `Sample`
- 81–86 `samples`
- 88–120 `Gallery()`
- 122–172 `Controls(open)`
- 174–199 `SampleSheet(type, dismiss)`
- 201–225 `LibraryPreview()`
- 227–291 `PlaybackPreview()`
- 293–296 `Control(icon, label, onClick)`
- 298–307 `LyricsPreview()`

### Referências prováveis

- [Artwork](#main-designsystem-components-artwork-artwork) via `Artwork`
- [MusicButtons](#main-designsystem-components-buttons-musicbuttons) via `MusicIconButton · MusicTextButton · PlayActions`
- [MusicSwitch](#main-designsystem-components-buttons-musicswitch) via `MusicSwitch`
- [GridCard](#main-designsystem-components-cards-gridcard) via `GridCard · GridCoverShape`
- [PortraitCards](#main-designsystem-components-cards-portraitcards) via `AlbumPortrait`
- [CicadaDialog](#main-designsystem-components-dialogs-cicadadialog) via `CicadaDialog`
- [MusicField](#main-designsystem-components-inputs-musicfield) via `MusicField`
- [SegmentedPicker](#main-designsystem-components-inputs-segmentedpicker) via `SegmentedPicker`
- [CicadaMenu](#main-designsystem-components-menus-cicadamenu) via `CicadaMenu · MenuAction · MenuPreview`
- [PlayerComponents](#main-designsystem-components-player-playercomponents) via `PlayerButton · PlayerSlider`
- [MediaRow](#main-designsystem-components-rows-mediarow) via `MediaRow`
- [Sections](#main-designsystem-components-rows-sections) via `Section · ShelfHeading`
- [CicadaSheet](#main-designsystem-components-sheets-cicadasheet) via `CicadaSheet · SheetHost · SheetVariant`
- [Glass](#main-designsystem-effects-glass) via `BarGlass · GlassSurface · recordBackdrop`
- [Theme](#main-designsystem-foundation-theme) via `CicadaTheme`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [LibraryLayout](#main-designsystem-layouts-librarylayout) via `Layout · PageMargin`
- [PlayerMotion](#main-designsystem-motion-playermotion) via `PlayerMotion`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`
- [CicadaExtensions](#main-logic-cicadaextensions) via `enableEdgeToEdgeProperly`
- [ArtworkBackdrop](#main-ui-compose-player-artworkbackdrop) via `ArtworkBackdrop · rememberBackdrop`

<a id="main-core-catalog-brainz"></a>
## main/core/catalog/Brainz.kt

Normaliza MBIDs, monta consultas, identifica gravações e lançamentos e interpreta tags e respostas de rádio. Para nomes ambíguos, siga searchPath, creditMatches e identify. Para estações, radioPath monta a consulta e radioResult coleta as gravações.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/core/catalog/Brainz.kt) · `d8c75032eb56`

- 7 `BRAINZ_METADATA`
- 9–16 `BrainzEntry`
- 18–21 `BrainzRadio`
- 23 `uuid`
- 24–26 `mbid()`
- 28–36 `searchPath()`
- 38–42 `creditMatches(name, artistId)`
- 44–50 `identifyRelease(response)`
- 52–62 `identify(recordings, artistId, durationMs, inAlbum)`
- 64–68 `communityTags(key)`
- 70–79 `musicBrainzEntry(seed)`
- 81–104 `listenBrainzEntry(seed)`
- 106–115 `radioPath(artistId, tags)`
- 117–137 `radioResult(body)`

### Referências prováveis

- [Catalog](#main-core-catalog-catalog) via `CatalogKey · encode · entries · matches`

**Referenciado por** [BrainzCache](#main-core-catalog-brainzcache), [BrainzCatalog](#main-core-catalog-brainzcatalog), [MusicProfile](#main-core-recommendation-musicprofile), [MusicSelector](#main-core-recommendation-musicselector), [Recommendations](#main-core-recommendation-recommendations), [Settings](#main-ui-compose-settings), [BrainzShelves](#main-ui-compose-library-brainzshelves), [HomeFeed](#main-ui-compose-library-homefeed)

**Testes relacionados** [BrainzTest](#test-core-catalog-brainztest), [MusicSelectorTest](#test-core-recommendation-musicselectortest)

<a id="main-core-catalog-brainzcache"></a>
## main/core/catalog/BrainzCache.kt

Serializa entradas Brainz e mantém resultados por faixa ou estação com data para avaliar validade. pack e unpackBrainz cuidam da representação gravada. Separe a validade por data da versão da faixa e da chave usada para rádio.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/core/catalog/BrainzCache.kt) · `135f3285ccfc`

- 11 `DAY`
- 12–14 `CachedBrainz`
- 13 `CachedBrainz.fresh(now, ttl)`
- 16–19 `strings(index)`
- 21–22 `pack()`
- 24–27 `unpackBrainz(raw)`
- 29–108 `BrainzCache`
- 32 `BrainzCache.path`
- 33–41 `BrainzCache.db`
- 43 `BrainzCache.version()`
- 45–62 `BrainzCache.tracks(items)`
- 64–81 `BrainzCache.save(batch)`
- 83–98 `BrainzCache.radios()`
- 100–107 `BrainzCache.save(seed, radio)`

### Referências prováveis

- [Brainz](#main-core-catalog-brainz) via `BrainzEntry · BrainzRadio`

**Referenciado por** [BrainzCatalog](#main-core-catalog-brainzcatalog)

**Testes relacionados** [BrainzTest](#test-core-catalog-brainztest)

<a id="main-core-catalog-brainzcatalog"></a>
## main/core/catalog/BrainzCatalog.kt

Orquestra atualização dos metadados e consulta de rádios. Publica resultados conforme a preferência e o cache. O fluxo de update divide as consultas em lotes e resolve música e lançamento. radio recebe artista ou tags e pode aproveitar o resultado persistido.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/core/catalog/BrainzCatalog.kt) · `a5ec39b66e72`

- 23–229 `BrainzCatalog`
- 25 `BrainzCatalog.prefs`
- 26 `BrainzCatalog.enabled`
- 27 `BrainzCatalog.cache`
- 28 `BrainzCatalog.radios`
- 29 `BrainzCatalog.refresh`
- 30 `BrainzCatalog.station`
- 31 `BrainzCatalog.state`
- 32 `BrainzCatalog.entries`
- 33 `BrainzCatalog.lastTracks`
- 34 `BrainzCatalog.lastOnline`
- 35 `BrainzCatalog.lastUpdate`
- 37–41 `BrainzCatalog.withRadio()`
- 43–80 `BrainzCatalog.update(tracks, enabled)`
- 82–89 `BrainzCatalog.Pending`
- 83–86 `BrainzCatalog.Pending.key`
- 87 `BrainzCatalog.Pending.duration`
- 88 `BrainzCatalog.Pending.releaseId`
- 91–98 `BrainzCatalog.music(path)`
- 100–111 `BrainzCatalog.release(key, group)`
- 113–141 `BrainzCatalog.enrich(pending)`
- 143–170 `BrainzCatalog.batches(pending, fill)`
- 172–189 `BrainzCatalog.resolve(batch)`
- 191–219 `BrainzCatalog.radio(artistId, tags)`
- 221–228 `BrainzCatalog.Companion`
- 222 `BrainzCatalog.Companion.EMPTY`
- 223 `BrainzCatalog.Companion.BATCH`
- 224 `BrainzCatalog.Companion.instance`
- 225–227 `BrainzCatalog.Companion.get(context)`

### Referências prováveis

- [Brainz](#main-core-catalog-brainz) via `BRAINZ_METADATA · BrainzEntry · BrainzRadio · identify · identifyRelease · listenBrainzEntry · musicBrainzEntry · radioPath · radioResult · searchPath`
- [BrainzCache](#main-core-catalog-brainzcache) via `BrainzCache · CachedBrainz · DAY`
- [BrainzClient](#main-core-catalog-brainzclient) via `BrainzClient`
- [Catalog](#main-core-catalog-catalog) via `CatalogKey · entries`
- [CicadaExtensions](#main-logic-cicadaextensions) via `appPreferences`

**Referenciado por** [HomeFeed](#main-ui-compose-library-homefeed), [Stations](#main-ui-compose-library-stations)

<a id="main-core-catalog-brainzclient"></a>
## main/core/catalog/BrainzClient.kt

Executa consultas HTTP em série, calcula espera por cota e distingue ausência de dados de erros de verificação. O cliente distingue respostas ausentes e falhas de verificação. quotaDelay calcula a espera com base no saldo e na renovação da cota.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/core/catalog/BrainzClient.kt) · `194c69bf73d0`

- 17–20 `quotaDelay(resetInSeconds, remaining)`
- 22–96 `BrainzClient`
- 24 `BrainzClient.Music`
- 25 `BrainzClient.Listen`
- 27 `BrainzClient.Missing`
- 28 `BrainzClient.Verification`
- 29 `BrainzClient.limit`
- 30 `BrainzClient.serial`
- 32–95 `BrainzClient.get(path, allowed)`

### Referências prováveis

- [CatalogRepository](#main-core-catalog-catalogrepository) via `CatalogRepository`

**Referenciado por** [BrainzCatalog](#main-core-catalog-brainzcatalog), [ListenBrainz](#main-logic-utils-listenbrainz)

<a id="main-core-catalog-catalog"></a>
## main/core/catalog/Catalog.kt

Define chaves de artista e álbum, consultas e critérios de correspondência para imagens, gênero e biografia. canonical e matches comparam nomes. deezerArt escolhe a imagem, audioInfo extrai o texto e trustedImage filtra as URLs de imagem.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/core/catalog/Catalog.kt) · `8af753bd2572`

- 9 `ONLINE_METADATA`
- 11 `encode(s)`
- 13–25 `CatalogKey`
- 14 `CatalogKey.isArtist`
- 15–19 `CatalogKey.deezer`
- 20–24 `CatalogKey.audioDb`
- 27–39 `CatalogInfo`
- 41–43 `tag()`
- 45 `punctuation`
- 46–47 `canonical()`
- 49 `field(name)`
- 50–51 `matches(name, expected)`
- 53–56 `entries(key)`
- 58–68 `deezerMatch(response)`
- 70–77 `deezerArt(response)`
- 79–101 `audioInfo(response, language)`
- 103–108 `trustedImage(url)`

**Referenciado por** [Brainz](#main-core-catalog-brainz), [BrainzCatalog](#main-core-catalog-brainzcatalog), [CatalogRepository](#main-core-catalog-catalogrepository), [CatalogPresentation](#main-ui-compose-catalogpresentation), [CicadaApp](#main-ui-compose-cicadaapp)

**Testes relacionados** [BrainzTest](#test-core-catalog-brainztest), [CatalogTest](#test-core-catalog-catalogtest)

<a id="main-core-catalog-catalogrepository"></a>
## main/core/catalog/CatalogRepository.kt

Busca informações no Deezer e TheAudioDB, coordena downloads simultâneos e limpa o cache remoto. info fornece descrição e artwork recupera arte. Em repetição de requisições, confira cached, acquire e backOff antes de mexer no carregador Compose.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/core/catalog/CatalogRepository.kt) · `9e7ecae3139a`

- 25–168 `CatalogRepository`
- 27 `CatalogRepository.directory`
- 28 `CatalogRepository.locks`
- 29 `CatalogRepository.downloads`
- 30 `CatalogRepository.deezer`
- 31 `CatalogRepository.audioDb`
- 32 `CatalogRepository.cleanup`
- 33 `CatalogRepository.nextCleanup`
- 34 `CatalogRepository.enabled`
- 36–37 `CatalogRepository.info(key, language)`
- 39–43 `CatalogRepository.artwork(key)`
- 45–55 `CatalogRepository.json(url, host)`
- 57–89 `CatalogRepository.cached(url, host)`
- 91–125 `CatalogRepository.download(url, file, host)`
- 127–137 `CatalogRepository.trim(now)`
- 139–158 `CatalogRepository.Throttle`
- 140 `CatalogRepository.Throttle.lock`
- 141 `CatalogRepository.Throttle.next`
- 142 `CatalogRepository.Throttle.resume`
- 144–149 `CatalogRepository.Throttle.acquire()`
- 151–153 `CatalogRepository.Throttle.backOff(ms)`
- 155–157 `CatalogRepository.Throttle.defer(ms)`
- 160–167 `CatalogRepository.Companion`
- 161 `CatalogRepository.Companion.TTL`
- 162 `CatalogRepository.Companion.BUDGET`
- 163 `CatalogRepository.Companion.instance`
- 164–166 `CatalogRepository.Companion.get(context)`

### Referências prováveis

- [Catalog](#main-core-catalog-catalog) via `CatalogInfo · CatalogKey · ONLINE_METADATA · audioInfo · deezerArt`
- [CicadaExtensions](#main-logic-cicadaextensions) via `appPreferences`

**Referenciado por** [BrainzClient](#main-core-catalog-brainzclient), [CatalogPresentation](#main-ui-compose-catalogpresentation), [CoverLoader](#main-ui-compose-coverloader)

<a id="main-core-playback-audioquality"></a>
## main/core/playback/AudioQuality.kt

Traduz formato e propriedades do áudio em classificação de qualidade para a interface. qualityOf concentra a classificação. A extensão quality adapta o MediaItem, enquanto o selo compartilhado resolve a exibição.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/core/playback/AudioQuality.kt) · `d219c0b61155`

- 5 `losslessMimeTypes`
- 7 `Quality`
- 7 `Quality.LOSSLESS`
- 7 `Quality.ATMOS`
- 9–17 `qualityOf(mime, codec)`
- 19 `quality()`

**Referenciado por** [Recommendations](#main-core-recommendation-recommendations), [QualityBadge](#main-designsystem-components-badges-qualitybadge), [PlayerControls](#main-ui-compose-player-playercontrols)

**Testes relacionados** [CoverLoaderTest](#test-ui-compose-coverloadertest)

<a id="main-core-playback-autoqueue"></a>
## main/core/playback/AutoQueue.kt

Controla a sessão de rádio e escolhe a continuação da fila considerando faixas recentes, repetidas e a atual. RadioSession controla a geração da estação. continuation filtra a próxima sequência e AutoQueue.update trata a reposição junto ao serviço.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/core/playback/AutoQueue.kt) · `b87b3704ac0b`

- 14 `CONTINUE_QUEUE`
- 16–44 `RadioSession`
- 18 `RadioSession.active`
- 19–20 `RadioSession.pool`
- 21 `RadioSession.request`
- 22–23 `RadioSession.generation`
- 25–31 `RadioSession.reset()`
- 33–43 `RadioSession.start(scope, initial, enrich)`
- 46–58 `continuation(candidates, recent, limit, id)`
- 60–93 `AutoQueue`
- 61 `AutoQueue.pending`
- 63–92 `AutoQueue.update(player, prefs)`

### Referências prováveis

- [Recommendations](#main-core-recommendation-recommendations) via `Recommendations`

**Referenciado por** [PlaybackConnection](#main-core-playback-playbackconnection), [CicadaPlaybackService](#main-logic-cicadaplaybackservice), [Stations](#main-ui-compose-library-stations), [Queue](#main-ui-compose-player-queue)

**Testes relacionados** [AutoQueueTest](#test-core-playback-autoqueuetest)

<a id="main-core-playback-playbackconnection"></a>
## main/core/playback/PlaybackConnection.kt

Liga o ciclo de vida do app à sessão Media3 e publica o controlador ativo e seu estado. onStart conecta, onEvents publica mudanças e onStop libera a conexão. playFrom e playAll convergem em start, que redefine a lista no player. enqueueNext tem caminho próprio.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/core/playback/PlaybackConnection.kt) · `2dae4e677b30`

- 24–166 `PlaybackConnection`
- 34 `PlaybackConnection.app`
- 35 `PlaybackConnection.pending`
- 36 `PlaybackConnection.active`
- 37 `PlaybackConnection.snapshot`
- 38 `PlaybackConnection.state`
- 40–41 `PlaybackConnection.session`
- 43–59 `PlaybackConnection.listener`
- 61–86 `PlaybackConnection.onStart(owner)`
- 88–98 `PlaybackConnection.onStop(owner)`
- 100–102 `PlaybackConnection.onEvents(player, events)`
- 104–111 `PlaybackConnection.publish(player)`
- 113–115 `PlaybackConnection.togglePlayback()`
- 117–124 `PlaybackConnection.next()`
- 126 `PlaybackConnection.enqueueNext(items)`
- 128 `PlaybackConnection.enqueueLast(items)`
- 130–141 `PlaybackConnection.enqueue(items, next)`
- 143–145 `PlaybackConnection.playFrom(items, index, positionMs)`
- 147–149 `PlaybackConnection.playAll(items, shuffle)`
- 151–165 `PlaybackConnection.start(items, plan, positionMs)`

### Referências prováveis

- [AutoQueue](#main-core-playback-autoqueue) via `RadioSession`
- [PlaybackController](#main-core-playback-playbackcontroller) via `PlaybackState`
- [QueueStart](#main-core-playback-queuestart) via `QueueInsert · QueueStart`
- [CicadaExtensions](#main-logic-cicadaextensions) via `playOrPause`
- [CicadaPlaybackService](#main-logic-cicadaplaybackservice) via `CicadaPlaybackService`

**Referenciado por** [MainActivity](#main-ui-mainactivity)

<a id="main-core-playback-playbackcontroller"></a>
## main/core/playback/PlaybackController.kt

Expõe comandos de reprodução, pausa, avanço, início de lista e tocar a seguir para a interface. PlaybackState reúne o estado visível. Para mudar o efeito real de um comando, confira a implementação em PlaybackConnection.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/core/playback/PlaybackController.kt) · `064da2775236`

- 6–16 `PlaybackController`
- 8 `PlaybackController.state`
- 10 `PlaybackController.togglePlayback()`
- 11 `PlaybackController.next()`
- 12 `PlaybackController.playFrom(items, index, positionMs)`
- 13 `PlaybackController.playAll(items, shuffle)`
- 14 `PlaybackController.enqueueNext(items)`
- 15 `PlaybackController.enqueueLast(items)`
- 18–24 `PlaybackState`

**Referenciado por** [PlaybackConnection](#main-core-playback-playbackconnection), [MainActivity](#main-ui-mainactivity)

<a id="main-core-playback-queuestart"></a>
## main/core/playback/QueueStart.kt

Define índice inicial, embaralhamento e repetição conforme a origem do toque individual ou Play All. selection trata o índice escolhido e preserva os modos individuais. all decide o plano de reprodução integral e se a repetição deve ser reiniciada.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/core/playback/QueueStart.kt) · `c37d740eda73`

- 5–28 `QueueStart`
- 15–27 `QueueStart.Companion`
- 16–17 `QueueStart.Companion.selection(size, index)`
- 19–26 `QueueStart.Companion.all(size, shuffle, random)`
- 30–45 `QueueInsert`
- 32 `QueueInsert.None`
- 33 `QueueInsert.Replace`
- 34 `QueueInsert.InsertAt`
- 35 `QueueInsert.Append`
- 37–44 `QueueInsert.Companion`
- 38–43 `QueueInsert.Companion.plan(currentCount, currentIndex, items, next)`

**Referenciado por** [PlaybackConnection](#main-core-playback-playbackconnection)

**Testes relacionados** [QueueInsertTest](#test-core-playback-queueinserttest), [QueueStartTest](#test-core-playback-queuestarttest)

<a id="main-core-playback-queuestorage"></a>
## main/core/playback/QueueStorage.kt

Codifica e restaura a sequência da fila, inclusive repetições e formatos antigos. dump gera a representação persistida e parse restaura posições. Use QueueStorageTest para casos de colisão, repetição e compatibilidade.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/core/playback/QueueStorage.kt) · `517667dffde3`

- 3–26 `QueueStorage`
- 5–14 `QueueStorage.parse(values, order)`
- 16–25 `QueueStorage.dump(items)`

**Referenciado por** [LastPlayedManager](#main-logic-utils-lastplayedmanager)

**Testes relacionados** [QueueStorageTest](#test-core-playback-queuestoragetest)

<a id="main-core-playback-sessiondetails"></a>
## main/core/playback/SessionDetails.kt

Conecta letras e temporizador à sessão. Recebe comandos e atualiza o estado quando o controlador muda. attach e detach delimitam a sessão válida. query envia pedidos e os métodos refresh atualizam letras e tempo restante.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/core/playback/SessionDetails.kt) · `35b090fa492c`

- 21–94 `SessionDetails`
- 27 `SessionDetails.active`
- 28 `SessionDetails.timer`
- 29 `SessionDetails.lyrics`
- 30 `SessionDetails.picker`
- 32–36 `SessionDetails.attach(controller)`
- 38–43 `SessionDetails.detach()`
- 45–55 `SessionDetails.onCustomCommand(controller, command, args)`
- 57–60 `SessionDetails.refreshTimer()`
- 62–65 `SessionDetails.openTimer(show)`
- 67–76 `SessionDetails.refreshLyrics()`
- 78–93 `SessionDetails.query(action, consume)`

**Referenciado por** [PlayerHost](#main-ui-compose-player-playerhost)

<a id="main-core-recommendation-audioanalysis"></a>
## main/core/recommendation/AudioAnalysis.kt

Decodifica amostras de áudio local e estima ritmo e potência. Investigue aqui medições ausentes ou instáveis. RhythmProbe recebe amostras e produz Acoustics quando há sinal suficiente. analyzeAudio faz a leitura e entrega o resultado com a versão do áudio.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/core/recommendation/AudioAnalysis.kt) · `db34cef7d649`

- 21 `Acoustics`
- 23–80 `RhythmProbe`
- 26 `RhythmProbe.samplesPerFrame`
- 27 `RhythmProbe.onsets`
- 28 `RhythmProbe.samples`
- 29 `RhythmProbe.frames`
- 30 `RhythmProbe.previous`
- 31 `RhythmProbe.power`
- 32 `RhythmProbe.brightness`
- 33 `RhythmProbe.total`
- 34 `RhythmProbe.previousLevel`
- 35 `RhythmProbe.done`
- 37–51 `RhythmProbe.sample(value)`
- 53–79 `RhythmProbe.result(stamp)`
- 82 `intOr(key, default)`
- 84–99 `read(pcm, format)`
- 101–177 `analyzeAudio(context, item, stamp)`

**Referenciado por** [ListeningHistory](#main-core-recommendation-listeninghistory), [MusicProfile](#main-core-recommendation-musicprofile)

**Testes relacionados** [AudioAnalysisTest](#test-core-recommendation-audioanalysistest)

<a id="main-core-recommendation-listeninghistory"></a>
## main/core/recommendation/ListeningHistory.kt

Grava escutas, recupera o perfil e coordena análise acústica com progresso e identificação da versão do áudio. record persiste mudanças de escuta. snapshot recompõe o perfil, enquanto analyze usa audioStamp para decidir se o áudio precisa de nova leitura.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/core/recommendation/ListeningHistory.kt) · `b9fecff9e681`

- 22–172 `ListeningHistory`
- 25 `ListeningHistory.storage`
- 26 `ListeningHistory.scope`
- 27 `ListeningHistory.changes`
- 28 `ListeningHistory.revision`
- 29 `ListeningHistory.analysis`
- 30 `ListeningHistory.profile`
- 31 `ListeningHistory.last`
- 32 `ListeningHistory.start`
- 33 `ListeningHistory.features`
- 35–44 `ListeningHistory.db`
- 46–62 `ListeningHistory.record(listen)`
- 64–88 `ListeningHistory.importEvents(events)`
- 90–98 `ListeningHistory.snapshot()`
- 100–113 `ListeningHistory.loadProfile()`
- 115–128 `ListeningHistory.acoustics()`
- 130–163 `ListeningHistory.analyze(tracks, onProgress)`
- 165–171 `ListeningHistory.Companion`
- 166 `ListeningHistory.Companion.TAG`
- 167 `ListeningHistory.Companion.instance`
- 168–170 `ListeningHistory.Companion.get(context)`
- 174–179 `audioStamp()`

### Referências prováveis

- [AudioAnalysis](#main-core-recommendation-audioanalysis) via `Acoustics · analyzeAudio`
- [ListeningProfile](#main-core-recommendation-listeningprofile) via `Listen · ListeningProfile · Profile · localStart`
- [SymfoniumBackup](#main-core-recommendation-symfoniumbackup) via `events`

**Referenciado por** [Recommendations](#main-core-recommendation-recommendations), [PlayCounts](#main-logic-utils-playcounts), [SymfoniumImport](#main-ui-compose-symfoniumimport), [HomeFeed](#main-ui-compose-library-homefeed)

<a id="main-core-recommendation-listeningprofile"></a>
## main/core/recommendation/ListeningProfile.kt

Acumula tempo, pulos e escutas qualificadas por período. Evita contar a mesma sessão a cada atualização. threshold usa metade da duração ou 30 segundos, o menor valor. checkpoint aplica o avanço desde a amostra anterior e localStart define o dia.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/core/recommendation/ListeningProfile.kt) · `542fd2b7cabd`

- 6–19 `Listen`
- 15–18 `Listen.Companion`
- 16–17 `Listen.Companion.threshold(duration)`
- 21–27 `Usage`
- 29–36 `Period`
- 38–41 `Profile`
- 43–101 `ListeningProfile`
- 46–56 `ListeningProfile.Totals`
- 47 `ListeningProfile.Totals.millis`
- 48 `ListeningProfile.Totals.plays`
- 49 `ListeningProfile.Totals.tracks`
- 50 `ListeningProfile.Totals.days`
- 51 `ListeningProfile.Totals.cached`
- 53–55 `ListeningProfile.Totals.snapshot(key)`
- 58 `ListeningProfile.periods`
- 59 `ListeningProfile.usage`
- 60 `ListeningProfile.cached`
- 62–75 `ListeningProfile.add(track, day, latest, plays, skips, millis, morning, night)`
- 77–86 `ListeningProfile.addPeriod(key, id, day, count, listened)`
- 88–94 `ListeningProfile.checkpoint(listen, previous, day, hour)`
- 96–100 `ListeningProfile.snapshot()`
- 103–106 `localStart(zone)`

**Referenciado por** [ListeningHistory](#main-core-recommendation-listeninghistory), [MusicSelector](#main-core-recommendation-musicselector), [Recommendations](#main-core-recommendation-recommendations), [SymfoniumBackup](#main-core-recommendation-symfoniumbackup), [PlayCounts](#main-logic-utils-playcounts)

**Testes relacionados** [ListeningProfileTest](#test-core-recommendation-listeningprofiletest), [MusicSelectorTest](#test-core-recommendation-musicselectortest)

<a id="main-core-recommendation-musicprofile"></a>
## main/core/recommendation/MusicProfile.kt

Define faixa, mix e categorias de humor. Combina tags e características acústicas para classificar músicas. classify transforma sinais em um conjunto de categorias. has verifica a presença de uma categoria usada pelo seletor.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/core/recommendation/MusicProfile.kt) · `65dd2acb170d`

- 5–7 `Mix`
- 6 `Mix.ROTATION`
- 6 `Mix.FAVORITES`
- 6 `Mix.NEW_MUSIC`
- 6 `Mix.DISCOVERY`
- 6 `Mix.DEEP_CUTS`
- 6 `Mix.CHILL`
- 6 `Mix.ENERGY`
- 6 `Mix.THROWBACK`
- 6 `Mix.MORNING`
- 6 `Mix.LATE_NIGHT`
- 9–46 `Mood`
- 11 `Mood.CHILL`
- 12 `Mood.FOCUS`
- 13 `Mood.ENERGY`
- 14 `Mood.SLEEP`
- 15 `Mood.SAD`
- 16 `Mood.HAPPY`
- 17 `Mood.ROMANCE`
- 18 `Mood.LATE_NIGHT`
- 19 `Mood.WORKOUT`
- 20 `Mood.RELAX`
- 22 `Mood.bit`
- 24–45 `Mood.Companion`
- 25–27 `Mood.Companion.byTag`
- 29–44 `Mood.Companion.classify(genres, tags, embedded, bpm, audio)`
- 48 `noBrainz`
- 50–63 `Song`
- 62 `Song.has(mood)`

### Referências prováveis

- [Brainz](#main-core-catalog-brainz) via `BrainzEntry`
- [AudioAnalysis](#main-core-recommendation-audioanalysis) via `Acoustics`

**Referenciado por** [MusicSelector](#main-core-recommendation-musicselector), [Recommendations](#main-core-recommendation-recommendations), [SmartPlaylists](#main-core-recommendation-smartplaylists), [Discovery](#main-ui-compose-library-discovery), [PersonalMixes](#main-ui-compose-library-personalmixes), [SmartPlaylistsPage](#main-ui-compose-library-smartplaylistspage), [Stations](#main-ui-compose-library-stations)

**Testes relacionados** [AudioAnalysisTest](#test-core-recommendation-audioanalysistest), [MusicSelectorTest](#test-core-recommendation-musicselectortest), [PersonalMixesTest](#test-ui-compose-library-personalmixestest)

<a id="main-core-recommendation-musicselector"></a>
## main/core/recommendation/MusicSelector.kt

Pontua e ordena candidatas para o feed, playlists inteligentes e músicas relacionadas. preference e jitter influenciam a pontuação. spaced distribui resultados e personalStation organiza a sequência. Separe filtros de playlist da seleção do feed.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/core/recommendation/MusicSelector.kt) · `9c5b08ced99a`

- 7 `DAY`
- 8 `STATION`
- 9 `MIX`
- 11–30 `Selection`
- 13–16 `Selection.Candidate`
- 14–15 `Selection.Candidate.compareTo(other)`
- 18 `Selection.best`
- 20–27 `Selection.add(song, score)`
- 29 `Selection.ordered()`
- 32–56 `spaced(limit, previous)`
- 58–63 `stationPattern`
- 65–80 `personalStation(mixes, fallback)`
- 82–252 `MusicSelector`
- 91 `MusicSelector.unheard`
- 92 `MusicSelector.familiar`
- 93 `MusicSelector.favoredGenres`
- 104–110 `MusicSelector.jitter(song)`
- 112–121 `MusicSelector.preference(song, usage)`
- 123–133 `MusicSelector.consider(rule, song, usage, score)`
- 135–145 `MusicSelector.playlist(filter)`
- 147–155 `MusicSelector.Feed`
- 157–218 `MusicSelector.feed(checkActive)`
- 220–251 `MusicSelector.related(seeds, remote, exclude, station, genre)`

### Referências prováveis

- [Brainz](#main-core-catalog-brainz) via `BrainzRadio`
- [ListeningProfile](#main-core-recommendation-listeningprofile) via `Usage`
- [MusicProfile](#main-core-recommendation-musicprofile) via `Mix · Mood · Song`
- [SmartPlaylists](#main-core-recommendation-smartplaylists) via `SmartPlaylist · SmartRule`

**Referenciado por** [Recommendations](#main-core-recommendation-recommendations)

**Testes relacionados** [MusicSelectorTest](#test-core-recommendation-musicselectortest)

<a id="main-core-recommendation-recommendations"></a>
## main/core/recommendation/Recommendations.kt

Monta o catálogo de recomendações e converte os resultados em faixas, estações e rankings do Replay. build reúne os dados usados pelo seletor. replay agrega o período, station aceita uma ou várias sementes e genre limita por gênero.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/core/recommendation/Recommendations.kt) · `959f6136cbec`

- 16 `ReplayAlbum`
- 18–28 `Replay`
- 30–106 `Catalog`
- 39 `Catalog.songs`
- 55–76 `Catalog.project(item, labels)`
- 78–105 `Catalog.replay(period)`
- 108–197 `Recommendations`
- 114 `Recommendations.media()`
- 115 `Recommendations.media()`
- 117 `Recommendations.yours`
- 118 `Recommendations.discovery`
- 119 `Recommendations.suggestions`
- 120 `Recommendations.mixes`
- 121 `Recommendations.moods`
- 122 `Recommendations.decades`
- 123 `Recommendations.genres`
- 124 `Recommendations.smart`
- 126 `Recommendations.playlist(filter)`
- 128 `Recommendations.seeds()`
- 130 `Recommendations.related(seeds)`
- 132–133 `Recommendations.station(seed, remote, exclude)`
- 135–136 `Recommendations.station(seeds, remote, exclude)`
- 138–140 `Recommendations.genre(name, remote)`
- 142–196 `Recommendations.Companion`
- 143–145 `Recommendations.Companion.Empty`
- 147–148 `Recommendations.Companion.current`
- 150–195 `Recommendations.Companion.build(context, tracks, favoriteIds, remotePicks, entries, tracksById, counts)`

### Referências prováveis

- [Brainz](#main-core-catalog-brainz) via `BrainzEntry · BrainzRadio`
- [AudioQuality](#main-core-playback-audioquality) via `Quality · quality`
- [ListeningHistory](#main-core-recommendation-listeninghistory) via `ListeningHistory · audioStamp`
- [ListeningProfile](#main-core-recommendation-listeningprofile) via `Period · Usage`
- [MusicProfile](#main-core-recommendation-musicprofile) via `Mood · Song · noBrainz`
- [MusicSelector](#main-core-recommendation-musicselector) via `MusicSelector`
- [SmartPlaylists](#main-core-recommendation-smartplaylists) via `SmartPlaylist`
- [SymfoniumBackup](#main-core-recommendation-symfoniumbackup) via `UNLOGGED_SKIPS`
- [PlayCounts](#main-logic-utils-playcounts) via `PlayCounts`

**Referenciado por** [AutoQueue](#main-core-playback-autoqueue), [Discovery](#main-ui-compose-library-discovery), [HomeFeed](#main-ui-compose-library-homefeed), [RelatedMusic](#main-ui-compose-library-relatedmusic), [ReplayPage](#main-ui-compose-library-replaypage), [SmartPlaylistsPage](#main-ui-compose-library-smartplaylistspage), [Stations](#main-ui-compose-library-stations)

<a id="main-core-recommendation-smartplaylists"></a>
## main/core/recommendation/SmartPlaylists.kt

Normaliza, salva e exclui regras de playlists inteligentes em JSON. A seleção de faixas fica em MusicSelector. SmartPlaylist descreve critérios e limite. normalized e read tratam a entrada, enquanto SmartPlaylists mantém as regras observáveis e persistidas.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/core/recommendation/SmartPlaylists.kt) · `e5b07fac0ded`

- 10 `SmartRule`
- 10 `SmartRule.NEVER_PLAYED`
- 10 `SmartRule.MOST_PLAYED`
- 10 `SmartRule.RECENTLY_ADDED`
- 10 `SmartRule.REDISCOVER`
- 10 `SmartRule.FAVORITES`
- 10 `SmartRule.LOSSLESS`
- 12–50 `SmartPlaylist`
- 20–24 `SmartPlaylist.normalized()`
- 26–27 `SmartPlaylist.toJson()`
- 29–49 `SmartPlaylist.Companion`
- 30–48 `SmartPlaylist.Companion.read(json)`
- 52–80 `SmartPlaylists`
- 54 `SmartPlaylists.prefs`
- 55 `SmartPlaylists.saved`
- 56 `SmartPlaylists.rules`
- 58–63 `SmartPlaylists.save(playlist)`
- 65–66 `SmartPlaylists.delete(name)`
- 68–72 `SmartPlaylists.update(value)`
- 74–79 `SmartPlaylists.Companion`
- 75 `SmartPlaylists.Companion.instance`
- 76–78 `SmartPlaylists.Companion.get(context)`

### Referências prováveis

- [MusicProfile](#main-core-recommendation-musicprofile) via `Mood`

**Referenciado por** [MusicSelector](#main-core-recommendation-musicselector), [Recommendations](#main-core-recommendation-recommendations), [SmartPlaylistsPage](#main-ui-compose-library-smartplaylistspage)

**Testes relacionados** [MusicSelectorTest](#test-core-recommendation-musicselectortest)

<a id="main-core-recommendation-symfoniumbackup"></a>
## main/core/recommendation/SymfoniumBackup.kt

Lê apenas user_data.json no arquivo Symfonium, associa itens locais e separa histórico e totais. matchSymfonium ignora conflitos de identificação.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/core/recommendation/SymfoniumBackup.kt) · `b6a6969e8314`

- 13 `ImportPart`
- 13 `ImportPart.SONGS`
- 13 `ImportPart.ALBUMS`
- 13 `ImportPart.ARTISTS`
- 13 `ImportPart.PLAYS`
- 13 `ImportPart.SKIPS`
- 13 `ImportPart.HISTORY`
- 13 `ImportPart.RESUME`
- 15–17 `ImportedTrack`
- 19–33 `SymfoniumBackup`
- 24–32 `SymfoniumBackup.size(part)`
- 35 `ProtectedBackup`
- 37–65 `readSymfonium(input)`
- 67–69 `pathKey()`
- 71–72 `artistKey()`
- 74 `albumKey()`
- 76–82 `time(field)`
- 84–87 `rows(key, block)`
- 89–161 `matchSymfonium(providers, files, albumKeys, artistNames)`
- 163 `UNLOGGED_SKIPS`
- 165–167 `mergedPlays(current, previous, incoming)`
- 169–172 `events(parts)`

### Referências prováveis

- [ListeningProfile](#main-core-recommendation-listeningprofile) via `Listen`

**Referenciado por** [ListeningHistory](#main-core-recommendation-listeninghistory), [Recommendations](#main-core-recommendation-recommendations), [SymfoniumImport](#main-ui-compose-symfoniumimport)

**Testes relacionados** [SymfoniumBackupTest](#test-core-recommendation-symfoniumbackuptest)

<a id="main-designsystem-components-artwork-artwork"></a>
## main/designsystem/components/artwork/Artwork.kt

Resolve a origem visual da capa e desenha imagens e recursos Android com o provedor da tela. LocalArtworkResolver permite que o app forneça o modelo de imagem. drawablePainter adapta o recurso Android ao desenho Compose.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/components/artwork/Artwork.kt) · `f268cafff6d7`

- 21–22 `LocalArtworkResolver`
- 24–39 `drawablePainter(id)`
- 41–70 `Artwork(model, modifier, description, fallback, colorFilter)`

**Referenciado por** [GridCard](#main-designsystem-components-cards-gridcard), [PortraitCards](#main-designsystem-components-cards-portraitcards), [CicadaMenu](#main-designsystem-components-menus-cicadamenu), [MediaRow](#main-designsystem-components-rows-mediarow), [CicadaApp](#main-ui-compose-cicadaapp), [PlaylistEditor](#main-ui-compose-playlisteditor), [Settings](#main-ui-compose-settings), [ArtistPage](#main-ui-compose-library-artistpage), [BrowseCategories](#main-ui-compose-library-browsecategories), [Details](#main-ui-compose-library-details), [Discovery](#main-ui-compose-library-discovery), [HomeCards](#main-ui-compose-library-homecards), [PlaylistArtwork](#main-ui-compose-library-playlistartwork), [ReplayPage](#main-ui-compose-library-replaypage), [FullPlayer](#main-ui-compose-player-fullplayer), [PlayerHost](#main-ui-compose-player-playerhost), [Queue](#main-ui-compose-player-queue)

**Prévia** [CicadaGalleryActivity](#debug-gallery-cicadagalleryactivity)

<a id="main-designsystem-components-badges-qualitybadge"></a>
## main/designsystem/components/badges/QualityBadge.kt

Mostra o selo de qualidade e determina a qualidade comum a um conjunto de faixas. Para um álbum, confira commonQuality antes de alterar o texto do selo. Para uma faixa, confira primeiro AudioQuality.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/components/badges/QualityBadge.kt) · `69f9c641b71a`

- 20–23 `commonQuality(tracks)`
- 25–36 `QualityBadge(quality, tint)`

### Referências prováveis

- [AudioQuality](#main-core-playback-audioquality) via `Quality · quality`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`

**Referenciado por** [Details](#main-ui-compose-library-details), [PlayerControls](#main-ui-compose-player-playercontrols)

<a id="main-designsystem-components-buttons-musicbuttons"></a>
## main/designsystem/components/buttons/MusicButtons.kt

Oferece botões de ícone e texto e o par Play e Shuffle com aparência e toque compartilhados. MusicIconButton e MusicTextButton fornecem os controles isolados. PlayActions coordena aparência e ações do par de reprodução.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/components/buttons/MusicButtons.kt) · `a2efe007f613`

- 24–39 `MusicIconButton(icon, label, modifier, diameter, glyph, tint, background, onClick)`
- 41–48 `MusicTextButton(label, modifier, bold, onClick)`
- 50–73 `PlayActions(enabled, modifier, play)`

### Referências prováveis

- [Colors](#main-designsystem-foundation-colors) via `CicadaColors`
- [Controls](#main-designsystem-foundation-controls) via `ControlSize`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [ControlMotion](#main-designsystem-motion-controlmotion) via `ControlMotion`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`

**Referenciado por** [MediaRow](#main-designsystem-components-rows-mediarow), [DetailHeader](#main-designsystem-layouts-detailheader), [CatalogPresentation](#main-ui-compose-catalogpresentation), [CicadaApp](#main-ui-compose-cicadaapp), [PlaylistEditor](#main-ui-compose-playlisteditor), [SymfoniumImport](#main-ui-compose-symfoniumimport), [ArtistPage](#main-ui-compose-library-artistpage), [Browse](#main-ui-compose-library-browse), [Collection](#main-ui-compose-library-collection), [Details](#main-ui-compose-library-details), [Discovery](#main-ui-compose-library-discovery), [Home](#main-ui-compose-library-home), [HomeCards](#main-ui-compose-library-homecards), [LibraryHost](#main-ui-compose-library-libraryhost), [Search](#main-ui-compose-library-search), [SmartPlaylistsPage](#main-ui-compose-library-smartplaylistspage), [PlayerHost](#main-ui-compose-player-playerhost), [SleepTimer](#main-ui-compose-player-sleeptimer)

**Prévia** [CicadaGalleryActivity](#debug-gallery-cicadagalleryactivity)

<a id="main-designsystem-components-buttons-musicswitch"></a>
## main/designsystem/components/buttons/MusicSwitch.kt

Desenha o interruptor e anima o preenchimento e a posição do seletor conforme o estado. O chamador mantém o valor ligado ou desligado. Consulte Controls para geometria do trilho e do polegar.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/components/buttons/MusicSwitch.kt) · `77b908628cb7`

- 16–26 `MusicSwitch(checked)`

### Referências prováveis

- [Controls](#main-designsystem-foundation-controls) via `ControlSize`
- [ControlMotion](#main-designsystem-motion-controlmotion) via `ControlMotion`

**Referenciado por** [Preferences](#main-designsystem-components-preferences-preferences), [SymfoniumImport](#main-ui-compose-symfoniumimport)

**Prévia** [CicadaGalleryActivity](#debug-gallery-cicadagalleryactivity)

<a id="main-designsystem-components-cards-gridcard"></a>
## main/designsystem/components/cards/GridCard.kt

Monta a capa de grade e as legendas de título e artista. Ajuste aqui a apresentação dos cartões comuns. GridCoverShape define contorno, CardLabelStyle seleciona a legenda e ArtistCaption trata o caso de artista.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/components/cards/GridCard.kt) · `cc77521ce8a9`

- 21 `GridCoverShape`
- 22 `CardLabelStyle`
- 24–41 `GridCard(title, subtitle, artwork, modifier, fallback, favorite, artist, shelf)`
- 43–54 `CardCaption(title, subtitle, favorite)`
- 56–65 `ArtistCaption(name, favorite)`

### Referências prováveis

- [Artwork](#main-designsystem-components-artwork-artwork) via `Artwork`
- [Colors](#main-designsystem-foundation-colors) via `CicadaColors`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`

**Referenciado por** [PortraitCards](#main-designsystem-components-cards-portraitcards), [MediaRow](#main-designsystem-components-rows-mediarow), [Discovery](#main-ui-compose-library-discovery), [HomeCards](#main-ui-compose-library-homecards), [HomeShelves](#main-ui-compose-library-homeshelves), [MediaRows](#main-ui-compose-library-mediarows), [ReplayPage](#main-ui-compose-library-replaypage)

**Prévia** [CicadaGalleryActivity](#debug-gallery-cicadagalleryactivity)

<a id="main-designsystem-components-cards-portraitcards"></a>
## main/designsystem/components/cards/PortraitCards.kt

Desenha cartões verticais de álbuns e mixes, incluindo tipografia sobre a arte e formato da capa. AlbumPortrait organiza imagem e Caption. MixPortrait divide a chamada em linhas com MixLine para compor a arte tipográfica.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/components/cards/PortraitCards.kt) · `23e823ba4f15`

- 29 `PortraitShape`
- 31–53 `AlbumPortrait(artwork, width, title, artist, year)`
- 55–58 `Caption(text, alpha, lines)`
- 60–86 `MixPortrait(width, title, base, artwork, artists, onClick)`
- 88–92 `MixLine(text, size, weight)`

### Referências prováveis

- [Artwork](#main-designsystem-components-artwork-artwork) via `Artwork`
- [GridCard](#main-designsystem-components-cards-gridcard) via `CardLabelStyle`
- [Blur](#main-designsystem-effects-blur) via `coverBlur`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`

**Referenciado por** [PersonalMixes](#main-ui-compose-library-personalmixes), [ReplayPage](#main-ui-compose-library-replaypage)

**Prévia** [CicadaGalleryActivity](#debug-gallery-cicadagalleryactivity)

<a id="main-designsystem-components-dialogs-cicadadialog"></a>
## main/designsystem/components/dialogs/CicadaDialog.kt

Centraliza o contêiner de diálogo Compose usado para conteúdo modal. O chamador fornece o conteúdo e trata o fechamento. Confira o uso em SmartPlaylistsPage antes de mudar um comportamento compartilhado.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/components/dialogs/CicadaDialog.kt) · `a12e786fe228`

- 31–88 `CicadaDialog(onDismissRequest, title, confirmButton, dismissButton, text)`

### Referências prováveis

- [Colors](#main-designsystem-foundation-colors) via `CicadaColors`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`

**Referenciado por** [Details](#main-ui-compose-library-details), [SmartPlaylistsPage](#main-ui-compose-library-smartplaylistspage)

**Prévia** [CicadaGalleryActivity](#debug-gallery-cicadagalleryactivity)

<a id="main-designsystem-components-indicators-emptystate"></a>
## main/designsystem/components/indicators/EmptyState.kt

Apresenta a mensagem de estado vazio para páginas sem resultados ou conteúdo. MusicEmpty recebe o conteúdo da tela. Para decidir se faltam dados ou se a lista terminou de carregar, siga o estado da tela chamadora.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/components/indicators/EmptyState.kt) · `81e54ca1e916`

- 14–28 `MusicEmpty(icon, title, modifier, message, action)`

### Referências prováveis

- [Typography](#main-designsystem-foundation-typography) via `musicTypography`

**Referenciado por** [CicadaApp](#main-ui-compose-cicadaapp), [Collection](#main-ui-compose-library-collection), [Details](#main-ui-compose-library-details), [Discovery](#main-ui-compose-library-discovery), [Home](#main-ui-compose-library-home), [ReplayPage](#main-ui-compose-library-replaypage)

<a id="main-designsystem-components-indicators-playbackindicator"></a>
## main/designsystem/components/indicators/PlaybackIndicator.kt

Anima as barras da faixa ativa e expõe o estado de reprodução à acessibilidade. LocalPlaybackActive informa se a reprodução está ativa. O componente calcula o movimento local das barras sem controlar o áudio.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/components/indicators/PlaybackIndicator.kt) · `c99d2451949c`

- 17 `LocalPlaybackActive`
- 19–39 `PlaybackIndicator(modifier, tint)`

### Referências prováveis

- [ControlMotion](#main-designsystem-motion-controlmotion) via `ControlMotion`

**Referenciado por** [MediaRow](#main-designsystem-components-rows-mediarow), [FullPlayer](#main-ui-compose-player-fullplayer), [PlayerHost](#main-ui-compose-player-playerhost), [Queue](#main-ui-compose-player-queue)

<a id="main-designsystem-components-inputs-musicfield"></a>
## main/designsystem/components/inputs/MusicField.kt

Estiliza o campo de texto, com contorno, cores de foco e conteúdo secundário. A tela controla o valor, a alteração de texto e o foco solicitado. O componente resolve o desenho do estado atual.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/components/inputs/MusicField.kt) · `d4947ea8b4ec`

- 34–68 `MusicField(value, onValueChange, hint, modifier, search, onFocus, onSubmit)`

### Referências prováveis

- [Colors](#main-designsystem-foundation-colors) via `CicadaColors`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`

**Referenciado por** [ListenBrainzSettings](#main-ui-compose-listenbrainzsettings), [PlaylistEditor](#main-ui-compose-playlisteditor), [Settings](#main-ui-compose-settings), [TagSettings](#main-ui-compose-tagsettings), [Browse](#main-ui-compose-library-browse), [Search](#main-ui-compose-library-search), [SmartPlaylistsPage](#main-ui-compose-library-smartplaylistspage)

**Prévia** [CicadaGalleryActivity](#debug-gallery-cicadagalleryactivity)

<a id="main-designsystem-components-inputs-segmentedpicker"></a>
## main/designsystem/components/inputs/SegmentedPicker.kt

Mede o maior rótulo e distribui os filtros segmentados em colunas conforme largura e fonte. segmentColumns calcula quantas opções cabem. SegmentedPicker mede os textos e indica a opção ativa com o estilo do controle.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/components/inputs/SegmentedPicker.kt) · `cb4c5d2042f3`

- 25–58 `SegmentedPicker(labels, selected, select)`
- 60–65 `segmentColumns(count, cell, width)`

### Referências prováveis

- [Colors](#main-designsystem-foundation-colors) via `CicadaColors`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [ControlMotion](#main-designsystem-motion-controlmotion) via `ControlMotion`

**Referenciado por** [PlaylistEditor](#main-ui-compose-playlisteditor), [Search](#main-ui-compose-library-search)

**Testes relacionados** [DesignSystemTest](#test-designsystem-designsystemtest)

**Prévia** [CicadaGalleryActivity](#debug-gallery-cicadagalleryactivity)

<a id="main-designsystem-components-menus-cicadamenu"></a>
## main/designsystem/components/menus/CicadaMenu.kt

Define a superfície do popup, prévia, ação, marca de seleção e tempo de saída. A tela fornece as ações. MenuPreview separa a prévia do corpo. MenuAction aplica musicTap e decide se desenha a divisória com showDivider.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/components/menus/CicadaMenu.kt) · `98b2050d4909`

- 30 `MenuExitMillis`
- 32–52 `CicadaMenu(expanded, onDismissRequest, inset, content)`
- 54–66 `MenuPreview(art, label, subtitle)`
- 68–71 `MenuGroupDivider()`
- 73–109 `MenuAction(text, onClick, enabled, icon, checked, showDivider, destructive)`
- 111–138 `MenuExpandHeader(label, expanded, icon, onClick, showDivider)`
- 140–175 `MenuSortChoice(label, selected, ascending, showDivider, onClick)`

### Referências prováveis

- [Artwork](#main-designsystem-components-artwork-artwork) via `Artwork`
- [Colors](#main-designsystem-foundation-colors) via `CicadaColors`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`

**Referenciado por** [PlaylistEditor](#main-ui-compose-playlisteditor), [Settings](#main-ui-compose-settings), [TrackMenu](#main-ui-compose-trackmenu), [AlbumMenu](#main-ui-compose-library-albummenu), [ArtistPage](#main-ui-compose-library-artistpage), [Browse](#main-ui-compose-library-browse), [Collection](#main-ui-compose-library-collection), [LibraryHost](#main-ui-compose-library-libraryhost), [MediaRows](#main-ui-compose-library-mediarows), [PlaylistArtwork](#main-ui-compose-library-playlistartwork), [PlaylistFavorites](#main-ui-compose-library-playlistfavorites), [SmartPlaylistsPage](#main-ui-compose-library-smartplaylistspage)

**Prévia** [CicadaGalleryActivity](#debug-gallery-cicadagalleryactivity)

<a id="main-designsystem-components-player-playercomponents"></a>
## main/designsystem/components/player/PlayerComponents.kt

Desenha botões do player, alternância da fila e controle deslizante reutilizado pelos controles de áudio. PlayerButton trata pressão e cor, QueueToggle representa modos da fila e PlayerSlider desenha o valor recebido do player.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/components/player/PlayerComponents.kt) · `d7e237879618`

- 39 `playerPrimary`
- 40 `playerSecondary`
- 42–72 `PlayerButton(icon, description, iconSize, modifier, tint, checked, enabled, circle, highlight, onLongClick, onClick)`
- 74–90 `QueueToggle(modifier, icon, description, checked, enabled, onToggle)`
- 92–130 `PlayerSlider(value, maximum, description, onChange, onFinished, modifier, enabled)`

### Referências prováveis

- [Controls](#main-designsystem-foundation-controls) via `ControlSize`
- [Haptics](#main-designsystem-interaction-haptics) via `HapticCue · rememberHaptic`
- [PlayerMotion](#main-designsystem-motion-playermotion) via `PlayerMotion`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`

**Referenciado por** [FullPlayer](#main-ui-compose-player-fullplayer), [LyricRendering](#main-ui-compose-player-lyricrendering), [Lyrics](#main-ui-compose-player-lyrics), [PlayerButtons](#main-ui-compose-player-playerbuttons), [PlayerControls](#main-ui-compose-player-playercontrols), [PlayerHost](#main-ui-compose-player-playerhost), [Queue](#main-ui-compose-player-queue)

**Prévia** [CicadaGalleryActivity](#debug-gallery-cicadagalleryactivity)

<a id="main-designsystem-components-player-playerlayout"></a>
## main/designsystem/components/player/PlayerLayout.kt

Calcula dimensões e folgas do miniplayer para altura disponível, escala de fonte e áreas reservadas. miniClearance calcula a reserva de espaço. transportTarget e transportGlyph separam alvo e ícone. verseSize ajusta a letra.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/components/player/PlayerLayout.kt) · `04a0b91ed44d`

- 6–36 `PlayerLayout`
- 8 `PlayerLayout.SHORT_HEIGHT_DP`
- 9 `PlayerLayout.compactHeight`
- 10 `PlayerLayout.COMPACT_FONT_SCALE`
- 11 `PlayerLayout.inset(compact)`
- 12 `PlayerLayout.miniHeight(short)`
- 13 `PlayerLayout.miniClearance(short)`
- 14 `PlayerLayout.miniCover(short)`
- 15 `PlayerLayout.miniGap`
- 16 `PlayerLayout.miniMargin`
- 17 `PlayerLayout.miniMaxWidth`
- 18 `PlayerLayout.miniRadius`
- 19 `PlayerLayout.miniCoverRadius`
- 20 `PlayerLayout.coverRadius`
- 21 `PlayerLayout.headerCoverRadius`
- 22 `PlayerLayout.coverShadow`
- 23 `PlayerLayout.headerCoverShadow`
- 24 `PlayerLayout.maxCover`
- 26 `PlayerLayout.transportHeight(compact)`
- 27 `PlayerLayout.transportGlyph(compact)`
- 28 `PlayerLayout.transportTarget(compact)`
- 30–35 `PlayerLayout.verseSize(timed, background, heightDp, widthDp)`

**Referenciado por** [PlayerEffects](#main-designsystem-effects-playereffects), [FullPlayer](#main-ui-compose-player-fullplayer), [LyricRendering](#main-ui-compose-player-lyricrendering), [Lyrics](#main-ui-compose-player-lyrics), [PlayerButtons](#main-ui-compose-player-playerbuttons), [PlayerHost](#main-ui-compose-player-playerhost), [Queue](#main-ui-compose-player-queue)

<a id="main-designsystem-components-preferences-preferences"></a>
## main/designsystem/components/preferences/Preferences.kt

Agrupa linhas de preferência, interruptores e sliders. Os valores e eventos vêm da tela de ajustes. PreferenceGroup organiza o bloco. SwitchRow e PreferenceSlider repassam mudanças ao chamador, que decide a persistência.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/components/preferences/Preferences.kt) · `5d7d319c826b`

- 32–75 `PreferenceRow(title, modifier, summary, icon, onClick, onLongClick, trailing)`
- 77–86 `SwitchRow(title, summary, checked, change)`
- 88–123 `PreferenceSlider(label, changing, maximum, change, finish)`
- 125–130 `PreferenceGroup(content)`

### Referências prováveis

- [MusicSwitch](#main-designsystem-components-buttons-musicswitch) via `MusicSwitch`
- [Sections](#main-designsystem-components-rows-sections) via `Disclosure`
- [Colors](#main-designsystem-foundation-colors) via `CicadaColors`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [LibraryLayout](#main-designsystem-layouts-librarylayout) via `PageMargin`
- [ControlMotion](#main-designsystem-motion-controlmotion) via `MusicEase`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`

**Referenciado por** [ListenBrainzSettings](#main-ui-compose-listenbrainzsettings), [Settings](#main-ui-compose-settings), [SymfoniumImport](#main-ui-compose-symfoniumimport), [TagSettings](#main-ui-compose-tagsettings), [SmartPlaylistsPage](#main-ui-compose-library-smartplaylistspage)

<a id="main-designsystem-components-rows-mediarow"></a>
## main/designsystem/components/rows/MediaRow.kt

Posiciona capa, textos, seleção e ações da linha de mídia conforme a variante de lista ou artista. A presença de número ou capa muda o recuo da divisória. Em edição, o estado marcado muda a semântica e o gesto disponível.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/components/rows/MediaRow.kt) · `260d2e038533`

- 33 `TrackNumberWidth`
- 34 `ArtworkGap`
- 36–137 `MediaRow(title, subtitle, artwork, layout, onClick, onMore, onSelect, playlist, track, editing, checked, favorite, current, anchor, number, fallback, showDivider, artist, shelf, moreMenu)`

### Referências prováveis

- [Artwork](#main-designsystem-components-artwork-artwork) via `Artwork`
- [MusicButtons](#main-designsystem-components-buttons-musicbuttons) via `MusicIconButton`
- [GridCard](#main-designsystem-components-cards-gridcard) via `GridCard`
- [PlaybackIndicator](#main-designsystem-components-indicators-playbackindicator) via `PlaybackIndicator`
- [Sections](#main-designsystem-components-rows-sections) via `Disclosure · ListDivider`
- [Selection](#main-designsystem-components-rows-selection) via `SelectionMark · SelectionStyle`
- [Colors](#main-designsystem-foundation-colors) via `CicadaColors`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [LibraryLayout](#main-designsystem-layouts-librarylayout) via `Layout · PageMargin`
- [ControlMotion](#main-designsystem-motion-controlmotion) via `ControlMotion`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`

**Referenciado por** [MediaRows](#main-ui-compose-library-mediarows)

**Prévia** [CicadaGalleryActivity](#debug-gallery-cicadagalleryactivity)

<a id="main-designsystem-components-rows-sections"></a>
## main/designsystem/components/rows/Sections.kt

Fornece títulos de seção e prateleira, divisórias de lista e indicador de navegação para detalhes. Use ListDivider para recuos na lista e ShelfHeading para títulos de prateleira. O menu possui divisórias próprias.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/components/rows/Sections.kt) · `3f5e0b3eee85`

- 17–21 `Section(title, top, inset)`
- 23–26 `DividerLine(modifier)`
- 28–32 `ListDivider(leading)`
- 34–44 `ShelfHeading(title, onAction)`
- 46–50 `Disclosure()`

### Referências prováveis

- [Colors](#main-designsystem-foundation-colors) via `CicadaColors`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [LibraryLayout](#main-designsystem-layouts-librarylayout) via `PageMargin`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`

**Referenciado por** [Preferences](#main-designsystem-components-preferences-preferences), [MediaRow](#main-designsystem-components-rows-mediarow), [DetailHeader](#main-designsystem-layouts-detailheader), [PlaylistEditor](#main-ui-compose-playlisteditor), [ArtistPage](#main-ui-compose-library-artistpage), [Browse](#main-ui-compose-library-browse), [Collection](#main-ui-compose-library-collection), [Details](#main-ui-compose-library-details), [Discovery](#main-ui-compose-library-discovery), [Home](#main-ui-compose-library-home), [HomeShelves](#main-ui-compose-library-homeshelves), [ReplayPage](#main-ui-compose-library-replaypage), [Search](#main-ui-compose-library-search), [SmartPlaylistsPage](#main-ui-compose-library-smartplaylistspage), [SongSelection](#main-ui-compose-library-songselection)

**Prévia** [CicadaGalleryActivity](#debug-gallery-cicadagalleryactivity)

<a id="main-designsystem-components-rows-selection"></a>
## main/designsystem/components/rows/Selection.kt

Define marca, recuo, dimensões da barra e animações de entrada e saída da seleção múltipla. SelectionStyle fixa espaço e temporização. SelectionMark desenha o indicador enquanto SongSelection mantém os itens selecionados.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/components/rows/Selection.kt) · `0a171879e61e`

- 19–27 `SelectionStyle`
- 20 `SelectionStyle.mark`
- 21 `SelectionStyle.gap`
- 22 `SelectionStyle.toolbarHeight`
- 23 `SelectionStyle.enter`
- 24 `SelectionStyle.exit`
- 25 `SelectionStyle.offset`
- 26 `SelectionStyle.fill`
- 29–40 `SelectionMark(checked, modifier)`

### Referências prováveis

- [ControlMotion](#main-designsystem-motion-controlmotion) via `MusicEase`

**Referenciado por** [MediaRow](#main-designsystem-components-rows-mediarow), [Settings](#main-ui-compose-settings), [Collection](#main-ui-compose-library-collection), [SongSelection](#main-ui-compose-library-songselection)

<a id="main-designsystem-components-sheets-cicadasheet"></a>
## main/designsystem/components/sheets/CicadaSheet.kt

Hospeda painéis compactos e expandidos na janela do app. Coordena teclado, Voltar, arraste e rolagem interna. SheetVariant controla tamanho e saída. SheetDrag concilia rolagem e arraste. O host impede interação acessível com a tela de fundo enquanto aberto.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/components/sheets/CicadaSheet.kt) · `8c0b1f01eabf`

- 38–44 `SheetVariant`
- 39 `SheetVariant.Compact`
- 40 `SheetVariant.Expanded`
- 42–43 `SheetVariant.shouldDismiss(fraction, velocity, flingThreshold)`
- 46–83 `SheetDrag`
- 48 `SheetDrag.height`
- 49 `SheetDrag.fraction`
- 50 `SheetDrag.enabled`
- 51 `SheetDrag.variant`
- 52 `SheetDrag.flingThreshold`
- 53 `SheetDrag.onClose`
- 54 `SheetDrag.settleRequest`
- 55 `SheetDrag.locked`
- 57–62 `SheetDrag.move(delta)`
- 64–68 `SheetDrag.release(velocity)`
- 70–72 `SheetDrag.onPreScroll(available, source)`
- 74–76 `SheetDrag.onPostScroll(consumed, available, source)`
- 78–82 `SheetDrag.onPreFling(available)`
- 85–97 `SheetHost(visible, sheet, content)`
- 99–165 `CicadaSheet(variant, onDismissRequest, busy, closeRequested, content)`

**Referenciado por** [CicadaApp](#main-ui-compose-cicadaapp), [PlaylistEditor](#main-ui-compose-playlisteditor)

**Testes relacionados** [DesignSystemTest](#test-designsystem-designsystemtest)

**Prévia** [CicadaGalleryActivity](#debug-gallery-cicadagalleryactivity)

<a id="main-designsystem-components-text-fadingtext"></a>
## main/designsystem/components/text/FadingText.kt

Mede texto longo e suaviza as bordas durante o deslocamento horizontal. FadingMarqueeText mede o conteúdo e fadingScrollEdges aplica a máscara nas extremidades da área rolável.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/components/text/FadingText.kt) · `58d490774a90`

- 19–91 `FadingMarqueeText(text, modifier, color, style, fontSize, lineHeight, fontWeight, letterSpacing, startFade, endFade)`
- 93–114 `fadingScrollEdges(scroll, edge)`

**Referenciado por** [FullPlayer](#main-ui-compose-player-fullplayer), [PlayerHost](#main-ui-compose-player-playerhost)

<a id="main-designsystem-effects-blur"></a>
## main/designsystem/effects/Blur.kt

Prepara a camada de amostragem para desfoque e aplica o efeito às capas. blurBuffer prepara a redução de resolução e coverBlur aplica o tratamento à capa. O recorte das barras fica em Glass.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/effects/Blur.kt) · `a7232bd0cf2e`

- 11 `BLUR_SAMPLE`
- 13–28 `blurBuffer()`
- 30 `coverBlur(radius)`

**Referenciado por** [PortraitCards](#main-designsystem-components-cards-portraitcards), [Glass](#main-designsystem-effects-glass), [Discovery](#main-ui-compose-library-discovery)

<a id="main-designsystem-effects-glass"></a>
## main/designsystem/effects/Glass.kt

Registra o fundo da página e calcula a área de vidro por superfície, incluindo as máscaras das barras. recordBackdrop captura o conteúdo, extendSample amplia a amostra nas bordas e BarGlass aplica a máscara conforme GlassSurface.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/effects/Glass.kt) · `be177b2f95dd`

- 31 `LocalBackdrop`
- 33–38 `recordBackdrop(layer)`
- 40 `GlassSurface`
- 40 `GlassSurface.Header`
- 40 `GlassSurface.Player`
- 40 `GlassSurface.Tabs`
- 41 `blurRadius`
- 43–53 `extendSample(surface)`
- 55–111 `BarGlass(modifier, layer, surface, fadeHeight)`

### Referências prováveis

- [Blur](#main-designsystem-effects-blur) via `BLUR_SAMPLE · blurBuffer`

**Referenciado por** [PageScaffold](#main-designsystem-layouts-pagescaffold), [MusicHeader](#main-designsystem-navigation-musicheader), [CicadaApp](#main-ui-compose-cicadaapp), [Settings](#main-ui-compose-settings), [ArtistPage](#main-ui-compose-library-artistpage), [PlayerHost](#main-ui-compose-player-playerhost)

**Prévia** [CicadaGalleryActivity](#debug-gallery-cicadagalleryactivity)

<a id="main-designsystem-effects-playereffects"></a>
## main/designsystem/effects/PlayerEffects.kt

Define sombra externa do miniplayer, contraste do fundo e esmaecimento das letras. miniPlayerShadow afeta o contorno externo. contrast e shade atuam no fundo expandido. lyricFade mascara as bordas do texto.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/effects/PlayerEffects.kt) · `3d287bb8f7e7`

- 13–16 `miniPlayerShadow()`
- 18–32 `PlayerEffects`
- 19–20 `PlayerEffects.BUFFER_PX`
- 21 `PlayerEffects.BLUR_PX`
- 22 `PlayerEffects.fallback`
- 24 `PlayerEffects.contrast(shallow)`
- 26–31 `PlayerEffects.shade(alpha)`
- 34–48 `lyricFade()`

### Referências prováveis

- [PlayerLayout](#main-designsystem-components-player-playerlayout) via `PlayerLayout`

**Referenciado por** [ArtworkBackdrop](#main-ui-compose-player-artworkbackdrop), [Lyrics](#main-ui-compose-player-lyrics), [PlayerHost](#main-ui-compose-player-playerhost)

<a id="main-designsystem-foundation-colors"></a>
## main/designsystem/foundation/Colors.kt

Organiza cores por função visual, incluindo campos, menus, separadores, grupos e barra inferior. Os valores vêm dos recursos Android conforme a configuração atual. menu, outline e separator são papéis distintos mesmo quando parecem próximos.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/foundation/Colors.kt) · `a589c05981e5`

- 7–18 `CicadaColors`
- 9 `CicadaColors.field`
- 10 `CicadaColors.control`
- 11 `CicadaColors.outline`
- 12 `CicadaColors.separator`
- 13 `CicadaColors.card`
- 14 `CicadaColors.menu`
- 15 `CicadaColors.groupedBackground`
- 16 `CicadaColors.bottomBar`
- 17 `CicadaColors.inactiveTab`

**Referenciado por** [MusicButtons](#main-designsystem-components-buttons-musicbuttons), [GridCard](#main-designsystem-components-cards-gridcard), [CicadaDialog](#main-designsystem-components-dialogs-cicadadialog), [MusicField](#main-designsystem-components-inputs-musicfield), [SegmentedPicker](#main-designsystem-components-inputs-segmentedpicker), [CicadaMenu](#main-designsystem-components-menus-cicadamenu), [Preferences](#main-designsystem-components-preferences-preferences), [MediaRow](#main-designsystem-components-rows-mediarow), [Sections](#main-designsystem-components-rows-sections), [DetailHeader](#main-designsystem-layouts-detailheader), [MusicHeader](#main-designsystem-navigation-musicheader), [NavigationBar](#main-designsystem-navigation-navigationbar), [CrashReport](#main-ui-compose-crashreport), [Settings](#main-ui-compose-settings), [ArtistPage](#main-ui-compose-library-artistpage), [Browse](#main-ui-compose-library-browse), [Collection](#main-ui-compose-library-collection), [SongSelection](#main-ui-compose-library-songselection), [PlayerHost](#main-ui-compose-player-playerhost), [SleepTimer](#main-ui-compose-player-sleeptimer)

<a id="main-designsystem-foundation-controls"></a>
## main/designsystem/foundation/Controls.kt

Centraliza área de toque, círculo e ícone, medidas de Play e Shuffle e dimensões do interruptor. touch, circle e glyph controlam partes diferentes do botão. As medidas do interruptor e do par de reprodução também partem daqui.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/foundation/Controls.kt) · `a1f0e9b53148`

- 7–21 `ControlSize`
- 9 `ControlSize.touch`
- 10 `ControlSize.circle`
- 11 `ControlSize.glyph`
- 12 `ControlSize.playGap`
- 13 `ControlSize.playShape`
- 14 `ControlSize.playHeight`
- 15 `ControlSize.toggleWidth`
- 16 `ControlSize.toggleHeight`
- 17 `ControlSize.thumb`
- 18 `ControlSize.thumbShadow`
- 19 `ControlSize.toggleOn`
- 20 `ControlSize.toggleOff`

**Referenciado por** [MusicButtons](#main-designsystem-components-buttons-musicbuttons), [MusicSwitch](#main-designsystem-components-buttons-musicswitch), [PlayerComponents](#main-designsystem-components-player-playercomponents), [MusicHeader](#main-designsystem-navigation-musicheader)

<a id="main-designsystem-foundation-theme"></a>
## main/designsystem/foundation/Theme.kt

Monta o tema Material 3 com recursos Android de contraste, superfícies e tipografia do Cicada. CicadaTheme escolhe o esquema claro ou escuro, mapeia as cores de superfície e instala musicTypography na raiz.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/foundation/Theme.kt) · `8b59e758ddfa`

- 12–38 `CicadaTheme(content)`

### Referências prováveis

- [Typography](#main-designsystem-foundation-typography) via `musicTypography`

**Referenciado por** [CicadaApp](#main-ui-compose-cicadaapp), [CrashReport](#main-ui-compose-crashreport)

**Prévia** [CicadaGalleryActivity](#debug-gallery-cicadagalleryactivity)

<a id="main-designsystem-foundation-typography"></a>
## main/designsystem/foundation/Typography.kt

Define a família Inter e a escala de estilos de texto aplicada pelo tema. type combina tamanho, altura de linha, peso e espaçamento sem preenchimento de fonte da plataforma.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/foundation/Typography.kt) · `9c0cf2bceee6`

- 10–15 `Inter`
- 17–20 `type(size, line, weight, spacing)`
- 22–38 `musicTypography`

**Referenciado por** [QualityBadge](#main-designsystem-components-badges-qualitybadge), [MusicButtons](#main-designsystem-components-buttons-musicbuttons), [GridCard](#main-designsystem-components-cards-gridcard), [CicadaDialog](#main-designsystem-components-dialogs-cicadadialog), [EmptyState](#main-designsystem-components-indicators-emptystate), [MusicField](#main-designsystem-components-inputs-musicfield), [SegmentedPicker](#main-designsystem-components-inputs-segmentedpicker), [CicadaMenu](#main-designsystem-components-menus-cicadamenu), [Preferences](#main-designsystem-components-preferences-preferences), [MediaRow](#main-designsystem-components-rows-mediarow), [Sections](#main-designsystem-components-rows-sections), [Theme](#main-designsystem-foundation-theme), [DetailHeader](#main-designsystem-layouts-detailheader), [MusicHeader](#main-designsystem-navigation-musicheader), [NavigationBar](#main-designsystem-navigation-navigationbar), [CatalogPresentation](#main-ui-compose-catalogpresentation), [ListenBrainzSettings](#main-ui-compose-listenbrainzsettings), [PlaylistEditor](#main-ui-compose-playlisteditor), [Settings](#main-ui-compose-settings), [SymfoniumImport](#main-ui-compose-symfoniumimport), [ArtistPage](#main-ui-compose-library-artistpage), [Browse](#main-ui-compose-library-browse), [BrowseCategories](#main-ui-compose-library-browsecategories), [Collection](#main-ui-compose-library-collection), [Details](#main-ui-compose-library-details), [Discovery](#main-ui-compose-library-discovery), [ReplayPage](#main-ui-compose-library-replaypage), [Search](#main-ui-compose-library-search), [SmartPlaylistsPage](#main-ui-compose-library-smartplaylistspage), [LyricRendering](#main-ui-compose-player-lyricrendering), [Lyrics](#main-ui-compose-player-lyrics), [PlayerButtons](#main-ui-compose-player-playerbuttons), [PlayerControls](#main-ui-compose-player-playercontrols), [PlayerHost](#main-ui-compose-player-playerhost), [Queue](#main-ui-compose-player-queue), [SleepTimer](#main-ui-compose-player-sleeptimer)

**Prévia** [CicadaGalleryActivity](#debug-gallery-cicadagalleryactivity)

<a id="main-designsystem-interaction-haptics"></a>
## main/designsystem/interaction/Haptics.kt

Converte eventos de interação em retorno tátil para o componente ativo. HapticCue identifica o evento. rememberHaptic associa a resposta à superfície Android que hospeda o componente.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/interaction/Haptics.kt) · `d7fc761176ae`

- 8–13 `HapticCue`
- 11 `HapticCue.Action`
- 12 `HapticCue.Wheel`
- 15–21 `rememberHaptic(cue)`

**Referenciado por** [PlayerComponents](#main-designsystem-components-player-playercomponents), [Lyrics](#main-ui-compose-player-lyrics), [SleepTimer](#main-ui-compose-player-sleeptimer)

<a id="main-designsystem-interaction-systembars"></a>
## main/designsystem/interaction/SystemBars.kt

Controla o contraste dos ícones de status e navegação e as substituições locais de aparência. SystemBarOverrides permite ajustar o contraste por superfície. setBarIcons aplica a decisão à janela.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/interaction/SystemBars.kt) · `b6988b14b9ec`

- 8–11 `SystemBarOverrides`
- 9 `SystemBarOverrides.playerDark`
- 10 `SystemBarOverrides.darkArtistOwner`
- 13 `LocalSystemBarOverrides`
- 15–23 `SystemBars(window, systemBars, settings)`
- 25–30 `setBarIcons(lightStatus, lightNavigation)`

**Referenciado por** [CicadaApp](#main-ui-compose-cicadaapp), [ArtistPage](#main-ui-compose-library-artistpage), [LibraryHost](#main-ui-compose-library-libraryhost), [PlayerHost](#main-ui-compose-player-playerhost)

<a id="main-designsystem-layouts-detailheader"></a>
## main/designsystem/layouts/DetailHeader.kt

Organiza a capa e o conteúdo do cabeçalho das páginas de detalhes. A tela fornece conteúdo, arte e comandos. hasDescription controla o espaço e a divisória após as ações. Para a descrição e a ordem das músicas, siga a página de detalhes.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/layouts/DetailHeader.kt) · `b74f968a0106`

- 20–45 `DetailHeader(title, cover, favorite, enabled, showActions, hasDescription, play, subtitle)`

### Referências prováveis

- [MusicButtons](#main-designsystem-components-buttons-musicbuttons) via `PlayActions`
- [Sections](#main-designsystem-components-rows-sections) via `DividerLine`
- [Colors](#main-designsystem-foundation-colors) via `CicadaColors`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [LibraryLayout](#main-designsystem-layouts-librarylayout) via `PageMargin`

**Referenciado por** [Details](#main-ui-compose-library-details)

<a id="main-designsystem-layouts-libraryfastscroll"></a>
## main/designsystem/layouts/LibraryFastScroll.kt

Converte a posição do arraste lateral em índice de lista e mostra a etiqueta correspondente. A posição proporcional aponta para a linha inicial da grade ou lista. Confira o rótulo durante o gesto e os extremos da rolagem.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/layouts/LibraryFastScroll.kt) · `a91a5919c266`

- 25–88 `LibraryFastScroll(state, count, columns, hint, modifier)`

**Referenciado por** [Browse](#main-ui-compose-library-browse), [Search](#main-ui-compose-library-search)

<a id="main-designsystem-layouts-librarylayout"></a>
## main/designsystem/layouts/LibraryLayout.kt

Define margem da página, intervalos de grade e prateleira, modos de lista e colunas por orientação. Layout distingue grade, lista comum, compacta e de artistas. libraryGridColumns escolhe o número de colunas.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/layouts/LibraryLayout.kt) · `e6581135599f`

- 8 `PageMargin`
- 10–13 `LibrarySpacing`
- 11 `LibrarySpacing.gridGap`
- 12 `LibrarySpacing.shelfGap`
- 15 `Layout`
- 15 `Layout.COMPACT_LIST`
- 15 `Layout.LIST`
- 15 `Layout.GRID`
- 15 `Layout.ARTIST_LIST`
- 17–19 `libraryGridColumns()`

**Referenciado por** [Preferences](#main-designsystem-components-preferences-preferences), [MediaRow](#main-designsystem-components-rows-mediarow), [Sections](#main-designsystem-components-rows-sections), [DetailHeader](#main-designsystem-layouts-detailheader), [SnappingShelf](#main-designsystem-layouts-snappingshelf), [MusicHeader](#main-designsystem-navigation-musicheader), [Settings](#main-ui-compose-settings), [ArtistPage](#main-ui-compose-library-artistpage), [Browse](#main-ui-compose-library-browse), [BrowseCategories](#main-ui-compose-library-browsecategories), [Collection](#main-ui-compose-library-collection), [Details](#main-ui-compose-library-details), [Discovery](#main-ui-compose-library-discovery), [Home](#main-ui-compose-library-home), [MediaRows](#main-ui-compose-library-mediarows), [ReplayPage](#main-ui-compose-library-replaypage), [Search](#main-ui-compose-library-search)

**Prévia** [CicadaGalleryActivity](#debug-gallery-cicadagalleryactivity)

<a id="main-designsystem-layouts-pagescaffold"></a>
## main/designsystem/layouts/PageScaffold.kt

Conecta rolagem da página, cabeçalho fixo ou recolhível e camada capturada para o vidro. PageScaffold passa a rolagem ao MusicHeader e registra a camada do conteúdo. Confira pinned quando o título não recolhe.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/layouts/PageScaffold.kt) · `58323fe9810e`

- 17–58 `PageScaffold(title, back, actions, compact, scrolled, hideTitle, backLabel, selectionHeader, content)`

### Referências prováveis

- [Glass](#main-designsystem-effects-glass) via `recordBackdrop`
- [ControlMotion](#main-designsystem-motion-controlmotion) via `MusicEase`
- [MusicHeader](#main-designsystem-navigation-musicheader) via `LocalBackLabel · LocalHeaderInset · MusicHeader`

**Referenciado por** [LibraryHost](#main-ui-compose-library-libraryhost)

<a id="main-designsystem-layouts-snappingshelf"></a>
## main/designsystem/layouts/SnappingShelf.kt

Calcula largura, prévia da próxima capa e alinhamento ao soltar a rolagem de prateleiras horizontais. shelfLayout calcula largura e alinhamento. HomePortraitShelf escolhe o formato vertical e ArtistCardShelf trata artistas.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/layouts/SnappingShelf.kt) · `b63504b5f968`

- 18–24 `SnappingShelf(cardWidth, spacing, inset, content)`
- 26–30 `CardShelf(content)`
- 32–34 `ArtistCardShelf(content)`
- 36 `ShelfLayout`
- 38–49 `shelfLayout(width, gap, inset, columns, fixed)`
- 51–78 `Shelf(cardWidth, spacing, inset, content, minimumColumns, preferredWidth)`
- 80–85 `HomePortraitShelf(variant, content)`
- 87 `PortraitShelf`
- 87 `PortraitShelf.TopPicks`
- 87 `PortraitShelf.Mixes`
- 87 `PortraitShelf.Replay`

### Referências prováveis

- [LibraryLayout](#main-designsystem-layouts-librarylayout) via `LibrarySpacing · PageMargin`

**Referenciado por** [Details](#main-ui-compose-library-details), [Discovery](#main-ui-compose-library-discovery), [Home](#main-ui-compose-library-home), [HomeShelves](#main-ui-compose-library-homeshelves), [ReplayPage](#main-ui-compose-library-replaypage)

**Testes relacionados** [DesignSystemTest](#test-designsystem-designsystemtest), [SnappingShelfTest](#test-ui-compose-library-snappingshelftest)

<a id="main-designsystem-motion-controlmotion"></a>
## main/designsystem/motion/ControlMotion.kt

Centraliza curvas, duração e escala de pressão, favorito e alternância de controles. MusicEase e os parâmetros de escala coordenam entrada e saída do toque com favorito, seleção e alternância.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/motion/ControlMotion.kt) · `356d996dd202`

- 10 `MusicEase`
- 12–23 `ControlMotion`
- 13 `ControlMotion.press`
- 14 `ControlMotion.release`
- 15 `ControlMotion.BUTTON_SCALE`
- 16 `ControlMotion.CARD_SCALE`
- 17 `ControlMotion.ROW_SCALE`
- 18 `ControlMotion.favorite`
- 19 `ControlMotion.toggle`
- 20 `ControlMotion.selectionTint`
- 21 `ControlMotion.toggleTint`
- 22 `ControlMotion.waveform`
- 25–34 `NavigationMotion`
- 26 `NavigationMotion.pageCurve`
- 27 `NavigationMotion.PAGE_MS`
- 28 `NavigationMotion.page`
- 29 `NavigationMotion.dim`
- 30 `NavigationMotion.title`
- 31 `NavigationMotion.tab`
- 32 `NavigationMotion.tabTint`
- 33 `NavigationMotion.tabPress`

**Referenciado por** [MusicButtons](#main-designsystem-components-buttons-musicbuttons), [MusicSwitch](#main-designsystem-components-buttons-musicswitch), [PlaybackIndicator](#main-designsystem-components-indicators-playbackindicator), [SegmentedPicker](#main-designsystem-components-inputs-segmentedpicker), [Preferences](#main-designsystem-components-preferences-preferences), [MediaRow](#main-designsystem-components-rows-mediarow), [Selection](#main-designsystem-components-rows-selection), [PageScaffold](#main-designsystem-layouts-pagescaffold), [PlayerMotion](#main-designsystem-motion-playermotion), [PressFeedback](#main-designsystem-motion-pressfeedback), [MusicHeader](#main-designsystem-navigation-musicheader), [NavigationBar](#main-designsystem-navigation-navigationbar), [PageTransition](#main-designsystem-navigation-pagetransition), [CicadaApp](#main-ui-compose-cicadaapp), [TagSettings](#main-ui-compose-tagsettings)

<a id="main-designsystem-motion-playermotion"></a>
## main/designsystem/motion/PlayerMotion.kt

Define expansão e recolhimento do player, limiar do gesto e opacidade relativa dos dois painéis. miniAlpha e panelAlpha controlam a troca visual. panelExpansion e artworkTravel definem crescimento do painel e trajeto da arte.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/motion/PlayerMotion.kt) · `046a38dea062`

- 10–52 `PlayerMotion`
- 12 `PlayerMotion.expand`
- 13 `PlayerMotion.collapse`
- 14 `PlayerMotion.settle`
- 15 `PlayerMotion.flingThreshold`
- 16 `PlayerMotion.MAX_VELOCITY`
- 18–19 `PlayerMotion.OPAQUE_AT`
- 20 `PlayerMotion.miniAlpha(t)`
- 21 `PlayerMotion.panelAlpha(t)`
- 22 `PlayerMotion.panelExpansion(t)`
- 23 `PlayerMotion.artworkTravel(t)`
- 25 `PlayerMotion.panel`
- 26 `PlayerMotion.panelFade`
- 27 `PlayerMotion.credits`
- 28 `PlayerMotion.artwork`
- 29 `PlayerMotion.artworkScale`
- 30 `PlayerMotion.SCRUB_SCALE`
- 31 `PlayerMotion.PAUSED_SCALE`
- 32 `PlayerMotion.SCRUB_HOLD_MS`
- 33 `PlayerMotion.BACKGROUND_FRAME_MS`
- 34 `PlayerMotion.background`
- 35 `PlayerMotion.contrast`
- 37 `PlayerMotion.button`
- 38 `PlayerMotion.symbol`
- 39 `PlayerMotion.icon`
- 40 `PlayerMotion.mode`
- 41 `PlayerMotion.timer`
- 42 `PlayerMotion.timeLabel`
- 43 `PlayerMotion.sliderTint`
- 44 `PlayerMotion.sliderHeight`
- 45 `PlayerMotion.volume`
- 46 `PlayerMotion.reorder`
- 47 `PlayerMotion.DRAG_SCALE`
- 49 `PlayerMotion.controlsTint`
- 50 `PlayerMotion.showControls`
- 51 `PlayerMotion.hideControls`
- 54–66 `LyricsMotion`
- 55 `LyricsMotion.SCROLL_MS`
- 56 `LyricsMotion.scroll`
- 57 `LyricsMotion.focus`
- 58 `LyricsMotion.dim`
- 59 `LyricsMotion.scale`
- 60 `LyricsMotion.sharpen`
- 61 `LyricsMotion.soften`
- 62 `LyricsMotion.empty`
- 63 `LyricsMotion.breakIn`
- 64 `LyricsMotion.breakTint`
- 65 `LyricsMotion.breakOut`

### Referências prováveis

- [ControlMotion](#main-designsystem-motion-controlmotion) via `MusicEase`

**Referenciado por** [PlayerComponents](#main-designsystem-components-player-playercomponents), [ArtworkBackdrop](#main-ui-compose-player-artworkbackdrop), [FullPlayer](#main-ui-compose-player-fullplayer), [LyricMotion](#main-ui-compose-player-lyricmotion), [LyricRendering](#main-ui-compose-player-lyricrendering), [Lyrics](#main-ui-compose-player-lyrics), [PlayerButtons](#main-ui-compose-player-playerbuttons), [PlayerControls](#main-ui-compose-player-playercontrols), [PlayerHost](#main-ui-compose-player-playerhost), [Queue](#main-ui-compose-player-queue), [SleepTimer](#main-ui-compose-player-sleeptimer)

**Testes relacionados** [DesignSystemTest](#test-designsystem-designsystemtest)

**Prévia** [CicadaGalleryActivity](#debug-gallery-cicadagalleryactivity)

<a id="main-designsystem-motion-pressfeedback"></a>
## main/designsystem/motion/PressFeedback.kt

Aplica resposta visual ao pressionar e soltar e integra os gestos de toque dos componentes. musicTap liga entrada de toque à ação. TapFeedback controla a pressão desenhada localmente.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/motion/PressFeedback.kt) · `823d2192b7d7`

- 20–53 `TapFeedback`
- 23–52 `TapFeedback.create(interactionSource)`
- 55–64 `musicTap(enabled, scale, onLongClick, onClick)`

### Referências prováveis

- [ControlMotion](#main-designsystem-motion-controlmotion) via `ControlMotion`

**Referenciado por** [MusicButtons](#main-designsystem-components-buttons-musicbuttons), [PortraitCards](#main-designsystem-components-cards-portraitcards), [MusicField](#main-designsystem-components-inputs-musicfield), [CicadaMenu](#main-designsystem-components-menus-cicadamenu), [PlayerComponents](#main-designsystem-components-player-playercomponents), [Preferences](#main-designsystem-components-preferences-preferences), [MediaRow](#main-designsystem-components-rows-mediarow), [Sections](#main-designsystem-components-rows-sections), [MusicHeader](#main-designsystem-navigation-musicheader), [CatalogPresentation](#main-ui-compose-catalogpresentation), [ListenBrainzSettings](#main-ui-compose-listenbrainzsettings), [PlaylistEditor](#main-ui-compose-playlisteditor), [Settings](#main-ui-compose-settings), [TagSettings](#main-ui-compose-tagsettings), [ArtistPage](#main-ui-compose-library-artistpage), [Browse](#main-ui-compose-library-browse), [BrowseCategories](#main-ui-compose-library-browsecategories), [Collection](#main-ui-compose-library-collection), [Details](#main-ui-compose-library-details), [Discovery](#main-ui-compose-library-discovery), [HomeCards](#main-ui-compose-library-homecards), [HomeShelves](#main-ui-compose-library-homeshelves), [MediaRows](#main-ui-compose-library-mediarows), [PersonalMixes](#main-ui-compose-library-personalmixes), [ReplayPage](#main-ui-compose-library-replaypage), [Search](#main-ui-compose-library-search), [SmartPlaylistsPage](#main-ui-compose-library-smartplaylistspage), [FullPlayer](#main-ui-compose-player-fullplayer), [Lyrics](#main-ui-compose-player-lyrics), [PlayerHost](#main-ui-compose-player-playerhost), [Queue](#main-ui-compose-player-queue), [SleepTimer](#main-ui-compose-player-sleeptimer)

**Prévia** [CicadaGalleryActivity](#debug-gallery-cicadagalleryactivity)

<a id="main-designsystem-navigation-musicheader"></a>
## main/designsystem/navigation/MusicHeader.kt

Posiciona título, ação de voltar e botões do topo conforme a rolagem e os recuos da janela. LocalBackLabel e LocalHeaderInset compartilham informações do topo. A condição de BarGlass depende da camada e do estado visual do título.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/navigation/MusicHeader.kt) · `2b144e62fef8`

- 36 `LocalBackLabel`
- 37 `LocalHeaderInset`
- 38 `ToolbarHeight`
- 40–119 `MusicHeader(title, back, behavior, background, backLabel, layer, showGlass, actions)`

### Referências prováveis

- [Glass](#main-designsystem-effects-glass) via `BarGlass`
- [Colors](#main-designsystem-foundation-colors) via `CicadaColors`
- [Controls](#main-designsystem-foundation-controls) via `ControlSize`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [LibraryLayout](#main-designsystem-layouts-librarylayout) via `PageMargin`
- [ControlMotion](#main-designsystem-motion-controlmotion) via `NavigationMotion`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`

**Referenciado por** [PageScaffold](#main-designsystem-layouts-pagescaffold), [Settings](#main-ui-compose-settings), [ArtistPage](#main-ui-compose-library-artistpage), [Browse](#main-ui-compose-library-browse), [Collection](#main-ui-compose-library-collection), [Details](#main-ui-compose-library-details), [Discovery](#main-ui-compose-library-discovery), [Home](#main-ui-compose-library-home), [LibraryHost](#main-ui-compose-library-libraryhost), [ReplayPage](#main-ui-compose-library-replaypage), [Search](#main-ui-compose-library-search), [SmartPlaylistsPage](#main-ui-compose-library-smartplaylistspage)

<a id="main-designsystem-navigation-navigationbar"></a>
## main/designsystem/navigation/NavigationBar.kt

Desenha as abas inferiores, ícones, estado ativo e resposta visual ao toque. BottomNavigation recebe a aba ativa e repassa o índice selecionado. O destino e o estado de cada aba pertencem à raiz.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/navigation/NavigationBar.kt) · `7f6bd624d30c`

- 25–31 `tabs`
- 33–65 `BottomNavigation(tab, select)`

### Referências prováveis

- [Colors](#main-designsystem-foundation-colors) via `CicadaColors`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [ControlMotion](#main-designsystem-motion-controlmotion) via `NavigationMotion`

**Referenciado por** [CicadaApp](#main-ui-compose-cicadaapp)

<a id="main-designsystem-navigation-pagetransition"></a>
## main/designsystem/navigation/PageTransition.kt

Coordena entrada e saída das páginas, deslocamento lateral, escurecimento e borda durante a navegação. NavigationPages interpreta a direção da navegação. pageEdge trata a borda que aparece ao deslocar as páginas.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/designsystem/navigation/PageTransition.kt) · `884861146bdc`

- 23 `pageMotion`
- 25–30 `pageEdge()`
- 32–56 `NavigationPages(target, depth, background, content)`

### Referências prováveis

- [ControlMotion](#main-designsystem-motion-controlmotion) via `NavigationMotion`

**Referenciado por** [CicadaApp](#main-ui-compose-cicadaapp), [Settings](#main-ui-compose-settings), [Browse](#main-ui-compose-library-browse), [LibraryHost](#main-ui-compose-library-libraryhost)

<a id="main-logic-cicadaapplication"></a>
## main/logic/CicadaApplication.kt

Inicializa o processo, canais de notificação, carregador de imagens e tratamento de falhas não capturadas. newImageLoader monta o carregador global. uncaughtException é a entrada para diagnóstico de uma falha fatal.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/CicadaApplication.kt) · `8ef5724ae660`

- 53–163 `CicadaApplication`
- 60–61 `CicadaApplication.prefs`
- 67–94 `CicadaApplication.onCreate()`
- 96–151 `CicadaApplication.newImageLoader(context)`
- 153–162 `CicadaApplication.uncaughtException(t, e)`

### Referências prováveis

- [CicadaExtensions](#main-logic-cicadaextensions) via `hasScopedStorageV1 · needsMissingOnDestroyCallWorkarounds`
- [BugHandlerActivity](#main-ui-bughandleractivity) via `BugHandlerActivity`

<a id="main-logic-cicadaextensions"></a>
## main/logic/CicadaExtensions.kt

Reúne extensões para controlar o player, acessar arquivo e URI, converter dimensões e ajustar o temporizador. Também há auxiliares de cursor, fila do Handler e apresentação de ponta a ponta. Busque pelo nome da extensão para distinguir os usos.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/CicadaExtensions.kt) · `d94f5521c2eb`

- 52–63 `playOrPause()`
- 65–67 `getUri()`
- 69–71 `getFile()`
- 73–77 `dpToPx(context)`
- 79–81 `dpToPx(context)`
- 83–87 `spToPx(context)`
- 89–91 `spToPx(context)`
- 93–97 `setTimer(value)`
- 99–107 `putIfAbsentSupport(key, value)`
- 109–115 `postAtFrontOfQueueAsync(callback)`
- 117–119 `getColumnIndexOrNull(columnName)`
- 121–131 `enableEdgeToEdgeProperly()`
- 133–142 `runInBg(runnable)`
- 144–161 `allowDiskAccessInStrictMode(relax, doIt)`
- 163–171 `checkIfNegativeOrNullOrMaxedOut(maxedOut)`
- 173–174 `appPreferences()`
- 176–181 `use(relax, doIt)`
- 183–187 `getStringStrict(key, defValue)`
- 189–192 `getIntStrict(key, defValue)`
- 194–197 `getBooleanStrict(key, defValue)`
- 199–202 `getStringSetStrict(key, defValue)`
- 204–211 `resourceUri(resourceId)`
- 213–216 `hasImagePermission()`
- 218–220 `needsMissingOnDestroyCallWorkarounds()`
- 222–224 `hasImprovedMediaStore()`
- 226–228 `hasAlbumArtistIdInMediaStore()`
- 230–232 `hasOsClipboardDialog()`
- 234–236 `hasScopedStorageV2()`
- 238–240 `hasScopedStorageV1()`
- 242–244 `hasScopedStorageWithMediaTypes()`
- 246–249 `mayThrowForegroundServiceStartNotAllowed()`

**Referenciado por** [BrainzCatalog](#main-core-catalog-brainzcatalog), [CatalogRepository](#main-core-catalog-catalogrepository), [PlaybackConnection](#main-core-playback-playbackconnection), [CicadaApplication](#main-logic-cicadaapplication), [CicadaPlaybackService](#main-logic-cicadaplaybackservice), [LibrarySnapshot](#main-logic-utils-librarysnapshot), [MediaStoreUtils](#main-logic-utils-mediastoreutils), [CicadaActivity](#main-ui-cicadaactivity), [MainActivity](#main-ui-mainactivity), [CatalogPresentation](#main-ui-compose-catalogpresentation), [CicadaApp](#main-ui-compose-cicadaapp), [Settings](#main-ui-compose-settings), [SymfoniumImport](#main-ui-compose-symfoniumimport), [AlbumFavorites](#main-ui-compose-library-albumfavorites), [ArtistPage](#main-ui-compose-library-artistpage), [Browse](#main-ui-compose-library-browse), [Collection](#main-ui-compose-library-collection), [Details](#main-ui-compose-library-details), [HomeFeed](#main-ui-compose-library-homefeed), [PlaylistArtwork](#main-ui-compose-library-playlistartwork), [PlaylistFavorites](#main-ui-compose-library-playlistfavorites), [Queue](#main-ui-compose-player-queue), [SleepTimer](#main-ui-compose-player-sleeptimer)

**Prévia** [CicadaGalleryActivity](#debug-gallery-cicadagalleryactivity)

<a id="main-logic-cicadaplaybackservice"></a>
## main/logic/CicadaPlaybackService.kt

Gerencia ExoPlayer e sessão Media3 em segundo plano, ações de notificação, fila e ciclo do serviço. onConnect e onCustomCommand tratam clientes. onPlaybackResumption restaura a sessão, loadLyrics resolve letras e onTimelineChanged reage à fila.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/CicadaPlaybackService.kt) · `c2ae7c6963a5`

- 98–692 `CicadaPlaybackService`
- 106–123 `CicadaPlaybackService.Companion`
- 107 `CicadaPlaybackService.Companion.TAG`
- 108 `CicadaPlaybackService.Companion.NOTIFY_CHANNEL_ID`
- 109 `CicadaPlaybackService.Companion.NOTIFY_ID`
- 110 `CicadaPlaybackService.Companion.PENDING_INTENT_SESSION_ID`
- 111 `CicadaPlaybackService.Companion.PENDING_INTENT_NOTIFY_ID`
- 112 `CicadaPlaybackService.Companion.PLAYBACK_SHUFFLE_ACTION_ON`
- 113 `CicadaPlaybackService.Companion.PLAYBACK_SHUFFLE_ACTION_OFF`
- 114 `CicadaPlaybackService.Companion.PLAYBACK_REPEAT_OFF`
- 115 `CicadaPlaybackService.Companion.PLAYBACK_REPEAT_ALL`
- 116 `CicadaPlaybackService.Companion.PLAYBACK_REPEAT_ONE`
- 117 `CicadaPlaybackService.Companion.SERVICE_SET_TIMER`
- 118 `CicadaPlaybackService.Companion.SERVICE_QUERY_TIMER`
- 119 `CicadaPlaybackService.Companion.SERVICE_GET_LYRICS`
- 120 `CicadaPlaybackService.Companion.SERVICE_TIMER_CHANGED`
- 122 `CicadaPlaybackService.Companion.instanceForWidgetAndLyricsOnly`
- 125 `CicadaPlaybackService.mediaSession`
- 126–127 `CicadaPlaybackService.endedWorkaroundPlayer`
- 128 `CicadaPlaybackService.controller`
- 129 `CicadaPlaybackService.lyrics`
- 130–131 `CicadaPlaybackService.shuffleFactory`
- 132 `CicadaPlaybackService.customCommands`
- 133 `CicadaPlaybackService.playCounts`
- 134 `CicadaPlaybackService.handler`
- 135 `CicadaPlaybackService.nm`
- 136 `CicadaPlaybackService.lastPlayedManager`
- 137 `CicadaPlaybackService.serviceScope`
- 138 `CicadaPlaybackService.autoQueue`
- 139 `CicadaPlaybackService.lyricsJob`
- 140 `CicadaPlaybackService.lyricsMediaId`
- 141–148 `CicadaPlaybackService.playbackPreferences`
- 149 `CicadaPlaybackService.prefs`
- 151–157 `CicadaPlaybackService.getRepeatCommand()`
- 159–163 `CicadaPlaybackService.getShufflingCommand()`
- 165–168 `CicadaPlaybackService.timer`
- 170 `CicadaPlaybackService.timerDeadline`
- 171–181 `CicadaPlaybackService.timerDuration`
- 183–189 `CicadaPlaybackService.headSetReceiver`
- 191–388 `CicadaPlaybackService.onCreate()`
- 390–417 `CicadaPlaybackService.onDestroy()`
- 419–422 `CicadaPlaybackService.onGetSession(controllerInfo)`
- 424–453 `CicadaPlaybackService.onConnect(session, controller)`
- 455–510 `CicadaPlaybackService.onCustomCommand(session, controller, customCommand, args)`
- 512–536 `CicadaPlaybackService.onPlaybackResumption(mediaSession, controller)`
- 538–547 `CicadaPlaybackService.embeddedLyrics(tracks, trim)`
- 549–576 `CicadaPlaybackService.loadLyrics(item, checkFiles)`
- 578–583 `CicadaPlaybackService.onTracksChanged(tracks)`
- 585–588 `CicadaPlaybackService.onMediaItemTransition(mediaItem, reason)`
- 590 `CicadaPlaybackService.queueChanged`
- 592–621 `CicadaPlaybackService.onEvents(player, events)`
- 623–626 `CicadaPlaybackService.onShuffleModeEnabledChanged(shuffleModeEnabled)`
- 628–637 `CicadaPlaybackService.onTimelineChanged(timeline, reason)`
- 639–642 `CicadaPlaybackService.onRepeatModeChanged(repeatMode)`
- 644–674 `CicadaPlaybackService.onForegroundServiceStartNotAllowedException()`
- 676–691 `CicadaPlaybackService.applyShuffleSeed(lazy, factory)`

### Referências prováveis

- [AutoQueue](#main-core-playback-autoqueue) via `AutoQueue · CONTINUE_QUEUE · RadioSession`
- [CicadaExtensions](#main-logic-cicadaextensions) via `appPreferences · getBooleanStrict · mayThrowForegroundServiceStartNotAllowed`
- [CircularShuffleOrder](#main-logic-utils-circularshuffleorder) via `CircularShuffleOrder`
- [LastPlayedManager](#main-logic-utils-lastplayedmanager) via `LastPlayedManager`
- [LocalLyrics](#main-logic-utils-locallyrics) via `LocalLyrics`
- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `MediaStoreUtils`
- [PlayCounts](#main-logic-utils-playcounts) via `PlayCounts`
- [CicadaMediaSourceFactory](#main-logic-utils-exoplayer-cicadamediasourcefactory) via `CicadaMediaSourceFactory`
- [CicadaRenderFactory](#main-logic-utils-exoplayer-cicadarenderfactory) via `CicadaRenderFactory`
- [EndedWorkaroundPlayer](#main-logic-utils-exoplayer-endedworkaroundplayer) via `EndedWorkaroundPlayer`
- [MainActivity](#main-ui-mainactivity) via `MainActivity`

**Referenciado por** [PlaybackConnection](#main-core-playback-playbackconnection), [LyricMotion](#main-ui-compose-player-lyricmotion)

<a id="main-logic-comparators-alphanumericcomparator"></a>
## main/logic/comparators/AlphaNumericComparator.kt

Compara textos por partes numéricas e alfabéticas para ordenar nomes como Faixa 2 antes de Faixa 10. slice separa trechos do nome. compareDigits trata sequências numéricas e compareCollatedStrings compara os demais trechos.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/comparators/AlphaNumericComparator.kt) · `13ac21f05f8d`

- 25–197 `AlphaNumericComparator`
- 89 `AlphaNumericComparator.collator`
- 91–98 `AlphaNumericComparator.AlphaNumericComparator`
- 100–107 `AlphaNumericComparator.AlphaNumericComparator`
- 109–121 `AlphaNumericComparator.AlphaNumericComparator`
- 123–174 `AlphaNumericComparator.compare(s1, s2)`
- 176–188 `AlphaNumericComparator.slice(s, index)`
- 190–192 `AlphaNumericComparator.compareDigits(s1, s2)`
- 194–196 `AlphaNumericComparator.compareCollatedStrings(s1, s2)`

**Referenciado por** [SupportComparator](#main-logic-comparators-supportcomparator)

<a id="main-logic-comparators-supportcomparator"></a>
## main/logic/comparators/SupportComparator.kt

Compõe comparações por chave, conversão de valor e inversão da ordem. As fábricas escolhem comparação neutra, inversão ou ordem alfanumérica. Confira a direção em quem solicita o comparador.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/comparators/SupportComparator.kt) · `3aa68205d6d5`

- 22–53 `SupportComparator`
- 27–29 `SupportComparator.compare(o1, o2)`
- 31–52 `SupportComparator.Companion`
- 32–34 `SupportComparator.Companion.createDummyComparator()`
- 36–40 `SupportComparator.Companion.createInversionComparator(cmp, invert)`
- 42–51 `SupportComparator.Companion.createAlphanumericComparator(inverted, cnv)`

### Referências prováveis

- [AlphaNumericComparator](#main-logic-comparators-alphanumericcomparator) via `AlphaNumericComparator`

**Referenciado por** [Sorter](#main-ui-adapters-sorter)

<a id="main-logic-data-db-appdatabase"></a>
## main/logic/data/db/AppDatabase.kt

Declara a base Room e fornece a instância compartilhada e os DAOs de faixas e playlists. getInstance controla o acesso compartilhado. As consultas de associação e a ordem das faixas são definidas nos DAOs.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/data/db/AppDatabase.kt) · `1885cbb2b787`

- 13 `APP_DATABASE_FILE_NAME`
- 15–44 `AppDatabase`
- 25 `AppDatabase.playlistDao()`
- 26 `AppDatabase.mediaItemDao()`
- 28–43 `AppDatabase.Companion`
- 29–30 `AppDatabase.Companion.instance`
- 32–42 `AppDatabase.Companion.getInstance(context)`

### Referências prováveis

- [MediaItemDao](#main-logic-data-db-dao-mediaitemdao) via `MediaItemDao`
- [PlaylistDao](#main-logic-data-db-dao-playlistdao) via `PlaylistDao`

**Referenciado por** [DatabaseUtils](#main-logic-utils-databaseutils), [LibraryPlaylists](#main-ui-libraryplaylists)

<a id="main-logic-data-db-dao-mediaitemdao"></a>
## main/logic/data/db/dao/MediaItemDao.kt

Insere e remove referências de faixa, registra associações e consulta playlists por música. addMediaItems e addMemberships distinguem cadastro da faixa de inclusão em listas. Remover uma associação tem efeito diferente de excluir o registro.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/data/db/dao/MediaItemDao.kt) · `a86b03fde052`

- 15–104 `MediaItemDao`
- 17–22 `MediaItemDao.addMediaItem(mediaItem)`
- 24–25 `MediaItemDao.addMediaItems(items)`
- 27–28 `MediaItemDao.addMemberships(items)`
- 30–31 `MediaItemDao.clearPlaylist(playlistId)`
- 33–38 `MediaItemDao.removeMediaItem(mediaItem)`
- 40–45 `MediaItemDao.removeMediaItemById(mediaItemId)`
- 47–57 `MediaItemDao.getMediaItems(mediaItemId)`
- 60–65 `MediaItemDao.getMediaItemWithPlaylists(mediaItemId)`
- 67–78 `MediaItemDao.addMediaItemToPlaylist(playlistId, mediaItemId)`
- 80–91 `MediaItemDao.removeMediaItemFromPlaylist(playlistId, mediaItemId)`
- 93–103 `MediaItemDao.removeMediaItemFromPlaylist(mediaItemId)`

### Referências prováveis

- [MediaItem](#main-logic-data-db-entity-mediaitem) via `MEDIA_ITEM_TABLE_NAME · MediaItem`
- [MediaItemWithPlaylist](#main-logic-data-db-entity-mediaitemwithplaylist) via `MediaItemWithPlaylist`
- [PlaylistMediaItemCrossRef](#main-logic-data-db-entity-playlistmediaitemcrossref) via `PLAYLIST_MEDIA_ITEM_CROSS_REF_TABLE_NAME · PlaylistMediaItemCrossRef`

**Referenciado por** [AppDatabase](#main-logic-data-db-appdatabase)

<a id="main-logic-data-db-dao-playlistdao"></a>
## main/logic/data/db/dao/PlaylistDao.kt

Consulta e altera playlists locais, seus itens em ordem e listas internas. Confira aqui as operações Room. localPlaylists enumera listas do app. orderedTracks consulta seus IDs em ordem e getBuiltInPlaylists recupera listas internas.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/data/db/dao/PlaylistDao.kt) · `34923187f9f3`

- 13–60 `PlaylistDao`
- 15–20 `PlaylistDao.addPlaylist(playlist)`
- 22–27 `PlaylistDao.removePlaylist(playlist)`
- 29–34 `PlaylistDao.removePlaylistById(playlistId)`
- 36–38 `PlaylistDao.localPlaylists()`
- 40–41 `PlaylistDao.orderedTracks(id)`
- 43–44 `PlaylistDao.createLocal(playlist)`
- 46–47 `PlaylistDao.renameLocal(playlistId, name)`
- 50–52 `PlaylistDao.getBuiltInPlaylists()`
- 54–59 `PlaylistDao.getPlaylistWithMediaItems(playlistId)`

### Referências prováveis

- [Playlist](#main-logic-data-db-entity-playlist) via `PLAYLIST_TABLE_NAME · Playlist`
- [PlaylistWithMediaItem](#main-logic-data-db-entity-playlistwithmediaitem) via `PlaylistWithMediaItem`

**Referenciado por** [AppDatabase](#main-logic-data-db-appdatabase)

<a id="main-logic-data-db-entity-mediaitem"></a>
## main/logic/data/db/entity/MediaItem.kt

Representa a identidade de uma faixa no banco usado pelas playlists. O identificador vincula a linha do banco à faixa encontrada no índice. O objeto de reprodução pertence ao Media3.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/data/db/entity/MediaItem.kt) · `0df0c5f310fc`

- 7 `MEDIA_ITEM_TABLE_NAME`
- 9–18 `MediaItem`
- 15–17 `MediaItem.Companion`
- 16 `MediaItem.Companion.MEDIA_ITEM_ID_COLUMN`

**Referenciado por** [MediaItemDao](#main-logic-data-db-dao-mediaitemdao), [DatabaseUtils](#main-logic-utils-databaseutils), [LibraryPlaylists](#main-ui-libraryplaylists)

<a id="main-logic-data-db-entity-mediaitemwithplaylist"></a>
## main/logic/data/db/entity/MediaItemWithPlaylist.kt

Projeta uma faixa com as playlists relacionadas para leitura pelo Room. Use esta direção da relação ao partir de uma música para descobrir em quais listas ela aparece.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/data/db/entity/MediaItemWithPlaylist.kt) · `551d80947fb5`

- 7–19 `MediaItemWithPlaylist`

**Referenciado por** [MediaItemDao](#main-logic-data-db-dao-mediaitemdao)

<a id="main-logic-data-db-entity-playlist"></a>
## main/logic/data/db/entity/Playlist.kt

Declara os campos persistidos de playlist, incluindo identificador, nome e capa. A composição da lista está na tabela de associação. O registro da playlist pode existir sem músicas.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/data/db/entity/Playlist.kt) · `6c0bc9d658d7`

- 7 `PLAYLIST_TABLE_NAME`
- 9–24 `Playlist`
- 19–23 `Playlist.Companion`
- 20 `Playlist.Companion.PLAYLIST_ID_COLUMN`
- 21 `Playlist.Companion.NAME_COLUMN`
- 22 `Playlist.Companion.PLAYLIST_COVER_COLUMN`

**Referenciado por** [PlaylistDao](#main-logic-data-db-dao-playlistdao), [DatabaseUtils](#main-logic-utils-databaseutils), [LibraryPlaylists](#main-ui-libraryplaylists)

<a id="main-logic-data-db-entity-playlistmediaitemcrossref"></a>
## main/logic/data/db/entity/PlaylistMediaItemCrossRef.kt

Representa o vínculo entre os identificadores de faixa e playlist nas consultas de associação. Cada par liga uma lista a uma faixa. Confira a inserção de vínculos no MediaItemDao e a recuperação em PlaylistDao.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/data/db/entity/PlaylistMediaItemCrossRef.kt) · `68ea3aeac31d`

- 8 `PLAYLIST_MEDIA_ITEM_CROSS_REF_TABLE_NAME`
- 10–44 `PlaylistMediaItemCrossRef`
- 40–43 `PlaylistMediaItemCrossRef.Companion`
- 41 `PlaylistMediaItemCrossRef.Companion.PLAYLIST_ID_COLUMN`
- 42 `PlaylistMediaItemCrossRef.Companion.MEDIA_ITEM_ID_COLUMN`

**Referenciado por** [MediaItemDao](#main-logic-data-db-dao-mediaitemdao), [DatabaseUtils](#main-logic-utils-databaseutils), [LibraryPlaylists](#main-ui-libraryplaylists)

<a id="main-logic-data-db-entity-playlistwithmediaitem"></a>
## main/logic/data/db/entity/PlaylistWithMediaItem.kt

Projeta uma playlist e suas faixas relacionadas para leitura pelo Room. Use esta projeção para consultar a lista com seus itens. Para ordem explícita de uma lista local, confira orderedTracks.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/data/db/entity/PlaylistWithMediaItem.kt) · `4045e4475bc3`

- 7–19 `PlaylistWithMediaItem`

**Referenciado por** [PlaylistDao](#main-logic-data-db-dao-playlistdao), [DatabaseUtils](#main-logic-utils-databaseutils), [LibraryViewModel](#main-ui-libraryviewmodel)

<a id="main-logic-utils-calculationutils"></a>
## main/logic/utils/CalculationUtils.kt

Formata duração e data e fornece cálculos de transparência, limites e interpolação. lerp e lerpInv fazem a conversão entre fração e intervalo. saturate e lerpInvSat limitam a saída.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/CalculationUtils.kt) · `86001571e86b`

- 26–102 `CalculationUtils`
- 32–47 `CalculationUtils.convertDurationToTimeStamp(duration)`
- 49–59 `CalculationUtils.convertUnixTimestampToMonthDay(unixTimestamp)`
- 61–71 `CalculationUtils.setAlphaComponent(color, alpha)`
- 73–75 `CalculationUtils.constrain(amount, low, high)`
- 78–80 `CalculationUtils.lerp(start, stop, amount)`
- 82–90 `CalculationUtils.lerpInv(a, b, value)`
- 92–95 `CalculationUtils.saturate(value)`
- 97–100 `CalculationUtils.lerpInvSat(a, b, value)`

**Referenciado por** [Sorter](#main-ui-adapters-sorter)

<a id="main-logic-utils-circularshuffleorder"></a>
## main/logic/utils/CircularShuffleOrder.kt

Constrói a ordem aleatória circular a partir da faixa inicial e mantém o índice inverso. Os métodos de navegação retornam os índices seguinte e anterior. cloneAndInsert e cloneAndRemove adaptam a sequência às mudanças da fila.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/CircularShuffleOrder.kt) · `dbd51833c842`

- 10–168 `CircularShuffleOrder`
- 19 `CircularShuffleOrder.indexInShuffled`
- 27–48 `CircularShuffleOrder.Companion`
- 28 `CircularShuffleOrder.Companion.TAG`
- 29–38 `CircularShuffleOrder.Companion.calculateShuffledList(offset, length, random)`
- 40–47 `CircularShuffleOrder.Companion.calculateListWithFirstIndex(shuffled, firstIndex)`
- 50–51 `CircularShuffleOrder.CircularShuffleOrder`
- 53–54 `CircularShuffleOrder.CircularShuffleOrder`
- 56–57 `CircularShuffleOrder.CircularShuffleOrder`
- 59–61 `CircularShuffleOrder.getLength()`
- 63–66 `CircularShuffleOrder.getNextIndex(index)`
- 68–71 `CircularShuffleOrder.getPreviousIndex(index)`
- 73–75 `CircularShuffleOrder.getLastIndex()`
- 77–79 `CircularShuffleOrder.getFirstIndex()`
- 81–109 `CircularShuffleOrder.cloneAndInsert(insertionIndex, insertionCount)`
- 111–127 `CircularShuffleOrder.cloneAndRemove(indexFrom, indexToExclusive)`
- 129–132 `CircularShuffleOrder.cloneAndClear()`
- 134–166 `CircularShuffleOrder.Persistent`
- 135 `CircularShuffleOrder.Persistent.Persistent`
- 136–143 `CircularShuffleOrder.Persistent.Companion`
- 137–142 `CircularShuffleOrder.Persistent.Companion.deserialize(data)`
- 145–147 `CircularShuffleOrder.Persistent.toString()`
- 149–165 `CircularShuffleOrder.Persistent.toFactory(controller)`

**Referenciado por** [CicadaPlaybackService](#main-logic-cicadaplaybackservice), [LastPlayedManager](#main-logic-utils-lastplayedmanager), [EndedWorkaroundPlayer](#main-logic-utils-exoplayer-endedworkaroundplayer)

<a id="main-logic-utils-colorutils"></a>
## main/logic/utils/ColorUtils.kt

Ajusta componentes HSL e resolve variações de cor pelos utilitários Android. manipulateHsl altera a cor de entrada. Para papéis semânticos da interface Compose consulte CicadaColors.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/ColorUtils.kt) · `fc59e7ae8483`

- 24–64 `ColorUtils`
- 26–37 `ColorUtils.ColorType`
- 32 `ColorUtils.ColorType.COLOR_BACKGROUND_TINTED`
- 33 `ColorUtils.ColorType.COLOR_BACKGROUND_ELEVATED`
- 34 `ColorUtils.ColorType.COLOR_BACKGROUND`
- 35 `ColorUtils.ColorType.TOOLBAR_ELEVATED`
- 36 `ColorUtils.ColorType.COLOR_CONTRAST_FAINTED`
- 39–60 `ColorUtils.manipulateHsl(color, colorType, context)`
- 62–63 `ColorUtils.getColor(color, colorType, context)`

### Referências prováveis

- [EnvUtils](#main-logic-utils-envutils) via `EnvUtils`

<a id="main-logic-utils-databaseutils"></a>
## main/logic/utils/DatabaseUtils.kt

Localiza ou cria listas internas e aplica operações de favoritos sobre os DAOs. getPrivatePlaylist encontra a lista interna. favouriteSong e removeFavouriteSong alteram um item, addFavorites atende a seleção em lote.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/DatabaseUtils.kt) · `b8c907ae2c23`

- 14–161 `DatabaseUtils`
- 16–49 `DatabaseUtils.getPrivatePlaylist(libraryViewModel, context)`
- 51–72 `DatabaseUtils.addFavorites(ids, model, context)`
- 74–99 `DatabaseUtils.addSongToPlaylist(mediaItemId, playlistId, libraryViewModel, context)`
- 101–126 `DatabaseUtils.removeFromPlaylist(mediaItemId, playlistId, libraryViewModel, context)`
- 128–134 `DatabaseUtils.favouriteSong(mediaItemId, libraryViewModel, context)`
- 136–142 `DatabaseUtils.removeFavouriteSong(mediaItemId, libraryViewModel, context)`
- 144–149 `DatabaseUtils.checkIfFavourite(mediaItemId, libraryViewModel)`
- 151–160 `DatabaseUtils.isFavourite(mediaItemId, libraryViewModel)`

### Referências prováveis

- [AppDatabase](#main-logic-data-db-appdatabase) via `AppDatabase`
- [MediaItem](#main-logic-data-db-entity-mediaitem) via `MediaItem`
- [Playlist](#main-logic-data-db-entity-playlist) via `Playlist`
- [PlaylistMediaItemCrossRef](#main-logic-data-db-entity-playlistmediaitemcrossref) via `PlaylistMediaItemCrossRef`
- [PlaylistWithMediaItem](#main-logic-data-db-entity-playlistwithmediaitem) via `PlaylistWithMediaItem`
- [LibraryViewModel](#main-ui-libraryviewmodel) via `LibraryViewModel`

**Referenciado por** [LibraryViewModel](#main-ui-libraryviewmodel), [TrackMenu](#main-ui-compose-trackmenu), [FullPlayer](#main-ui-compose-player-fullplayer)

<a id="main-logic-utils-embeddedartwork"></a>
## main/logic/utils/EmbeddedArtwork.kt

Lê a imagem embutida no arquivo local, controla acessos simultâneos e mantém capas em memória. read consulta a imagem pela identidade do arquivo e extract faz a extração. A política de prioridade está em CoverLoader.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/EmbeddedArtwork.kt) · `e770ce2959fc`

- 13–44 `EmbeddedArtwork`
- 16 `EmbeddedArtwork.locks`
- 17–19 `EmbeddedArtwork.covers`
- 21–32 `EmbeddedArtwork.read(uri)`
- 34–43 `EmbeddedArtwork.extract(file)`

**Referenciado por** [CoverLoader](#main-ui-compose-coverloader)

<a id="main-logic-utils-embeddedcredits"></a>
## main/logic/utils/EmbeddedCredits.kt

Indexa presença de textos longos, selo, humor, IDs Brainz, ano e BPM. Recupera créditos extensos sob demanda. indexCredits grava no Bundle os sinalizadores de texto e campos compactos. Note separa informações de faixa, artista e álbum.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/EmbeddedCredits.kt) · `dfcd69f61801`

- 5–11 `Note`
- 8 `Note.ARTIST`
- 9 `Note.ALBUM`
- 10 `Note.SONG`
- 13 `text(note)`
- 15–26 `indexCredits(tags)`

### Referências prováveis

- [FlacTags](#main-logic-utils-flactags) via `FlacTags`

**Referenciado por** [FlacCache](#main-logic-utils-flaccache), [MediaStoreUtils](#main-logic-utils-mediastoreutils), [CatalogPresentation](#main-ui-compose-catalogpresentation), [ArtistPage](#main-ui-compose-library-artistpage), [Details](#main-ui-compose-library-details)

<a id="main-logic-utils-envutils"></a>
## main/logic/utils/EnvUtils.kt

Consulta o modo escuro da configuração Android para chamadas fora do Compose. isDarkMode atende código baseado em configuração. CicadaTheme faz a escolha do esquema no Compose.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/EnvUtils.kt) · `c785aa4df999`

- 6–12 `EnvUtils`
- 8–10 `EnvUtils.isDarkMode(context)`

**Referenciado por** [ColorUtils](#main-logic-utils-colorutils)

<a id="main-logic-utils-fileoputils"></a>
## main/logic/utils/FileOpUtils.kt

Lê e grava mapas de pares chave e valor nas preferências compartilhadas. Os dois métodos usam o mesmo formato em preferências. Ao mudar a gravação confira a leitura dos registros antigos.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/FileOpUtils.kt) · `ee5745f20677`

- 6–33 `FileOpUtils`
- 7–20 `FileOpUtils.readHashMapFromSharedPreferences(sharedPreferences, key)`
- 22–32 `FileOpUtils.writeHashMapToSharedPreferences(sharedPreferences, key, hashMap)`

<a id="main-logic-utils-flaccache"></a>
## main/logic/utils/FlacCache.kt

Reaproveita os campos FLAC indexados enquanto a assinatura do arquivo permanece válida. read compara a assinatura atual com os campos armazenados. O scanner limita a vida do cache ao ciclo de leitura.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/FlacCache.kt) · `77d7141f371e`

- 12–102 `FlacCache`
- 14–15 `FlacCache.hits`
- 16–17 `FlacCache.misses`
- 18–19 `FlacCache.fileNanos`
- 21–24 `FlacCache.indexKeys`
- 25 `FlacCache.file`
- 26 `FlacCache.database`
- 27 `FlacCache.lookup`
- 29–36 `FlacCache.open()`
- 38–68 `FlacCache.read(audio, generation, modified, size, mp3)`
- 70–87 `FlacCache.readFile(audio, mp3, stamp)`
- 89–101 `FlacCache.close()`

### Referências prováveis

- [EmbeddedCredits](#main-logic-utils-embeddedcredits) via `Note`
- [FlacTags](#main-logic-utils-flactags) via `FlacReader · FlacTags`
- [Id3Tags](#main-logic-utils-id3tags) via `Id3Tags`

**Referenciado por** [MediaStoreUtils](#main-logic-utils-mediastoreutils)

<a id="main-logic-utils-flactags"></a>
## main/logic/utils/FlacTags.kt

Interpreta comentários FLAC, campos repetidos, números, datas e tipos de lançamento. FlacReader decodifica os comentários. FlacTags expõe acesso simples, repetido e numérico, além de identificadores e tipo de lançamento.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/FlacTags.kt) · `0c4bd474441d`

- 15–58 `FlacTags`
- 16–20 `FlacTags.fields`
- 22–31 `FlacTags.byName`
- 32 `FlacTags.values(key)`
- 34 `FlacTags.get(key)`
- 35 `FlacTags.number(key)`
- 37 `FlacTags.id(key)`
- 38 `FlacTags.bpm`
- 39–40 `FlacTags.originalYear`
- 42–49 `FlacTags.releaseType(compilation)`
- 51–57 `FlacTags.Companion`
- 52–53 `FlacTags.Companion.discoveryKeys`
- 54–55 `FlacTags.Companion.typeKeys`
- 56 `FlacTags.Companion.EMPTY`
- 60–66 `FlacInfo`
- 68–134 `FlacReader`
- 70 `FlacReader.MAGIC`
- 72–117 `FlacReader.read(file)`
- 119–133 `FlacReader.decodeComments(bytes)`

**Referenciado por** [EmbeddedCredits](#main-logic-utils-embeddedcredits), [FlacCache](#main-logic-utils-flaccache), [MediaStoreUtils](#main-logic-utils-mediastoreutils), [CatalogPresentation](#main-ui-compose-catalogpresentation), [Details](#main-ui-compose-library-details)

**Testes relacionados** [FlacReaderTest](#test-flacreadertest), [DiscoveryTagsTest](#test-logic-utils-discoverytagstest)

<a id="main-logic-utils-foldercover"></a>
## main/logic/utils/FolderCover.kt

Valida a data da pasta e prioriza imagens locais para a capa do álbum.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/FolderCover.kt) · `c267f16867a7`

- 5–8 `FolderCover`
- 7 `FolderCover.validAt(stamp)`
- 10–37 `bestCover(files)`

**Referenciado por** [LibrarySnapshot](#main-logic-utils-librarysnapshot), [MediaStoreUtils](#main-logic-utils-mediastoreutils)

**Testes relacionados** [LibrarySnapshotTest](#test-logic-utils-librarysnapshottest)

<a id="main-logic-utils-id3tags"></a>
## main/logic/utils/Id3Tags.kt

Lê quadros ID3 e extrai campos de descoberta e identificadores sem carregar imagens desnecessárias. syncSafe interpreta tamanhos codificados. field relaciona os nomes dos quadros aos campos consumidos pela descoberta.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/Id3Tags.kt) · `6ed0617da329`

- 7–83 `Id3Tags`
- 10–17 `Id3Tags.names`
- 19–23 `Id3Tags.syncSafe()`
- 25–62 `Id3Tags.read(file)`
- 64–82 `Id3Tags.field(name, bytes)`

**Referenciado por** [FlacCache](#main-logic-utils-flaccache)

**Testes relacionados** [DiscoveryTagsTest](#test-logic-utils-discoverytagstest)

<a id="main-logic-utils-lastplayedmanager"></a>
## main/logic/utils/LastPlayedManager.kt

Salva e recupera a reprodução anterior, incluindo posição, fila e sequência embaralhada. save e restore tratam o estado persistido. eraseShuffleOrder descarta a ordem aleatória e os leitores internos decodificam valores e URIs.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/LastPlayedManager.kt) · `f4c79d4073a2`

- 43–280 `LastPlayedManager`
- 47–51 `LastPlayedManager.Companion`
- 48 `LastPlayedManager.Companion.TAG`
- 49–50 `LastPlayedManager.Companion.storage`
- 53 `LastPlayedManager.allowSavingState`
- 54 `LastPlayedManager.prefs`
- 56–62 `LastPlayedManager.eraseShuffleOrder()`
- 64 `LastPlayedManager.savedQueue`
- 66–142 `LastPlayedManager.save(queueChanged)`
- 144–279 `LastPlayedManager.restore(callback)`
- 282–288 `runCallback(callback, seed, parameter)`
- 290–319 `SafeDelimitedStringConcat`
- 291 `SafeDelimitedStringConcat.b`
- 292 `SafeDelimitedStringConcat.hadFirst`
- 294–304 `SafeDelimitedStringConcat.append(s)`
- 306–308 `SafeDelimitedStringConcat.toString()`
- 310 `SafeDelimitedStringConcat.writeStringUnsafe(s)`
- 311 `SafeDelimitedStringConcat.writeBase64(b)`
- 312–313 `SafeDelimitedStringConcat.writeStringSafe(s)`
- 315 `SafeDelimitedStringConcat.writeInt(i)`
- 316 `SafeDelimitedStringConcat.writeLong(i)`
- 317 `SafeDelimitedStringConcat.writeBool(b)`
- 318 `SafeDelimitedStringConcat.writeUri(u)`
- 321–337 `SafeDelimitedStringDecat`
- 322 `SafeDelimitedStringDecat.items`
- 323 `SafeDelimitedStringDecat.pos`
- 325–328 `SafeDelimitedStringDecat.read()`
- 330 `SafeDelimitedStringDecat.readStringUnsafe()`
- 331 `SafeDelimitedStringDecat.readBase64()`
- 332 `SafeDelimitedStringDecat.readStringSafe()`
- 333 `SafeDelimitedStringDecat.readInt()`
- 334 `SafeDelimitedStringDecat.readLong()`
- 335 `SafeDelimitedStringDecat.readBool()`
- 336 `SafeDelimitedStringDecat.readUri()`

### Referências prováveis

- [QueueStorage](#main-core-playback-queuestorage) via `QueueStorage`
- [CircularShuffleOrder](#main-logic-utils-circularshuffleorder) via `CircularShuffleOrder`

**Referenciado por** [CicadaPlaybackService](#main-logic-cicadaplaybackservice)

<a id="main-logic-utils-librarysnapshot"></a>
## main/logic/utils/LibrarySnapshot.kt

Cache privado da biblioteca local para abertura a frio. Restaura faixas e coleções com os mesmos filtros e salva a leitura concluída de forma atômica. Não contém imagens, favoritos ou playlists locais do Room.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/LibrarySnapshot.kt) · `1164e1d9ca01`

- 18–77 `LibrarySnapshot`
- 20 `LibrarySnapshot.file`
- 21 `LibrarySnapshot.covers`
- 22–29 `LibrarySnapshot.filters`
- 31–48 `LibrarySnapshot.restore()`
- 50–76 `LibrarySnapshot.save(store)`
- 79–82 `text(value)`
- 83 `text()`
- 84–87 `id(value)`
- 88 `id()`
- 89 `count()`
- 91–125 `writeSong(song)`
- 127–151 `readSong()`
- 153–193 `writeLibrary(store)`
- 195–232 `readLibrary()`
- 234–243 `snapshotKey(filters, recursive, duration, imageAccess)`

### Referências prováveis

- [CicadaExtensions](#main-logic-cicadaextensions) via `appPreferences · hasImagePermission · hasScopedStorageWithMediaTypes`
- [FolderCover](#main-logic-utils-foldercover) via `FolderCover`
- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `Store`
- [MusicFolders](#main-logic-utils-musicfolders) via `MusicFolders`
- [TagSeparators](#main-logic-utils-tagseparators) via `TagSeparators`

**Referenciado por** [MediaStoreUtils](#main-logic-utils-mediastoreutils)

**Testes relacionados** [LibrarySnapshotTest](#test-logic-utils-librarysnapshottest)

<a id="main-logic-utils-listenbrainz"></a>
## main/logic/utils/ListenBrainz.kt

Baixa e armazena o perfil ListenBrainz, histórico e sugestões por usuário. Controla atualização e desconexão. refresh controla a atualização por usuário. download busca as seções, encode e decode preservam as linhas. A associação local pertence a BrainzShelves.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/ListenBrainz.kt) · `e333487169d6`

- 15–17 `BrainzTrack`
- 18–27 `BrainzProfile`
- 26 `BrainzProfile.Problem`
- 26 `BrainzProfile.Problem.MISSING`
- 26 `BrainzProfile.Problem.NETWORK`
- 26 `BrainzProfile.Problem.PARTIAL`
- 26 `BrainzProfile.Problem.VERIFICATION`
- 29 `objects()`
- 30 `items(key)`
- 31 `text(key)`
- 33–42 `brainzTrack(listenedAtMillis)`
- 44–48 `playlistRecordingId()`
- 50–215 `ListenBrainz`
- 52 `ListenBrainz.prefs`
- 53 `ListenBrainz.scope`
- 54–56 `ListenBrainz.state`
- 57 `ListenBrainz.profile`
- 58 `ListenBrainz.request`
- 59 `ListenBrainz.lastAttempt`
- 65–69 `ListenBrainz.disconnect()`
- 71–76 `ListenBrainz.enable(on)`
- 78–116 `ListenBrainz.refresh(force, username)`
- 118–127 `ListenBrainz.encode(rows)`
- 129–139 `ListenBrainz.decode(data)`
- 141 `ListenBrainz.get(path)`
- 143–207 `ListenBrainz.download(user, previous)`
- 209–214 `ListenBrainz.Companion`
- 210 `ListenBrainz.Companion.mixKeys`
- 211 `ListenBrainz.Companion.instance`
- 212–213 `ListenBrainz.Companion.get(context)`

### Referências prováveis

- [BrainzClient](#main-core-catalog-brainzclient) via `BrainzClient`

**Referenciado por** [ListenBrainzSettings](#main-ui-compose-listenbrainzsettings), [BrainzShelves](#main-ui-compose-library-brainzshelves), [HomeFeed](#main-ui-compose-library-homefeed)

**Testes relacionados** [ListenBrainzTest](#test-ui-compose-library-listenbrainztest)

<a id="main-logic-utils-locallyrics"></a>
## main/logic/utils/LocalLyrics.kt

Procura arquivos de letra correspondentes ao áudio, inclusive na pasta escolhida pelo usuário. findDocuments localiza candidatos por nome. O leitor tenta TTML e depois LRC se o primeiro não produzir versos.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/LocalLyrics.kt) · `3e9c5d2ed802`

- 14–109 `LocalLyrics`
- 15 `LocalLyrics.FOLDER`
- 16 `LocalLyrics.STORAGE_PROVIDER`
- 17 `LocalLyrics.MAX_BYTES`
- 19–26 `LocalLyrics.load(context, music, folder, trim)`
- 28–65 `LocalLyrics.load(music, trim, fallback)`
- 67–82 `LocalLyrics.readText(input)`
- 84–108 `LocalLyrics.findDocuments(context, tree, parent, stem)`

### Referências prováveis

- [LrcUtils](#main-logic-utils-lrcutils) via `LrcUtils`
- [TtmlLyrics](#main-logic-utils-ttmllyrics) via `TtmlLyrics`

**Referenciado por** [CicadaPlaybackService](#main-logic-cicadaplaybackservice), [Settings](#main-ui-compose-settings)

**Testes relacionados** [LocalLyricsTest](#test-locallyricstest)

<a id="main-logic-utils-lrcutils"></a>
## main/logic/utils/LrcUtils.kt

Extrai e interpreta letras LRC, metadados e marcações de tempo. parseLrcString interpreta a marcação temporal, parseSpeakerLabel separa vozes e os auxiliares de decodificação tratam texto embutido.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/LrcUtils.kt) · `dbc05020a6b1`

- 15–291 `LrcUtils`
- 17 `LrcUtils.TAG`
- 19–28 `LrcUtils.Label`
- 21 `LrcUtils.Label.Male`
- 22 `LrcUtils.Label.Female`
- 23 `LrcUtils.Label.Duet`
- 24 `LrcUtils.Label.Background`
- 25 `LrcUtils.Label.Voice1`
- 26 `LrcUtils.Label.Voice2`
- 27 `LrcUtils.Label.None`
- 30–56 `LrcUtils.extractAndParseLyrics(metadata, trim)`
- 58–254 `LrcUtils.parseLrcString(lrcContent, trim)`
- 256–284 `LrcUtils.parseSpeakerLabel(labelContent, firstVoice)`
- 286–290 `LrcUtils.parseTime(timeString)`
- 293–379 `UsltFrameDecoder`
- 297–378 `UsltFrameDecoder.Companion`
- 298 `UsltFrameDecoder.Companion.ID3_TEXT_ENCODING_ISO_8859_1`
- 299 `UsltFrameDecoder.Companion.ID3_TEXT_ENCODING_UTF_16`
- 300 `UsltFrameDecoder.Companion.ID3_TEXT_ENCODING_UTF_16BE`
- 301 `UsltFrameDecoder.Companion.ID3_TEXT_ENCODING_UTF_8`
- 303–321 `UsltFrameDecoder.Companion.decode(id3Data)`
- 323–331 `UsltFrameDecoder.Companion.getCharsetName(encodingByte)`
- 333–350 `UsltFrameDecoder.Companion.indexOfEos(data, fromIndex, encoding)`
- 352–359 `UsltFrameDecoder.Companion.indexOfZeroByte(data, fromIndex)`
- 361–366 `UsltFrameDecoder.Companion.delimiterLength(encodingByte)`
- 368–377 `UsltFrameDecoder.Companion.decodeStringIfValid(data, from, to, charset)`

### Referências prováveis

- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `MediaStoreUtils`

**Referenciado por** [LocalLyrics](#main-logic-utils-locallyrics)

**Testes relacionados** [LocalLyricsTest](#test-locallyricstest), [LrcUtilsTest](#test-lrcutilstest)

<a id="main-logic-utils-mediastoreutils"></a>
## main/logic/utils/MediaStoreUtils.kt

Lê o MediaStore, reúne faixas e coleções, constrói o índice e publica a biblioteca atualizada. readLibrary monta itens e pastas. updateLibraryWithInCoroutine publica o cache na abertura e constrói LibraryIndex para cada leitura. CicadaScan registra tempos por fase. deleteSong é uma operação separada.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/MediaStoreUtils.kt) · `d04aa24804d7`

- 65–904 `MediaStoreUtils`
- 71 `MediaStoreUtils.TAG`
- 72 `MediaStoreUtils.DEBUG_MISSING_SONG`
- 74–78 `MediaStoreUtils.Item`
- 75 `MediaStoreUtils.Item.id`
- 76 `MediaStoreUtils.Item.title`
- 77 `MediaStoreUtils.Item.songList`
- 80–91 `MediaStoreUtils.Album`
- 84 `MediaStoreUtils.Album.id`
- 85 `MediaStoreUtils.Album.title`
- 86 `MediaStoreUtils.Album.artist`
- 87 `MediaStoreUtils.Album.artistId`
- 88 `MediaStoreUtils.Album.albumYear`
- 89 `MediaStoreUtils.Album.cover`
- 90 `MediaStoreUtils.Album.songList`
- 93–101 `MediaStoreUtils.AlbumImpl`
- 103–111 `MediaStoreUtils.Artist`
- 113–120 `MediaStoreUtils.Genre`
- 122–129 `MediaStoreUtils.Date`
- 131–138 `MediaStoreUtils.Playlist`
- 140–149 `MediaStoreUtils.Lyric`
- 151–178 `MediaStoreUtils.RecentlyAdded`
- 155 `MediaStoreUtils.RecentlyAdded.rawList`
- 156 `MediaStoreUtils.RecentlyAdded.filteredList`
- 157–163 `MediaStoreUtils.RecentlyAdded.minAddDate`
- 164–177 `MediaStoreUtils.RecentlyAdded.songList`
- 180–182 `MediaStoreUtils.ManuScript`
- 184–190 `MediaStoreUtils.CarouselType`
- 185 `MediaStoreUtils.CarouselType.DAILY_SHUFFLE`
- 186 `MediaStoreUtils.CarouselType.MEET_AGAIN`
- 187 `MediaStoreUtils.CarouselType.NEW_DELIVERY`
- 188 `MediaStoreUtils.CarouselType.GENRE_SHUFFLE`
- 189 `MediaStoreUtils.CarouselType.CUSTOM`
- 192–198 `MediaStoreUtils.HomepageCarouselHolder`
- 200–215 `MediaStoreUtils.LibraryStoreClass`
- 217–233 `MediaStoreUtils.FileNode`
- 220 `MediaStoreUtils.FileNode.folderList`
- 221 `MediaStoreUtils.FileNode.songList`
- 222–223 `MediaStoreUtils.FileNode.albumId`
- 225–232 `MediaStoreUtils.FileNode.addSong(item, id)`
- 235–249 `MediaStoreUtils.handleMediaFolder(path, rootNode)`
- 251–258 `MediaStoreUtils.addToFolders(file, root, shallow, song, albumId)`
- 260–702 `MediaStoreUtils.readLibrary(context, cache, coverFolders, progress)`
- 704–748 `MediaStoreUtils.resolveCovers(folders, cached, progress)`
- 750–782 `MediaStoreUtils.updateLibraryWithInCoroutine(libraryViewModel, context)`
- 784–802 `MediaStoreUtils.publish(libraryViewModel, context, pairObject, index)`
- 804–815 `MediaStoreUtils.dummyMediaItem(id, title)`
- 817–902 `MediaStoreUtils.deleteSong(context, item)`

### Referências prováveis

- [CicadaExtensions](#main-logic-cicadaextensions) via `appPreferences · getColumnIndexOrNull · hasAlbumArtistIdInMediaStore · hasImagePermission · hasImprovedMediaStore · hasScopedStorageV1 · hasScopedStorageV2 · hasScopedStorageWithMediaTypes · putIfAbsentSupport`
- [EmbeddedCredits](#main-logic-utils-embeddedcredits) via `indexCredits`
- [FlacCache](#main-logic-utils-flaccache) via `FlacCache`
- [FlacTags](#main-logic-utils-flactags) via `FlacTags`
- [FolderCover](#main-logic-utils-foldercover) via `FolderCover · bestCover`
- [LibrarySnapshot](#main-logic-utils-librarysnapshot) via `LibrarySnapshot · readLibrary`
- [MusicFolders](#main-logic-utils-musicfolders) via `MusicFolders`
- [TagSeparators](#main-logic-utils-tagseparators) via `TagSeparators`
- [LibraryIndex](#main-ui-libraryindex) via `LibraryIndex`
- [LibraryViewModel](#main-ui-libraryviewmodel) via `LibraryScan · LibraryViewModel`

**Referenciado por** [CicadaPlaybackService](#main-logic-cicadaplaybackservice), [LibrarySnapshot](#main-logic-utils-librarysnapshot), [LrcUtils](#main-logic-utils-lrcutils), [LibraryIndex](#main-ui-libraryindex), [LibraryPlaylists](#main-ui-libraryplaylists), [LibraryViewModel](#main-ui-libraryviewmodel), [CatalogPresentation](#main-ui-compose-catalogpresentation), [PlaylistEditor](#main-ui-compose-playlisteditor), [TrackMenu](#main-ui-compose-trackmenu), [AlbumFavorites](#main-ui-compose-library-albumfavorites), [AlbumMenu](#main-ui-compose-library-albummenu), [ArtistPage](#main-ui-compose-library-artistpage), [BrainzShelves](#main-ui-compose-library-brainzshelves), [Browse](#main-ui-compose-library-browse), [Collection](#main-ui-compose-library-collection), [DetailSort](#main-ui-compose-library-detailsort), [Details](#main-ui-compose-library-details), [Home](#main-ui-compose-library-home), [HomeCards](#main-ui-compose-library-homecards), [HomeFeed](#main-ui-compose-library-homefeed), [HomeShelves](#main-ui-compose-library-homeshelves), [MediaRows](#main-ui-compose-library-mediarows), [PersonalMixes](#main-ui-compose-library-personalmixes), [PlaylistArtwork](#main-ui-compose-library-playlistartwork), [PlaylistFavorites](#main-ui-compose-library-playlistfavorites)

**Testes relacionados** [LibraryNavigationTest](#test-ui-compose-library-librarynavigationtest)

<a id="main-logic-utils-musicfolders"></a>
## main/logic/utils/MusicFolders.kt

Decide quais caminhos de áudio entram na biblioteca conforme raízes e busca recursiva. includes diferencia inclusão direta e recursiva e respeita fronteiras de diretório. Uma seleção vazia inclui todas as pastas.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/MusicFolders.kt) · `75a646d4d1a4`

- 3–10 `MusicFolders`
- 4 `MusicFolders.PATHS`
- 5 `MusicFolders.RECURSIVE`
- 7–9 `MusicFolders.includes(parent, roots, recursive)`

**Referenciado por** [LibrarySnapshot](#main-logic-utils-librarysnapshot), [MediaStoreUtils](#main-logic-utils-mediastoreutils), [Settings](#main-ui-compose-settings)

**Testes relacionados** [MusicFoldersTest](#test-logic-utils-musicfolderstest)

<a id="main-logic-utils-playcounts"></a>
## main/logic/utils/PlayCounts.kt

Observa eventos do player e registra duração e mudança de faixa para contabilizar as escutas. transition troca a faixa observada. schedule e checkpoint registram avanços e pause encerra o trecho de escuta ativo.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/PlayCounts.kt) · `b13834e1d35a`

- 11–80 `PlayCounts`
- 14 `PlayCounts.counts`
- 15 `PlayCounts.history`
- 16 `PlayCounts.attempt`
- 17 `PlayCounts.threshold`
- 18 `PlayCounts.startedAt`
- 19 `PlayCounts.manualChange`
- 20 `PlayCounts.qualify`
- 22–25 `PlayCounts.transition(reason)`
- 27–45 `PlayCounts.onEvents(player, events)`
- 47–50 `PlayCounts.schedule()`
- 52–68 `PlayCounts.checkpoint(playing, skip)`
- 70 `PlayCounts.pause()`
- 72–79 `PlayCounts.Companion`
- 73 `PlayCounts.Companion.preferences(context)`
- 75–76 `PlayCounts.Companion.lastPlayedAt(snapshot, mediaId)`
- 78 `PlayCounts.Companion.lastPlayedKey(mediaId)`

### Referências prováveis

- [ListeningHistory](#main-core-recommendation-listeninghistory) via `ListeningHistory`
- [ListeningProfile](#main-core-recommendation-listeningprofile) via `Listen`

**Referenciado por** [Recommendations](#main-core-recommendation-recommendations), [CicadaPlaybackService](#main-logic-cicadaplaybackservice), [SymfoniumImport](#main-ui-compose-symfoniumimport), [ArtistPage](#main-ui-compose-library-artistpage), [HomeFeed](#main-ui-compose-library-homefeed)

<a id="main-logic-utils-tagseparators"></a>
## main/logic/utils/TagSeparators.kt

Separa nomes de artistas e gêneros conforme os delimitadores independentes de cada preferência. split aplica a preferência do campo selecionado. Sem delimitadores definidos, conserva o nome completo.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/TagSeparators.kt) · `4dd409ad33c9`

- 3–26 `TagSeparators`
- 5–8 `TagSeparators.Companion`
- 6 `TagSeparators.Companion.ARTISTS`
- 7 `TagSeparators.Companion.GENRES`
- 10–11 `TagSeparators.delimiters`
- 13–25 `TagSeparators.split(tags)`

**Referenciado por** [LibrarySnapshot](#main-logic-utils-librarysnapshot), [MediaStoreUtils](#main-logic-utils-mediastoreutils), [TagSettings](#main-ui-compose-tagsettings)

**Testes relacionados** [TagSeparatorsTest](#test-logic-utils-tagseparatorstest)

<a id="main-logic-utils-ttmllyrics"></a>
## main/logic/utils/TtmlLyrics.kt

Interpreta letras TTML, tempos dos elementos, versos e palavras sincronizadas. time interpreta a escala temporal. start e end delimitam o elemento e readLine monta a letra com as palavras.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/TtmlLyrics.kt) · `c967434995b2`

- 12–158 `TtmlLyrics`
- 14 `TtmlLyrics.offset`
- 15 `TtmlLyrics.whitespace`
- 17–33 `TtmlLyrics.time(value)`
- 35–41 `TtmlLyrics.attribute(key)`
- 43 `TtmlLyrics.start()`
- 44–45 `TtmlLyrics.end(start)`
- 47–87 `TtmlLyrics.parse(xml, trim)`
- 89–157 `TtmlLyrics.readLine(element, label, trim, background, fallbackStart)`

**Referenciado por** [LocalLyrics](#main-logic-utils-locallyrics)

**Testes relacionados** [LocalLyricsTest](#test-locallyricstest)

<a id="main-logic-utils-exoplayer-cicadaextractorsfactory"></a>
## main/logic/utils/exoplayer/CicadaExtractorsFactory.kt

Define a ordem de extratores de mídia e a disponibilidade de extensões de formato. Os métodos de configuração ajustam flags por contêiner e busca por taxa constante antes da criação dos extratores.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/exoplayer/CicadaExtractorsFactory.kt) · `99b9498bc212`

- 25–232 `CicadaExtractorsFactory`
- 27–46 `CicadaExtractorsFactory.Companion`
- 28–29 `CicadaExtractorsFactory.Companion.DEFAULT_EXTRACTOR_ORDER`
- 30–39 `CicadaExtractorsFactory.Companion.FLAC_EXTENSION_LOADER`
- 40–45 `CicadaExtractorsFactory.Companion.MIDI_EXTENSION_LOADER`
- 47 `CicadaExtractorsFactory.constantBitrateSeekingEnabled`
- 48 `CicadaExtractorsFactory.constantBitrateSeekingAlwaysEnabled`
- 49 `CicadaExtractorsFactory.adtsFlags`
- 50 `CicadaExtractorsFactory.flacFlags`
- 51 `CicadaExtractorsFactory.matroskaFlags`
- 52 `CicadaExtractorsFactory.mp4Flags`
- 53 `CicadaExtractorsFactory.fragmentedMp4Flags`
- 54 `CicadaExtractorsFactory.mp3Flags`
- 56–60 `CicadaExtractorsFactory.setConstantBitrateSeekingEnabled(constantBitrateSeekingEnabled)`
- 62–66 `CicadaExtractorsFactory.setConstantBitrateSeekingAlwaysEnabled(constantBitrateSeekingAlwaysEnabled)`
- 68–72 `CicadaExtractorsFactory.setAdtsExtractorFlags(flags)`
- 74–78 `CicadaExtractorsFactory.setFlacExtractorFlags(flags)`
- 80–84 `CicadaExtractorsFactory.setMatroskaExtractorFlags(flags)`
- 86–90 `CicadaExtractorsFactory.setMp4ExtractorFlags(flags)`
- 92–96 `CicadaExtractorsFactory.setFragmentedMp4ExtractorFlags(flags)`
- 98–102 `CicadaExtractorsFactory.setMp3ExtractorFlags(flags)`
- 104–107 `CicadaExtractorsFactory.createExtractors()`
- 109–134 `CicadaExtractorsFactory.createExtractors(uri, responseHeaders)`
- 136–181 `CicadaExtractorsFactory.addExtractorsForFileType(fileType, extractors)`
- 183–221 `CicadaExtractorsFactory.ExtensionLoader`
- 184 `CicadaExtractorsFactory.ExtensionLoader.extensionLoaded`
- 186–187 `CicadaExtractorsFactory.ExtensionLoader.extractorConstructor`
- 189–200 `CicadaExtractorsFactory.ExtensionLoader.getExtractor(constructorParams)`
- 202–220 `CicadaExtractorsFactory.ExtensionLoader.maybeLoadExtractorConstructor()`
- 223–231 `CicadaExtractorsFactory.ConstructorSupplier`
- 224–230 `CicadaExtractorsFactory.ConstructorSupplier.getConstructor()`

**Referenciado por** [CicadaMediaSourceFactory](#main-logic-utils-exoplayer-cicadamediasourcefactory)

<a id="main-logic-utils-exoplayer-cicadamediasourcefactory"></a>
## main/logic/utils/exoplayer/CicadaMediaSourceFactory.kt

Cria fontes para reprodução e delega a leitura conforme o tipo de mídia e a configuração do player. A fábrica concentra configuração de fontes, transmissão ao vivo e imagens externas. Para ordem da fila, siga o controlador.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/exoplayer/CicadaMediaSourceFactory.kt) · `96e2173a177b`

- 37–500 `CicadaMediaSourceFactory`
- 42–43 `CicadaMediaSourceFactory.delegateFactoryLoader`
- 44 `CicadaMediaSourceFactory.serverSideAdInsertionMediaSourceFactory`
- 45 `CicadaMediaSourceFactory.externalImageLoader`
- 46 `CicadaMediaSourceFactory.loadErrorHandlingPolicy`
- 47 `CicadaMediaSourceFactory.liveTargetOffsetMs`
- 48 `CicadaMediaSourceFactory.liveMinOffsetMs`
- 49 `CicadaMediaSourceFactory.liveMaxOffsetMs`
- 50 `CicadaMediaSourceFactory.liveMinSpeed`
- 51 `CicadaMediaSourceFactory.liveMaxSpeed`
- 53–57 `CicadaMediaSourceFactory.CicadaMediaSourceFactory`
- 59–61 `CicadaMediaSourceFactory.CicadaMediaSourceFactory`
- 72–76 `CicadaMediaSourceFactory.setExternalImageLoader(externalImageLoader)`
- 78–82 `CicadaMediaSourceFactory.setLiveTargetOffsetMs(liveTargetOffsetMs)`
- 84–88 `CicadaMediaSourceFactory.setLiveMinOffsetMs(liveMinOffsetMs)`
- 90–94 `CicadaMediaSourceFactory.setLiveMaxOffsetMs(liveMaxOffsetMs)`
- 96–100 `CicadaMediaSourceFactory.setLiveMinSpeed(minSpeed)`
- 102–106 `CicadaMediaSourceFactory.setLiveMaxSpeed(maxSpeed)`
- 108–116 `CicadaMediaSourceFactory.setCmcdConfigurationFactory(cmcdConfigurationFactory)`
- 118–120 `CicadaMediaSourceFactory.setDrmSessionManagerProvider(param)`
- 122–131 `CicadaMediaSourceFactory.setLoadErrorHandlingPolicy(loadErrorHandlingPolicy)`
- 133–136 `CicadaMediaSourceFactory.getSupportedTypes()`
- 138–242 `CicadaMediaSourceFactory.createMediaSource(inMediaItem)`
- 244–430 `CicadaMediaSourceFactory.DelegateFactoryLoader`
- 248–249 `CicadaMediaSourceFactory.DelegateFactoryLoader.mediaSourceFactorySuppliers`
- 250 `CicadaMediaSourceFactory.DelegateFactoryLoader.supportedTypes`
- 251 `CicadaMediaSourceFactory.DelegateFactoryLoader.mediaSourceFactories`
- 252 `CicadaMediaSourceFactory.DelegateFactoryLoader.dataSourceFactory`
- 253 `CicadaMediaSourceFactory.DelegateFactoryLoader.cmcdConfigurationFactory`
- 254 `CicadaMediaSourceFactory.DelegateFactoryLoader.drmSessionManagerProvider`
- 255 `CicadaMediaSourceFactory.DelegateFactoryLoader.loadErrorHandlingPolicy`
- 257–260 `CicadaMediaSourceFactory.DelegateFactoryLoader.getSupportedTypes()`
- 262–295 `CicadaMediaSourceFactory.DelegateFactoryLoader.getMediaSourceFactory(contentType)`
- 297–303 `CicadaMediaSourceFactory.DelegateFactoryLoader.setDataSourceFactory(dataSourceFactory)`
- 305–313 `CicadaMediaSourceFactory.DelegateFactoryLoader.setCmcdConfigurationFactory(cmcdConfigurationFactory)`
- 315–323 `CicadaMediaSourceFactory.DelegateFactoryLoader.setLoadErrorHandlingPolicy(loadErrorHandlingPolicy)`
- 325–329 `CicadaMediaSourceFactory.DelegateFactoryLoader.setJpegExtractorFlags(flags)`
- 331–337 `CicadaMediaSourceFactory.DelegateFactoryLoader.ensureAllSuppliersAreLoaded()`
- 339–429 `CicadaMediaSourceFactory.DelegateFactoryLoader.maybeLoadSupplier(contentType)`
- 432–459 `CicadaMediaSourceFactory.UnknownSubtitlesExtractor`
- 433–435 `CicadaMediaSourceFactory.UnknownSubtitlesExtractor.sniff(input)`
- 437–446 `CicadaMediaSourceFactory.UnknownSubtitlesExtractor.init(output)`
- 448–452 `CicadaMediaSourceFactory.UnknownSubtitlesExtractor.read(input, seekPosition)`
- 454–455 `CicadaMediaSourceFactory.UnknownSubtitlesExtractor.seek(position, timeUs)`
- 457–458 `CicadaMediaSourceFactory.UnknownSubtitlesExtractor.release()`
- 461–499 `CicadaMediaSourceFactory.Companion`
- 462–478 `CicadaMediaSourceFactory.Companion.maybeClipMediaSource(mediaItem, mediaSource)`
- 480–490 `CicadaMediaSourceFactory.Companion.newInstance(clazz, dataSourceFactory)`
- 492–498 `CicadaMediaSourceFactory.Companion.newInstance(clazz)`

### Referências prováveis

- [CicadaExtractorsFactory](#main-logic-utils-exoplayer-cicadaextractorsfactory) via `CicadaExtractorsFactory`

**Referenciado por** [CicadaPlaybackService](#main-logic-cicadaplaybackservice)

<a id="main-logic-utils-exoplayer-cicadarenderfactory"></a>
## main/logic/utils/exoplayer/CicadaRenderFactory.kt

Personaliza os renderizadores usados pelo ExoPlayer, incluindo os tipos de saída que o app dispensa. Confira as implementações de texto, vídeo, imagem e movimento de câmera ao investigar quais saídas o app cria.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/exoplayer/CicadaRenderFactory.kt) · `96e0b702ecff`

- 14–50 `CicadaRenderFactory`
- 16–24 `CicadaRenderFactory.buildTextRenderers(context, output, outputLooper, extensionRendererMode, out)`
- 26–37 `CicadaRenderFactory.buildVideoRenderers(context, extensionRendererMode, mediaCodecSelector, enableDecoderFallback, eventHandler, eventListener, allowedVideoJoiningTimeMs, out)`
- 39–41 `CicadaRenderFactory.buildImageRenderers(out)`
- 43–49 `CicadaRenderFactory.buildCameraMotionRenderers(context, extensionRendererMode, out)`

**Referenciado por** [CicadaPlaybackService](#main-logic-cicadaplaybackservice)

<a id="main-logic-utils-exoplayer-endedworkaroundplayer"></a>
## main/logic/utils/exoplayer/EndedWorkaroundPlayer.kt

Adapta o estado de fim da reprodução e mantém a ordem embaralhada ao mover itens. getPlaybackState adapta a leitura de estado. setShuffleOrder e moveMediaItems mantêm a ordem ao reposicionar faixas.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/logic/utils/exoplayer/EndedWorkaroundPlayer.kt) · `6b22e7ef3462`

- 12–86 `EndedWorkaroundPlayer`
- 21–23 `EndedWorkaroundPlayer.Companion`
- 22 `EndedWorkaroundPlayer.Companion.TAG`
- 25–26 `EndedWorkaroundPlayer.exoPlayer`
- 27–38 `EndedWorkaroundPlayer.isEnded`
- 39–40 `EndedWorkaroundPlayer.shufflePersistent`
- 41 `EndedWorkaroundPlayer.shuffleOrder`
- 43–52 `EndedWorkaroundPlayer.onPositionDiscontinuity(oldPosition, newPosition, reason)`
- 54–57 `EndedWorkaroundPlayer.getPlaybackState()`
- 59–64 `EndedWorkaroundPlayer.setShuffleOrder(shuffleOrderFactory)`
- 66–79 `EndedWorkaroundPlayer.moveMediaItems(fromIndex, toIndex, newIndex)`
- 81–85 `EndedWorkaroundPlayer.moveMediaItem(currentIndex, newIndex)`

### Referências prováveis

- [CircularShuffleOrder](#main-logic-utils-circularshuffleorder) via `CircularShuffleOrder`

**Referenciado por** [CicadaPlaybackService](#main-logic-cicadaplaybackservice)

<a id="main-ui-bughandleractivity"></a>
## main/ui/BugHandlerActivity.kt

Reúne contexto da exceção e informações do dispositivo para a tela de relatório de falhas. onCreate prepara dados de contexto e entrega a exibição ao CrashReport. O tratamento global começa em CicadaApplication.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/BugHandlerActivity.kt) · `86ffed82349b`

- 36–91 `BugHandlerActivity`
- 42–44 `BugHandlerActivity.Companion`
- 43 `BugHandlerActivity.Companion.TAG`
- 46–90 `BugHandlerActivity.onCreate(savedInstanceState)`

### Referências prováveis

- [CrashReport](#main-ui-compose-crashreport) via `CrashReport`

**Referenciado por** [CicadaApplication](#main-logic-cicadaapplication)

<a id="main-ui-cicadaactivity"></a>
## main/ui/CicadaActivity.kt

Aplica a escolha de modo noturno ao contexto base das atividades. attachBaseContext aplica a configuração antes da composição. Para cores específicas dos controles, siga Theme e Colors.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/CicadaActivity.kt) · `e46d375358ba`

- 8–19 `CicadaActivity`
- 10–18 `CicadaActivity.attachBaseContext(newBase)`

### Referências prováveis

- [CicadaExtensions](#main-logic-cicadaextensions) via `appPreferences`

<a id="main-ui-libraryindex"></a>
## main/ui/LibraryIndex.kt

Indexa faixas por artista, artista do álbum, gênero e álbum para localizar entidades da biblioteca. Faixas e álbuns usam IDs. Artistas e gêneros usam nomes em minúsculas. album encontra o agrupamento da faixa e evita depender só do título.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/LibraryIndex.kt) · `8e9342e90ffd`

- 6–18 `LibraryIndex`
- 8 `LibraryIndex.tracks`
- 9 `LibraryIndex.artists`
- 10 `LibraryIndex.albumArtists`
- 11 `LibraryIndex.genres`
- 12 `LibraryIndex.albums`
- 14–17 `LibraryIndex.album(track)`

### Referências prováveis

- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `Store`

**Referenciado por** [MediaStoreUtils](#main-logic-utils-mediastoreutils), [LibraryPlaylists](#main-ui-libraryplaylists), [LibraryViewModel](#main-ui-libraryviewmodel)

<a id="main-ui-libraryplaylists"></a>
## main/ui/LibraryPlaylists.kt

Combina listas locais e externas e coordena leitura e gravação das playlists locais em ordem. refresh usa as listas lidas e o índice atual. save recebe nome, identificador opcional e IDs de faixa e grava sob exclusão mútua.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/LibraryPlaylists.kt) · `559104396ef2`

- 15 `isLocal`
- 17–112 `LibraryPlaylists`
- 19 `LibraryPlaylists.items`
- 20 `LibraryPlaylists.lock`
- 21 `LibraryPlaylists.index`
- 23–38 `LibraryPlaylists.refresh(context, scanned, snapshot)`
- 40–62 `LibraryPlaylists.save(context, id, name, trackIds)`
- 64–85 `LibraryPlaylists.update(context, id, name, trackIds)`
- 87–102 `LibraryPlaylists.removeTrack(context, id, mediaId)`
- 104–111 `LibraryPlaylists.delete(context, id)`

### Referências prováveis

- [AppDatabase](#main-logic-data-db-appdatabase) via `AppDatabase`
- [MediaItem](#main-logic-data-db-entity-mediaitem) via `MediaItem`
- [Playlist](#main-logic-data-db-entity-playlist) via `Playlist`
- [PlaylistMediaItemCrossRef](#main-logic-data-db-entity-playlistmediaitemcrossref) via `PlaylistMediaItemCrossRef`
- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `Store`
- [LibraryIndex](#main-ui-libraryindex) via `LibraryIndex`

**Referenciado por** [LibraryViewModel](#main-ui-libraryviewmodel), [PlaylistEditor](#main-ui-compose-playlisteditor), [Details](#main-ui-compose-library-details), [PlaylistFavorites](#main-ui-compose-library-playlistfavorites)

**Testes relacionados** [LibraryNavigationTest](#test-ui-compose-library-librarynavigationtest)

<a id="main-ui-libraryviewmodel"></a>
## main/ui/LibraryViewModel.kt

Expõe listas e índice observáveis, atualização da biblioteca, favoritos e progresso de análise para as telas. indexInitially evita repetir uma carga já ativa. refreshLibrary serializa leituras e publica LibraryScan, separado do progresso de análise. addFavorites e setFavorite diferenciam lote e faixa.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/LibraryViewModel.kt) · `65c52c22946a`

- 34–38 `LibraryScan`
- 35 `LibraryScan.Idle`
- 36 `LibraryScan.Running`
- 37 `LibraryScan.Failed`
- 40–112 `LibraryViewModel`
- 48 `LibraryViewModel.index`
- 49 `LibraryViewModel.scan`
- 50 `LibraryViewModel.analysisProgress`
- 52 `LibraryViewModel.refresh`
- 54–73 `LibraryViewModel.refreshLibrary(context, then)`
- 75–77 `LibraryViewModel.indexInitially(context)`
- 79 `LibraryViewModel.mediaItemList`
- 80 `LibraryViewModel.albumItemList`
- 81 `LibraryViewModel.albumArtistItemList`
- 82 `LibraryViewModel.artistItemList`
- 83 `LibraryViewModel.genreItemList`
- 84 `LibraryViewModel.dateItemList`
- 85 `LibraryViewModel.playlists`
- 86 `LibraryViewModel.playlistList`
- 87 `LibraryViewModel.folderStructure`
- 88 `LibraryViewModel.shallowFolderStructure`
- 89 `LibraryViewModel.allFolderSet`
- 90 `LibraryViewModel.privatePlaylistList`
- 91 `LibraryViewModel.privatePlaylistId`
- 92 `LibraryViewModel.favoriteWrites`
- 94–98 `LibraryViewModel.addFavorites(ids, application, done)`
- 100–101 `LibraryViewModel.mergeFavorites(ids, application)`
- 103–111 `LibraryViewModel.setFavorite(id, checked, application)`

### Referências prováveis

- [PlaylistWithMediaItem](#main-logic-data-db-entity-playlistwithmediaitem) via `PlaylistWithMediaItem`
- [DatabaseUtils](#main-logic-utils-databaseutils) via `DatabaseUtils`
- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `MediaStoreUtils`
- [LibraryIndex](#main-ui-libraryindex) via `LibraryIndex`
- [LibraryPlaylists](#main-ui-libraryplaylists) via `LibraryPlaylists`

**Referenciado por** [DatabaseUtils](#main-logic-utils-databaseutils), [MediaStoreUtils](#main-logic-utils-mediastoreutils), [MainActivity](#main-ui-mainactivity), [SymfoniumImport](#main-ui-compose-symfoniumimport), [TrackMenu](#main-ui-compose-trackmenu), [Collection](#main-ui-compose-library-collection), [Home](#main-ui-compose-library-home)

<a id="main-ui-mainactivity"></a>
## main/ui/MainActivity.kt

Coordena permissões, entrada no Compose, conexão de reprodução e sinalização da primeira tela completa. hasAudioAccess condiciona a leitura inicial. reportFullyDrawn acompanha a publicação de faixas e consumeAutoPlay trata a reprodução solicitada na entrada.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/MainActivity.kt) · `fe4475251dfb`

- 49–165 `MainActivity`
- 58–60 `MainActivity.Companion`
- 59 `MainActivity.Companion.PLAYBACK_AUTO_START_FOR_FGS`
- 62–63 `MainActivity.libraryViewModel`
- 64–66 `MainActivity.startingActivity`
- 68–73 `MainActivity.requestAudio`
- 75 `MainActivity.handler`
- 76 `MainActivity.ready`
- 77 `MainActivity.autoPlay`
- 78 `MainActivity.playbackConnection`
- 79 `MainActivity.playback`
- 80 `MainActivity.playbackSession`
- 81 `MainActivity.playerSessionListener`
- 83–89 `MainActivity.updateLibrary(then)`
- 91–116 `MainActivity.onCreate(savedInstanceState)`
- 118–120 `MainActivity.audioPermission`
- 122–123 `MainActivity.hasAudioAccess()`
- 125–126 `MainActivity.needsAudioAccess`
- 128–134 `MainActivity.onResume()`
- 136–145 `MainActivity.reportFullyDrawn()`
- 147–160 `MainActivity.onDestroy()`
- 162–164 `MainActivity.consumeAutoPlay()`

### Referências prováveis

- [PlaybackConnection](#main-core-playback-playbackconnection) via `PlaybackConnection`
- [PlaybackController](#main-core-playback-playbackcontroller) via `PlaybackController`
- [CicadaExtensions](#main-logic-cicadaextensions) via `appPreferences · enableEdgeToEdgeProperly · getBooleanStrict · postAtFrontOfQueueAsync`
- [LibraryViewModel](#main-ui-libraryviewmodel) via `LibraryViewModel`
- [CicadaApp](#main-ui-compose-cicadaapp) via `CicadaApp`
- [PlayerHost](#main-ui-compose-player-playerhost) via `PlayerSessionListener`

**Referenciado por** [CicadaPlaybackService](#main-logic-cicadaplaybackservice), [CicadaApp](#main-ui-compose-cicadaapp), [ListenBrainzSettings](#main-ui-compose-listenbrainzsettings), [PlaylistEditor](#main-ui-compose-playlisteditor), [Settings](#main-ui-compose-settings), [SymfoniumImport](#main-ui-compose-symfoniumimport), [TrackMenu](#main-ui-compose-trackmenu), [Discovery](#main-ui-compose-library-discovery), [LibraryHost](#main-ui-compose-library-libraryhost), [Stations](#main-ui-compose-library-stations), [FullPlayer](#main-ui-compose-player-fullplayer), [PlayerButtons](#main-ui-compose-player-playerbuttons), [PlayerHost](#main-ui-compose-player-playerhost)

<a id="main-ui-adapters-libraryorder"></a>
## main/ui/adapters/LibraryOrder.kt

Calcula a ordenação com itens fixados e preserva a sequência dos modos de ordem nativa. orderForLibrary separa itens fixados e demais grupos. Para ordenar atalhos da Biblioteca, a função correta é libraryOrder em Collection.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/adapters/LibraryOrder.kt) · `1a611b851eec`

- 3–21 `orderForLibrary(type, comparator, isPinned)`

### Referências prováveis

- [Sorter](#main-ui-adapters-sorter) via `Sorter`

**Referenciado por** [Browse](#main-ui-compose-library-browse)

**Testes relacionados** [LibraryOrderTest](#test-ui-adapters-libraryordertest)

<a id="main-ui-adapters-sorter"></a>
## main/ui/adapters/Sorter.kt

Define os critérios e auxiliares de comparação para ordenar diferentes tipos de mídia. Helper expõe valores e quais chaves cada tipo suporta. O navegador fornece título, artista, tamanho e datas conforme a categoria.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/adapters/Sorter.kt) · `ab0f9326ae02`

- 24–246 `Sorter`
- 30–67 `Sorter.Helper`
- 36 `Sorter.Helper.typesSupported`
- 37 `Sorter.Helper.getTitle(item)`
- 38 `Sorter.Helper.getId(item)`
- 39 `Sorter.Helper.getCover(item)`
- 41 `Sorter.Helper.getArtist(item)`
- 42 `Sorter.Helper.getAlbumTitle(item)`
- 43 `Sorter.Helper.getAlbumArtist(item)`
- 44 `Sorter.Helper.getSize(item)`
- 45 `Sorter.Helper.getAddDate(item)`
- 46 `Sorter.Helper.getModifiedDate(item)`
- 47–48 `Sorter.Helper.canGetTitle()`
- 50–51 `Sorter.Helper.canGetArtist()`
- 53–54 `Sorter.Helper.canGetAlbumTitle()`
- 56–57 `Sorter.Helper.canGetAlbumArtist()`
- 59–60 `Sorter.Helper.canGetSize()`
- 62–63 `Sorter.Helper.canGetAddDate()`
- 65–66 `Sorter.Helper.canGetModifiedDate()`
- 69–71 `Sorter.NaturalOrderHelper`
- 70 `Sorter.NaturalOrderHelper.lookup(item)`
- 73–84 `Sorter.Type`
- 74 `Sorter.Type.ByTitleDescending`
- 74 `Sorter.Type.ByTitleAscending`
- 75 `Sorter.Type.ByArtistDescending`
- 75 `Sorter.Type.ByArtistAscending`
- 76 `Sorter.Type.ByAlbumTitleDescending`
- 76 `Sorter.Type.ByAlbumTitleAscending`
- 77 `Sorter.Type.ByAlbumArtistDescending`
- 77 `Sorter.Type.ByAlbumArtistAscending`
- 78 `Sorter.Type.BySizeDescending`
- 78 `Sorter.Type.BySizeAscending`
- 79 `Sorter.Type.NaturalOrder`
- 79 `Sorter.Type.ByAddDateDescending`
- 79 `Sorter.Type.ByAddDateAscending`
- 80 `Sorter.Type.ByModifiedDateDescending`
- 80 `Sorter.Type.ByModifiedDateAscending`
- 82–83 `Sorter.Type.None`
- 83 `Sorter.Type.NativeOrder`
- 83 `Sorter.Type.NativeOrderDescending`
- 86–97 `Sorter.getSupportedTypes()`
- 99–199 `Sorter.getComparator(type)`
- 201–237 `Sorter.getFastScrollHintFor(item, sortType)`
- 239 `Sorter.HintedComparator`
- 240–245 `Sorter.WrappingHintedComparator`
- 242–244 `Sorter.WrappingHintedComparator.compare(o1, o2)`

### Referências prováveis

- [SupportComparator](#main-logic-comparators-supportcomparator) via `SupportComparator`
- [CalculationUtils](#main-logic-utils-calculationutils) via `CalculationUtils`

**Referenciado por** [LibraryOrder](#main-ui-adapters-libraryorder), [Browse](#main-ui-compose-library-browse)

**Testes relacionados** [LibraryOrderTest](#test-ui-adapters-libraryordertest)

<a id="main-ui-components-background-blendartwork"></a>
## main/ui/components/background/BlendArtwork.kt

Processa a imagem da capa e prepara as cores e o fundo misturado do player. loadBlendArtwork prepara a imagem e regiões de cor. ArtworkBackdrop decide quando usar o resultado na tela.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/components/background/BlendArtwork.kt) · `ac7c370467e6`

- 12–18 `BlendArtwork`
- 20 `SAMPLE_SIZE`
- 21 `SATURATION`
- 23–44 `loadBlendArtwork(previous)`

**Referenciado por** [ArtworkBackdrop](#main-ui-compose-player-artworkbackdrop)

<a id="main-ui-components-controls-playbackprogress"></a>
## main/ui/components/controls/PlaybackProgress.kt

Calcula posição limitada à duração e rótulos de tempo decorrido e restante. at calcula os valores de apresentação a partir da posição e duração. O gesto e a leitura do controlador ficam em PlayerControls.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/components/controls/PlaybackProgress.kt) · `a5003f627a06`

- 5–16 `PlaybackProgress`
- 7 `PlaybackProgress.elapsed`
- 8 `PlaybackProgress.remaining`
- 10–15 `PlaybackProgress.Companion`
- 11–14 `PlaybackProgress.Companion.at(position, duration)`

**Referenciado por** [PlayerControls](#main-ui-compose-player-playercontrols)

**Testes relacionados** [PlaybackProgressTest](#test-ui-components-controls-playbackprogresstest)

<a id="main-ui-components-lyrics-lyricpresentation"></a>
## main/ui/components/lyrics/LyricPresentation.kt

Prepara a linha do tempo de letras e localiza o intervalo visual ativo para a posição do áudio. interval localiza mudanças e nextChange indica a próxima. O relógio interpola entre amostras com velocidade e pausa.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/components/lyrics/LyricPresentation.kt) · `ecd8f86e31be`

- 5–25 `presentedLyrics(lines, durationMs)`
- 27–52 `LyricTimeline`
- 30–35 `LyricTimeline.changes`
- 37–40 `LyricTimeline.interval(position)`
- 42–43 `LyricTimeline.visible(interval)`
- 45–49 `LyricTimeline.scrollTarget(interval, active, requested)`
- 51 `LyricTimeline.nextChange(interval)`
- 54–83 `LyricClock`
- 57 `LyricClock.anchorMs`
- 58 `LyricClock.anchorNanos`
- 59 `LyricClock.rate`
- 61–62 `LyricClock.at(nanos)`
- 64–70 `LyricClock.idleMillis(nextCue, nanos)`
- 72–78 `LyricClock.sample(positionMs, nanos, speed, seek)`
- 80–82 `LyricClock.Companion`
- 81 `LyricClock.Companion.SAMPLE_MS`

### Referências prováveis

- [LyricsSynchronizer](#main-ui-components-lyrics-lyricssynchronizer) via `LyricsSynchronizer`

**Referenciado por** [LyricMotion](#main-ui-compose-player-lyricmotion), [Lyrics](#main-ui-compose-player-lyrics)

**Testes relacionados** [LyricPresentationTest](#test-ui-components-lyrics-lyricpresentationtest)

<a id="main-ui-components-lyrics-lyricssynchronizer"></a>
## main/ui/components/lyrics/LyricsSynchronizer.kt

Determina versos simultaneamente ativos e qual deles deve guiar a rolagem, inclusive em pausas. activeLines permite sobreposição. scrollTarget escolhe um alvo mesmo quando existe uma pausa instrumental entre versos.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/components/lyrics/LyricsSynchronizer.kt) · `f87ecfe0d7e0`

- 5–32 `LyricsSynchronizer`
- 7–13 `LyricsSynchronizer.activeLines(lines, positionMs)`
- 15–26 `LyricsSynchronizer.scrollTarget(lines, active, positionMs, requested)`
- 28–31 `LyricsSynchronizer.focus(active, firstAllowed)`

**Referenciado por** [LyricPresentation](#main-ui-components-lyrics-lyricpresentation)

**Testes relacionados** [LyricPresentationTest](#test-ui-components-lyrics-lyricpresentationtest), [LyricsSynchronizerTest](#test-ui-components-lyrics-lyricssynchronizertest)

<a id="main-ui-components-queue-queuesnapshot"></a>
## main/ui/components/queue/QueueSnapshot.kt

Traduz linhas visíveis em índices reais do player e atualiza a ordem após remover ou mover itens. indexAt e rowOf fazem o caminho de ida e volta. move e remove atualizam a projeção sem usar o ID da música como posição única.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/components/queue/QueueSnapshot.kt) · `45e5bf88faa3`

- 3–34 `QueueSnapshot`
- 11 `QueueSnapshot.size`
- 13 `QueueSnapshot.indexAt(row)`
- 14 `QueueSnapshot.rowOf(index)`
- 15 `QueueSnapshot.get(row)`
- 17–22 `QueueSnapshot.remove(row)`
- 24–33 `QueueSnapshot.move(fromRow, toRow)`
- 36 `QueueMove`

**Referenciado por** [Queue](#main-ui-compose-player-queue)

**Testes relacionados** [QueueSnapshotTest](#test-ui-components-queue-queuesnapshottest)

<a id="main-ui-compose-catalogpresentation"></a>
## main/ui/compose/CatalogPresentation.kt

Adapta mídia a chaves de catálogo e fontes de capa. Liga metadados e disponibilidade online à apresentação. coverModel e portrait escolhem modelos visuais. catalogInfo e embeddedNote fornecem texto para AlbumDescription nos álbuns e EditorialText nos demais detalhes.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/CatalogPresentation.kt) · `80ed6b8e5986`

- 41 `LocalCatalogEnabled`
- 43–47 `Cover`
- 49–52 `artVersion()`
- 54–60 `trackKey()`
- 62–71 `cover()`
- 73–81 `coverModel()`
- 83 `portrait()`
- 85–96 `catalogInfo(key)`
- 98–147 `AlbumDescription(text, online, modifier)`
- 149–164 `EditorialText(text, online, modifier)`
- 166–176 `embeddedNote(tracks, note)`

### Referências prováveis

- [Catalog](#main-core-catalog-catalog) via `CatalogInfo · CatalogKey`
- [CatalogRepository](#main-core-catalog-catalogrepository) via `CatalogRepository`
- [MusicButtons](#main-designsystem-components-buttons-musicbuttons) via `MusicTextButton`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`
- [CicadaExtensions](#main-logic-cicadaextensions) via `getFile`
- [EmbeddedCredits](#main-logic-utils-embeddedcredits) via `Note`
- [FlacTags](#main-logic-utils-flactags) via `FlacReader`
- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `Store`

**Referenciado por** [CicadaApp](#main-ui-compose-cicadaapp), [CoverLoader](#main-ui-compose-coverloader), [AlbumMenu](#main-ui-compose-library-albummenu), [ArtistPage](#main-ui-compose-library-artistpage), [BrowseCategories](#main-ui-compose-library-browsecategories), [Details](#main-ui-compose-library-details), [Discovery](#main-ui-compose-library-discovery), [HomeCards](#main-ui-compose-library-homecards), [MediaRows](#main-ui-compose-library-mediarows), [PersonalMixes](#main-ui-compose-library-personalmixes), [ArtworkBackdrop](#main-ui-compose-player-artworkbackdrop)

<a id="main-ui-compose-cicadaapp"></a>
## main/ui/compose/CicadaApp.kt

Compõe biblioteca, player, menus e editor na raiz e conecta navegação, preferências e provedores compartilhados. Mantém o estado das abas e fornece LocalTrackMenu e LocalPlaylistEditor. navigateTrack resolve o salto do player para a biblioteca.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/CicadaApp.kt) · `91317d4e2235`

- 40–134 `CicadaApp(activity)`

### Referências prováveis

- [Catalog](#main-core-catalog-catalog) via `ONLINE_METADATA`
- [Artwork](#main-designsystem-components-artwork-artwork) via `LocalArtworkResolver`
- [MusicButtons](#main-designsystem-components-buttons-musicbuttons) via `MusicTextButton`
- [EmptyState](#main-designsystem-components-indicators-emptystate) via `MusicEmpty`
- [CicadaSheet](#main-designsystem-components-sheets-cicadasheet) via `SheetHost`
- [Glass](#main-designsystem-effects-glass) via `LocalBackdrop · recordBackdrop`
- [Theme](#main-designsystem-foundation-theme) via `CicadaTheme`
- [SystemBars](#main-designsystem-interaction-systembars) via `LocalSystemBarOverrides · SystemBarOverrides · SystemBars`
- [ControlMotion](#main-designsystem-motion-controlmotion) via `NavigationMotion`
- [NavigationBar](#main-designsystem-navigation-navigationbar) via `BottomNavigation`
- [PageTransition](#main-designsystem-navigation-pagetransition) via `pageEdge · pageMotion`
- [CicadaExtensions](#main-logic-cicadaextensions) via `appPreferences`
- [MainActivity](#main-ui-mainactivity) via `MainActivity`
- [CatalogPresentation](#main-ui-compose-catalogpresentation) via `Cover · LocalCatalogEnabled`
- [CoverLoader](#main-ui-compose-coverloader) via `request`
- [PlaylistEditor](#main-ui-compose-playlisteditor) via `LocalPlaylistEditor · PlaylistEditor · PlaylistSheet`
- [Settings](#main-ui-compose-settings) via `Settings · preferenceValue`
- [TrackMenu](#main-ui-compose-trackmenu) via `LocalTrackMenu · TrackDestination · TrackMenu · TrackMenuState`
- [HomeFeed](#main-ui-compose-library-homefeed) via `homeFeed`
- [LibraryHost](#main-ui-compose-library-libraryhost) via `LibraryData · LibraryHost · LocalPlayerInset`
- [PlayerHost](#main-ui-compose-player-playerhost) via `PlayerHost`

**Referenciado por** [MainActivity](#main-ui-mainactivity)

<a id="main-ui-compose-composeresources"></a>
## main/ui/compose/ComposeResources.kt

Adapta LiveData a valores observáveis em Compose com a extensão observeValue. observeValue retorna o valor atual ou nulo. A decisão sobre carregamento, ausência e estado vazio pertence ao chamador.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/ComposeResources.kt) · `da7d7e8709b2`

- 7–8 `observeValue()`

**Referenciado por** [PlaylistEditor](#main-ui-compose-playlisteditor), [Settings](#main-ui-compose-settings), [TrackMenu](#main-ui-compose-trackmenu), [AlbumFavorites](#main-ui-compose-library-albumfavorites), [Browse](#main-ui-compose-library-browse), [BrowseCategories](#main-ui-compose-library-browsecategories), [Details](#main-ui-compose-library-details), [Discovery](#main-ui-compose-library-discovery), [Home](#main-ui-compose-library-home), [HomeFeed](#main-ui-compose-library-homefeed), [PlaylistFavorites](#main-ui-compose-library-playlistfavorites), [Search](#main-ui-compose-library-search), [SongSelection](#main-ui-compose-library-songselection), [FullPlayer](#main-ui-compose-player-fullplayer), [PlayerHost](#main-ui-compose-player-playerhost), [Queue](#main-ui-compose-player-queue)

<a id="main-ui-compose-coverloader"></a>
## main/ui/compose/CoverLoader.kt

Escolhe a origem da imagem, agrupa resoluções de miniatura e controla a chave e o cache em disco. resolveCover tenta origem principal, alternativa, arte embutida e catálogo nessa ordem. thumbnailEdge agrupa resoluções e storeThumbnail persiste a miniatura.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/CoverLoader.kt) · `1ec0b95b58e5`

- 26–38 `request(context, online)`
- 40–45 `thumbnailEdge(pixels)`
- 47–87 `CoverLoader`
- 48 `CoverLoader.locks`
- 50–86 `CoverLoader.create(data, options, imageLoader)`
- 89–92 `resolveCover(primary, alternate, embedded, remote)`
- 94 `MAX_AGE`
- 96–105 `thumbnail(key)`
- 107–121 `storeThumbnail(key, bitmap)`

### Referências prováveis

- [CatalogRepository](#main-core-catalog-catalogrepository) via `CatalogRepository`
- [EmbeddedArtwork](#main-logic-utils-embeddedartwork) via `EmbeddedArtwork`
- [CatalogPresentation](#main-ui-compose-catalogpresentation) via `Cover`

**Referenciado por** [CicadaApp](#main-ui-compose-cicadaapp), [PlaylistEditor](#main-ui-compose-playlisteditor), [TrackMenu](#main-ui-compose-trackmenu), [ArtworkBackdrop](#main-ui-compose-player-artworkbackdrop), [PlayerHost](#main-ui-compose-player-playerhost)

**Testes relacionados** [CoverLoaderTest](#test-ui-compose-coverloadertest)

<a id="main-ui-compose-crashreport"></a>
## main/ui/compose/CrashReport.kt

Renderiza a tela de relatório de falha com o conteúdo recebido da atividade. A atividade fornece os dados. O composable concentra a apresentação e a rolagem do relatório.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/CrashReport.kt) · `fb9362bd5d46`

- 19–37 `CrashReport(log, close)`

### Referências prováveis

- [Colors](#main-designsystem-foundation-colors) via `CicadaColors`
- [Theme](#main-designsystem-foundation-theme) via `CicadaTheme`
- [Settings](#main-ui-compose-settings) via `ScreenHeader`

**Referenciado por** [BugHandlerActivity](#main-ui-bughandleractivity)

<a id="main-ui-compose-listenbrainzsettings"></a>
## main/ui/compose/ListenBrainzSettings.kt

Exibe perfil, estado de sincronização e controles da integração ListenBrainz. A tela recebe o estado do serviço e encaminha ações de perfil. Confira ListenBrainz para cache, conexão e atualização de dados.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/ListenBrainzSettings.kt) · `6ae38ceab9cd`

- 24–63 `ListenBrainzSettings(activity)`
- 65–71 `ActionLabel(label, enabled, destructive, action)`

### Referências prováveis

- [MusicField](#main-designsystem-components-inputs-musicfield) via `MusicField`
- [Preferences](#main-designsystem-components-preferences-preferences) via `PreferenceGroup · SwitchRow`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`
- [ListenBrainz](#main-logic-utils-listenbrainz) via `BrainzProfile · ListenBrainz`
- [MainActivity](#main-ui-mainactivity) via `MainActivity`

**Referenciado por** [Settings](#main-ui-compose-settings)

<a id="main-ui-compose-playlisteditor"></a>
## main/ui/compose/PlaylistEditor.kt

Abre a escolha de destino ou criação de playlist e encaminha as músicas selecionadas para gravação. create, choose e addTo preparam pedidos diferentes. PlaylistSheet usa MusicPicker e PickerFilters e salva pelo repositório de listas locais.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/PlaylistEditor.kt) · `918deeab78bc`

- 42–49 `PlaylistEditor`
- 43 `PlaylistEditor.Request`
- 44 `PlaylistEditor.request`
- 45 `PlaylistEditor.create()`
- 46 `PlaylistEditor.choose(tracks)`
- 47 `PlaylistEditor.addTo(playlist)`
- 48 `PlaylistEditor.edit(playlist)`
- 51 `LocalPlaylistEditor`
- 53–60 `AddToPlaylistAction(tracks, dismiss, showDivider)`
- 62–179 `PlaylistSheet(activity, editor)`
- 181–198 `PickerRow(title, subtitle, track, checked, enabled, onClick)`
- 200–270 `MusicPicker(activity, tracks, target, existing, selected, update)`
- 272–275 `navigationClearance()`
- 277–282 `PickerFilters(category, select)`

### Referências prováveis

- [Artwork](#main-designsystem-components-artwork-artwork) via `Artwork`
- [MusicButtons](#main-designsystem-components-buttons-musicbuttons) via `MusicTextButton`
- [MusicField](#main-designsystem-components-inputs-musicfield) via `MusicField`
- [SegmentedPicker](#main-designsystem-components-inputs-segmentedpicker) via `SegmentedPicker`
- [CicadaMenu](#main-designsystem-components-menus-cicadamenu) via `MenuAction`
- [Sections](#main-designsystem-components-rows-sections) via `DividerLine`
- [CicadaSheet](#main-designsystem-components-sheets-cicadasheet) via `CicadaSheet · SheetVariant`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`
- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `Store`
- [LibraryPlaylists](#main-ui-libraryplaylists) via `isLocal`
- [MainActivity](#main-ui-mainactivity) via `MainActivity`
- [ComposeResources](#main-ui-compose-composeresources) via `observeValue`
- [CoverLoader](#main-ui-compose-coverloader) via `request`
- [Settings](#main-ui-compose-settings) via `category`
- [Details](#main-ui-compose-library-details) via `orderAlbumTracks`

**Referenciado por** [CicadaApp](#main-ui-compose-cicadaapp), [TrackMenu](#main-ui-compose-trackmenu), [AlbumMenu](#main-ui-compose-library-albummenu), [Browse](#main-ui-compose-library-browse), [Details](#main-ui-compose-library-details), [PlaylistFavorites](#main-ui-compose-library-playlistfavorites), [SongSelection](#main-ui-compose-library-songselection)

<a id="main-ui-compose-settings"></a>
## main/ui/compose/Settings.kt

Organiza telas e grupos de ajustes, observa preferências e trata a saída após mudanças. Os grupos incluem tema, comportamento, duração, pastas de áudio e letras, permissões de capa e exclusões. As telas especializadas cuidam de Brainz, tags e importação.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/Settings.kt) · `3e756403c778`

- 71–82 `SettingsPage`
- 72 `SettingsPage.Main`
- 73 `SettingsPage.Import`
- 74 `SettingsPage.Suggestions`
- 75 `SettingsPage.Appearance`
- 76 `SettingsPage.Library`
- 77 `SettingsPage.Behavior`
- 78 `SettingsPage.Tags`
- 79 `SettingsPage.Audio`
- 80 `SettingsPage.Blacklist`
- 81 `SettingsPage.About`
- 84–195 `Settings(activity, active, origin, close)`
- 197–206 `ScreenHeader(title, background, scrollBehavior, back)`
- 208–214 `category(title)`
- 216–229 `preferenceValue(prefs, key, read)`
- 231–236 `PreferenceSwitch(prefs, key, title, summary, default)`
- 238–260 `ThemeSetting(prefs, recreate)`
- 262–286 `behaviorSettings(activity, prefs, openBlacklist)`
- 288–298 `DurationFilter(prefs)`
- 300–326 `LyricsFolder(activity, prefs)`
- 328–344 `CoverPermission(activity)`
- 346–388 `BlacklistSettings(activity, prefs, modifier, top)`
- 390–415 `AboutCard(activity)`
- 417–471 `MusicFolderSettings(activity, prefs)`

### Referências prováveis

- [Brainz](#main-core-catalog-brainz) via `BRAINZ_METADATA`
- [Artwork](#main-designsystem-components-artwork-artwork) via `drawablePainter`
- [MusicField](#main-designsystem-components-inputs-musicfield) via `MusicField`
- [CicadaMenu](#main-designsystem-components-menus-cicadamenu) via `CicadaMenu · MenuAction`
- [Preferences](#main-designsystem-components-preferences-preferences) via `PreferenceRow · PreferenceSlider · SwitchRow`
- [Selection](#main-designsystem-components-rows-selection) via `SelectionMark`
- [Glass](#main-designsystem-effects-glass) via `recordBackdrop`
- [Colors](#main-designsystem-foundation-colors) via `CicadaColors`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [LibraryLayout](#main-designsystem-layouts-librarylayout) via `PageMargin`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`
- [MusicHeader](#main-designsystem-navigation-musicheader) via `MusicHeader`
- [PageTransition](#main-designsystem-navigation-pagetransition) via `NavigationPages`
- [CicadaExtensions](#main-logic-cicadaextensions) via `appPreferences · getBooleanStrict · getIntStrict · getStringSetStrict · getStringStrict · hasScopedStorageWithMediaTypes`
- [LocalLyrics](#main-logic-utils-locallyrics) via `LocalLyrics`
- [MusicFolders](#main-logic-utils-musicfolders) via `MusicFolders`
- [MainActivity](#main-ui-mainactivity) via `MainActivity`
- [ComposeResources](#main-ui-compose-composeresources) via `observeValue`
- [ListenBrainzSettings](#main-ui-compose-listenbrainzsettings) via `ListenBrainzSettings`
- [SymfoniumImport](#main-ui-compose-symfoniumimport) via `SymfoniumSettings`
- [TagSettings](#main-ui-compose-tagsettings) via `TagSettings`
- [HomeFeed](#main-ui-compose-library-homefeed) via `AUDIO_ANALYSIS`

**Referenciado por** [CicadaApp](#main-ui-compose-cicadaapp), [CrashReport](#main-ui-compose-crashreport), [PlaylistEditor](#main-ui-compose-playlisteditor), [ArtistPage](#main-ui-compose-library-artistpage), [BrowseCategories](#main-ui-compose-library-browsecategories), [Collection](#main-ui-compose-library-collection), [HomeFeed](#main-ui-compose-library-homefeed), [PlaylistFavorites](#main-ui-compose-library-playlistfavorites), [Queue](#main-ui-compose-player-queue)

<a id="main-ui-compose-symfoniumimport"></a>
## main/ui/compose/SymfoniumImport.kt

Mostra a prévia do backup e as seleções em Ajustes. SymfoniumImport coordena a união de favoritos, histórico, contadores e retomadas opcionais.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/SymfoniumImport.kt) · `447453ddc0eb`

- 33 `IMPORT_PREFS`
- 34–35 `importedResume(context, id)`
- 37–153 `SymfoniumImport`
- 38–39 `SymfoniumImport.backup`
- 40 `SymfoniumImport.parts`
- 41–42 `SymfoniumImport.message`
- 43–44 `SymfoniumImport.busy`
- 45 `SymfoniumImport.source`
- 47–67 `SymfoniumImport.preview(app, library, uri)`
- 69–134 `SymfoniumImport.applySelection(app, library)`
- 136–152 `SymfoniumImport.runImport(error, block)`
- 155–203 `SymfoniumSettings(activity)`

### Referências prováveis

- [ListeningHistory](#main-core-recommendation-listeninghistory) via `ListeningHistory`
- [SymfoniumBackup](#main-core-recommendation-symfoniumbackup) via `ImportPart · ProtectedBackup · SymfoniumBackup · UNLOGGED_SKIPS · events · matchSymfonium · mergedPlays · readSymfonium`
- [MusicButtons](#main-designsystem-components-buttons-musicbuttons) via `MusicTextButton`
- [MusicSwitch](#main-designsystem-components-buttons-musicswitch) via `MusicSwitch`
- [Preferences](#main-designsystem-components-preferences-preferences) via `PreferenceRow`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [CicadaExtensions](#main-logic-cicadaextensions) via `appPreferences`
- [PlayCounts](#main-logic-utils-playcounts) via `PlayCounts`
- [LibraryViewModel](#main-ui-libraryviewmodel) via `LibraryViewModel`
- [MainActivity](#main-ui-mainactivity) via `MainActivity`
- [AlbumFavorites](#main-ui-compose-library-albumfavorites) via `FAVORITE_ALBUMS · favoriteKey`
- [ArtistPage](#main-ui-compose-library-artistpage) via `STARRED_ARTISTS`

**Referenciado por** [Settings](#main-ui-compose-settings), [TrackMenu](#main-ui-compose-trackmenu)

<a id="main-ui-compose-tagsettings"></a>
## main/ui/compose/TagSettings.kt

Edita separadores de artistas e gêneros e mostra a prévia com uma amostra. SeparatorOptions monta as opções por campo. Para o efeito sobre nomes indexados, confira TagSeparators e a atualização da biblioteca.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/TagSettings.kt) · `c188e6c7fa2d`

- 29 `choices`
- 31–64 `TagSettings(prefs, refresh)`
- 66–107 `SeparatorOptions(title, example, values, onChange)`

### Referências prováveis

- [MusicField](#main-designsystem-components-inputs-musicfield) via `MusicField`
- [Preferences](#main-designsystem-components-preferences-preferences) via `PreferenceGroup`
- [ControlMotion](#main-designsystem-motion-controlmotion) via `ControlMotion`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`
- [TagSeparators](#main-logic-utils-tagseparators) via `TagSeparators`

**Referenciado por** [Settings](#main-ui-compose-settings), [Discovery](#main-ui-compose-library-discovery)

<a id="main-ui-compose-trackmenu"></a>
## main/ui/compose/TrackMenu.kt

Monta ações da faixa e destinos de navegação a partir dos créditos e do contexto de abertura. trackMenuAnchor registra a origem do toque. TrackMenuState abre e fecha o menu. trackGroupLinks resolve destinos e TrackMenu escolhe as ações disponíveis.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/TrackMenu.kt) · `a4bef9ae1514`

- 31 `TrackDestination`
- 33 `TrackGroupLink`
- 35–39 `indexedTrack(mediaId)`
- 41–48 `trackArtistCredits(track)`
- 50–58 `trackGroupLinks(groups, tags, fallback)`
- 60–90 `TrackMenuState`
- 61–67 `TrackMenuState.Request`
- 69 `TrackMenuState.anchor`
- 70–71 `TrackMenuState.request`
- 73–75 `TrackMenuState.mark(mediaId, offset)`
- 77–85 `TrackMenuState.show(item, fromPlayer, onSelect, onRemoveFromPlaylist)`
- 87–89 `TrackMenuState.dismiss()`
- 92 `LocalTrackMenu`
- 94–108 `trackMenuAnchor(item)`
- 110–289 `TrackMenu(activity, menu, navigate)`

### Referências prováveis

- [CicadaMenu](#main-designsystem-components-menus-cicadamenu) via `CicadaMenu · MenuAction · MenuExitMillis · MenuGroupDivider · MenuPreview`
- [DatabaseUtils](#main-logic-utils-databaseutils) via `DatabaseUtils`
- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `MediaStoreUtils`
- [LibraryViewModel](#main-ui-libraryviewmodel) via `LibraryViewModel`
- [MainActivity](#main-ui-mainactivity) via `MainActivity`
- [ComposeResources](#main-ui-compose-composeresources) via `observeValue`
- [CoverLoader](#main-ui-compose-coverloader) via `request`
- [PlaylistEditor](#main-ui-compose-playlisteditor) via `AddToPlaylistAction`
- [SymfoniumImport](#main-ui-compose-symfoniumimport) via `importedResume`
- [Stations](#main-ui-compose-library-stations) via `playStation`

**Referenciado por** [CicadaApp](#main-ui-compose-cicadaapp), [Details](#main-ui-compose-library-details), [HomeShelves](#main-ui-compose-library-homeshelves), [LibraryHost](#main-ui-compose-library-libraryhost), [MediaRows](#main-ui-compose-library-mediarows), [FullPlayer](#main-ui-compose-player-fullplayer), [PlayerHost](#main-ui-compose-player-playerhost)

<a id="main-ui-compose-library-albumfavorites"></a>
## main/ui/compose/library/AlbumFavorites.kt

Identifica álbuns favoritos por chave, observa as preferências e resolve quais ainda existem na biblioteca. favoriteKey determina a identidade salva. favoriteAlbums reconcilia as chaves com o catálogo e setAlbumFavorite altera a preferência.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/library/AlbumFavorites.kt) · `f8a7f9ad5b1f`

- 17 `FAVORITE_ALBUMS`
- 19–23 `favoriteKey()`
- 25–26 `readFavoriteAlbums()`
- 28–41 `albumFavoriteKeys()`
- 43–48 `favoriteAlbums()`
- 50–52 `isAlbumFavorite(album)`
- 54–60 `setAlbumFavorite(album, favorite)`

### Referências prováveis

- [CicadaExtensions](#main-logic-cicadaextensions) via `appPreferences · getStringSetStrict`
- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `Store`
- [ComposeResources](#main-ui-compose-composeresources) via `observeValue`
- [LibraryHost](#main-ui-compose-library-libraryhost) via `LibraryActions · LibraryData`

**Referenciado por** [SymfoniumImport](#main-ui-compose-symfoniumimport), [AlbumMenu](#main-ui-compose-library-albummenu), [Browse](#main-ui-compose-library-browse), [Collection](#main-ui-compose-library-collection), [Details](#main-ui-compose-library-details), [HomeFeed](#main-ui-compose-library-homefeed), [MediaRows](#main-ui-compose-library-mediarows), [SongSelection](#main-ui-compose-library-songselection)

**Testes relacionados** [LibraryOrderTest](#test-ui-compose-library-libraryordertest)

<a id="main-ui-compose-library-albummenu"></a>
## main/ui/compose/library/AlbumMenu.kt

Monta ações do álbum e destinos para os artistas creditados, inclusive quando há vários nomes. creditedArtists resolve os nomes que podem abrir páginas de artista. A disponibilidade das ações também depende das faixas do álbum.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/library/AlbumMenu.kt) · `0ff4d2c94d56`

- 15–28 `creditedArtists()`
- 30–125 `AlbumMenu(album, expanded, inDetailPage, onDismiss)`

### Referências prováveis

- [CicadaMenu](#main-designsystem-components-menus-cicadamenu) via `CicadaMenu · MenuAction · MenuGroupDivider · MenuPreview`
- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `Store`
- [CatalogPresentation](#main-ui-compose-catalogpresentation) via `coverModel`
- [PlaylistEditor](#main-ui-compose-playlisteditor) via `AddToPlaylistAction`
- [AlbumFavorites](#main-ui-compose-library-albumfavorites) via `favoriteKey · setAlbumFavorite`
- [Details](#main-ui-compose-library-details) via `orderAlbumTracks`
- [LibraryHost](#main-ui-compose-library-libraryhost) via `LibraryActions`
- [MediaRows](#main-ui-compose-library-mediarows) via `LocalAlbumFavorites`
- [Stations](#main-ui-compose-library-stations) via `playStation`

**Referenciado por** [Details](#main-ui-compose-library-details), [Discovery](#main-ui-compose-library-discovery), [HomeCards](#main-ui-compose-library-homecards), [MediaRows](#main-ui-compose-library-mediarows), [PersonalMixes](#main-ui-compose-library-personalmixes)

<a id="main-ui-compose-library-artistpage"></a>
## main/ui/compose/library/ArtistPage.kt

Compõe a página do artista com faixas e álbuns e trata a lista de artistas favoritos. starredArtists recupera a seleção salva. Para o destino aberto por um crédito, siga openArtist em LibraryHost.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/library/ArtistPage.kt) · `09dd65b641ce`

- 48 `STARRED_ARTISTS`
- 50–54 `starredArtists()`
- 56–266 `ArtistPage(artist, back)`
- 268–314 `ArtistMenu(artist, expanded, onDismiss)`

### Referências prováveis

- [Artwork](#main-designsystem-components-artwork-artwork) via `Artwork`
- [MusicButtons](#main-designsystem-components-buttons-musicbuttons) via `MusicIconButton`
- [CicadaMenu](#main-designsystem-components-menus-cicadamenu) via `CicadaMenu · MenuAction · MenuExpandHeader · MenuGroupDivider · MenuPreview · MenuSortChoice`
- [Sections](#main-designsystem-components-rows-sections) via `ShelfHeading`
- [Glass](#main-designsystem-effects-glass) via `recordBackdrop`
- [Colors](#main-designsystem-foundation-colors) via `CicadaColors`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [SystemBars](#main-designsystem-interaction-systembars) via `LocalSystemBarOverrides`
- [LibraryLayout](#main-designsystem-layouts-librarylayout) via `Layout · PageMargin`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`
- [MusicHeader](#main-designsystem-navigation-musicheader) via `MusicHeader · ToolbarHeight`
- [CicadaExtensions](#main-logic-cicadaextensions) via `appPreferences`
- [EmbeddedCredits](#main-logic-utils-embeddedcredits) via `Note`
- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `Store`
- [PlayCounts](#main-logic-utils-playcounts) via `PlayCounts`
- [CatalogPresentation](#main-ui-compose-catalogpresentation) via `catalogInfo · embeddedNote · portrait`
- [Settings](#main-ui-compose-settings) via `preferenceValue`
- [Collection](#main-ui-compose-library-collection) via `titles`
- [DetailSort](#main-ui-compose-library-detailsort) via `ArtistAlbumSort · sortArtistAlbums`
- [Details](#main-ui-compose-library-details) via `ABOUT_SECTION · AboutSection · DetailField · TrackShelf · aboutFooter`
- [HomeShelves](#main-ui-compose-library-homeshelves) via `ArtistShelf · HomeAlbumShelf · homeSection`
- [LibraryHost](#main-ui-compose-library-libraryhost) via `LibraryActions · LocalPlayerInset`
- [MediaRows](#main-ui-compose-library-mediarows) via `GroupRow`
- [RelatedMusic](#main-ui-compose-library-relatedmusic) via `relatedMusic`
- [SongSelection](#main-ui-compose-library-songselection) via `LocalSongSelection · SelectionHeader`
- [Stations](#main-ui-compose-library-stations) via `playStation`

**Referenciado por** [SymfoniumImport](#main-ui-compose-symfoniumimport), [Details](#main-ui-compose-library-details), [Discovery](#main-ui-compose-library-discovery), [Home](#main-ui-compose-library-home), [HomeCards](#main-ui-compose-library-homecards), [HomeShelves](#main-ui-compose-library-homeshelves), [MediaRows](#main-ui-compose-library-mediarows)

<a id="main-ui-compose-library-brainzshelves"></a>
## main/ui/compose/library/BrainzShelves.kt

Associa resultados do ListenBrainz a faixas locais por gravação ou nome e monta as seções sem duplicatas. matchTrack resolve a gravação, matchTracks elimina duplicatas e matchProfile agrupa os resultados mantendo a ordem remota.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/library/BrainzShelves.kt) · `d3151edb69c7`

- 10–19 `BrainzShelves`
- 21 `spaces`
- 22–23 `brainzName()`
- 25–39 `matchTrack(row, index, recordings, recordingId, album)`
- 41–45 `matchTracks(rows, index, recordings, recordingId, album)`
- 47–95 `matchProfile(rows, tracks, albums, artists, entries)`

### Referências prováveis

- [Brainz](#main-core-catalog-brainz) via `BrainzEntry`
- [ListenBrainz](#main-logic-utils-listenbrainz) via `BrainzTrack · ListenBrainz`
- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `Store`

**Referenciado por** [HomeFeed](#main-ui-compose-library-homefeed)

**Testes relacionados** [ListenBrainzTest](#test-ui-compose-library-listenbrainztest)

<a id="main-ui-compose-library-browse"></a>
## main/ui/compose/library/Browse.kt

Abre uma categoria da biblioteca e organiza cabeçalho, grupos, listas e playlists disponíveis. CategoryPage escolhe o navegador de pastas, grupos ou músicas. OrderedLibrary aplica a ordem e LibrarySortMenu expõe os critérios.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/library/Browse.kt) · `fca08438ef74`

- 49 `FAVORITES_PLAYLIST_ID`
- 51–57 `CategoryPage(page, back, backEnabled)`
- 59 `BrowserHeader`
- 61–99 `CategoryBrowser(page, header)`
- 101–164 `FolderBrowser(filesystem, active, title, back)`
- 166–190 `FolderRow(title, count, open)`
- 192–211 `GroupBrowser(header, groups, preferenceId, plural, defaultLayout, withArtist, albumArtist, onAlbumArtist, openGroup)`
- 213–237 `SongBrowser(header, songs, preferenceId, naturalOrder)`
- 239–248 `sortLabels`
- 250–254 `layoutLabels`
- 256–371 `OrderedLibrary(header, source, sorter, defaultOrder, defaultLayout, plural, preferenceId, playAll, albumArtist, onAlbumArtist, row)`
- 373–413 `LibrarySortMenu(orders, order, onOrder, layout, onLayout, albumArtist, onAlbumArtist)`
- 415–418 `Choice(label, checked, showDivider, onClick)`
- 420–430 `GroupSortHelper`
- 424 `GroupSortHelper.getTitle(item)`
- 425 `GroupSortHelper.getId(item)`
- 426–427 `GroupSortHelper.getCover(item)`
- 428 `GroupSortHelper.getArtist(item)`
- 429 `GroupSortHelper.getSize(item)`
- 432–446 `TrackSortHelper`
- 438 `TrackSortHelper.getTitle(item)`
- 439 `TrackSortHelper.getId(item)`
- 440 `TrackSortHelper.getCover(item)`
- 441 `TrackSortHelper.getArtist(item)`
- 442 `TrackSortHelper.getAlbumTitle(item)`
- 443 `TrackSortHelper.getAlbumArtist(item)`
- 444 `TrackSortHelper.getAddDate(item)`
- 445 `TrackSortHelper.getModifiedDate(item)`

### Referências prováveis

- [MusicButtons](#main-designsystem-components-buttons-musicbuttons) via `MusicIconButton · PlayActions`
- [MusicField](#main-designsystem-components-inputs-musicfield) via `MusicField`
- [CicadaMenu](#main-designsystem-components-menus-cicadamenu) via `CicadaMenu · MenuAction`
- [Sections](#main-designsystem-components-rows-sections) via `Disclosure · ListDivider`
- [Colors](#main-designsystem-foundation-colors) via `CicadaColors`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [LibraryFastScroll](#main-designsystem-layouts-libraryfastscroll) via `LibraryFastScroll`
- [LibraryLayout](#main-designsystem-layouts-librarylayout) via `Layout · LibrarySpacing · PageMargin · libraryGridColumns`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`
- [MusicHeader](#main-designsystem-navigation-musicheader) via `LocalBackLabel · LocalHeaderInset`
- [PageTransition](#main-designsystem-navigation-pagetransition) via `NavigationPages`
- [CicadaExtensions](#main-logic-cicadaextensions) via `appPreferences`
- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `Store`
- [LibraryOrder](#main-ui-adapters-libraryorder) via `orderForLibrary`
- [Sorter](#main-ui-adapters-sorter) via `Sorter`
- [ComposeResources](#main-ui-compose-composeresources) via `observeValue`
- [PlaylistEditor](#main-ui-compose-playlisteditor) via `LocalPlaylistEditor`
- [AlbumFavorites](#main-ui-compose-library-albumfavorites) via `FAVORITE_ALBUMS · favoriteAlbums`
- [Home](#main-ui-compose-library-home) via `savedArtists · savedPlaylists`
- [LibraryHost](#main-ui-compose-library-libraryhost) via `LibraryActions · LibraryPage · LocalPlayerInset · Page · Route`
- [MediaRows](#main-ui-compose-library-mediarows) via `GroupRow · TrackRow`
- [PlaylistFavorites](#main-ui-compose-library-playlistfavorites) via `FAVORITE_PLAYLISTS · smartFavorites`
- [SongSelection](#main-ui-compose-library-songselection) via `LocalSongSelection`

**Referenciado por** [Details](#main-ui-compose-library-details), [LibraryHost](#main-ui-compose-library-libraryhost), [PlaylistFavorites](#main-ui-compose-library-playlistfavorites), [SmartPlaylistsPage](#main-ui-compose-library-smartplaylistspage)

**Testes relacionados** [LibraryNavigationTest](#test-ui-compose-library-librarynavigationtest)

<a id="main-ui-compose-library-browsecategories"></a>
## main/ui/compose/library/BrowseCategories.kt

Compõe a exploração por categorias e escolhe imagens distintas para gêneros que compartilham artistas. selectUniqueGenreArt evita repetir o mesmo artista em vários gêneros. PhotoTile e CategoryTile desenham os destinos.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/library/BrowseCategories.kt) · `6f8f191a0713`

- 30–31 `colors`
- 33 `Category`
- 35–40 `GenreArtCandidate`
- 42–73 `selectUniqueGenreArt(genres, initialUsed)`
- 75–79 `themes`
- 81–140 `BrowseCategories()`
- 142–160 `PhotoTile(category, tint)`
- 162–171 `CategoryTile(label, action, art)`

### Referências prováveis

- [Artwork](#main-designsystem-components-artwork-artwork) via `Artwork`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [LibraryLayout](#main-designsystem-layouts-librarylayout) via `LibrarySpacing · PageMargin · libraryGridColumns`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`
- [CatalogPresentation](#main-ui-compose-catalogpresentation) via `LocalCatalogEnabled · coverModel · portrait`
- [ComposeResources](#main-ui-compose-composeresources) via `observeValue`
- [Settings](#main-ui-compose-settings) via `category`
- [LibraryHost](#main-ui-compose-library-libraryhost) via `LibraryActions · LocalPlayerInset · Page · Route`

**Referenciado por** [Discovery](#main-ui-compose-library-discovery), [ReplayPage](#main-ui-compose-library-replaypage), [Search](#main-ui-compose-library-search), [SongSelection](#main-ui-compose-library-songselection)

**Testes relacionados** [BrowseCategoriesTest](#test-ui-compose-library-browsecategoriestest)

<a id="main-ui-compose-library-collection"></a>
## main/ui/compose/library/Collection.kt

Monta a Biblioteca, exibe LibraryUpdate durante a leitura, restaura visibilidade e ordem dos atalhos e posiciona Adicionados recentemente. libraryOrder restaura a ordem salva e completa atalhos ausentes. LinkEditor cuida da edição e AddedAlbums exibe a grade de recentes.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/library/Collection.kt) · `ac2167af0a62`

- 62–73 `defaultLinks`
- 74–84 `links`
- 86–91 `titles`
- 93 `LIBRARY_ORDER`
- 95–99 `libraryOrder(saved)`
- 101 `LIBRARY_LINKS`
- 103–152 `Collection(recent, active, general)`
- 154–191 `LibraryUpdate()`
- 193–212 `AddedAlbums(recent, header)`
- 214–233 `LinkRow(page, checked, handle, onClick)`
- 235–308 `LinkEditor(order, visible, toggle, save)`

### Referências prováveis

- [MusicButtons](#main-designsystem-components-buttons-musicbuttons) via `MusicIconButton · MusicTextButton`
- [EmptyState](#main-designsystem-components-indicators-emptystate) via `MusicEmpty`
- [CicadaMenu](#main-designsystem-components-menus-cicadamenu) via `CicadaMenu · MenuAction`
- [Sections](#main-designsystem-components-rows-sections) via `Disclosure · DividerLine`
- [Selection](#main-designsystem-components-rows-selection) via `SelectionMark · SelectionStyle`
- [Colors](#main-designsystem-foundation-colors) via `CicadaColors`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [LibraryLayout](#main-designsystem-layouts-librarylayout) via `LibrarySpacing · PageMargin · libraryGridColumns`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`
- [MusicHeader](#main-designsystem-navigation-musicheader) via `LocalHeaderInset`
- [CicadaExtensions](#main-logic-cicadaextensions) via `appPreferences`
- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `Store`
- [LibraryViewModel](#main-ui-libraryviewmodel) via `LibraryScan`
- [Settings](#main-ui-compose-settings) via `preferenceValue`
- [AlbumFavorites](#main-ui-compose-library-albumfavorites) via `FAVORITE_ALBUMS`
- [LibraryHost](#main-ui-compose-library-libraryhost) via `LibraryActions · LibraryPage · LocalPlayerInset · Page · Route`
- [MediaRows](#main-ui-compose-library-mediarows) via `AlbumGridCard`
- [PlaylistFavorites](#main-ui-compose-library-playlistfavorites) via `FAVORITE_PLAYLISTS`

**Referenciado por** [ArtistPage](#main-ui-compose-library-artistpage), [LibraryHost](#main-ui-compose-library-libraryhost)

**Testes relacionados** [LibraryOrderTest](#test-ui-compose-library-libraryordertest)

<a id="main-ui-compose-library-detailsort"></a>
## main/ui/compose/library/DetailSort.kt

Define ordenação visual de faixas em playlists e de lançamentos na página do artista sem alterar a ordem persistida no banco. sortPlaylistTracks e sortArtistAlbums delegam às funções puras sortByPlaylistOrder e sortByArtistAlbumOrder.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/library/DetailSort.kt) · `7d97d2789215`

- 7–13 `PlaylistSortOrder`
- 8 `PlaylistSortOrder.PLAYLIST_ORDER`
- 9 `PlaylistSortOrder.TITLE`
- 10 `PlaylistSortOrder.ARTIST`
- 11 `PlaylistSortOrder.ALBUM`
- 12 `PlaylistSortOrder.RELEASE_DATE`
- 15–19 `ArtistAlbumSort`
- 16 `ArtistAlbumSort.RELEASE_DATE`
- 17 `ArtistAlbumSort.TITLE`
- 18 `ArtistAlbumSort.DATE_ADDED`
- 21–28 `TrackSortKey`
- 30–34 `AlbumSortKey`
- 36–45 `sortKey()`
- 47–53 `sortKey()`
- 55–90 `sortByPlaylistOrder(items, order, ascending, keyOf)`
- 92–118 `sortByArtistAlbumOrder(items, order, ascending, keyOf)`
- 120–124 `sortPlaylistTracks(tracks, order, ascending)`
- 126–130 `sortArtistAlbums(albums, order, ascending)`

### Referências prováveis

- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `Store`
- [HomeFeed](#main-ui-compose-library-homefeed) via `releaseDate`

**Referenciado por** [ArtistPage](#main-ui-compose-library-artistpage), [Details](#main-ui-compose-library-details), [PlaylistFavorites](#main-ui-compose-library-playlistfavorites)

**Testes relacionados** [DetailSortTest](#test-ui-compose-library-detailsorttest)

<a id="main-ui-compose-library-details"></a>
## main/ui/compose/library/Details.kt

Renderiza detalhes de álbum e playlist, descrição expansível, ações de reprodução e lista de faixas. DetailPage resolve rotas e ausência de itens. AlbumPage ordena faixas, PlaylistPage abre o editor e TrackDetails apresenta metadados. GenrePage e AboutSection atendem outros blocos.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/library/Details.kt) · `8d6fb54c7cb8`

- 67–75 `resolve(route)`
- 77–130 `DetailPage(route, back)`
- 132 `disc`
- 133 `number`
- 135–136 `orderAlbumTracks(tracks)`
- 138–151 `MediaDetailPage(title, back, actions, content)`
- 153–157 `MissingItem(back)`
- 159–163 `FavoriteButton(saved, add, remove, toggle)`
- 165–172 `DetailMenu(menu)`
- 174–238 `AlbumPage(album, list)`
- 240–251 `AlbumArtists(names)`
- 253–356 `PlaylistPage(playlist, back)`
- 358–365 `MediaHeader(title, tracks, cover, favorite, hasDescription, subtitle)`
- 367–381 `ReleaseSummary(tracks, label)`
- 383 `ABOUT_SECTION`
- 385–398 `aboutFooter(list)`
- 400–407 `AboutSection(title, note, online, details)`
- 409–412 `appearingIn(added)`
- 414–432 `GenrePage(tracks)`
- 434–459 `TrackShelf(tracks, artistPage)`
- 461–524 `TrackDetails(track)`
- 526–533 `DetailField(label, value)`

### Referências prováveis

- [Artwork](#main-designsystem-components-artwork-artwork) via `Artwork`
- [QualityBadge](#main-designsystem-components-badges-qualitybadge) via `QualityBadge · commonQuality`
- [MusicButtons](#main-designsystem-components-buttons-musicbuttons) via `MusicIconButton · MusicTextButton`
- [CicadaDialog](#main-designsystem-components-dialogs-cicadadialog) via `CicadaDialog`
- [EmptyState](#main-designsystem-components-indicators-emptystate) via `MusicEmpty`
- [Sections](#main-designsystem-components-rows-sections) via `DividerLine · ListDivider · Section`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [DetailHeader](#main-designsystem-layouts-detailheader) via `DetailHeader`
- [LibraryLayout](#main-designsystem-layouts-librarylayout) via `PageMargin`
- [SnappingShelf](#main-designsystem-layouts-snappingshelf) via `SnappingShelf`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`
- [MusicHeader](#main-designsystem-navigation-musicheader) via `LocalHeaderInset`
- [CicadaExtensions](#main-logic-cicadaextensions) via `getFile`
- [EmbeddedCredits](#main-logic-utils-embeddedcredits) via `Note`
- [FlacTags](#main-logic-utils-flactags) via `FlacInfo · FlacReader`
- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `Store`
- [LibraryPlaylists](#main-ui-libraryplaylists) via `isLocal`
- [CatalogPresentation](#main-ui-compose-catalogpresentation) via `AlbumDescription · EditorialText · catalogInfo · coverModel · embeddedNote · trackKey`
- [ComposeResources](#main-ui-compose-composeresources) via `observeValue`
- [PlaylistEditor](#main-ui-compose-playlisteditor) via `LocalPlaylistEditor`
- [TrackMenu](#main-ui-compose-trackmenu) via `indexedTrack`
- [AlbumFavorites](#main-ui-compose-library-albumfavorites) via `FAVORITE_ALBUMS · favoriteKey · setAlbumFavorite`
- [AlbumMenu](#main-ui-compose-library-albummenu) via `AlbumMenu · creditedArtists`
- [ArtistPage](#main-ui-compose-library-artistpage) via `ArtistPage`
- [Browse](#main-ui-compose-library-browse) via `BrowserHeader · CategoryPage · FAVORITES_PLAYLIST_ID · SongBrowser`
- [DetailSort](#main-ui-compose-library-detailsort) via `PlaylistSortOrder · sortPlaylistTracks`
- [Home](#main-ui-compose-library-home) via `favoriteTracks`
- [HomeShelves](#main-ui-compose-library-homeshelves) via `ArtistShelf · HomeAlbumShelf · homeSection`
- [LibraryHost](#main-ui-compose-library-libraryhost) via `LibraryActions · LibraryPage · LocalPlayerInset · Page · Route`
- [MediaRows](#main-ui-compose-library-mediarows) via `LocalAlbumFavorites · TrackRow`
- [PlaylistArtwork](#main-ui-compose-library-playlistartwork) via `PlaylistCover`
- [PlaylistFavorites](#main-ui-compose-library-playlistfavorites) via `FAVORITE_PLAYLISTS · PlaylistMenu · isPlaylistFavorite · isSmartFavorites`
- [RelatedMusic](#main-ui-compose-library-relatedmusic) via `LocalRecommendations · relatedMusic`
- [ReplayPage](#main-ui-compose-library-replaypage) via `ReplayPage`
- [SmartPlaylistsPage](#main-ui-compose-library-smartplaylistspage) via `SmartPage`
- [SongSelection](#main-ui-compose-library-songselection) via `LocalSongSelection`

**Referenciado por** [PlaylistEditor](#main-ui-compose-playlisteditor), [AlbumMenu](#main-ui-compose-library-albummenu), [ArtistPage](#main-ui-compose-library-artistpage), [Discovery](#main-ui-compose-library-discovery), [Home](#main-ui-compose-library-home), [HomeFeed](#main-ui-compose-library-homefeed), [LibraryHost](#main-ui-compose-library-libraryhost), [MediaRows](#main-ui-compose-library-mediarows), [ReplayPage](#main-ui-compose-library-replaypage)

**Testes relacionados** [DetailSortTest](#test-ui-compose-library-detailsorttest), [LibraryNavigationTest](#test-ui-compose-library-librarynavigationtest)

<a id="main-ui-compose-library-discovery"></a>
## main/ui/compose/library/Discovery.kt

Monta Novidades, Recentes e Rádio, incluindo exploração de estações, cartões e ilustrações por humor. StationBrowser permite navegar por humor. tune inicia a reprodução. StationArtwork e drawMood cuidam da aparência das estações.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/library/Discovery.kt) · `d82fad240a3b`

- 61–120 `NewMusic(feed)`
- 122–135 `Recent(feed)`
- 137–140 `Station`
- 142–147 `tunedStations(engine, moods)`
- 149–150 `tune(station)`
- 152–168 `StationBrowser(engine, moods, back)`
- 170–173 `MoodShelf(engine)`
- 175–205 `Radio(feed)`
- 207–219 `personalStations(feed, includeYours, actions)`
- 221–257 `RadioHero(station, onClick)`
- 259–266 `StationShelf(stations, onPlay)`
- 268–277 `StationCard(station, modifier, onPlay)`
- 279–300 `StationArtwork(station, modifier)`
- 302–315 `accent()`
- 317–361 `drawMood(mood, accent)`
- 363 `stationColor(seed)`

### Referências prováveis

- [MusicProfile](#main-core-recommendation-musicprofile) via `Mood`
- [Recommendations](#main-core-recommendation-recommendations) via `Recommendations`
- [Artwork](#main-designsystem-components-artwork-artwork) via `Artwork`
- [MusicButtons](#main-designsystem-components-buttons-musicbuttons) via `MusicIconButton`
- [GridCard](#main-designsystem-components-cards-gridcard) via `CardCaption · GridCoverShape`
- [EmptyState](#main-designsystem-components-indicators-emptystate) via `MusicEmpty`
- [Sections](#main-designsystem-components-rows-sections) via `DividerLine`
- [Blur](#main-designsystem-effects-blur) via `coverBlur`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [LibraryLayout](#main-designsystem-layouts-librarylayout) via `Layout · LibrarySpacing · PageMargin · libraryGridColumns`
- [SnappingShelf](#main-designsystem-layouts-snappingshelf) via `CardShelf · SnappingShelf`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`
- [MusicHeader](#main-designsystem-navigation-musicheader) via `LocalHeaderInset`
- [MainActivity](#main-ui-mainactivity) via `MainActivity`
- [CatalogPresentation](#main-ui-compose-catalogpresentation) via `coverModel · portrait`
- [ComposeResources](#main-ui-compose-composeresources) via `observeValue`
- [TagSettings](#main-ui-compose-tagsettings) via `choices`
- [AlbumMenu](#main-ui-compose-library-albummenu) via `creditedArtists`
- [ArtistPage](#main-ui-compose-library-artistpage) via `starredArtists`
- [BrowseCategories](#main-ui-compose-library-browsecategories) via `colors`
- [Details](#main-ui-compose-library-details) via `TrackShelf · orderAlbumTracks`
- [HomeFeed](#main-ui-compose-library-homefeed) via `HomeFeed`
- [HomeShelves](#main-ui-compose-library-homeshelves) via `ArtistShelf · HomeAlbumShelf · homeSection`
- [LibraryHost](#main-ui-compose-library-libraryhost) via `LibraryActions · LibraryPage · LocalPlayerInset · Page · Route`
- [MediaRows](#main-ui-compose-library-mediarows) via `TrackRow`
- [Stations](#main-ui-compose-library-stations) via `playStation · titleRes`

**Referenciado por** [Home](#main-ui-compose-library-home), [LibraryHost](#main-ui-compose-library-libraryhost)

<a id="main-ui-compose-library-home"></a>
## main/ui/compose/library/Home.kt

Ordena as seções da Home e controla quando o conteúdo aparece e como a rolagem é mantida. topPicks, savedArtists e savedPlaylists selecionam o conteúdo que será apresentado. Exibe preparação ou nova tentativa enquanto aguarda feed.isReady.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/library/Home.kt) · `9d7ffcd3a603`

- 26–27 `homeShelf(localTitle, local, remoteTitle, remote)`
- 29–30 `topPicks(remote, local)`
- 32–165 `Home(feed)`
- 167–176 `favoriteTracks()`
- 178–185 `savedArtists()`
- 187–192 `savedPlaylists()`

### Referências prováveis

- [MusicButtons](#main-designsystem-components-buttons-musicbuttons) via `MusicTextButton`
- [EmptyState](#main-designsystem-components-indicators-emptystate) via `MusicEmpty`
- [Sections](#main-designsystem-components-rows-sections) via `Section`
- [LibraryLayout](#main-designsystem-layouts-librarylayout) via `Layout · PageMargin`
- [SnappingShelf](#main-designsystem-layouts-snappingshelf) via `CardShelf · HomePortraitShelf · PortraitShelf`
- [MusicHeader](#main-designsystem-navigation-musicheader) via `LocalHeaderInset`
- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `Store`
- [LibraryViewModel](#main-ui-libraryviewmodel) via `LibraryScan`
- [ComposeResources](#main-ui-compose-composeresources) via `observeValue`
- [ArtistPage](#main-ui-compose-library-artistpage) via `starredArtists`
- [Details](#main-ui-compose-library-details) via `TrackShelf`
- [Discovery](#main-ui-compose-library-discovery) via `MoodShelf · personalStations`
- [HomeCards](#main-ui-compose-library-homecards) via `HomeUnfinishedCard`
- [HomeFeed](#main-ui-compose-library-homefeed) via `HomeFeed`
- [HomeShelves](#main-ui-compose-library-homeshelves) via `ArtistShelf · HomeAlbumShelf · HomeTrackCards · homeSection`
- [LibraryHost](#main-ui-compose-library-libraryhost) via `LibraryActions · LibraryData · LocalPlayerInset · Page · Route`
- [MediaRows](#main-ui-compose-library-mediarows) via `GroupRow`
- [PersonalMixes](#main-ui-compose-library-personalmixes) via `MixCard · PickCard · personalMixes`
- [PlaylistFavorites](#main-ui-compose-library-playlistfavorites) via `favoritePlaylists · isPlaylistFavorite · isSmartFavorites · smartFavorites`
- [RelatedMusic](#main-ui-compose-library-relatedmusic) via `relatedMusic`
- [ReplayPage](#main-ui-compose-library-replaypage) via `ReplayShelf`

**Referenciado por** [Browse](#main-ui-compose-library-browse), [Details](#main-ui-compose-library-details), [HomeFeed](#main-ui-compose-library-homefeed), [LibraryHost](#main-ui-compose-library-libraryhost), [PlaylistFavorites](#main-ui-compose-library-playlistfavorites)

**Testes relacionados** [HomeFeedTest](#test-ui-compose-library-homefeedtest)

<a id="main-ui-compose-library-homecards"></a>
## main/ui/compose/library/HomeCards.kt

Desenha cartões específicos da Home para artistas e álbuns cuja reprodução ficou incompleta. HomeArtistCard adapta a arte e o estado de favorito. HomeUnfinishedCard representa um álbum que pode ser retomado.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/library/HomeCards.kt) · `77b8e13b2430`

- 24–39 `HomeArtistCard(artist, width, favorite)`
- 41–60 `HomeUnfinishedCard(album, width)`

### Referências prováveis

- [Artwork](#main-designsystem-components-artwork-artwork) via `Artwork`
- [MusicButtons](#main-designsystem-components-buttons-musicbuttons) via `MusicIconButton`
- [GridCard](#main-designsystem-components-cards-gridcard) via `ArtistCaption · CardCaption · GridCoverShape`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`
- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `Store`
- [CatalogPresentation](#main-ui-compose-catalogpresentation) via `coverModel · portrait`
- [AlbumMenu](#main-ui-compose-library-albummenu) via `AlbumMenu · creditedArtists`
- [ArtistPage](#main-ui-compose-library-artistpage) via `ArtistMenu`
- [HomeFeed](#main-ui-compose-library-homefeed) via `resumeAlbum`
- [LibraryHost](#main-ui-compose-library-libraryhost) via `LibraryActions`

**Referenciado por** [Home](#main-ui-compose-library-home), [HomeShelves](#main-ui-compose-library-homeshelves)

<a id="main-ui-compose-library-homefeed"></a>
## main/ui/compose/library/HomeFeed.kt

Prepara coleções e sugestões da Home e indica quando os dados locais estão prontos para exibição. rankCatalog organiza álbuns e artistas. rankListening usa as contagens e mergedHistory combina histórico. isReady exige dados locais e catálogo classificado.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/library/HomeFeed.kt) · `aab4452f1a1f`

- 39 `AUDIO_ANALYSIS`
- 40 `SHELF_LIMIT`
- 41 `HOUR_MS`
- 43 `suggestionHour(now)`
- 45–48 `mergedHistory(local, remote, id)`
- 50–68 `HomeFeed`
- 70–180 `homeFeed()`
- 182–196 `observeHomePlayCounts()`
- 198–202 `HomeCatalog`
- 204–209 `HomeListening`
- 211–216 `HomeHistory`
- 218 `AlbumListen`
- 220–245 `rankHistory(tracks, albums, counts)`
- 247–248 `isUnplayed(counts)`
- 250–266 `resumeAlbum(album)`
- 268–269 `addDate`
- 271–272 `hasName()`
- 274–284 `rankCatalog(albums, artists)`
- 286–287 `recentlyAddedAlbums(albums)`
- 289–294 `latestBy(date)`
- 296–302 `releaseDate()`
- 304–316 `toReleaseDate()`
- 318–351 `rankListening(tracks, artists, favoriteTracks, favoriteAlbums, playCounts, suggestionSeed, favoriteIds)`
- 353–358 `shuffledFavorites(favorites, seed, id)`

### Referências prováveis

- [Brainz](#main-core-catalog-brainz) via `BRAINZ_METADATA`
- [BrainzCatalog](#main-core-catalog-brainzcatalog) via `BrainzCatalog`
- [ListeningHistory](#main-core-recommendation-listeninghistory) via `ListeningHistory`
- [Recommendations](#main-core-recommendation-recommendations) via `Recommendations`
- [CicadaExtensions](#main-logic-cicadaextensions) via `appPreferences`
- [ListenBrainz](#main-logic-utils-listenbrainz) via `ListenBrainz`
- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `Store`
- [PlayCounts](#main-logic-utils-playcounts) via `PlayCounts`
- [ComposeResources](#main-ui-compose-composeresources) via `observeValue`
- [Settings](#main-ui-compose-settings) via `preferenceValue`
- [AlbumFavorites](#main-ui-compose-library-albumfavorites) via `favoriteAlbums`
- [BrainzShelves](#main-ui-compose-library-brainzshelves) via `BrainzShelves · matchProfile`
- [Details](#main-ui-compose-library-details) via `orderAlbumTracks`
- [Home](#main-ui-compose-library-home) via `favoriteTracks`
- [LibraryHost](#main-ui-compose-library-libraryhost) via `LibraryActions · LibraryData`

**Referenciado por** [CicadaApp](#main-ui-compose-cicadaapp), [Settings](#main-ui-compose-settings), [DetailSort](#main-ui-compose-library-detailsort), [Discovery](#main-ui-compose-library-discovery), [Home](#main-ui-compose-library-home), [HomeCards](#main-ui-compose-library-homecards), [LibraryHost](#main-ui-compose-library-libraryhost), [PersonalMixes](#main-ui-compose-library-personalmixes)

**Testes relacionados** [DetailSortTest](#test-ui-compose-library-detailsorttest), [HomeFeedTest](#test-ui-compose-library-homefeedtest), [HomeSuggestionsTest](#test-ui-compose-library-homesuggestionstest)

<a id="main-ui-compose-library-homeshelves"></a>
## main/ui/compose/library/HomeShelves.kt

Constrói seções horizontais de álbuns, artistas e faixas e conecta cartões aos destinos. homeSection cria o bloco da lista. HomeAlbumShelf, ArtistShelf e HomeTrackCards especializam a composição por tipo de mídia.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/library/HomeShelves.kt) · `48a6cd5a6b02`

- 24–37 `homeSection(title, visible, titleArgument, onAction, content)`
- 39–44 `HomeAlbumShelf(albums)`
- 46–52 `ArtistShelf(artists)`
- 54–68 `HomeTrackCards(tracks)`

### Referências prováveis

- [GridCard](#main-designsystem-components-cards-gridcard) via `GridCard`
- [Sections](#main-designsystem-components-rows-sections) via `ShelfHeading`
- [SnappingShelf](#main-designsystem-layouts-snappingshelf) via `ArtistCardShelf · CardShelf`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`
- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `Store`
- [TrackMenu](#main-ui-compose-trackmenu) via `trackMenuAnchor`
- [ArtistPage](#main-ui-compose-library-artistpage) via `starredArtists`
- [HomeCards](#main-ui-compose-library-homecards) via `HomeArtistCard`
- [LibraryHost](#main-ui-compose-library-libraryhost) via `LibraryActions`
- [MediaRows](#main-ui-compose-library-mediarows) via `AlbumGridCard · LocalFavorites`

**Referenciado por** [ArtistPage](#main-ui-compose-library-artistpage), [Details](#main-ui-compose-library-details), [Discovery](#main-ui-compose-library-discovery), [Home](#main-ui-compose-library-home), [ReplayPage](#main-ui-compose-library-replaypage)

<a id="main-ui-compose-library-libraryhost"></a>
## main/ui/compose/library/LibraryHost.kt

Define páginas e rotas, resolve itens pelo índice e compartilha dados e ações entre telas da biblioteca. navigate encaminha rotas e previousTitle calcula o texto de retorno. LibraryPage compõe o cabeçalho e GeneralMenu oferece ações da página.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/library/LibraryHost.kt) · `f8f5f39dd512`

- 43–44 `LocalPlayerInset`
- 46–62 `Page`
- 47 `Page.ALBUM`
- 47 `Page.ARTIST`
- 47 `Page.ALBUM_ARTIST`
- 47 `Page.GENRE`
- 47 `Page.DATE`
- 47 `Page.PLAYLIST`
- 47 `Page.DETAILS`
- 47 `Page.FAVORITES`
- 47 `Page.RECENT`
- 48 `Page.MOODS`
- 48 `Page.DECADES`
- 48 `Page.SMART`
- 48 `Page.SMART_LIST`
- 48 `Page.REPLAY`
- 49 `Page.PLAYLISTS`
- 50 `Page.ARTISTS`
- 51 `Page.ALBUMS`
- 52 `Page.SONGS`
- 53 `Page.GENRES`
- 54 `Page.YEARS`
- 55 `Page.FILESYSTEM`
- 56 `Page.FOLDERS`
- 57 `Page.ALBUM_ARTISTS`
- 58 `Page.FAVORITE_ARTISTS`
- 59 `Page.FAVORITE_ALBUMS`
- 60 `Page.FAVORITE_PLAYLISTS`
- 61 `Page.RECENTLY_ADDED`
- 64–66 `Route`
- 68–77 `route(albumArtist)`
- 79–81 `LibraryData`
- 80 `LibraryData.library`
- 83–113 `LibraryActions`
- 89 `LibraryActions.playback`
- 91–95 `LibraryActions.openArtist(name)`
- 97–112 `LibraryActions.navigate(target)`
- 115–220 `LibraryHost(activity, feed, tab, tabRequest, backEnabled, onSettings, onTrackAction, destination, onDestinationConsumed)`
- 222–234 `previousTitle(path, tab)`
- 236–251 `LibraryPage(title, back, actions, compact, scrolled, hideTitle, backLabel, content)`
- 253–289 `GeneralMenu(activity, onSettings, onMessage)`

### Referências prováveis

- [MusicButtons](#main-designsystem-components-buttons-musicbuttons) via `MusicIconButton`
- [CicadaMenu](#main-designsystem-components-menus-cicadamenu) via `CicadaMenu · MenuAction · MenuGroupDivider`
- [SystemBars](#main-designsystem-interaction-systembars) via `LocalSystemBarOverrides`
- [PageScaffold](#main-designsystem-layouts-pagescaffold) via `PageScaffold`
- [MusicHeader](#main-designsystem-navigation-musicheader) via `LocalBackLabel`
- [PageTransition](#main-designsystem-navigation-pagetransition) via `NavigationPages`
- [MainActivity](#main-ui-mainactivity) via `MainActivity`
- [TrackMenu](#main-ui-compose-trackmenu) via `TrackDestination`
- [Browse](#main-ui-compose-library-browse) via `CategoryPage`
- [Collection](#main-ui-compose-library-collection) via `AddedAlbums · Collection`
- [Details](#main-ui-compose-library-details) via `DetailPage`
- [Discovery](#main-ui-compose-library-discovery) via `NewMusic · Radio · Recent · StationBrowser`
- [Home](#main-ui-compose-library-home) via `Home`
- [HomeFeed](#main-ui-compose-library-homefeed) via `HomeFeed`
- [RelatedMusic](#main-ui-compose-library-relatedmusic) via `LocalRecommendations`
- [Search](#main-ui-compose-library-search) via `Search`
- [SongSelection](#main-ui-compose-library-songselection) via `LocalSongSelection · SelectionHeader · SelectionHost`

**Referenciado por** [CicadaApp](#main-ui-compose-cicadaapp), [AlbumFavorites](#main-ui-compose-library-albumfavorites), [AlbumMenu](#main-ui-compose-library-albummenu), [ArtistPage](#main-ui-compose-library-artistpage), [Browse](#main-ui-compose-library-browse), [BrowseCategories](#main-ui-compose-library-browsecategories), [Collection](#main-ui-compose-library-collection), [Details](#main-ui-compose-library-details), [Discovery](#main-ui-compose-library-discovery), [Home](#main-ui-compose-library-home), [HomeCards](#main-ui-compose-library-homecards), [HomeFeed](#main-ui-compose-library-homefeed), [HomeShelves](#main-ui-compose-library-homeshelves), [MediaRows](#main-ui-compose-library-mediarows), [PersonalMixes](#main-ui-compose-library-personalmixes), [PlaylistArtwork](#main-ui-compose-library-playlistartwork), [PlaylistFavorites](#main-ui-compose-library-playlistfavorites), [RelatedMusic](#main-ui-compose-library-relatedmusic), [ReplayPage](#main-ui-compose-library-replaypage), [Search](#main-ui-compose-library-search), [SmartPlaylistsPage](#main-ui-compose-library-smartplaylistspage), [SongSelection](#main-ui-compose-library-songselection)

**Testes relacionados** [LibraryNavigationTest](#test-ui-compose-library-librarynavigationtest), [LibraryOrderTest](#test-ui-compose-library-libraryordertest)

<a id="main-ui-compose-library-mediarows"></a>
## main/ui/compose/library/MediaRows.kt

Liga grupos e faixas a favoritos, mídia atual e menus. Para alinhamento da linha, consulte MediaRow. GroupRow escolhe comportamento de cada coleção. TrackRow fornece os dados de faixa e a âncora do menu. AlbumGridCard atende a grade.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/library/MediaRows.kt) · `77016a820bc8`

- 22 `LocalFavorites`
- 23 `LocalCurrentTrack`
- 24 `LocalAlbumFavorites`
- 26–35 `label()`
- 37–111 `GroupRow(item, layout, albumArtist, shelf, showDivider, onClick)`
- 113–131 `AlbumGridCard(album, modifier, shelf, onClick)`
- 133–169 `TrackRow(tracks, index, layout, number, hideArtist, caption, showDivider, onRemoveFromPlaylist, beforePlay)`

### Referências prováveis

- [GridCard](#main-designsystem-components-cards-gridcard) via `GridCard`
- [CicadaMenu](#main-designsystem-components-menus-cicadamenu) via `CicadaMenu · MenuAction · MenuPreview`
- [MediaRow](#main-designsystem-components-rows-mediarow) via `MediaRow`
- [LibraryLayout](#main-designsystem-layouts-librarylayout) via `Layout`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`
- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `Store`
- [CatalogPresentation](#main-ui-compose-catalogpresentation) via `coverModel · portrait`
- [TrackMenu](#main-ui-compose-trackmenu) via `LocalTrackMenu · trackMenuAnchor`
- [AlbumFavorites](#main-ui-compose-library-albumfavorites) via `favoriteKey`
- [AlbumMenu](#main-ui-compose-library-albummenu) via `AlbumMenu`
- [ArtistPage](#main-ui-compose-library-artistpage) via `ArtistMenu`
- [Details](#main-ui-compose-library-details) via `number`
- [LibraryHost](#main-ui-compose-library-libraryhost) via `LibraryActions`
- [PlaylistArtwork](#main-ui-compose-library-playlistartwork) via `playlistArtwork`
- [PlaylistFavorites](#main-ui-compose-library-playlistfavorites) via `PlaylistMenu · isPlaylistFavorite · isSmartFavorites · smartFavorites`
- [SongSelection](#main-ui-compose-library-songselection) via `LocalSongSelection`

**Referenciado por** [AlbumMenu](#main-ui-compose-library-albummenu), [ArtistPage](#main-ui-compose-library-artistpage), [Browse](#main-ui-compose-library-browse), [Collection](#main-ui-compose-library-collection), [Details](#main-ui-compose-library-details), [Discovery](#main-ui-compose-library-discovery), [Home](#main-ui-compose-library-home), [HomeShelves](#main-ui-compose-library-homeshelves), [Search](#main-ui-compose-library-search), [SongSelection](#main-ui-compose-library-songselection)

<a id="main-ui-compose-library-personalmixes"></a>
## main/ui/compose/library/PersonalMixes.kt

Seleciona mixes pessoais e apresenta os cartões de Top Picks e Made for You com seus rótulos e artistas. personalMixes combina as fontes disponíveis. PickCard e MixCard adaptam o resultado ao cartão, incluindo artistas e estilo da arte.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/library/PersonalMixes.kt) · `529c6bde8a0a`

- 23 `PersonalMix`
- 25–33 `personalMixes(feed)`
- 35–52 `personalMixes(rotation, favorites, newMusic, playlists, ranked)`
- 54–58 `PickLabel(label)`
- 60–70 `PickCard(album, width, label)`
- 72–81 `MixCard(mix, width)`

### Referências prováveis

- [MusicProfile](#main-core-recommendation-musicprofile) via `Mix`
- [PortraitCards](#main-designsystem-components-cards-portraitcards) via `AlbumPortrait · MixPortrait`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`
- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `Store`
- [CatalogPresentation](#main-ui-compose-catalogpresentation) via `coverModel`
- [AlbumMenu](#main-ui-compose-library-albummenu) via `AlbumMenu`
- [HomeFeed](#main-ui-compose-library-homefeed) via `HomeFeed`
- [LibraryHost](#main-ui-compose-library-libraryhost) via `LibraryActions`

**Referenciado por** [Home](#main-ui-compose-library-home)

**Testes relacionados** [PersonalMixesTest](#test-ui-compose-library-personalmixestest)

<a id="main-ui-compose-library-playlistartwork"></a>
## main/ui/compose/library/PlaylistArtwork.kt

Escolhe e apresenta a arte da playlist conforme a capa salva e a preferência da lista. artworkKey identifica a escolha persistida. savePlaylistArtwork grava a personalização e PlaylistCover resolve como exibi-la.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/library/PlaylistArtwork.kt) · `93a7ae7ea39d`

- 46 `COVER_DIRECTORY`
- 47 `MAX_COVER_DIMENSION`
- 48 `artworkWrites`
- 50–51 `artworkKey(playlist)`
- 53–75 `playlistArtwork(playlist)`
- 77–117 `PlaylistCover(playlist, modifier)`
- 119–162 `savePlaylistArtwork(context, key, uri)`

### Referências prováveis

- [Artwork](#main-designsystem-components-artwork-artwork) via `Artwork`
- [CicadaMenu](#main-designsystem-components-menus-cicadamenu) via `CicadaMenu · MenuAction`
- [CicadaExtensions](#main-logic-cicadaextensions) via `appPreferences · getStringStrict`
- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `Store`
- [LibraryHost](#main-ui-compose-library-libraryhost) via `LibraryActions`
- [PlaylistFavorites](#main-ui-compose-library-playlistfavorites) via `isSmartFavorites`

**Referenciado por** [Details](#main-ui-compose-library-details), [MediaRows](#main-ui-compose-library-mediarows), [PlaylistFavorites](#main-ui-compose-library-playlistfavorites)

<a id="main-ui-compose-library-playlistfavorites"></a>
## main/ui/compose/library/PlaylistFavorites.kt

Gerencia playlists favoritas e a lista especial de faixas favoritas. PlaylistMenu define as ações da playlist. favoritePlaylists enumera listas marcadas. smartFavorites monta a coleção de faixas favoritas. setPlaylistFavorite altera a marca da lista.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/library/PlaylistFavorites.kt) · `785bf900dea7`

- 26 `FAVORITE_PLAYLISTS`
- 27 `HIDE_SMART_FAVORITES`
- 29–30 `isSmartFavorites`
- 32–33 `readFavoritePlaylists()`
- 35 `LocalPlaylistFavorites`
- 37–41 `favoritePlaylistKeys()`
- 43–48 `smartFavorites()`
- 50–57 `favoritePlaylists()`
- 59–63 `isPlaylistFavorite(playlist)`
- 65–73 `setPlaylistFavorite(playlist, favorite)`
- 75–225 `PlaylistMenu(playlist, expanded, inDetailPage, tracksOverride, sortOrder, sortAscending, onSortChange, onEdit, onDelete, onDismiss)`

### Referências prováveis

- [CicadaMenu](#main-designsystem-components-menus-cicadamenu) via `CicadaMenu · MenuAction · MenuExpandHeader · MenuGroupDivider · MenuPreview · MenuSortChoice`
- [CicadaExtensions](#main-logic-cicadaextensions) via `appPreferences · getStringSetStrict`
- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `Store`
- [LibraryPlaylists](#main-ui-libraryplaylists) via `isLocal`
- [ComposeResources](#main-ui-compose-composeresources) via `observeValue`
- [PlaylistEditor](#main-ui-compose-playlisteditor) via `AddToPlaylistAction`
- [Settings](#main-ui-compose-settings) via `preferenceValue`
- [Browse](#main-ui-compose-library-browse) via `FAVORITES_PLAYLIST_ID`
- [DetailSort](#main-ui-compose-library-detailsort) via `PlaylistSortOrder`
- [Home](#main-ui-compose-library-home) via `favoriteTracks`
- [LibraryHost](#main-ui-compose-library-libraryhost) via `LibraryActions`
- [PlaylistArtwork](#main-ui-compose-library-playlistartwork) via `playlistArtwork`

**Referenciado por** [Browse](#main-ui-compose-library-browse), [Collection](#main-ui-compose-library-collection), [Details](#main-ui-compose-library-details), [Home](#main-ui-compose-library-home), [MediaRows](#main-ui-compose-library-mediarows), [PlaylistArtwork](#main-ui-compose-library-playlistartwork), [SongSelection](#main-ui-compose-library-songselection)

<a id="main-ui-compose-library-relatedmusic"></a>
## main/ui/compose/library/RelatedMusic.kt

Resolve artistas e álbuns relacionados a partir das recomendações e do índice local. relatedMusic traduz a saída do motor em itens locais navegáveis. Para alterar o ranking consulte MusicSelector.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/library/RelatedMusic.kt) · `d9bb1df70026`

- 10 `LocalRecommendations`
- 12–15 `RelatedMusic`
- 17–37 `relatedMusic(seeds, engine)`

### Referências prováveis

- [Recommendations](#main-core-recommendation-recommendations) via `Recommendations`
- [LibraryHost](#main-ui-compose-library-libraryhost) via `LibraryActions`

**Referenciado por** [ArtistPage](#main-ui-compose-library-artistpage), [Details](#main-ui-compose-library-details), [Home](#main-ui-compose-library-home), [LibraryHost](#main-ui-compose-library-libraryhost), [ReplayPage](#main-ui-compose-library-replaypage), [SmartPlaylistsPage](#main-ui-compose-library-smartplaylistspage)

<a id="main-ui-compose-library-replaypage"></a>
## main/ui/compose/library/ReplayPage.kt

Apresenta cartões e períodos de Replay, rankings e navegação para os itens classificados. ReplayShelf seleciona cartões por período e Ranking monta as linhas de destinos. A agregação de escutas pertence a Recommendations.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/library/ReplayPage.kt) · `d0d69fe9afd4`

- 40 `key`
- 41–42 `label()`
- 44–65 `ReplayCard(replay, onClick)`
- 67–94 `ReplayShelf(periods)`
- 96–132 `ReplayPage(back, initialPeriod)`
- 134–149 `Ranking(entries, label, open)`

### Referências prováveis

- [Recommendations](#main-core-recommendation-recommendations) via `Replay`
- [Artwork](#main-designsystem-components-artwork-artwork) via `Artwork`
- [GridCard](#main-designsystem-components-cards-gridcard) via `CardLabelStyle`
- [PortraitCards](#main-designsystem-components-cards-portraitcards) via `PortraitShape`
- [EmptyState](#main-designsystem-components-indicators-emptystate) via `MusicEmpty`
- [Sections](#main-designsystem-components-rows-sections) via `DividerLine`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [LibraryLayout](#main-designsystem-layouts-librarylayout) via `PageMargin`
- [SnappingShelf](#main-designsystem-layouts-snappingshelf) via `HomePortraitShelf · PortraitShelf`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`
- [MusicHeader](#main-designsystem-navigation-musicheader) via `LocalHeaderInset`
- [BrowseCategories](#main-ui-compose-library-browsecategories) via `colors`
- [Details](#main-ui-compose-library-details) via `DetailField · TrackShelf`
- [HomeShelves](#main-ui-compose-library-homeshelves) via `homeSection`
- [LibraryHost](#main-ui-compose-library-libraryhost) via `LibraryActions · LibraryPage · LocalPlayerInset · Page · Route`
- [RelatedMusic](#main-ui-compose-library-relatedmusic) via `LocalRecommendations`

**Referenciado por** [Details](#main-ui-compose-library-details), [Home](#main-ui-compose-library-home)

<a id="main-ui-compose-library-search"></a>
## main/ui/compose/library/Search.kt

Mantém a consulta e exibe resultados de artistas, álbuns e faixas. A prioridade vem de SearchRanking. rememberSearch mantém a consulta. SearchCandidates e rank resolvem o conjunto e a prioridade, enquanto Search apresenta os filtros e resultados.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/library/Search.kt) · `893019fe1ecd`

- 37–42 `Results`
- 44–47 `rememberSearch(history, query)`
- 49–217 `Search(active, general)`

### Referências prováveis

- [MusicButtons](#main-designsystem-components-buttons-musicbuttons) via `MusicTextButton`
- [MusicField](#main-designsystem-components-inputs-musicfield) via `MusicField`
- [SegmentedPicker](#main-designsystem-components-inputs-segmentedpicker) via `SegmentedPicker`
- [Sections](#main-designsystem-components-rows-sections) via `ListDivider · Section`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [LibraryFastScroll](#main-designsystem-layouts-libraryfastscroll) via `LibraryFastScroll`
- [LibraryLayout](#main-designsystem-layouts-librarylayout) via `Layout · PageMargin`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`
- [MusicHeader](#main-designsystem-navigation-musicheader) via `LocalHeaderInset`
- [ComposeResources](#main-ui-compose-composeresources) via `observeValue`
- [BrowseCategories](#main-ui-compose-library-browsecategories) via `BrowseCategories`
- [LibraryHost](#main-ui-compose-library-libraryhost) via `LibraryActions · LibraryPage · LocalPlayerInset`
- [MediaRows](#main-ui-compose-library-mediarows) via `GroupRow · TrackRow`
- [SongSelection](#main-ui-compose-library-songselection) via `LocalSongSelection`
- [SearchRanking](#main-ui-fragments-searchranking) via `SearchCandidates · matchQuery`

**Referenciado por** [LibraryHost](#main-ui-compose-library-libraryhost)

**Testes relacionados** [LibraryNavigationTest](#test-ui-compose-library-librarynavigationtest)

<a id="main-ui-compose-library-smartplaylistspage"></a>
## main/ui/compose/library/SmartPlaylistsPage.kt

Exibe e edita regras de playlists inteligentes, verifica nomes duplicados e mostra as faixas resultantes. SmartPage usa um editor de critérios próprio com ChoiceField. A edição de uma lista de músicas escolhidas manualmente fica em outro arquivo.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/library/SmartPlaylistsPage.kt) · `aaba0c3ce61a`

- 32–39 `label`
- 41–101 `SmartPage(route, back)`
- 103–137 `PlaylistEditor(initial, saved, engine, close, save)`
- 139–171 `ChoiceField(label, value, options, text, any, select)`

### Referências prováveis

- [MusicProfile](#main-core-recommendation-musicprofile) via `Mood`
- [Recommendations](#main-core-recommendation-recommendations) via `Recommendations`
- [SmartPlaylists](#main-core-recommendation-smartplaylists) via `SmartPlaylist · SmartPlaylists · SmartRule`
- [MusicButtons](#main-designsystem-components-buttons-musicbuttons) via `MusicTextButton`
- [CicadaDialog](#main-designsystem-components-dialogs-cicadadialog) via `CicadaDialog`
- [MusicField](#main-designsystem-components-inputs-musicfield) via `MusicField`
- [CicadaMenu](#main-designsystem-components-menus-cicadamenu) via `CicadaMenu · MenuAction`
- [Preferences](#main-designsystem-components-preferences-preferences) via `PreferenceRow`
- [Sections](#main-designsystem-components-rows-sections) via `Section`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`
- [MusicHeader](#main-designsystem-navigation-musicheader) via `LocalHeaderInset`
- [Browse](#main-ui-compose-library-browse) via `BrowserHeader · SongBrowser`
- [LibraryHost](#main-ui-compose-library-libraryhost) via `LibraryActions · LibraryPage · LocalPlayerInset · Page · Route`
- [RelatedMusic](#main-ui-compose-library-relatedmusic) via `LocalRecommendations`
- [Stations](#main-ui-compose-library-stations) via `titleRes`

**Referenciado por** [Details](#main-ui-compose-library-details)

<a id="main-ui-compose-library-songselection"></a>
## main/ui/compose/library/SongSelection.kt

Controla entrada na seleção múltipla, itens marcados, selecionar tudo e ações em lote. SelectionHost fornece estado compartilhado. SelectionHeader controla a apresentação do modo ativo e SelectionActions executa operações com os itens marcados.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/library/SongSelection.kt) · `b78834b96c05`

- 26 `LocalSongSelection`
- 28–55 `SongSelection`
- 29 `SongSelection.source`
- 30 `SongSelection.ids`
- 31 `SongSelection.all`
- 32 `SongSelection.active`
- 33 `SongSelection.count`
- 34 `SongSelection.complete`
- 35 `SongSelection.marked(track)`
- 37–41 `SongSelection.start(tracks, track)`
- 43–45 `SongSelection.toggle(track)`
- 47 `SongSelection.selectAll()`
- 48 `SongSelection.items()`
- 50–54 `SongSelection.close()`
- 57–93 `SelectionHost(enabled, content)`
- 95–111 `SelectionHeader(selection)`
- 113–157 `SelectionActions(selection)`

### Referências prováveis

- [Sections](#main-designsystem-components-rows-sections) via `DividerLine`
- [Selection](#main-designsystem-components-rows-selection) via `SelectionStyle`
- [Colors](#main-designsystem-foundation-colors) via `CicadaColors`
- [ComposeResources](#main-ui-compose-composeresources) via `observeValue`
- [PlaylistEditor](#main-ui-compose-playlisteditor) via `LocalPlaylistEditor`
- [AlbumFavorites](#main-ui-compose-library-albumfavorites) via `albumFavoriteKeys`
- [BrowseCategories](#main-ui-compose-library-browsecategories) via `colors`
- [LibraryHost](#main-ui-compose-library-libraryhost) via `LibraryActions · LocalPlayerInset`
- [MediaRows](#main-ui-compose-library-mediarows) via `LocalAlbumFavorites · LocalCurrentTrack · LocalFavorites`
- [PlaylistFavorites](#main-ui-compose-library-playlistfavorites) via `LocalPlaylistFavorites · favoritePlaylistKeys`

**Referenciado por** [ArtistPage](#main-ui-compose-library-artistpage), [Browse](#main-ui-compose-library-browse), [Details](#main-ui-compose-library-details), [LibraryHost](#main-ui-compose-library-libraryhost), [MediaRows](#main-ui-compose-library-mediarows), [Search](#main-ui-compose-library-search)

<a id="main-ui-compose-library-stations"></a>
## main/ui/compose/library/Stations.kt

Inicia Create Station com uma sequência local. A consulta Brainz opcional influencia as próximas reposições. playStation invalida a geração anterior, calcula a seleção inicial, chama playAll e inicia RadioSession. A geração impede que uma resposta antiga substitua uma estação mais nova.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/library/Stations.kt) · `12416e9ec9b5`

- 15–26 `titleRes`
- 28–61 `playStation(tracks, related, genre, mood)`

### Referências prováveis

- [BrainzCatalog](#main-core-catalog-brainzcatalog) via `BrainzCatalog`
- [AutoQueue](#main-core-playback-autoqueue) via `RadioSession`
- [MusicProfile](#main-core-recommendation-musicprofile) via `Mood`
- [Recommendations](#main-core-recommendation-recommendations) via `Recommendations`
- [MainActivity](#main-ui-mainactivity) via `MainActivity`

**Referenciado por** [TrackMenu](#main-ui-compose-trackmenu), [AlbumMenu](#main-ui-compose-library-albummenu), [ArtistPage](#main-ui-compose-library-artistpage), [Discovery](#main-ui-compose-library-discovery), [SmartPlaylistsPage](#main-ui-compose-library-smartplaylistspage)

<a id="main-ui-compose-player-artworkbackdrop"></a>
## main/ui/compose/player/ArtworkBackdrop.kt

Carrega a imagem do fundo e desenha a composição animada atrás do player expandido. rememberBackdrop associa a imagem à mídia atual. ArtworkBackdrop controla a apresentação e o movimento de fundo.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/player/ArtworkBackdrop.kt) · `dbcaa1fc7cbb`

- 29–39 `rememberBackdrop(cover)`
- 41–82 `ArtworkBackdrop(art, playing, shallow)`

### Referências prováveis

- [PlayerEffects](#main-designsystem-effects-playereffects) via `PlayerEffects`
- [PlayerMotion](#main-designsystem-motion-playermotion) via `PlayerMotion`
- [BlendArtwork](#main-ui-components-background-blendartwork) via `BlendArtwork · loadBlendArtwork`
- [CatalogPresentation](#main-ui-compose-catalogpresentation) via `Cover · LocalCatalogEnabled`
- [CoverLoader](#main-ui-compose-coverloader) via `request`

**Referenciado por** [FullPlayer](#main-ui-compose-player-fullplayer), [PlayerHost](#main-ui-compose-player-playerhost)

**Prévia** [CicadaGalleryActivity](#debug-gallery-cicadagalleryactivity)

<a id="main-ui-compose-player-audiooutput"></a>
## main/ui/compose/player/AudioOutput.kt

Observa a saída de música, identifica o ícone e obtém o nome para PlayerButtons. Usa AudioManager e MediaRouter durante a exibição do player.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/player/AudioOutput.kt) · `ac48d2d8afab`

- 14 `AudioOutput`
- 16–20 `speakerName`
- 22–36 `audioOutput(type, product)`
- 38–43 `musicAttributes`
- 45–68 `musicOutput(router)`
- 70–98 `rememberAudioOutput()`

**Referenciado por** [PlayerButtons](#main-ui-compose-player-playerbuttons)

**Testes relacionados** [AudioOutputTest](#test-ui-compose-player-audiooutputtest)

<a id="main-ui-compose-player-fullplayer"></a>
## main/ui/compose/player/FullPlayer.kt

Organiza capa, letras, fila e controles em retrato ou paisagem. Gerencia foco e visibilidade dos controles. PlayerStage organiza a área visual. TrackHeader contém ações como favorito e menu. Para toques com letras abertas confira também os gestos em Lyrics.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/player/FullPlayer.kt) · `a73a229531d3`

- 61–183 `FullPlayer(activity, player, item, playing, panel, setPanel, minimize, trackAction, artistAction, modifier, backdrop, onRemoved, floatingArtwork, onArtworkFrame)`
- 185–256 `PlayerStage(item, panel, playing, compact, shrink, floating, artworkFrame, restore, header, body)`
- 258–332 `TrackHeader(activity, item, action, artistAction, fraction, compactInset)`

### Referências prováveis

- [Artwork](#main-designsystem-components-artwork-artwork) via `Artwork`
- [PlaybackIndicator](#main-designsystem-components-indicators-playbackindicator) via `LocalPlaybackActive`
- [PlayerComponents](#main-designsystem-components-player-playercomponents) via `PlayerButton · playerPrimary · playerSecondary`
- [PlayerLayout](#main-designsystem-components-player-playerlayout) via `PlayerLayout`
- [FadingText](#main-designsystem-components-text-fadingtext) via `FadingMarqueeText · fadingScrollEdges`
- [PlayerMotion](#main-designsystem-motion-playermotion) via `PlayerMotion`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`
- [DatabaseUtils](#main-logic-utils-databaseutils) via `DatabaseUtils`
- [MainActivity](#main-ui-mainactivity) via `MainActivity`
- [ComposeResources](#main-ui-compose-composeresources) via `observeValue`
- [TrackMenu](#main-ui-compose-trackmenu) via `indexedTrack · trackArtistCredits · trackMenuAnchor`
- [ArtworkBackdrop](#main-ui-compose-player-artworkbackdrop) via `ArtworkBackdrop`
- [Lyrics](#main-ui-compose-player-lyrics) via `Lyrics`
- [PlayerButtons](#main-ui-compose-player-playerbuttons) via `PlayerControls`
- [PlayerControls](#main-ui-compose-player-playercontrols) via `Progress`
- [PlayerHost](#main-ui-compose-player-playerhost) via `Panel`
- [Queue](#main-ui-compose-player-queue) via `Queue · QueueRemoval`
- [SleepTimer](#main-ui-compose-player-sleeptimer) via `TimerDialog`

**Referenciado por** [PlayerHost](#main-ui-compose-player-playerhost)

<a id="main-ui-compose-player-lyricmotion"></a>
## main/ui/compose/player/LyricMotion.kt

Acompanha relógio, pausa e saltos do player e anima a mudança entre versos. SyncLyricPosition atualiza o relógio. verseMotion e trailingOffset tratam o acompanhamento e o deslocamento de linhas adjacentes.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/player/LyricMotion.kt) · `9f509af40779`

- 21–60 `SyncLyricPosition(player, playing, state, nextCue, sweeping, onSeek)`
- 62–113 `VerseMotion`
- 64–68 `VerseMotion.focusEffects`
- 69 `VerseMotion.effect(px)`
- 71 `VerseMotion.distance`
- 72 `VerseMotion.elapsed`
- 73–74 `VerseMotion.focus`
- 76–98 `VerseMotion.follow(list, target, immediate)`
- 100–108 `VerseMotion.trailingOffset(index)`
- 110–112 `VerseMotion.Companion`
- 111 `VerseMotion.Companion.MAX_BLUR`
- 115–142 `verseMotion(index, motion, selected, browsing, playing, alignEnd)`

### Referências prováveis

- [PlayerMotion](#main-designsystem-motion-playermotion) via `LyricsMotion`
- [CicadaPlaybackService](#main-logic-cicadaplaybackservice) via `CicadaPlaybackService`
- [LyricPresentation](#main-ui-components-lyrics-lyricpresentation) via `LyricClock`
- [LyricWordProgress](#main-ui-compose-player-lyricwordprogress) via `verseProgress`

**Referenciado por** [Lyrics](#main-ui-compose-player-lyrics)

<a id="main-ui-compose-player-lyricrendering"></a>
## main/ui/compose/player/LyricRendering.kt

Calcula regiões de realce no texto e desenha palavras, respeitando quebras e escrita da direita para a esquerda. runs resolve as regiões do texto e reveal calcula a parte iluminada. Verse e Instrumental desenham conteúdos distintos.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/player/LyricRendering.kt) · `d113c1688b4f`

- 28–33 `WordRun`
- 35–59 `runs(lyric)`
- 61 `WAITING_INK`
- 63–93 `reveal(runs, clock, strength)`
- 95–119 `Verse(line, alignEnd, selected, position)`
- 121–138 `Instrumental(line, position)`

### Referências prováveis

- [PlayerComponents](#main-designsystem-components-player-playercomponents) via `playerPrimary`
- [PlayerLayout](#main-designsystem-components-player-playerlayout) via `PlayerLayout`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [PlayerMotion](#main-designsystem-motion-playermotion) via `LyricsMotion`
- [LyricWordProgress](#main-ui-compose-player-lyricwordprogress) via `lyricWordProgress`

**Referenciado por** [Lyrics](#main-ui-compose-player-lyrics), [SleepTimer](#main-ui-compose-player-sleeptimer)

<a id="main-ui-compose-player-lyricwordprogress"></a>
## main/ui/compose/player/LyricWordProgress.kt

Interpola o avanço dentro das palavras e do verso e calcula a defasagem da transição entre linhas. lyricWordProgress interpola entre marcas consecutivas. verseProgress calcula o avanço visual do verso em transição.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/player/LyricWordProgress.kt) · `ba2d85f6a7a0`

- 3–7 `lyricWordProgress(position, start, end)`
- 9–17 `verseProgress(elapsed, rank)`

**Referenciado por** [LyricMotion](#main-ui-compose-player-lyricmotion), [LyricRendering](#main-ui-compose-player-lyricrendering)

**Testes relacionados** [LyricWordProgressTest](#test-ui-compose-player-lyricwordprogresstest)

<a id="main-ui-compose-player-lyrics"></a>
## main/ui/compose/player/Lyrics.kt

Apresenta a letra, acompanha o verso ativo e trata toque para buscar posição e rolagem manual. A tela liga SyncLyricPosition à LyricTimeline e ao desenho dos versos. otherSpeaker diferencia a apresentação da outra voz.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/player/Lyrics.kt) · `3830982c508c`

- 42–167 `Lyrics(player, lyrics, playing, revealControls)`
- 169 `otherSpeaker()`

### Referências prováveis

- [PlayerComponents](#main-designsystem-components-player-playercomponents) via `playerPrimary · playerSecondary`
- [PlayerLayout](#main-designsystem-components-player-playerlayout) via `PlayerLayout`
- [PlayerEffects](#main-designsystem-effects-playereffects) via `lyricFade`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [Haptics](#main-designsystem-interaction-haptics) via `HapticCue · rememberHaptic`
- [PlayerMotion](#main-designsystem-motion-playermotion) via `LyricsMotion`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`
- [LyricPresentation](#main-ui-components-lyrics-lyricpresentation) via `LyricTimeline · presentedLyrics`
- [LyricMotion](#main-ui-compose-player-lyricmotion) via `SyncLyricPosition · VerseMotion · verseMotion`
- [LyricRendering](#main-ui-compose-player-lyricrendering) via `Instrumental · Verse · reveal`

**Referenciado por** [FullPlayer](#main-ui-compose-player-fullplayer), [PlayerButtons](#main-ui-compose-player-playerbuttons)

<a id="main-ui-compose-player-playerbuttons"></a>
## main/ui/compose/player/PlayerButtons.kt

Define a função PlayerControls com botões de transporte, letras, fila e estados dos modos de reprodução. PlayerControls monta transporte e alternância de painéis. ModeBadge exibe o modo e showAudioOutput inicia a escolha de saída.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/player/PlayerButtons.kt) · `22f6c4757b47`

- 32–79 `PlayerControls(activity, player, playing, compact, panel, setPanel, timer)`
- 81–102 `ModeBadge(player, timerOn, modifier)`
- 104–113 `showAudioOutput()`

### Referências prováveis

- [PlayerComponents](#main-designsystem-components-player-playercomponents) via `PlayerButton · playerPrimary · playerSecondary`
- [PlayerLayout](#main-designsystem-components-player-playerlayout) via `PlayerLayout`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [PlayerMotion](#main-designsystem-motion-playermotion) via `PlayerMotion`
- [MainActivity](#main-ui-mainactivity) via `MainActivity`
- [AudioOutput](#main-ui-compose-player-audiooutput) via `rememberAudioOutput`
- [Lyrics](#main-ui-compose-player-lyrics) via `Lyrics`
- [PlayerControls](#main-ui-compose-player-playercontrols) via `Volume`
- [PlayerHost](#main-ui-compose-player-playerhost) via `Panel`
- [Queue](#main-ui-compose-player-queue) via `Queue`

**Referenciado por** [FullPlayer](#main-ui-compose-player-fullplayer)

<a id="main-ui-compose-player-playercontrols"></a>
## main/ui/compose/player/PlayerControls.kt

Implementa Progress e Volume, incluindo posição, duração, arraste, qualidade e alterações de volume do sistema. playbackPosition lê o estado da sessão. ProgressLabels formata os tempos e Volume acompanha mudanças do sistema.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/player/PlayerControls.kt) · `e2869f34ea59`

- 40–61 `playbackPosition(player, playing, position)`
- 63–102 `Progress(player, item, playing, onScrub)`
- 104–114 `ProgressLabels(elapsed, remaining, quality, scrubbing)`
- 116–165 `Volume(modifier)`

### Referências prováveis

- [AudioQuality](#main-core-playback-audioquality) via `Quality · quality · qualityOf`
- [QualityBadge](#main-designsystem-components-badges-qualitybadge) via `QualityBadge`
- [PlayerComponents](#main-designsystem-components-player-playercomponents) via `PlayerSlider · playerPrimary · playerSecondary`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [PlayerMotion](#main-designsystem-motion-playermotion) via `PlayerMotion`
- [PlaybackProgress](#main-ui-components-controls-playbackprogress) via `PlaybackProgress`

**Referenciado por** [FullPlayer](#main-ui-compose-player-fullplayer), [PlayerButtons](#main-ui-compose-player-playerbuttons)

<a id="main-ui-compose-player-playerhost"></a>
## main/ui/compose/player/PlayerHost.kt

Coordena sessão, miniplayer, expansão por arraste e troca de painel conforme eventos de reprodução. PlayerSessionListener encaminha comandos e eventos. MiniPlayer usa a camada de vidro, enquanto PlayerHost controla a abertura do FullPlayer.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/player/PlayerHost.kt) · `eb3329e7ff38`

- 64–99 `PlayerSessionListener`
- 66–67 `PlayerSessionListener.lyrics`
- 68 `PlayerSessionListener.error`
- 69–70 `PlayerSessionListener.timer`
- 71 `PlayerSessionListener.details`
- 73–74 `PlayerSessionListener.onCustomCommand(controller, command, args)`
- 76–98 `PlayerSessionListener.attach(player)`
- 101 `Panel`
- 101 `Panel.Album`
- 101 `Panel.Lyrics`
- 101 `Panel.Queue`
- 103–364 `PlayerHost(activity, visible, bottomBar, onTrackAction, onArtistAction, collapseRequest, content)`
- 366–394 `MiniPlayer(item, playing, short, hiddenCover, canPlay, modifier, open, toggle, next, onCover)`

### Referências prováveis

- [SessionDetails](#main-core-playback-sessiondetails) via `SessionDetails`
- [Artwork](#main-designsystem-components-artwork-artwork) via `Artwork`
- [MusicButtons](#main-designsystem-components-buttons-musicbuttons) via `MusicTextButton`
- [PlaybackIndicator](#main-designsystem-components-indicators-playbackindicator) via `LocalPlaybackActive`
- [PlayerComponents](#main-designsystem-components-player-playercomponents) via `PlayerButton`
- [PlayerLayout](#main-designsystem-components-player-playerlayout) via `PlayerLayout`
- [FadingText](#main-designsystem-components-text-fadingtext) via `FadingMarqueeText`
- [Glass](#main-designsystem-effects-glass) via `BarGlass · GlassSurface`
- [PlayerEffects](#main-designsystem-effects-playereffects) via `miniPlayerShadow`
- [Colors](#main-designsystem-foundation-colors) via `CicadaColors`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [SystemBars](#main-designsystem-interaction-systembars) via `LocalSystemBarOverrides`
- [PlayerMotion](#main-designsystem-motion-playermotion) via `PlayerMotion`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`
- [MainActivity](#main-ui-mainactivity) via `MainActivity`
- [ComposeResources](#main-ui-compose-composeresources) via `observeValue`
- [CoverLoader](#main-ui-compose-coverloader) via `request`
- [TrackMenu](#main-ui-compose-trackmenu) via `indexedTrack`
- [ArtworkBackdrop](#main-ui-compose-player-artworkbackdrop) via `rememberBackdrop`
- [FullPlayer](#main-ui-compose-player-fullplayer) via `FullPlayer`
- [Queue](#main-ui-compose-player-queue) via `QueueRemoval`

**Referenciado por** [MainActivity](#main-ui-mainactivity), [CicadaApp](#main-ui-compose-cicadaapp), [FullPlayer](#main-ui-compose-player-fullplayer), [PlayerButtons](#main-ui-compose-player-playerbuttons)

<a id="main-ui-compose-player-queue"></a>
## main/ui/compose/player/Queue.kt

Monta a fila visível, modos de reprodução e gestos para mover, remover e desfazer. queueState reúne ordem e modos ativos. QueueRow trata a linha, QueueDrag acompanha movimentos e restore reverte a remoção.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/player/Queue.kt) · `5278a5f48c91`

- 60–66 `QueueState`
- 68–71 `queueState()`
- 73 `QueueDrag`
- 75–96 `QueueRemoval`
- 81–95 `QueueRemoval.restore(player)`
- 98–286 `Queue(library, player, removed, timerOn, compact, openTimer)`
- 288–314 `QueueRow(item, current, editable, editing, modifier, select, remove)`

### Referências prováveis

- [AutoQueue](#main-core-playback-autoqueue) via `CONTINUE_QUEUE · RadioSession`
- [Artwork](#main-designsystem-components-artwork-artwork) via `Artwork`
- [PlaybackIndicator](#main-designsystem-components-indicators-playbackindicator) via `PlaybackIndicator`
- [PlayerComponents](#main-designsystem-components-player-playercomponents) via `PlayerButton · QueueToggle · playerPrimary · playerSecondary`
- [PlayerLayout](#main-designsystem-components-player-playerlayout) via `PlayerLayout`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [PlayerMotion](#main-designsystem-motion-playermotion) via `PlayerMotion`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`
- [CicadaExtensions](#main-logic-cicadaextensions) via `appPreferences`
- [QueueSnapshot](#main-ui-components-queue-queuesnapshot) via `QueueSnapshot`
- [ComposeResources](#main-ui-compose-composeresources) via `observeValue`
- [Settings](#main-ui-compose-settings) via `preferenceValue`

**Referenciado por** [FullPlayer](#main-ui-compose-player-fullplayer), [PlayerButtons](#main-ui-compose-player-playerbuttons), [PlayerHost](#main-ui-compose-player-playerhost)

<a id="main-ui-compose-player-sleeptimer"></a>
## main/ui/compose/player/SleepTimer.kt

Apresenta o diálogo do temporizador com escolha de horas e minutos e retorno tátil. TimerWheel apresenta os valores selecionáveis. TimerDialog combina horas e minutos antes de enviar a escolha.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/compose/player/SleepTimer.kt) · `a29b0daee72f`

- 36–78 `TimerDialog(player, duration, dismiss)`
- 80–113 `TimerWheel(list, count, label)`

### Referências prováveis

- [MusicButtons](#main-designsystem-components-buttons-musicbuttons) via `MusicTextButton`
- [Colors](#main-designsystem-foundation-colors) via `CicadaColors`
- [Typography](#main-designsystem-foundation-typography) via `musicTypography`
- [Haptics](#main-designsystem-interaction-haptics) via `HapticCue · rememberHaptic`
- [PlayerMotion](#main-designsystem-motion-playermotion) via `PlayerMotion`
- [PressFeedback](#main-designsystem-motion-pressfeedback) via `musicTap`
- [CicadaExtensions](#main-logic-cicadaextensions) via `setTimer`
- [LyricRendering](#main-ui-compose-player-lyricrendering) via `reveal`

**Referenciado por** [FullPlayer](#main-ui-compose-player-fullplayer)

<a id="main-ui-fragments-searchranking"></a>
## main/ui/fragments/SearchRanking.kt

Classifica resultados por correspondência e tipo de mídia. A busca em Compose usa esta lógica. Os resultados são separados por qualidade da correspondência. SearchCandidates recebe os grupos pesquisáveis e rank estabelece a ordem final.

[Fonte](../../app/src/main/java/com/vidalwannabe/cicada/ui/fragments/SearchRanking.kt) · `8fc96611744c`

- 3 `Match`
- 3 `Match.EXACT`
- 3 `Match.PREFIX`
- 3 `Match.CONTAINS`
- 3 `Match.RELATED`
- 3 `Match.NONE`
- 5–11 `matchQuery(query)`
- 13–16 `matchQuery(query, related)`
- 18 `RankedResults`
- 20–29 `rankMatches(score)`
- 31–50 `SearchCandidates`
- 34 `SearchCandidates.Window`
- 35 `SearchCandidates.previous`
- 37–49 `SearchCandidates.rank(query, score)`

**Referenciado por** [Search](#main-ui-compose-library-search)

**Testes relacionados** [SearchRankingTest](#test-ui-fragments-searchrankingtest)

<a id="test-flacreadertest"></a>
## test/FlacReaderTest.kt

Confere créditos em ordem, artista do álbum e tipos de lançamento em arquivos FLAC.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/FlacReaderTest.kt) · `9d30f0aafa7c`

- 11–50 `FlacReaderTest`
- 12–18 `FlacReaderTest.releaseTypesRespectExplicitTagsAndSecondaryTypes()`
- 20 `FlacReaderTest.folder`
- 22–34 `FlacReaderTest.readsAllPerformersInFileOrderAndKeepsAlbumArtistSeparate()`
- 36–43 `FlacReaderTest.preservesPunctuationAndRawDuplicatesWithoutDuplicatingLibraryEntries()`
- 45–49 `FlacReaderTest.truncatedMetadataFallsBackToMediaStore()`

### Referências prováveis

- [FlacTags](#main-logic-utils-flactags) via `FlacReader · FlacTags`

<a id="test-locallyricstest"></a>
## test/LocalLyricsTest.kt

Verifica associação do arquivo de letra e prioridade de TTML com alternativa LRC.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/LocalLyricsTest.kt) · `4b1bc3b92c33`

- 12–61 `LocalLyricsTest`
- 13 `LocalLyricsTest.folder`
- 15–28 `LocalLyricsTest.matchingTtmlTakesPrecedenceAndEmptyTtmlFallsBackToLrc()`
- 30–39 `LocalLyricsTest.unrelatedFilenamesAreIgnoredAndFolderAccessCanSupplyMissingLyrics()`
- 41–55 `LocalLyricsTest.timedWordsKeepSpacesAndTranslationsSeparate()`
- 57–60 `LocalLyricsTest.noExternalXmlResources()`

### Referências prováveis

- [LocalLyrics](#main-logic-utils-locallyrics) via `LocalLyrics`
- [LrcUtils](#main-logic-utils-lrcutils) via `LrcUtils`
- [TtmlLyrics](#main-logic-utils-ttmllyrics) via `TtmlLyrics`

<a id="test-lrcutilstest"></a>
## test/LrcUtilsTest.kt

Cobre a entrada vazia no interpretador de LRC.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/LrcUtilsTest.kt) · `b4b709e681cb`

- 7–14 `LrcUtilsTest`
- 9–12 `LrcUtilsTest.emptyInEmptyOut()`

### Referências prováveis

- [LrcUtils](#main-logic-utils-lrcutils) via `LrcUtils`

<a id="test-core-catalog-brainztest"></a>
## test/core/catalog/BrainzTest.kt

Testa identificação Brainz, consultas com caracteres especiais e correspondências ambíguas.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/core/catalog/BrainzTest.kt) · `8c433619fb30`

- 7–105 `BrainzTest`
- 8 `BrainzTest.recording`
- 9 `BrainzTest.artist`
- 10 `BrainzTest.release`
- 11 `BrainzTest.genre`
- 13–24 `BrainzTest.searchesEscapeNamesAndRejectMissingCredits()`
- 26–41 `BrainzTest.recordingMatchesRequireAnUnambiguousArtistTitleAndDuration()`
- 43–50 `BrainzTest.releaseLookupAcceptsOnlyOneReleaseGroup()`
- 52–62 `BrainzTest.musicBrainzSeparatesGenresAndDeduplicatesPositiveTags()`
- 64–76 `BrainzTest.listenBrainzPrefersRecordingTagsAndUsesAlbumThenArtistAsFallback()`
- 78–87 `BrainzTest.validatesAndNormalizesSeedsForBothRadioEndpoints()`
- 89–94 `BrainzTest.acceptsBothRadioResponseShapesAndDropsInvalidIds()`
- 96–104 `BrainzTest.cachedEntriesRoundTripIncludingMissesAndExpiredRows()`

### Referências prováveis

- [Brainz](#main-core-catalog-brainz) via `BrainzEntry · BrainzRadio · identify · identifyRelease · listenBrainzEntry · musicBrainzEntry · radioPath · radioResult · searchPath`
- [BrainzCache](#main-core-catalog-brainzcache) via `CachedBrainz · DAY · unpackBrainz`
- [Catalog](#main-core-catalog-catalog) via `CatalogKey`

<a id="test-core-catalog-catalogtest"></a>
## test/core/catalog/CatalogTest.kt

Confere rejeição de homônimos e imagens inválidas e escolha do idioma da biografia.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/core/catalog/CatalogTest.kt) · `7048c876db62`

- 7–48 `CatalogTest`
- 8–14 `CatalogTest.queriesUseOnlyEscapedMusicNames()`
- 16–27 `CatalogTest.rejectNamesakesAndUntrustedImages()`
- 29–38 `CatalogTest.biographyPrefersLocaleAndFallsBackToEnglish()`
- 40–47 `CatalogTest.tracksAcceptOnlyTheRequestedRelease()`

### Referências prováveis

- [Catalog](#main-core-catalog-catalog) via `CatalogKey · audioInfo · deezerArt · trustedImage`

<a id="test-core-playback-autoqueuetest"></a>
## test/core/playback/AutoQueueTest.kt

Garante que a continuação evita duplicatas, faixas recentes e repetição imediata da música atual.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/core/playback/AutoQueueTest.kt) · `b0eb72b86f7b`

- 6–15 `AutoQueueTest`
- 7–9 `AutoQueueTest.skipsRecentAndDuplicateCandidates()`
- 11–14 `AutoQueueTest.recyclesLeastRecentlyHeardWithoutRepeatingCurrentTrack()`

### Referências prováveis

- [AutoQueue](#main-core-playback-autoqueue) via `continuation`

<a id="test-core-playback-queueinserttest"></a>
## test/core/playback/QueueInsertTest.kt

Verifica o plano de inserção de Tocar a seguir e Tocar por último preservando a ordem do lote.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/core/playback/QueueInsertTest.kt) · `6e49de0ba4f9`

- 7–35 `QueueInsertTest`
- 8–12 `QueueInsertTest.emptyItemsAlwaysReturnNone()`
- 14–19 `QueueInsertTest.emptyQueueReplacesAndPreservesOrder()`
- 21–27 `QueueInsertTest.enqueueNextInsertsRightAfterCurrentAndPreservesBatchOrder()`
- 29–34 `QueueInsertTest.enqueueLastAppendsAndPreservesBatchOrder()`

### Referências prováveis

- [QueueStart](#main-core-playback-queuestart) via `QueueInsert`

<a id="test-core-playback-queuestarttest"></a>
## test/core/playback/QueueStartTest.kt

Distingue o início individual de Play All e cobre posições inválidas e modos de reprodução.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/core/playback/QueueStartTest.kt) · `c80866821557`

- 10–46 `QueueStartTest`
- 11–16 `QueueStartTest.selectingATrackPreservesShuffleAndRepeat()`
- 18–22 `QueueStartTest.invalidatedAdapterPositionsDoNotStartPlayback()`
- 24–29 `QueueStartTest.playAllResetsModesAndStartsAtBeginning()`
- 31–40 `QueueStartTest.shuffleKeepsRepeatAndSelectsAnExistingIndex()`
- 42–45 `QueueStartTest.emptyQueuesNeverSeekOrStart()`

### Referências prováveis

- [QueueStart](#main-core-playback-queuestart) via `QueueStart`

<a id="test-core-playback-queuestoragetest"></a>
## test/core/playback/QueueStorageTest.kt

Verifica restauração de filas antigas, repetidas, vazias ou grandes e colisões de identificadores.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/core/playback/QueueStorageTest.kt) · `09395fab2253`

- 6–17 `QueueStorageTest`
- 7–9 `QueueStorageTest.readsLegacyQueuesWithRepeats()`
- 11–16 `QueueStorageTest.roundTripsEmptyAndLargeQueuesAndCollisions()`

### Referências prováveis

- [QueueStorage](#main-core-playback-queuestorage) via `QueueStorage`

<a id="test-core-recommendation-audioanalysistest"></a>
## test/core/recommendation/AudioAnalysisTest.kt

Compara amostras PCM de ritmo conhecido com silêncio e trechos curtos.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/core/recommendation/AudioAnalysisTest.kt) · `b3f09464ccd9`

- 9–57 `AudioAnalysisTest`
- 10–20 `AudioAnalysisTest.rejectsShortSamplesSilenceAndNonRhythmicTones()`
- 22–40 `AudioAnalysisTest.tempoAndPowerAreDerivedFromPcm()`
- 42–56 `AudioAnalysisTest.moodComesFromWholeTagsOrJointPowerAndTempo()`

### Referências prováveis

- [AudioAnalysis](#main-core-recommendation-audioanalysis) via `Acoustics · RhythmProbe`
- [MusicProfile](#main-core-recommendation-musicprofile) via `Mood`

<a id="test-core-recommendation-listeningprofiletest"></a>
## test/core/recommendation/ListeningProfileTest.kt

Confere limite de escuta e contagem única após pausas e atualizações da sessão.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/core/recommendation/ListeningProfileTest.kt) · `80a5ec9b3784`

- 8–64 `ListeningProfileTest`
- 9–14 `ListeningProfileTest.playThresholdIsHalfTheSongOrThirtySeconds()`
- 16–33 `ListeningProfileTest.pauseResumeAndFinalCheckpointCountOnePlay()`
- 35–51 `ListeningProfileTest.skipsAndLocalDatesSurviveIncrementalUpdates()`
- 53–63 `ListeningProfileTest.coldStartAndIncrementalReplayHaveTheSameTotals()`

### Referências prováveis

- [ListeningProfile](#main-core-recommendation-listeningprofile) via `Listen · ListeningProfile · Usage · localStart`

<a id="test-core-recommendation-musicselectortest"></a>
## test/core/recommendation/MusicSelectorTest.kt

Exercita seleção e classificação de músicas com perfis de uso e datas controladas.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/core/recommendation/MusicSelectorTest.kt) · `fb4c3e5add4c`

- 9–88 `MusicSelectorTest`
- 10 `MusicSelectorTest.day`
- 11 `MusicSelectorTest.now`
- 12 `MusicSelectorTest.old`
- 13 `MusicSelectorTest.new`
- 14 `MusicSelectorTest.deep`
- 15–16 `MusicSelectorTest.other`
- 17 `MusicSelectorTest.all`
- 18–19 `MusicSelectorTest.stats`
- 21–22 `MusicSelectorTest.selector(songs, seed)`
- 24–34 `MusicSelectorTest.emptyAndTinyLibrariesRemainPlayableWithoutDuplicates()`
- 36–51 `MusicSelectorTest.mixesUseTheMatchingListeningSignals()`
- 53–62 `MusicSelectorTest.radioUsesLocalMatchesAndNeverReinsertsExcludedQueueItems()`
- 64–74 `MusicSelectorTest.customRulesIntersectAllConstraintsAndRoundTrip()`
- 76–87 `MusicSelectorTest.largeLibraryIsBoundedAndOrderIsStableWithinADay()`

### Referências prováveis

- [Brainz](#main-core-catalog-brainz) via `BrainzEntry · BrainzRadio`
- [ListeningProfile](#main-core-recommendation-listeningprofile) via `Usage`
- [MusicProfile](#main-core-recommendation-musicprofile) via `Mix · Mood · Song`
- [MusicSelector](#main-core-recommendation-musicselector) via `MusicSelector`
- [SmartPlaylists](#main-core-recommendation-smartplaylists) via `SmartPlaylist · SmartRule`

<a id="test-core-recommendation-symfoniumbackuptest"></a>
## test/core/recommendation/SymfoniumBackupTest.kt

Verifica leitura seletiva, recusa de dados protegidos, correspondência e reimportação de contagens.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/core/recommendation/SymfoniumBackupTest.kt) · `42ab2efc8251`

- 9–60 `SymfoniumBackupTest`
- 10 `SymfoniumBackupTest.uri`
- 11–17 `SymfoniumBackupTest.json`
- 18–27 `SymfoniumBackupTest.archive(entry)`
- 29–31 `SymfoniumBackupTest.match()`
- 33–40 `SymfoniumBackupTest.onlyMatchesUniqueLocalItems()`
- 42–49 `SymfoniumBackupTest.separatesEventsAndPreservesSessionAcrossImports()`
- 51–56 `SymfoniumBackupTest.duplicateImportsPreserveLocalPlays()`
- 58–59 `SymfoniumBackupTest.rejectsProtectedUserData()`

### Referências prováveis

- [SymfoniumBackup](#main-core-recommendation-symfoniumbackup) via `ImportPart · ProtectedBackup · events · matchSymfonium · mergedPlays · readSymfonium`

<a id="test-designsystem-designsystemtest"></a>
## test/designsystem/DesignSystemTest.kt

Cobre adaptação dos filtros à largura e critérios de gesto e fechamento dos painéis.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/designsystem/DesignSystemTest.kt) · `52ddeaa86048`

- 11–46 `DesignSystemTest`
- 12–16 `DesignSystemTest.pickerFitsLabelsWithoutHorizontalScroll()`
- 18–24 `DesignSystemTest.compactPanelIsFasterAndRequiresMoreTravel()`
- 26–34 `DesignSystemTest.sheetReleaseHonorsTravelAndFlingDirection()`
- 36–41 `DesignSystemTest.playerSurfaceBecomesOpaqueBeforeExpansion()`
- 43–45 `DesignSystemTest.mixCardsRemainWiderThanTopPicks()`

### Referências prováveis

- [SegmentedPicker](#main-designsystem-components-inputs-segmentedpicker) via `segmentColumns`
- [CicadaSheet](#main-designsystem-components-sheets-cicadasheet) via `SheetVariant`
- [SnappingShelf](#main-designsystem-layouts-snappingshelf) via `PortraitShelf`
- [PlayerMotion](#main-designsystem-motion-playermotion) via `PlayerMotion`

<a id="test-logic-utils-discoverytagstest"></a>
## test/logic/utils/DiscoveryTagsTest.kt

Verifica IDs, datas, tempo musical e campos Picard em FLAC e ID3.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/logic/utils/DiscoveryTagsTest.kt) · `45152224e814`

- 9–67 `DiscoveryTagsTest`
- 10 `DiscoveryTagsTest.folder`
- 11 `DiscoveryTagsTest.id`
- 13–24 `DiscoveryTagsTest.flacNormalizesIdsDatesAndFractionalTempo()`
- 26–58 `DiscoveryTagsTest.id3ReadsPicardFieldsAndSkipsArtworkInBothVersions()`
- 60–66 `DiscoveryTagsTest.malformedOrTruncatedId3IsIgnored()`

### Referências prováveis

- [FlacTags](#main-logic-utils-flactags) via `FlacTags`
- [Id3Tags](#main-logic-utils-id3tags) via `Id3Tags`

<a id="test-logic-utils-librarysnapshottest"></a>
## test/logic/utils/LibrarySnapshotTest.kt

Verifica a compatibilidade dos filtros e as regras de cache e prioridade de capas.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/logic/utils/LibrarySnapshotTest.kt) · `b315d9e21fa2`

- 7–40 `LibrarySnapshotTest`
- 8–9 `LibrarySnapshotTest.key(paths, recursive, duration, images)`
- 11–13 `LibrarySnapshotTest.setOrderDoesNotInvalidateSnapshot()`
- 15–19 `LibrarySnapshotTest.pathsAndTagSeparatorsHaveUnambiguousBoundaries()`
- 21–25 `LibrarySnapshotTest.changedLibraryOptionsRequireNewScan()`
- 27–32 `LibrarySnapshotTest.negativeCoverResultsRequireAnUnchangedReadableFolder()`
- 34–39 `LibrarySnapshotTest.folderArtKeepsItsOriginalPriority()`

### Referências prováveis

- [FolderCover](#main-logic-utils-foldercover) via `FolderCover · bestCover`
- [LibrarySnapshot](#main-logic-utils-librarysnapshot) via `snapshotKey`

<a id="test-logic-utils-musicfolderstest"></a>
## test/logic/utils/MusicFoldersTest.kt

Distingue pastas explícitas, subpastas recursivas e limites de caminho.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/logic/utils/MusicFoldersTest.kt) · `66b84ed167b2`

- 7–27 `MusicFoldersTest`
- 8 `MusicFoldersTest.roots`
- 10–12 `MusicFoldersTest.emptySelectionIncludesAllFolders()`
- 14–19 `MusicFoldersTest.recursiveSelectionRespectsDirectoryBoundaries()`
- 21–26 `MusicFoldersTest.directSelectionAllowsExplicitSubfoldersOnly()`

### Referências prováveis

- [MusicFolders](#main-logic-utils-musicfolders) via `MusicFolders`

<a id="test-logic-utils-tagseparatorstest"></a>
## test/logic/utils/TagSeparatorsTest.kt

Confere separadores independentes de gêneros e artistas e nomes sem preferência definida.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/logic/utils/TagSeparatorsTest.kt) · `9c880c9e407f`

- 6–34 `TagSeparatorsTest`
- 7–10 `TagSeparatorsTest.noPreferenceKeepsNamesIntact()`
- 12–17 `TagSeparatorsTest.genresAndArtistsHaveIndependentSeparators()`
- 19–22 `TagSeparatorsTest.repeatedFieldsUseFirstSpellingAndIgnoreEmptyNames()`
- 24–27 `TagSeparatorsTest.preservesWhitespaceInACustomSeparator()`
- 29–33 `TagSeparatorsTest.matchesLiteralPunctuationAndLongestDelimiterFirst()`

### Referências prováveis

- [TagSeparators](#main-logic-utils-tagseparators) via `TagSeparators`

<a id="test-ui-adapters-libraryordertest"></a>
## test/ui/adapters/LibraryOrderTest.kt

Testa itens fixados, grupos e direção da ordem nativa nas listas de mídia.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/ui/adapters/LibraryOrderTest.kt) · `73af88eb0c2e`

- 6–39 `LibraryOrderTest`
- 7 `LibraryOrderTest.rows`
- 9–12 `LibraryOrderTest.ordered(type, comparator)`
- 14–17 `LibraryOrderTest.nativeModesNeverMovePinnedRowsIndependently()`
- 19–24 `LibraryOrderTest.descendingOnlyReversesItemsWithinEachGroup()`
- 26–31 `LibraryOrderTest.ascendingPlacesVirtualItemsFirst()`
- 33–38 `LibraryOrderTest.tiesRetainSourceOrderWithinEachGroup()`

### Referências prováveis

- [LibraryOrder](#main-ui-adapters-libraryorder) via `orderForLibrary`
- [Sorter](#main-ui-adapters-sorter) via `Sorter`

<a id="test-ui-components-controls-playbackprogresstest"></a>
## test/ui/components/controls/PlaybackProgressTest.kt

Cobre duração desconhecida, mudança de faixa e arredondamento dos rótulos de tempo.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/ui/components/controls/PlaybackProgressTest.kt) · `06d353b4e4ef`

- 7–25 `PlaybackProgressTest`
- 8–10 `PlaybackProgressTest.unknownDurationDoesNotResetTheSlider()`
- 12–15 `PlaybackProgressTest.clampAroundTrackChanges()`
- 17–24 `PlaybackProgressTest.timeLabelsHaveIndependentBoundaries()`

### Referências prováveis

- [PlaybackProgress](#main-ui-components-controls-playbackprogress) via `PlaybackProgress`

<a id="test-ui-components-lyrics-lyricpresentationtest"></a>
## test/ui/components/lyrics/LyricPresentationTest.kt

Compara a linha do tempo com varredura completa durante pausa, busca, sobreposição e mudança de velocidade.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/ui/components/lyrics/LyricPresentationTest.kt) · `ae699257d1d6`

- 8–77 `LyricPresentationTest`
- 9–17 `LyricPresentationTest.clockHonorsRatePauseAndSeek()`
- 19–25 `LyricPresentationTest.intervalsMatchFullScanIncludingOverlapsEndAndRewind()`
- 27–40 `LyricPresentationTest.idleClockWakesBeforeNextBoundaryAtVariablePlaybackSpeeds()`
- 42–49 `LyricPresentationTest.instrumentalDotsOnlyAppearInMeasuredSilence()`
- 51–60 `LyricPresentationTest.outroRequiresKnownEndsAndEnoughSilence()`
- 62–76 `LyricPresentationTest.scrollingKeepsTheLeadThroughBackingVocalsAndFollowsOnlyTheCurrentBreak()`

### Referências prováveis

- [LyricPresentation](#main-ui-components-lyrics-lyricpresentation) via `LyricClock · LyricTimeline · presentedLyrics`
- [LyricsSynchronizer](#main-ui-components-lyrics-lyricssynchronizer) via `LyricsSynchronizer`

<a id="test-ui-components-lyrics-lyricssynchronizertest"></a>
## test/ui/components/lyrics/LyricsSynchronizerTest.kt

Confere realce e destino da rolagem em intervalos instrumentais e versos simultâneos.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/ui/components/lyrics/LyricsSynchronizerTest.kt) · `d3681549941e`

- 8–48 `LyricsSynchronizerTest`
- 9–16 `LyricsSynchronizerTest.inclusiveOverlapsAndGaps()`
- 18–28 `LyricsSynchronizerTest.scrollAcrossInstrumentalBreaksWithoutHighlightingTheNextVerse()`
- 30–35 `LyricsSynchronizerTest.tappedDuetDoesNotHideEarlierLinesAfterSeekingBack()`
- 37–40 `LyricsSynchronizerTest.duplicateLinesKeepTheirOwnIndices()`
- 42–47 `LyricsSynchronizerTest.tappingDuringDuetDoesNotRewindFocus()`

### Referências prováveis

- [LyricsSynchronizer](#main-ui-components-lyrics-lyricssynchronizer) via `LyricsSynchronizer`

<a id="test-ui-components-queue-queuesnapshottest"></a>
## test/ui/components/queue/QueueSnapshotTest.kt

Verifica se reordenar a fila embaralhada preserva a correspondência com os índices do player.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/ui/components/queue/QueueSnapshotTest.kt) · `8cd78428baa4`

- 6–46 `QueueSnapshotTest`
- 7–25 `QueueSnapshotTest.movingShuffledRowsPreservesDisplayedOrderAndPlayerIndices()`
- 27–34 `QueueSnapshotTest.changingPlaybackOrderMayKeepTheSameStorageIndex()`
- 36–45 `QueueSnapshotTest.removeWhileShuffledAndRepeatTracks()`

### Referências prováveis

- [QueueSnapshot](#main-ui-components-queue-queuesnapshot) via `QueueMove · QueueSnapshot`

<a id="test-ui-compose-coverloadertest"></a>
## test/ui/compose/CoverLoaderTest.kt

Testa prioridade da arte local sobre a remota e reutilização dos tamanhos de miniatura.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/ui/compose/CoverLoaderTest.kt) · `7a0dcda9ed39`

- 10–48 `CoverLoaderTest`
- 11–16 `CoverLoaderTest.localArtStopsAllFallbacks()`
- 18–20 `CoverLoaderTest.filePicturePreventsAnOnlineLookup()`
- 22–29 `CoverLoaderTest.remoteIsLastAndOptional()`
- 31–37 `CoverLoaderTest.thumbnailsShareSizesWithoutLimitingPlayerArtwork()`
- 39–47 `CoverLoaderTest.badgesRequireSpecificFormats()`

### Referências prováveis

- [AudioQuality](#main-core-playback-audioquality) via `Quality · qualityOf`
- [CoverLoader](#main-ui-compose-coverloader) via `resolveCover · thumbnailEdge`

<a id="test-ui-compose-library-browsecategoriestest"></a>
## test/ui/compose/library/BrowseCategoriesTest.kt

Confere alternativas de capa quando gêneros compartilham o mesmo artista principal.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/ui/compose/library/BrowseCategoriesTest.kt) · `3ecd4224359e`

- 6–37 `BrowseCategoriesTest`
- 7–24 `BrowseCategoriesTest.deduplicatesSharedTopArtistAcrossGenres()`
- 26–36 `BrowseCategoriesTest.fallsBackToDistinctCoverThenFirstCandidate()`

### Referências prováveis

- [BrowseCategories](#main-ui-compose-library-browsecategories) via `GenreArtCandidate · selectUniqueGenreArt`

<a id="test-ui-compose-library-detailsorttest"></a>
## test/ui/compose/library/DetailSortTest.kt

Verifica ordenação visual de faixas de playlist e de álbuns do artista em ambas as direções e com datas ausentes.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/ui/compose/library/DetailSortTest.kt) · `90fdc15930c9`

- 6–118 `DetailSortTest`
- 7 `DetailSortTest.FakeTrack`
- 8 `DetailSortTest.FakeAlbum`
- 10–18 `DetailSortTest.track(id, title, artist, album, releaseDate, disc, number)`
- 20–25 `DetailSortTest.album(id, title, releaseDate, addDate)`
- 27–43 `DetailSortTest.playlistOrderRestoresAndReverses()`
- 45–69 `DetailSortTest.playlistSortByTitleArtistAlbum()`
- 71–87 `DetailSortTest.playlistSortByReleaseDateKeepsUndatedLast()`
- 89–117 `DetailSortTest.artistAlbumsSortByReleaseDateTitleAndDateAdded()`

### Referências prováveis

- [DetailSort](#main-ui-compose-library-detailsort) via `AlbumSortKey · ArtistAlbumSort · PlaylistSortOrder · TrackSortKey · sortByArtistAlbumOrder · sortByPlaylistOrder`
- [Details](#main-ui-compose-library-details) via `number`
- [HomeFeed](#main-ui-compose-library-homefeed) via `addDate · releaseDate`

<a id="test-ui-compose-library-homefeedtest"></a>
## test/ui/compose/library/HomeFeedTest.kt

Verifica conteúdo local enquanto faltam rankings e álbuns remotos.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/ui/compose/library/HomeFeedTest.kt) · `b0372de26849`

- 6–39 `HomeFeedTest`
- 7–13 `HomeFeedTest.localPicksOnlyUntilRemoteAlbumsAreAvailable()`
- 15–20 `HomeFeedTest.emptyRankingsKeepTheirLocalTitleAndContent()`
- 22–28 `HomeFeedTest.historyKeepsNewestPlayAcrossSourcesAndHandlesOldCache()`
- 30–33 `HomeFeedTest.historyLimitsDistinctTracksAfterMerging()`
- 35–38 `HomeFeedTest.suggestionsChangeAtTheHourBoundary()`

### Referências prováveis

- [Home](#main-ui-compose-library-home) via `homeShelf · topPicks`
- [HomeFeed](#main-ui-compose-library-homefeed) via `mergedHistory · suggestionHour`

<a id="test-ui-compose-library-homesuggestionstest"></a>
## test/ui/compose/library/HomeSuggestionsTest.kt

Testa unicidade e estabilidade da ordem das sugestões ao adicionar favoritos.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/ui/compose/library/HomeSuggestionsTest.kt) · `ee77ce2cb53f`

- 7–27 `HomeSuggestionsTest`
- 8–16 `HomeSuggestionsTest.shuffleContainsEachFavoriteExactlyOnce()`
- 18–26 `HomeSuggestionsTest.addingFavoritesPreservesTheOrderOfExistingFavoritesForTheSameSeed()`

### Referências prováveis

- [HomeFeed](#main-ui-compose-library-homefeed) via `shuffledFavorites`

<a id="test-ui-compose-library-librarynavigationtest"></a>
## test/ui/compose/library/LibraryNavigationTest.kt

Cobre resolução de rotas após mudar a ordem do índice ou o título de uma playlist.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/ui/compose/library/LibraryNavigationTest.kt) · `71f84cf8f371`

- 12–57 `LibraryNavigationTest`
- 13–22 `LibraryNavigationTest.albumArtistRouteSurvivesIndexOrderAndIdChanges()`
- 24–30 `LibraryNavigationTest.playlistRouteUsesIdWhenTitleChanges()`
- 32–41 `LibraryNavigationTest.localPlaylistDoesNotShadowBuiltInOrImportedLists()`
- 43–47 `LibraryNavigationTest.replayGenreResolvesByNameWithoutMediaStoreId()`
- 49–56 `LibraryNavigationTest.searchHistoryMovesQueriesWithoutCaseSensitiveDuplicates()`

### Referências prováveis

- [MediaStoreUtils](#main-logic-utils-mediastoreutils) via `MediaStoreUtils`
- [LibraryPlaylists](#main-ui-libraryplaylists) via `isLocal`
- [Browse](#main-ui-compose-library-browse) via `FAVORITES_PLAYLIST_ID`
- [Details](#main-ui-compose-library-details) via `resolve`
- [LibraryHost](#main-ui-compose-library-libraryhost) via `Page · Route`
- [Search](#main-ui-compose-library-search) via `rememberSearch`

<a id="test-ui-compose-library-libraryordertest"></a>
## test/ui/compose/library/LibraryOrderTest.kt

Verifica restauração da ordem dos atalhos e tratamento de entradas ausentes ou duplicadas.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/ui/compose/library/LibraryOrderTest.kt) · `e516aae204d5`

- 6–20 `LibraryOrderTest`
- 7–13 `LibraryOrderTest.restoresEveryShortcutInSavedOrder()`
- 15–19 `LibraryOrderTest.ignoresUnknownAndDuplicateLinksAndAppendsMissingOnes()`

### Referências prováveis

- [AlbumFavorites](#main-ui-compose-library-albumfavorites) via `FAVORITE_ALBUMS`
- [Collection](#main-ui-compose-library-collection) via `libraryOrder`
- [LibraryHost](#main-ui-compose-library-libraryhost) via `Page`

<a id="test-ui-compose-library-listenbrainztest"></a>
## test/ui/compose/library/ListenBrainzTest.kt

Confere ordem remota, remoção de duplicatas e ausência de substituições para músicas indisponíveis.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/ui/compose/library/ListenBrainzTest.kt) · `3a8992c04625`

- 10–53 `ListenBrainzTest`
- 11–14 `ListenBrainzTest.library`
- 16–20 `ListenBrainzTest.preservesRemoteOrderAndDropsDuplicatesAndMissingFiles()`
- 22–26 `ListenBrainzTest.noLocalSubstitutionsWhenRecommendationsAreEmptyOrUnknown()`
- 28–30 `ListenBrainzTest.normalizesCommonUnicodeDifferences()`
- 32–40 `ListenBrainzTest.recordingIdsOverrideDisplayNamesButCannotMatchAConflict()`
- 42–52 `ListenBrainzTest.parsesRecordingIdsFromListensStatsAndJspf()`

### Referências prováveis

- [ListenBrainz](#main-logic-utils-listenbrainz) via `BrainzTrack · brainzTrack · playlistRecordingId`
- [BrainzShelves](#main-ui-compose-library-brainzshelves) via `brainzName · matchTrack · matchTracks`

<a id="test-ui-compose-library-personalmixestest"></a>
## test/ui/compose/library/PersonalMixesTest.kt

Testa mixes locais em biblioteca nova e quando faltam correspondências do ListenBrainz.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/ui/compose/library/PersonalMixesTest.kt) · `3a0cee1994a2`

- 8–34 `PersonalMixesTest`
- 9–12 `PersonalMixesTest.newLibraryWithNoPlaysOrFavoritesHasOnlyOneNewMusicMix()`
- 14–19 `PersonalMixesTest.localMixesRemainWhenListenBrainzHasNoMatches()`
- 21–25 `PersonalMixesTest.remoteMixesFollowAvailableLocalMixes()`
- 27–33 `PersonalMixesTest.themedMixesPreserveOrderAndOmitEmptySelections()`

### Referências prováveis

- [MusicProfile](#main-core-recommendation-musicprofile) via `Mix`
- [PersonalMixes](#main-ui-compose-library-personalmixes) via `personalMixes`

<a id="test-ui-compose-library-snappingshelftest"></a>
## test/ui/compose/library/SnappingShelfTest.kt

Verifica prévia do próximo cartão e alinhamento da última página em diferentes larguras.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/ui/compose/library/SnappingShelfTest.kt) · `667d443fbda0`

- 9–35 `SnappingShelfTest`
- 10–15 `SnappingShelfTest.phoneRowsLeaveTheSamePreviewRegardlessOfItemCount()`
- 17–29 `SnappingShelfTest.lastPageSnapsToTheLeadingMarginAcrossScreenSizes()`
- 31–34 `SnappingShelfTest.featuredBannersAndSongColumnsKeepTheirOwnWidths()`

### Referências prováveis

- [SnappingShelf](#main-designsystem-layouts-snappingshelf) via `ShelfLayout · shelfLayout`

<a id="test-ui-compose-player-audiooutputtest"></a>
## test/ui/compose/player/AudioOutputTest.kt

Verifica ícone e nome da saída interna, fones e caixas Bluetooth.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/ui/compose/player/AudioOutputTest.kt) · `644ecf610eeb`

- 8–32 `AudioOutputTest`
- 9–11 `AudioOutputTest.phoneUsesUnlabelledOutputButton()`
- 13–17 `AudioOutputTest.headsetKeepsDeviceName()`
- 19–22 `AudioOutputTest.explicitSpeakerTypeWinsOverName()`
- 24–27 `AudioOutputTest.classicBluetoothUsesSpeakerNameWhenAvailable()`
- 29–31 `AudioOutputTest.wiredHeadphonesWithBlankNameKeepTheIcon()`

### Referências prováveis

- [AudioOutput](#main-ui-compose-player-audiooutput) via `AudioOutput · audioOutput`

<a id="test-ui-compose-player-lyricwordprogresstest"></a>
## test/ui/compose/player/LyricWordProgressTest.kt

Cobre interpolação, palavras sem duração e transição escalonada de versos.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/ui/compose/player/LyricWordProgressTest.kt) · `3a469cf87b8b`

- 7–39 `LyricWordProgressTest`
- 8–15 `LyricWordProgressTest.interpolatesBetweenWordBoundaries()`
- 17–21 `LyricWordProgressTest.zeroLengthWordLightsAtItsTimestamp()`
- 23–38 `LyricWordProgressTest.transitionStaggersTheRowsAndSettlesWithoutOvershoot()`

### Referências prováveis

- [LyricWordProgress](#main-ui-compose-player-lyricwordprogress) via `lyricWordProgress · verseProgress`

<a id="test-ui-fragments-searchrankingtest"></a>
## test/ui/fragments/SearchRankingTest.kt

Verifica precedência de nomes exatos de artistas e álbuns sobre correspondências parciais.

[Fonte](../../app/src/test/java/com/vidalwannabe/cicada/ui/fragments/SearchRankingTest.kt) · `90338ccb91d4`

- 7–52 `SearchRankingTest`
- 8–15 `SearchRankingTest.exactArtistComesBeforeRelatedAlbumsAndSongs()`
- 17–23 `SearchRankingTest.albumTitleBeatsPartialArtistNameAndRelatedTrack()`
- 25–30 `SearchRankingTest.exactSongBeatsPrefixesAndSubstringsAndExcludesUnrelatedTitles()`
- 32–41 `SearchRankingTest.incrementalRankingStillUsesLibraryOrderWhenRanksAndQueriesChange()`
- 43–51 `SearchRankingTest.extendingASparseQueryOnlyVisitsItsPreviousMatches()`

### Referências prováveis

- [SearchRanking](#main-ui-fragments-searchranking) via `Match · SearchCandidates · matchQuery · rankMatches`
