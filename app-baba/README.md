# Babá Local — app da tela dos pais (Galaxy A22)

App Android (Kotlin + Compose) da babá eletrônica local. Projeto em `app-baba/`, especificação das telas em [`../docs/telas-do-app.md`](../docs/telas-do-app.md).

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

## Como instalar no Galaxy A22 (teste)

1. Baixe o APK de teste (`baba-local-v0.1-teste.apk`, gerado em `app/build/outputs/apk/debug/app-debug.apk`) e passe para o A22 (cabo USB, Google Drive, WhatsApp para você mesmo etc.).
2. No A22, toque no arquivo e permita **instalar apps de fonte desconhecida** quando o Android pedir (é o nosso próprio app, assinatura de teste).
3. Abra **Babá Local**. Ele abre deitado, no Ao Vivo em modo demonstração.
4. Teste sem câmera: botão de menu (canto inferior direito) → Ajustes → **Simular choro**. A tela de Alerta acende e apaga sozinha no tempo da Vigia.
5. Quando a MC210 chegar e estiver configurada (Etapa 2 do plano): Menu → Ajustes → Trocar/reconectar câmera → **Procurar câmera** (ou digite o IP), usuário/senha da Conta da Câmera, **Testar**, **Salvar**. Desligue o modo demonstração nessa tela, se estiver ligado.

## Como compilar de novo

```bash
cd app-baba
# local.properties com: sdk.dir=/caminho/do/android-sdk
./gradlew assembleDebug
# APK em app/build/outputs/apk/debug/app-debug.apk
```

## Próximas etapas (na ordem)

1. Detecção real de som (volume do stream) e movimento na máscara, em serviço permanente, acendendo a tela (nosso VOX).
2. Áudio de 2 vias (falar com o bebê) e posições PTZ gravadas (Berço/Quarto/Porta).
3. Comando local da tomada Kian (chave local Tuya) no ciclo 30%–85%.
4. Registro de eventos da noite (Fase 1.1 do plano).
