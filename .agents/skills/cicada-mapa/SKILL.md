---
name: cicada-mapa
description: Localiza e explica código, componentes Compose, dependências e testes do app Android Cicada. Use ao diagnosticar, implementar ou revisar mudanças no cicada-app, inclusive pedidos por tela, sintoma ou código de pendência.
---

# Cicada · consulta seletiva

Use a raiz do Cicada com `docs/mapa.md` e `docs/indice/consultar.py`. Responda em pt-BR breve. Respeite o escopo do pedido. Uma consulta não inicia implementação.

1. Se já souber o arquivo, vá direto à ficha. Para pendências, procure o identificador em `contexto.md`. Para localizar uma área, leia só o índice com `sed '/^## Consulta/,$d' docs/mapa.md`.
2. Para comportamento entre arquivos, procure o sintoma em `docs/fluxos.md` com `grep -in -C 1`. Siga apenas o ramo útil. Para Create Station, por exemplo, confira quem implementa playAll e substitui a fila.
3. Consulte sob demanda, substituindo os exemplos. Use o sufixo do caminho em caso de homônimos.
   - Resumo — `python3 docs/indice/consultar.py --resumo Stations`
   - Funções, referências, consumidores e testes — `python3 docs/indice/consultar.py Stations`
   - Intervalo específico — `python3 docs/indice/consultar.py PlaybackConnection start`
4. Evite carregar o conjunto de fichas. Para explicar responsabilidades, use o resumo quando suficiente. As relações são pistas sintáticas. Antes de editar, confira o trecho atual e os usos relevantes. Se a ficha faltar, estiver desatualizada ou terminar em uma interface, procure a declaração e a implementação no pacote afetado. Amplie a busca conforme necessário.
5. Para UI, consulte o tópico relevante em `app/src/main/java/com/vidalwannabe/cicada/designsystem/README.md` e as referências locais do Apple Music. Reutilize os componentes Compose. Para reprodução, consulte os contratos em `docs/player.md`.
6. Preserve alterações locais. Ao mudar responsabilidades, revise as entradas afetadas no mapa e nos fluxos. Após alterações Kotlin, atualize as fichas com `python3 docs/indice/gerar.py` e confira a consulta afetada. Selecione testes pelo comportamento alterado.

Quando houver build, use `./build.sh --no-install` incremental sem R8 por padrão e informe o caminho absoluto do APK gerado. Acesso ao aparelho, instalação do app, commit e push dependem de pedido explícito.
