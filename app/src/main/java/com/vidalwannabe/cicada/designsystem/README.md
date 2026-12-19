# Cicada Design System

As telas fornecem dados, estado e ações. Os componentes Compose cuidam de apresentação, gestos e acessibilidade. Este pacote não importa telas, serviços de reprodução nem bancos de dados.

## Linha visual

A referência é o Apple Music adaptado ao Android em Compose. A capa identifica o conteúdo, o título orienta a navegação e o vermelho destaca ações e estados ativos. Preserve a hierarquia tanto no tema claro quanto no escuro.

Consulte o [mapa por pedido](../../../../../../../../docs/mapa.md) para achar a tela. As seções [Componentes](../../../../../../../../docs/mapa.md#componentes) e [Design](../../../../../../../../docs/mapa.md#design) descrevem cada arquivo deste pacote. Os valores abaixo ajudam a reconhecer o padrão atual. Use as definições compartilhadas ao implementar.

### Cor e texto

- O fundo principal é branco no tema claro e preto no escuro. O destaque passa de `#FA233B` para `#FA2D48`. Confira `contrast_themeColor` nos dois arquivos `res/values*/colors.xml`. Para menus, separadores e campos, use os papéis de `CicadaColors`.
- Inter distingue títulos, conteúdo e metadados por peso e tamanho. Na escala de `Typography.kt`, `headlineLarge` usa 34 sp em negrito, `titleMedium` 17 sp seminegrito, `bodyLarge` 17 sp regular e `bodySmall` 13 sp regular. Confira também `res/values/cicada_design.xml` para medidas específicas de capas, filas e legendas.
- Preserve o espaço das ações quando o título crescer. Confira nomes longos, textos traduzidos e fonte ampliada. Em filtros, permita que os rótulos ocupem mais linhas de controles.

### Biblioteca e capas

- A margem padrão é 20 dp. A grade usa intervalo de 12 dp e duas colunas em retrato ou quatro em paisagem. As prateleiras usam intervalo de 10 dp. Confira `LibraryLayout.kt` e o encaixe em `SnappingShelf.kt`.
- Em listas, use foto circular para artista e capa arredondada para álbum. Alinhe a divisória interna ao texto, considerando capa ou número da faixa. A estrela fica à esquerda. Reserve espaço para seleção e ações sem deslocar as demais linhas.
- Preserve as larguras próprias de Top Picks e Made for You. Made for You e Replay usam cartões verticais com artistas no rodapé. Os mixes têm arte em gradiente. Confira a composição em `PersonalMixes.kt` e o desenho em `PortraitCards.kt`.

### Movimento e superfícies

- O botão padrão separa toque de 48 dp, círculo de 30 dp e símbolo de 19 dp. Use `ControlSize` e confira a resposta ao pressionar, soltar e manter o toque. Em seleção múltipla, preserve o estado anunciado pelo leitor de tela.
- No cabeçalho, confira separadamente a posição do título e a entrada do vidro e da divisória. Em playlists e álbuns, o início da página deve permanecer limpo.
- No rodapé, mantenha as capas nítidas até os cantos superiores do miniplayer. O gradiente da navegação passa pela metade das laterais. Confira a sombra externa e a continuidade da capa ao arrastar para expandir.
- Para mudar o conteúdo de um menu, comece em `TrackMenu.kt`, `AlbumMenu.kt` ou `PlaylistFavorites.kt`. Para mudar a aparência comum, consulte `CicadaMenu.kt`. Para fluxos com teclado ou arraste, confira os contratos de painel abaixo.

### Referências locais

A partir da raiz, consulte apenas as capturas ligadas ao pedido. O acervo local fica fora do Git.

| Dúvida | Referência |
|---|---|
| Navegação inferior e miniplayer claros | `referencias/iphone/catalogo.json`, entradas 0, 2, 6 e 8 |
| Rodapé e recorte no escuro | `referencias/apple-music-home-ios17-18.zip`, capturas 04, 07 e 15 |
| Proporção de cartões e rodapé de artistas | Mesmo ZIP, capturas 07, 15 e 27 |
| Outras telas e estados | `referencias/iphone/index.html` e `referencias/apple-music/index.html` |

As imagens orientam proporções e alinhamento. Para duração, curvas e limiares de gestos, consulte os arquivos de movimento.

## Onde ajustar

| Mudança | Origem |
| --- | --- |
| Paleta, controles e texto | `foundation/Theme.kt`, `Colors.kt`, `Controls.kt`, `Typography.kt` |
| Toque, seleção e transições | `motion/PressFeedback.kt`, `ControlMotion.kt`, `components/rows/Selection.kt` |
| Título, voltar, abas e troca de página | `navigation/` e `layouts/PageScaffold.kt` |
| Capas, listas, grades e prateleiras | `components/artwork`, `cards`, `rows` e `layouts/` |
| Blur e máscara | `effects/Glass.kt`, `Blur.kt` e `PlayerEffects.kt` |
| Menus, campos, diálogos e painéis | `components/menus`, `inputs`, `dialogs` e `sheets` |
| Miniplayer, fila, controles e letras | `components/player/`, `motion/PlayerMotion.kt` |
| Contraste das barras e vibração | `interaction/SystemBars.kt` e `Haptics.kt` |

## Contratos

- Use as funções de cor do tema ou de `CicadaColors`. As variantes Android ficam em `res/values` e `values-night`. A tipografia parte de Inter.
- Prefira variantes do componente para diferenças de tamanho ou comportamento. Mantenha os tempos de áudio e sincronização fora dos perfis de animação.
- Preserve a área de toque ao mudar o tamanho visível do ícone. Informe a ação dos controles e o estado de seleção. Use `SegmentedPicker` para adaptar filtros à largura e à fonte.
- Coloque `SheetHost` na raiz da janela para manter as barras do Android e dar prioridade ao Voltar. Use `SheetVariant.Compact` para escolher um destino e `Expanded` para editores. Acione `closeRequested` e desmonte o painel quando `onDismissRequest` for chamado. O painel reserva espaço para o teclado. Nas listas, reserve o espaço da navegação no fim da rolagem.
- Mantenha o blur recortado por superfície. Compartilhe a captura da página e preserve a sombra externa do miniplayer.
- Valide na galeria de desenvolvimento em temas claro e escuro, com fonte ampliada e teclado. Confira também o fluxo real no app. A galeria usa apenas dados locais e não inicia reprodução.
