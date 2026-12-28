# Babá Local — app da tela dos pais (Galaxy A22)

App Android (Kotlin + Compose) da babá eletrônica local. Projeto em `app-baba/`, especificação das telas em [`../docs/telas-do-app.md`](../docs/telas-do-app.md).

## Versão 1.5.0 (28/12/2026)

- **Recorte correto:** mostrar a área de uma posição não estica mais a imagem. Escala uniforme sempre; se a área é “em pé” (mais alta que larga), ela **deita** (gira 90°) na tela com o zoom certo — vale no Ao Vivo e no “Ver só a área” do editor (`cropTransform`).
- **Quedas da câmera identificadas:** o relatório “Como foi a noite” lista cada queda (caiu → voltou, duração) e inclui no PDF. Com a vigia em segundo plano, se o celular perder carga durante a queda, marca **provável queda de energia** (evento `energia` gravado pelo `VigiaService`; o ciclo normal da tomada não confunde porque a câmera segue respondendo).
- **Medidor de movimento ao vivo** na Vigia: prévia (stream2) + barra com o nível real dentro do quadro do berço, verde/vermelha conforme o limite calculado da sensibilidade — calibrar sem chute.
- **Aviso de câmera fora do ar:** mais de 5 min sem resposta durante a vigia dispara o alerta “Câmera fora do ar” na Soneca e notificação de tela cheia no serviço em segundo plano.
- **Assistente “Vou viajar”** na tela da câmera: procura na rede nova (WS-Discovery), testa RTSP/ONVIF e, se ok, salva e abre o Ao Vivo.

## Versão 1.4.1 (28/12/2026)

- **Correção do quadro azul no editor de posições:** ele não arrastava porque três camadas de gesto (pontas, mover o quadro e pinça) disputavam o mesmo toque. O `MascaraEditor` virou um gesto único (`awaitEachGesture`): perto de uma ponta move só ela, dentro do quadro move o quadro, dois dedos fazem a pinça. As pontas viraram só desenho.

## Versão 1.4.0 (28/12/2026)

- **Bateria mudou de lugar:** a seção Bateria e Tomada (nível real com raio de carregando, limites 30/85 e aviso das 06h) foi inteira para dentro de **Ajustes**, abaixo das informações existentes. O botão Bateria saiu do menu.
- **Menu do bebê:** no lugar da Bateria entrou um botão com carinha de neném cujo rótulo é **o nome do bebê** (sem nome preenchido, fica só a carinha). A tela do bebê (`Screen.BEBE`) nasceu como área própria, a ser completada com as informações do bebê na próxima etapa.
- **Quadro só em Posições:** removidos o botão “Ajustar quadro do berço” da Vigia e a antiga tela separada do quadro. O ajuste vive no editor de Posições, com atalho “Ajustar quadro do berço (zona da vigia)” e rótulo explicando o quadro azul.
- **Área por posição:** cada posição guarda seu próprio quadro; no editor, **Ver só a área** recorta a exibição para dentro do quadro, e tocar **Ir** faz o Ao Vivo mostrar a área daquela posição (selo para voltar a ver tudo). A área do Berço segue sendo a zona da vigia.
- **Adicionar e renomear áreas:** botão **+** cria novas áreas (abrindo direto no editor) e o **lápis** renomeia qualquer uma; nomes/posições/áreas persistem (`posNames`/`posTokenN`/`pmN*`), com migração das 4 originais e dos presets já salvos.

## Versão 1.3.0 (28/12/2026)

- **Vigia em segundo plano/bloqueado:** novo `VigiaService` (serviço em primeiro plano, notificação fixa “vigiando”). Ligável na Soneca ou nos Ajustes. Detecta pelos eventos da própria câmera (ONVIF), grava no histórico/cobertura, respeita o silenciar (persistido) e dispara notificação de tela cheia que abre o Alerta por cima do bloqueio (`setShowWhenLocked`/`setTurnScreenOn` já estavam na Activity). Volta sozinho após reiniciar se estava ligado. Neste modo quem detecta é a câmera — o quadro do berço medido pelo app vale na Soneca com o app aberto.
- **Editor de posição completo:** o quadro azul na tela de editar posição agora é editável (4 pontas livres, salva junto com a posição) e o zoom virou **pinça** (imagem + quadro ampliam juntos, 1×–4×, botão para voltar ao normal). Os botões +/− de zoom da câmera saíram (a MC210 não respondeu ao zoom ONVIF).
- **Rotação:** `sensorLandscape` — acompanha os dois lados deitado, nunca fica em pé nem de cabeça para baixo.
- **Raio de carregando:** ícone de raio verde ao lado da porcentagem (inicial e tela Bateria) só enquanto `BATTERY_STATUS_CHARGING`; some fora da tomada ou com 100%.

## Versão 1.2.0 (28/12/2026)

