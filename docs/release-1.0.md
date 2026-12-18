# Cicada 1.0

> A partir do código 20, o nome de versão segue o formato `0.<versionCode>`. A atualização da versão 1.0 (19) para a 0.20 (20) mantém o pacote e a assinatura. O APK universal da 0.20 é `app/build/outputs/apk/release/cicada_0.20.apk`.

O pacote Android é `com.vidalwannabe.cicada`. A versão 1.0 usa o código 19 e é instalada separadamente das versões com o identificador anterior. Os dados locais dessas versões não são transferidos automaticamente.

## Biblioteca

Em **Configurações → Separadores de tags**, escolha os separadores de gêneros e de artistas de forma independente. Cada campo aceita vários sinais e um separador de texto personalizado. Os espaços dentro de um separador personalizado fazem parte dele. Toque em **Aplicar à biblioteca** para atualizar o índice. As alterações não modificam os arquivos de áudio.

- Com a vírgula marcada em **Gêneros**, uma faixa marcada como `Pop, Rock` aparece em ambos os gêneros.
- A seleção de **Artistas** também vale para artistas de álbum. Se o nome de uma banda contém uma vírgula ou barra, deixe esse sinal desmarcado nesse campo.
- Para restaurar os valores originais, desmarque os sinais, apague o texto personalizado e aplique novamente.

A lista de pastas ignoradas aceita buscas pelo caminho. O aplicativo atualiza a biblioteca quando você sai dos ajustes após mudar filtros.

## Seleção e favoritos

Mantenha o dedo sobre uma faixa ou use **… → Selecionar**. Marque mais músicas, use **Todas** para selecionar a lista ou **Cancelar** para sair. A barra de ações permite favoritar as faixas, reproduzir na ordem da lista, embaralhar ou tocar a seguir. A inclusão em Favoritos ignora duplicatas.

A playlist **Favoritos** fica em **Playlists** e, quando fixada, no **Início**. A capa azul com o coração já vem no aplicativo. Para escolher outra, mantenha o dedo sobre a capa na tela da playlist.

## Reprodução

- Arraste o player compacto para cima para expandi-lo. A fila, o temporizador e as letras ficam na parte inferior.
- Toque em um verso sincronizado para ir até ele. Ao rolar manualmente, o acompanhamento automático dá uma pausa.
- Na fila, toque numa música para ouvi-la ou segure e arraste para mudar sua posição. O botão de menos remove a faixa. **Desfazer** fica disponível por alguns segundos.
- O ajuste para pular silêncio tem efeito imediato. As opções de saída em ponto flutuante e de aceleração por hardware entram em vigor na próxima inicialização do serviço de áudio.

## Compilação

Com o SDK e a chave local configurados, `./build.sh` gera o APK universal em `app/build/outputs/apk/release/cicada_1.0.apk`. Para conferir os testes e a análise estática, execute `./gradlew :app:testDebugUnitTest :app:lintRelease`.
