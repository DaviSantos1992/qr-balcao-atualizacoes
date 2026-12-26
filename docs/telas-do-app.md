# Telas do app da babá — Galaxy A22 (tela dos pais)

**Especificação aprovada em 26/12/2026: 6 telas essenciais + 2 estados.**
Protótipo visual navegável: https://cursor.com/canvas/store-78ec7032-4db8-4c4f-ab2b-ea09b6dbf42c/85aefb2b-127b-48c4-827a-fd8063c4ffe8

Aparelho dedicado, sempre em **paisagem**, uso noturno ao lado da cama. O app abre direto no **Ao Vivo** — sem tela inicial. Regras que valem para todas as telas: botões grandes (uso sonolento), brilho noturno suave, nada depende de internet (rede local apenas).

**Imagens das telas** (pasta `telas-app/`): [visão geral](telas-app/00-visao-geral.png) · [1 Ao Vivo](telas-app/01-ao-vivo.png) · [1 Ao Vivo — menu aberto](telas-app/09-ao-vivo-menu-aberto.png) · [2 Configurar Câmera](telas-app/02-configurar-camera.png) · [3 Vigia](telas-app/03-vigia.png) · [4 Máscara do Berço](telas-app/04-mascara-berco.png) · [5 Bateria e Tomada](telas-app/05-bateria-tomada.png) · [6 Ajustes e Diagnóstico](telas-app/06-ajustes-diagnostico.png) · [E1 Repouso](telas-app/07-estado-repouso.png) · [E2 Alerta](telas-app/08-estado-alerta.png)

---

## 1. Ao Vivo (home) — vídeo limpo, menu escondido

- **O vídeo ocupa a tela inteira** (`stream1` 2K com a tela acesa; na vigia, o serviço usa o `stream2` leve). Nada de fileira de botões roubando imagem.
- Só fica visível uma **barrinha fina no topo** (bolinha verde = conectada, nome da câmera, relógio, bateria) e o selo discreto "AO VIVO". Sem tocar por alguns segundos, até esses somem — sobra só o vídeo.
- **Botão de menu flutuante** (círculo azul, canto inferior direito). Ao tocar, abre a **folha de opções por baixo**, com o vídeo escurecido atrás:
  - **Segurar para falar** — segura: voz sai na MC210; solta: volta a ouvir.
  - **Mover câmera** — abre um **joystick circular sobre o vídeo** (arrasta para girar via ONVIF porta 2020; solta, para) e as posições salvas **Berço / Quarto / Porta**. Durante o giro e 2–3 s depois, a detecção de movimento pausa.
  - **Brilho** noturno, **Soneca 5 min**, e atalhos para **Vigia**, **Bateria** e **Ajustes**.
  - Tocar fora da folha (no vídeo) fecha e volta ao vídeo limpo.
- Imagens: [menu fechado](telas-app/01-ao-vivo.png) · [menu aberto](telas-app/09-ao-vivo-menu-aberto.png)

## 2. Configurar Câmera (assistente)

Aparece na primeira ligação, ao trocar de rede (casa/viagem) ou se a câmera sumir da rede. Três passos:

1. **Procurar** — descoberta ONVIF (porta 2020) na rede atual; lista a MC210 encontrada (nome, IP atual, sinal). O app **não depende de IP fixo**: localiza de novo a cada abertura.
2. **Conta da Câmera** — usuário e senha RTSP/ONVIF criados no app Mercusys (senha forte, diferente das outras).
3. **Testar e salvar** — só salva depois que vídeo principal + leve responderem **e** a câmera mover por ONVIF.

## 3. Vigia

O nosso VOX — quando a tela acende e quando apaga:

- **Som (choro):** liga/desliga, limiar Baixo/Médio/Alto, medidor do nível atual. Choro sustenta o som por ~0,5 s e acende; ruído curto e único, não.
- **Movimento:** liga/desliga, sensibilidade Baixa/Média/Alta, medidor na máscara. Botão para a Tela 4.
- **Tela acesa sem novo evento:** 15 s / **30 s** / 60 s. Depois apaga e volta a vigiar.
- Soneca do alerta (5 min) e brilho noturno também moram aqui.

## 4. Máscara do Berço (editor visual)

- Imagem congelada da câmera com um retângulo ajustável (arrastar os cantos com o dedo).
- Só movimento **dentro** do retângulo acende a tela; ventilador, cobertor fora do berço e quem passa pelo quarto são ignorados.
- Botão **Testar** mostra marcador ao detectar movimento na área.
- Salvar volta para a Vigia. Ao mover a câmera (PTZ), detecção pausa no giro + 2–3 s.

## 5. Bateria e Tomada

- Bateria atual do A22, estado da **Tomada Telinha** (Kian/Tuya) e próximo corte/ligação.
- Limites ajustáveis: liga aos **30%**, desliga aos **85%** (com o limite de 85% do Android como segunda trava).
- **Programação de segurança diária (ex.: ligar às 06h)** sempre visível — o celular nunca amanhece morto.
- Liga/desliga manual com confirmação. Lembrete: inspeção visual mensal da bateria.

## 6. Ajustes e Diagnóstico

- **Checklist One UI (Samsung):** bateria do app Irrestrita, início automático ao reiniciar, fora da economia de energia, permissão de tela cheia no alerta.
- **Diagnóstico ao vivo:** IP da câmera, fps dos dois streams, atraso estimado, força do Wi-Fi 2,4 GHz, último evento.
- Ações: trocar/reconectar câmera (vai à Tela 2) e reiniciar a vigia sem fechar o app.

## Estados (comportamentos da Tela 1, não são menus)

- **E1 · Repouso:** tela apagada, serviço permanente ouvindo som/movimento no stream leve. Ao tocar, painel bem escuro: relógio, "monitorando", bateria/tomada, último evento, botão *ver o bebê*.
- **E2 · Alerta:** acende sozinha em até ~2 s no evento, já com vídeo principal + som. Mostra o motivo (**Som (choro)** ou **Movimento no berço**) e ações de um toque: *Ouvir agora*, *Falar*, *Silenciar 5 min*. Sem novo evento por 30 s, apaga e volta à vigia.

## Fluxo

```text
Abrir o app ──► 1 Ao Vivo ──► (evento) ──► E2 Alerta ──► 30 s sem evento ──► E1 Repouso (vigiando)
                  │  ▲                                                    (toque) ──► 1 Ao Vivo
                  ├──► 3 Vigia ──► 4 Máscara do Berço
                  ├──► 5 Bateria e Tomada
                  └──► 6 Ajustes e Diagnóstico ──► 2 Configurar Câmera
Primeira vez / câmera não encontrada ──► 2 Configurar Câmera ──► 1 Ao Vivo
```

## Adiadas de propósito

| Tela | Fase | Motivo |
| :--- | :--- | :--- |
| Eventos da noite (histórico) | 1.1 | Junto com o registro de eventos no aparelho |
| Gravações (microSD/servidor) | 2 | Depende de onde a gravação vai morar |
| Grade multi-câmeras | 3 | Só quando houver mais de uma câmera |

A navegação já nasce prevendo essas telas; não serão desenhadas agora.