- **Relatório “Como foi a noite”:** histórico real da vigia gravado no aparelho (30 dias, com data/hora). Despertares agrupados (eventos em até 10 min contam como um só, com duração), maior tempo seguido dormindo, cobertura honesta (períodos sem resposta da câmera entram como falta de monitoramento), linha do tempo 19h–07h e gráfico dos últimos 7 dias. Botão **Compartilhar relatório (PDF)** gera o PDF e abre o compartilhar do Android (a pessoa escolhe o destino).
- **Nome do bebê:** campo nos Ajustes; aparece no canto superior esquerdo do Ao Vivo, no relatório e no PDF.
- **Posições refeita:** lista limpa (Ir/Editar). **Editar** abre a câmera em tela cheia com joystick e zoom +/− da câmera; **Salvar nesta posição** grava direção + zoom (preset ONVIF).
- **Zoom por pinça no Ao Vivo:** dois dedos ampliam a exibição (1×–4×, arrastar para navegar; dois toques resetam). É zoom digital da tela — não move a câmera nem altera posições salvas.

## Versão 1.1.0 (28/12/2026)

- **Menu em uma linha só:** os 8 botões lado a lado, sem o botão Fechar (tocar fora fecha) e sem cortar os nomes.
- **Pílula Ao vivo corrigida:** o VLC manda "Buffering" mesmo com o vídeo rodando; depois que a imagem abre, a pílula fica em Ao vivo até cair de verdade.
- **Quadro do berço com foto:** a tela 4 congela uma foto da câmera ao fundo (botão Nova foto) para posicionar as 4 pontas livres; botão **Tela toda** usa a imagem inteira como zona.
- **Tudo lembrado ao reabrir:** brilho da tela, volume (novo controle deslizante no menu Ouvir) e modo Tela (Preencher/Ajustar) voltam como foram deixados.
- **Posições editáveis na própria tela:** imagem ao vivo, joystick e zoom +/− sobre a imagem; **Salvar aqui** guarda direção + zoom. Nova 4ª posição **Visão completa**.

## Versão 1.0.0 (28/12/2026) — app original

- **Sem nada de teste:** saíram o modo demonstração, os botões de simular e o botão Falar (que ainda não funcionava). Tudo o que aparece no app funciona; só ficou o teste de conexão com a câmera, que é padrão.
- **Vigia real:** na Soneca/Repouso, movimento é medido nos quadros dentro do quadro do berço e som/choro vem dos eventos da própria câmera (ONVIF). Detectou: acende no Alerta, vibra, apita, anota o horário e guarda os últimos eventos.
- **Reconexão automática:** caiu Wi-Fi/câmera, o app tenta reconectar sozinho; se o IP mudou (modo viagem), procura a câmera de novo na rede.
- **Ouvir o quarto:** botão Ouvir/Mudo no menu do Ao Vivo.
- **Posições da câmera:** Berço/Porta/Trocador salvos via presets ONVIF (tela Posições); com o Berço salvo, a câmera volta sozinha para ele 30 s após o joystick.
- **Quadro do berço com cantos livres:** cada ponta se move sozinha, igual ao app da câmera (nada de tamanhos fixos); é dentro dele que a vigia mede movimento.
- **Modo dedicado:** abre sozinho ao ligar/reiniciar o A22 (desligável nos Ajustes) e botão para fixar o app na tela.
- Menu compacto só com ícones e pílula Ao vivo fixa com cor por conexão (verde/amarelo/vermelho).

## Versão 0.6-teste (27/12/2026)

- **Joystick na tela inicial:** bolinha flutuante no canto inferior esquerdo do Ao Vivo (onde ficava o selo). Arrastar gira a câmera na direção/força do arrasto; soltar para e a bolinha volta ao centro. O “Mover” saiu do menu.
- **Modo Tela no menu:** alterna **Preencher** (tela cheia, sem faixas, corta um pouco em cima/embaixo) e **Ajustar** (imagem inteira, com faixas).

## Versão 0.5-teste (27/12/2026)

- **Menu só com ícones:** microfone (Falar), joystick (Mover), sol (Brilho), Zzz (Soneca), olho (Vigia), bateria, engrenagem (Ajustes) e X (Fechar), com mini legenda abaixo de cada ícone.
- **Brilho funcional:** tocar no sol abre um controle deslizante que muda o brilho da tela do aparelho na hora.
- **Seta de voltar** no canto superior esquerdo de todas as telas abertas (e no cabeçalho do menu).
- **Topo sem faixa:** somem a barra escura atrás dos textos; nome da câmera à esquerda, relógio/bateria à direita e a pílula **● Ao vivo** flutuante no centro, como no app da câmera.

## Versão 0.4-teste (27/12/2026)

- **Correção do fechamento ao trocar de tela:** o player VLC virou uma peça única do app — ao navegar para Vigia/Bateria/Ajustes ele só desconecta da superfície e para, sem ser destruído/recriado (era isso que fechava o app).
- **Toque no vídeo (Ao Vivo):** um toque esconde a barra superior, o selo "AO VIVO" e o botão de menu; outro toque traz de volta. Com o menu aberto, o toque fecha o menu.
- Canal de atualização migrado para a branch `main` (a v0.3 ainda lê a branch antiga, que recebeu o `update.json` da v0.4 apontando para esta versão).

