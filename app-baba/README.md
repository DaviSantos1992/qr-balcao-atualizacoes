# Babá Local — app da tela dos pais (Galaxy A22)

App Android (Kotlin + Compose) da babá eletrônica local. Projeto em `app-baba/`, especificação das telas em [`../docs/telas-do-app.md`](../docs/telas-do-app.md).

## Versão 0.1-teste (26/12/2026) — o que já funciona

- **Ao Vivo:** vídeo RTSP da Mercusys MC210 (`stream1` 2K ou `stream2` leve) em tela cheia, menu flutuante com folha inferior de opções. Sem câmera configurada, entra em **modo demonstração** (quarto simulado) para testar as telas.
- **Mover câmera (PTZ):** segurar as setas move a MC210 por **ONVIF (porta 2020)**, soltar para — com usuário/senha da Conta da Câmera. Posições Berço/Quarto/Porta: placeholders até a calibração com a câmera instalada.
- **Configurar Câmera:** procurar na rede (descoberta ONVIF), IP/usuário/senha, escolha do stream, **Testar vídeo e movimento** (porta 554 + ONVIF) antes de salvar.
- **Vigia:** limiares de som/movimento e tempo de tela acesa (15/30/60 s) salvos no aparelho. A detecção automática ligada ao stream entra na próxima etapa.
- **Máscara do Berço:** arrastar o retângulo sobre a imagem e escolher o tamanho; fica salvo.
- **Bateria e Tomada:** mostra a bateria **real** do aparelho e salva os limites 30%/85%. O comando automático da tomada Kian (Tuya local) entra na próxima etapa.
- **Ajustes e Diagnóstico:** dados reais (modo, IP, bateria, último evento) e botões **Simular choro / Simular movimento** para testar a tela de Alerta e o Repouso sem a câmera.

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