## Versão 0.3-teste (27/12/2026)

- **Player trocado para o motor VLC (LibVLC):** o player anterior (ExoPlayer) ficava com tela preta nesta câmera mesmo por TCP; o VLC foi o que funcionou no teste manual. RTSP por TCP, `network-caching=250` para atraso baixo.
- **Tela cheia imersiva:** com o app aberto somem a barra de status e a de navegação do Android (voltam ao arrastar da borda).
- **Botões do menu menores e legíveis:** texto branco, altura menor, painel mais baixo sobre o vídeo.

## Versão 0.2-teste (27/12/2026)

- **Correção do vídeo:** RTSP forçado por **TCP** (MC210 ficava com tela preta no UDP padrão; no VLC/TCP funciona) e erro do player visível na tela em vez de tela preta muda.
- **Atualização obrigatória ao abrir** (ver seção própria abaixo).

## Versão 0.1-teste (26/12/2026) — o que já funciona

- **Ao Vivo:** vídeo RTSP da Mercusys MC210 (`stream1` 2K ou `stream2` leve) em tela cheia, menu flutuante com folha inferior de opções. Sem câmera configurada, entra em **modo demonstração** (quarto simulado) para testar as telas.
- **Mover câmera (PTZ):** segurar as setas move a MC210 por **ONVIF (porta 2020)**, soltar para — com usuário/senha da Conta da Câmera. Posições Berço/Quarto/Porta: placeholders até a calibração com a câmera instalada.
- **Configurar Câmera:** procurar na rede (descoberta ONVIF), IP/usuário/senha, escolha do stream, **Testar vídeo e movimento** (porta 554 + ONVIF) antes de salvar.
- **Vigia:** limiares de som/movimento e tempo de tela acesa (15/30/60 s) salvos no aparelho. A detecção automática ligada ao stream entra na próxima etapa.
- **Máscara do Berço:** arrastar o retângulo sobre a imagem e escolher o tamanho; fica salvo.
- **Bateria e Tomada:** mostra a bateria **real** do aparelho e salva os limites 30%/85%. O comando automático da tomada Kian (Tuya local) entra na próxima etapa.
- **Ajustes e Diagnóstico:** dados reais (modo, IP, bateria, último evento) e botões **Simular choro / Simular movimento** para testar a tela de Alerta e o Repouso sem a câmera.

## Atualização obrigatória (desde a v0.2)

Ao abrir, o app consulta [`update.json`](update.json) neste repositório (raw do GitHub):

- **Versão nova publicada** → tela bloqueante “Atualização obrigatória” com o botão **Atualizar agora** (baixa o APK novo de `releases/baba-local.apk`). O app não abre sem atualizar.
- **Sem internet / consulta falhou** → o app abre normalmente. A babá nunca fica refém da internet (modo viagem).
- Para publicar uma versão: subir `versionCode`/`versionName`, compilar, copiar o APK para `releases/baba-local.apk` e atualizar `update.json` com o mesmo `versionCode`, nesta ordem de commit/push: primeiro pensar que quem já tem a versão anterior vai ser forçado assim que o `update.json` novo for lido.
- Ao fundir o PR na `main`, trocar a branch na URL de `UpdateChecker.MANIFEST_URL` e no `apkUrl` do `update.json` para `main`, com novo `versionCode`.

**Atenção:** quem tem a **v0.1** instalada precisa instalar a **v0.2 na mão uma última vez** (a v0.1 não tinha o verificador). Da v0.2 em diante, é tudo pelo fluxo acima.

## Como instalar no Galaxy A22

Quem já tem a v0.2+ recebe esta versão pela **atualização obrigatória** ao abrir o app (botão Atualizar agora). Instalação manual, se precisar:

1. Baixe o APK (`releases/baba-local.apk`) e passe para o A22 (cabo USB, Google Drive, WhatsApp para você mesmo etc.).
2. No A22, toque no arquivo e permita **instalar apps de fonte desconhecida** quando o Android pedir (é o nosso próprio app).
3. Abra **Babá Local**. Sem câmera configurada, ele mostra "Sem câmera" e leva para a configuração — nada de demonstração.
4. Configurar a MC210: Menu → Ajustes → Trocar/reconectar câmera → **Procurar câmera** (ou digite o IP), usuário/senha da Conta da Câmera, **Testar conexão**, **Salvar**.

## Como compilar de novo

```bash
cd app-baba
# local.properties com: sdk.dir=/caminho/do/android-sdk
./gradlew assembleDebug
# APK em app/build/outputs/apk/debug/app-debug.apk
```

## Próximas etapas (na ordem)

1. Áudio de 2 vias (falar com o bebê) — depende do caminho de retorno de áudio da MC210.
2. Comando local da tomada Kian (chave local Tuya) no ciclo 30%–85%.
3. Foto e gravação curta do ao vivo, e registro de eventos da noite (Fase 1.1 do plano).
