# Babá Eletrônica Local — Plano do Projeto

**Sistema próprio de babá eletrônica, só na rede de casa (Wi-Fi local, sem depender de nuvem)**
Versão 1.4 — 26 de dezembro de 2026 (**projeto fechado para a Mercusys MC210** + Modo Viagem com TL-WA850RE + **telas do app aprovadas: 6 essenciais + 2 estados**, ver seção 11)
Preços consultados em 25/12/2026 no Brasil; valores mudam, confira antes de pagar.

---

## 1. O objetivo

Criar uma babá eletrônica própria, barata e funcional, reaproveitando o que já existe em casa:

- Ver o bebê pelo celular/tablet dentro de casa, com atraso menor que 1 segundo.
- A tela dos pais fica apagada e **acende sozinha quando o bebê chorar ou se mexer** (função tipo VOX das babás comerciais).
- Ouvir o bebê e, na fase seguinte, falar com ele pela câmera.
- Tudo na **rede local**: se a internet cair, o sistema continua funcionando. Nada de assinatura mensal.
- A arquitetura já nasce pronta para crescer: mais câmeras (segurança), gravação central e periféricos da casa.

### Por que não converter a TakTark atual?

A babá atual (TakTark BM812, tela 4,3" Pan & Tilt) usa rádio digital proprietário de 2,4 GHz (GFSK/FHSS com criptografia), **sem Wi-Fi, sem app e sem saída de vídeo** — câmera e monitor só têm o conector de energia. Não existe configuração, adaptador ou placa simples que faça o celular receber esse sinal. Ela continua útil como babá reserva (funciona sem internet), mas o sistema novo será construído ao lado dela.

---

## 2. Inventário — o que já existe em casa

| Peça | Modelo | Papel no sistema | Status |
|---|---|---|---|
| Tela dos pais | Samsung Galaxy A22 4G (SM-A225M), tela Super AMOLED 6,4", bateria 5.000 mAh, Android até 13 | Fica ao lado da cama; apaga/acende sozinha com choro/movimento | ✅ Já tem |
| Tomada inteligente | Kian Smart Trend Wi-Fi Plug (10A, bivolt, plataforma Tuya — apps Kian Smart / Smart Life) | Liga/desliga o carregador do celular-tela para manter a bateria entre 30% e 85% | ✅ Já tem (2 unidades) |
| Babá atual | TakTark BM812 | Reserva/uso paralelo durante a transição | ✅ Já tem |
| Rede de viagem | Repetidor TP-Link **TL-WA850RE V7** (2,4 GHz, modos Repetidor/Access Point, DHCP próprio) | Em casa: reforça o Wi-Fi no quarto do bebê. Em viagem: cria a "rede de casa" portátil (seção 8) | ✅ Já tem |
| Servidor (Pi 4 / mini PC N100) | — | **Não faz parte desta fase.** Só entra na expansão (várias câmeras) | ⏳ Futuro |

---

## 3. Lista de compras — Fase 1 (a única compra necessária)

### 3.1 A câmera do projeto: Mercusys MC210 ⭐ (já comprada)

O projeto é desenhado **inteiramente para a Mercusys MC210** (marca econômica da TP-Link, garantia de 2 anos no Brasil). Todo o restante deste documento — instalação, endereços de stream, comandos de movimento e testes — usa as características exatas dela:

| Característica da MC210 | Valor (ficha oficial) | Uso no nosso sistema |
|---|---|---|
| Resolução | 2K 3MP (2304 × 1296), H.264, até 30 fps | Vídeo ao vivo e zoom digital com detalhe |
| Pan/Tilt | Pan 360° (mecânico 340°) · Tilt 110° (mecânico 70°) | Setas e posições salvas (Berço/Quarto/Porta) pelo nosso app |
| Visão noturna | LED IR 850 nm, até ~12 m | Berço nítido no escuro |
| Áudio | Microfone + alto-falante, 2 vias | Ouvir o bebê; falar com ele na Fase 1.1 |
| Detecções (IA) | Movimento, pessoa e **choro de bebê**; zonas de atividade | Camada reserva de alerta (push do app Mercusys) |
| RTSP | `rtsp://USUARIO:SENHA@IP:554/stream1` (principal) e `/stream2` (leve) | stream2 = vigia; stream1 = ao acender a tela |
| ONVIF | Profile S, **porta 2020**, controle PTZ | Comandar Pan/Tilt pelo Galaxy A22, sem nuvem |
| Rede/armazenamento | Wi-Fi 2,4 GHz · microSD até 512 GB · fonte 9V | IP fixo no roteador; gravação local de eventos |

**Comprar (para unidades futuras/reposição):** [Mercado Livre — loja oficial TP-Link (R$ 104,92 no Pix em 25/12/2026)](https://www.mercadolivre.com.br/mercusys-mc210-camera-seguranca-wifi-2k-3mp-360-por-tp-link/p/MLB65352564) · [Amazon (R$ 165)](https://www.amazon.com.br/dp/B0FLF4464M) · [Ficha oficial](https://www.mercusys.com.br/product/smart-camera/mc210/)

**Ao receber (unidade atual):** o **primeiro teste é abrir o RTSP no VLC e mover o PTZ por um cliente ONVIF** (Etapa 2), ainda dentro do prazo de devolução.

### 3.2 Anexo — alternativas avaliadas (fora do caminho principal)

Avaliadas e preteridas em favor da MC210: **Tapo C210** (mesmas funções, ~2× o preço — [Amazon](https://www.amazon.com.br/C%C3%A2mera-Seguran%C3%A7a-TP-Link-Tapo-Resolu%C3%A7%C3%A3o/dp/B095CLQ1PT)); **Tapo C200** (1080p/15 fps — [Amazon](https://www.amazon.com.br/TP-Link-Tapo-C200-Movimentos-Armazenamento/dp/B0D4ZKZLMQ)); **Tapo C100** (sem Pan/Tilt — [Amazon](https://www.amazon.com.br/dp/B083V41T6M)). Se um dia uma MC210 não estiver disponível, a C210 é a substituta direta; o app foi pensado para RTSP/ONVIF genéricos, mas **todas as calibragens deste plano são da MC210**.

### 3.3 O que NÃO comprar (barato que vira prejuízo)

| Modelo/tipo | Por que evitar |
|---|---|
| Câmeras "lâmpada/robozinho" genéricas **Yoosee/V380** de R$ 48–120 | Algumas têm RTSP escondido, outras só nuvem do app — varia por lote/firmware e modelos novos já vieram **sem RTSP nenhum**. Loteria; no máximo como câmera de teste/secundária |
| **Ezviz C6N** (versões atuais) | Protocolo proprietário EZVIZ Cloud, sem RTSP/ONVIF garantido nas versões atuais |
| **Xiaomi Mi 360 / Mi Camera** | Sem RTSP oficial — só app Mi Home |
| **Intelbras Mibo (iM3/iM4 atuais)** | Linhas atuais não garantem RTSP/ONVIF local documentado; confirmar antes é obrigatório e em geral não atende |

### 3.4 Opcional (melhora, não bloqueia o projeto)

| # | Item | Para quê | Preço ref. | Link |
|---|---|---|---|---|
| 2 | **Cartão microSD 64 GB linha Endurance** (SanDisk High Endurance / Max Endurance ou Samsung PRO Endurance) | Gravar na própria câmera mesmo se o Wi-Fi cair; cartão comum estraga rápido gravando 24h — tem que ser linha *Endurance* | A partir de ~R$ 120–250 conforme marca/loja | [SanDisk High Endurance 64 GB — Amazon](https://www.amazon.com.br/dp/B07P3D6Y5B) |
| 3 | **Suporte de mesa articulado para celular** | Deixar o Galaxy A22 firme e inclinado ao lado da cama, sem apoiar em livros | ~R$ 30–60 | [Buscar na Amazon](https://www.amazon.com.br/s?k=suporte+de+mesa+articulado+para+celular) |

### 3.5 Total estimado da Fase 1

- **Câmera (já comprada): ~R$ 105–165** (MC210, conforme a loja)
- **Com opcionais: ~R$ 255–475**

Nenhum outro gasto: celular-tela, tomadas, carregador e a TakTark já existem. Sem mensalidade.

---

## 4. Arquitetura do sistema (Fase 1, sem servidor)

```text
QUARTO DO BEBÊ                          QUARTO DOS PAIS
┌──────────────────┐   Wi-Fi 2,4 GHz   ┌──────────────────────────────┐
│  Mercusys MC210  │ ────────────────► │  Galaxy A22 (SM-A225M)       │
│  - vídeo 2K      │   RTSP local       │  NOSSO APP (tela dos pais):  │
│  - microfone     │   stream2: vigia   │  - vigia stream leve (360p)  │
│  - alto-falante  │   stream1: ao vivo │  - detecta SOM (volume)      │
│  - infravermelho │                    │  - detecta MOVIMENTO (berço) │
│  - microSD local │                    │  - evento? ACENDE a tela     │
└──────────────────┘                    │    com stream principal + som │
        ▲                               │  - após 30 s de silêncio,    │
        │ tomada comum (sempre ligada)  │    apaga de novo (modo VOX)  │
                                        │  - cuida da própria bateria: │
                                        │    85% → desliga a tomada    │
                                        │    30% → liga a tomada       │
                                        └──────────────┬───────────────┘
                                              Wi-Fi local│
                                        ┌──────────────▼───────────────┐
                                        │ Tomada Kian Smart Trend      │
                                        │ (Tuya) + carregador Samsung  │
                                        │ 15W do Galaxy A22            │
                                        └──────────────────────────────┘

Roteador de casa = a "estrada" de tudo. Internet NÃO é necessária para ver/detectar.
App Mercusys (celular pessoal) = configuração inicial e acesso manual eventual.
```

### Como funciona o "acender a tela" (nosso VOX)

1. O A22 fica com a tela apagada, rodando nosso app em serviço permanente, recebendo o stream leve da câmera.
2. O app mede o **volume do áudio** a cada ~200 ms e compara os quadros de vídeo procurando **movimento só na região do berço** (máscara configurável na tela).
3. Som acima do limiar por ~0,5 s (choro sustenta; ruído curto não) **ou** movimento relevante → **evento**.
4. No evento: a tela **acende já no vídeo ao vivo com som**, com brilho noturno suave.
5. Sem novo evento por ~30 s (configurável), a tela apaga e volta a vigiar. Botões na tela: *falar com o bebê* (fase 1.1), *soneca do alerta por 5 min*, *brilho*, *Pan/Tilt* (via ONVIF, fase 1.1).

Isso reproduz o comportamento da TakTark, com limiares ajustáveis por nós — e funciona mesmo com a internet caída, porque é tudo rede local.

---

## 5. O que será feito — passo a passo de instalação

### Etapa 0 — Preparar o Galaxy A22 (pode fazer antes da câmera chegar)
1. Atualizar o sistema até o fim (`Configurações → Atualização de software`; ele vai até Android 13 / One UI 5.1).
2. Remover chip SIM e contas pessoais; ideal: restauração de fábrica. Ele vira aparelho dedicado.
3. `Configurações → Bateria → Proteção da bateria` → **Ligado** (limita a carga a 85% nesta versão).
4. Deixar o carregador original Samsung 15W ligado na **Tomada Kian**, sem capinha, em local ventilado.
5. Conferir a saúde da bateria (não pode estar estufada/esquentando). Se estiver ruim, trocar a bateria antes do uso 24h.

### Etapa 1 — Preparar a tomada Kian
1. Parear no app **Smart Life** (preferir ele ao Kian Smart: facilita a integração local depois). Rede 2,4 GHz. Se não piscar rápido, ligar/desligar 3 vezes.
2. Renomear para **"Tomada Telinha"**.
3. Configurar **estado ao religar = Ligado** e uma **programação diária de segurança** (ex.: ligar todo dia às 06h por 30 min) — plano B para o celular nunca ficar morto com a tomada desligada.

### Etapa 2 — Instalar a Mercusys MC210
1. Ligar a MC210 na **tomada comum** (nunca na tomada inteligente — ela não pode desligar), a 1,5–2,5 m do berço, fora do alcance do bebê.
2. App Mercusys no celular pessoal → adicionar a MC210 → conectar no Wi-Fi **2,4 GHz** de casa.
3. No roteador, **reservar um IP fixo** para a MC210 (DHCP reservation pelo MAC) — anotar esse IP.
4. No app Mercusys: câmera → Configurações do Dispositivo → **Configurações Avançadas → Conta da Câmera** → criar usuário e senha próprios (6–32 caracteres, senha forte, diferente da conta Mercusys). É isso que libera RTSP e ONVIF. Guias oficiais: https://www.mercusys.com.br/faq-1168/ e ficha https://www.mercusys.com.br/product/smart-camera/mc210/
5. Testar no computador/celular com VLC: `rtsp://USUARIO:SENHA@IP-DA-CAMERA:554/stream1` (principal, 2K) e `.../stream2` (leve, vigia). Viu os dois? Metade do caminho andou.
6. Testar o movimento fora do app: cliente ONVIF (ex.: iSpy/ONVIF Device Manager) no **IP:2020** com a Conta da Câmera → mover Pan/Tilt. Respondeu? Nosso app no A22 também vai comandar.
7. No app Mercusys, ativar a **Detecção de Choro de Bebê** (Detecção → Detecção de Som, sensibilidade média) e as notificações — é a camada reserva de alerta no celular pessoal. Desativar o rastreamento automático de movimento (a câmera deve ficar fixa na posição Berço).
8. Gravar as posições no Pan & Tilt do app: **Berço** (principal), Quarto e Porta. (Opcional) Inserir o microSD Endurance e ativar gravação por eventos.

### Etapa 3 — Nosso app no Galaxy A22 (o desenvolvimento)
1. Instalar o app da tela dos pais (Android/Kotlin): player RTSP (stream2 para vigia, stream1 ao acender), detector de áudio (nível RMS com limiar e histerese), detector de movimento por diferença de quadros com máscara do berço.
2. Serviço em primeiro plano permanente + tela cheia ao evento (`wake lock`/intenção de tela cheia), retorno automático ao repouso, brilho noturno.
3. Ajustes obrigatórios da Samsung: bateria do app em **Irrestrito**, app fora da economia de energia, início automático após reiniciar. Sem isso a One UI encerra o app de madrugada.
4. Módulo da bateria: ao chegar em 85% desliga a Tomada Telinha; aos 30%, religa. Na primeira versão, o controle da tomada pode ser pelo ecossistema Tuya/Smart Life; na versão definitiva, extraímos a **chave local (local key)** Tuya uma única vez e o app passa a comandar a tomada **direto pela rede local, sem nuvem**.
5. Testes de uma noite: ajustar limiar de som, sensibilidade de movimento e tempo de tela acesa até ficar confortável.

### Etapa 4 — Validação
- Internet desligada no roteador → o sistema continua vendo e alertando? (Deve continuar.)
- Luz do quarto apagada → visão noturna nítida no berço?
- Choro/movimento → tela acende em até ~2 s? Silêncio → apaga sozinha?
- Bateria do A22 ciclando entre 30% e 85% sem intervenção?

---

## 6. Segurança e cuidados

- **Senhas diferentes** para: Wi-Fi, conta Mercusys e Conta da Câmera (RTSP/ONVIF). Nunca reutilizar.
- RTSP/ONVIF só dentro da rede de casa. **Nunca** redirecionar porta 554/2020 para a internet.
- Celular-tela sem contas pessoais/bancárias, só com os apps do sistema.
- Bateria do A22: inspeção visual mensal (estufamento = trocar/aposentar). Carregador original, ventilação, longe de tecido/cama.
- A TakTark antiga segue como **reserva**: se Wi-Fi/internet cair à noite, ela continua funcionando de forma independente.
- Câmera fora do alcance do bebê, cabo de energia sem folga sobre o berço.

---

## 7. Planos para o futuro

### Fase 1.1 — Refinos (sem comprar servidor)
- Falar com o bebê pelo A22 (áudio de 2 vias) e Pan/Tilt da MC210 pelo nosso app (ONVIF porta 2020): setas (segura = gira, solta = para) e botões de posição Berço/Quarto/Porta. Durante o giro (e 2–3 s depois), o detector de movimento pausa para não disparar com a própria imagem se movendo.
- Controle 100% local da tomada Kian (chave local Tuya) e registro de eventos da noite (que horas acordou, por quanto tempo).
- Segundo celular/tablet como tela adicional (ex.: sala), assistindo ao mesmo stream.

### Fase 2 — Servidor central (quando quiser mais câmeras/segurança)
Adicionar **um** servidor pequeno ligado 24h ao lado do roteador. Ele assume o trabalho pesado e o A22 vira só uma das telas. Nada da Fase 1 se joga fora — a câmera e o app são os mesmos.

| Opção de servidor | Quando faz sentido | Referência |
|---|---|---|
| Raspberry Pi 4 (4 GB, kit com fonte oficial 5V/3A, microSD A2/SSD e case com dissipador) | 1–2 câmeras, só babá evoluída | https://www.raspberrypi.com/products/raspberry-pi-4-model-b/ |
| Mini PC Intel N100 16 GB/512 GB (ex.: Beelink Mini S12 Pro / EQ13) | **Recomendado p/ 4–8 câmeras** + segurança + casa conectada; ~6–10 W, silencioso, detecção de pessoas integrada (OpenVINO) | Buscar "Beelink Mini S12 Pro N100" / "Beelink EQ13 N100" |
| Mini PC corporativo usado (HP EliteDesk 800 G3/G4 Mini, Dell OptiPlex Micro, Lenovo ThinkCentre Tiny — i5 "T" 6ª geração+, 8–16 GB, SSD) | Melhor custo-benefício no Brasil (~R$ 750–1.600 recondicionado com garantia) | Buscar nesses modelos em lojas de recondicionados |
| **Evitar:** Celeron N5095/J4125/N3350, Atom, TV Box | Sem AVX2: as versões novas do Frigate não rodam a detecção; economia que trava o projeto | — |

Com o servidor, entram: **Frigate** (detecção de pessoas/movimento por câmera, gravação de eventos), **go2rtc** (vídeo ao vivo com <1 s de atraso para vários aparelhos), **Home Assistant** (periféricos da casa) e **MQTT** (os eventos que acendem telas e disparam avisos). Nessa fase, o aviso de choro/movimento pode chegar também ao **celular pessoal**, mesmo com o app fechado.

### Fase 3 — Casa conectada e segurança completa
- Mais câmeras **Mercusys MC210** (mesmo modelo em todos os ambientes = mesma configuração replicada) e, onde precisar, câmeras externas com RTSP/ONVIF — o app já nasce multi-câmeras (grade ao vivo).
- Rede preparada: servidor no cabo, Wi-Fi 2,4 GHz dedicado às câmeras (ponto de acesso próprio se passar de 3–4 câmeras) e, se o roteador permitir, rede separada (VLAN) para os dispositivos, com internet bloqueada para as câmeras.
- Periféricos só com protocolo aberto/local: **Matter, Zigbee ou compatível local com Home Assistant**. Para sensores a pilha (porta/janela, presença, temperatura do quarto do bebê), um **dongle Zigbee USB** no servidor (~R$ 150) — bateria dura anos e não congestiona o Wi-Fi.
- Gravação: eventos no SSD do servidor (gravar 24h contínuo consome ~21 GB/dia/câmera a 2 Mbps — por isso gravamos eventos, não tudo).
- Acesso de fora de casa (se um dia quiser): **somente via VPN** (ex.: Tailscale/WireGuard). Nunca expor câmera direto na internet.

### O que NÃO faremos
- Não vamos expor câmeras na internet nem pagar nuvem de fabricante para o básico.
- Não vamos comprar câmera/dispositivo "que só funciona no app da marca" sem RTSP/Matter — é o mesmo beco sem saída da TakTark BM812.

---

## 8. Modo viagem e adaptações (equipamentos já disponíveis)

A babá acompanha a família (casa dos avós, sítio, hotel). Como o sistema é Wi-Fi, a estratégia é **levar a nossa rede junto**, recriada pelo TL-WA850RE que já existe em casa.

### 8.1 Configuração única do TL-WA850RE (fazer em casa)

1. Conectar no Wi-Fi padrão dele (`TP-Link_Extender`) e entrar em `tplinkrepeater.net` ou no app Tether.
2. **Trocar o modo para Access Point** (ele reinicia).
3. Rede Wi-Fi dele com **exatamente o mesmo SSID e a mesma senha do Wi-Fi de casa**.
4. `Configurações → Rede → Servidor DHCP`: **Auto**. (Com roteador na rede ele desliga o DHCP dele e vira ponte; sozinho, ele distribui os endereços 192.168.0.100–199.)
5. Salvar e guardar no kit viagem. LED em modo noturno, se ele for ficar em quarto de dormir.

### 8.2 Os dois cenários de viagem (mesma configuração)

| Cenário | Ligação | Resultado |
|---|---|---|
| **Sem internet** (só tomada) | WA850RE na tomada, sem cabo | Rede "de casa" isolada: MC210 + A22 se enxergam; vídeo, som/movimento, tela acende, Pan/Tilt — **tudo local**. Só não funciona o push da Mercusys no celular pessoal (usa nuvem) |
| **Com internet do local** | Cabo do roteador do local → porta Ethernet do WA850RE, **antes** de ligá-lo na tomada; depois religar a MC210 | Além do monitoramento local, há internet (push da Mercusys e app funcionam). Nesse modo a câmera fica na rede do local: usar só em redes de confiança (família). Em rede estranha, preferir o cenário sem cabo |

Por causa das viagens, o nosso app **não depende de IP fixo**: ao abrir, ele localiza a MC210 na rede (descoberta ONVIF/identificador) e reconecta onde ela estiver — em casa ou viajando.

### 8.3 Teste de validação (fazer em casa antes da primeira viagem)

1. Desligar o Wi-Fi do roteador principal.
2. Ligar WA850RE (sem cabo), MC210 e A22 → o stream tem que abrir (cenário sem internet ✓).
3. Repetir com um cabo do roteador principal no WA850RE (ligar o cabo antes dele) e religar a MC210 → stream + internet (cenário com internet ✓).

### 8.4 Kit viagem (guardar junto, numa necessaire)

Checklist: ☐ MC210 + fonte 9V ☐ Galaxy A22 + carregador Samsung 15W ☐ Tomada Kian (a do A22) ☐ TL-WA850RE ☐ cabo de rede curto (1–2 m) ☐ suporte/garra da câmera ☐ microSD já na câmera.

**Estojo recomendado:** organizador de eletrônicos **semi-rígido/acolchoado com divisórias removíveis**, interno útil de pelo menos **~27 × 20 × 9 cm** (a MC210 deitada ocupa ~11 × 8 × 8 cm; o A22 vai no bolso plano). Opções avaliadas em 25/12/2026:
- Organizador Roccamare 25 × 19 × 10 cm, divisórias de espuma (~R$ 32,99, Amazon — 4,6★/698 avaliações): https://www.amazon.com.br/dp/B0C5GMKNN3 — **só o kit Mercusys**; com a TakTark junto, usar bolsa de câmera ≥ 33 × 24 × 12 cm internos ou um segundo estojo
- Estojo rígido EVA Elonbo 23,3 × 15 × 6,6 cm (~R$ 118, Amazon) — **só para cabos/carregadores** (raso demais para a MC210): https://www.amazon.com.br/dp/B09Y13TTQ1

Regra: MC210 sempre em nicho acolchoado próprio, lente sem nada encostando; WA850RE e tomadas longe da lente; nada solto batendo.

### 8.5 Adaptações oficiais com o que já existe

1. **WA850RE em casa (perfil Repetidor):** fora de viagem, ele pode ficar em modo Repetidor estendendo o Wi-Fi de casa para o quarto do bebê, se o sinal da MC210 ficar fraco. (Trocar de perfil é um ajuste no Tether; os dois perfis ficam anotados: Casa = Repetidor da rede de casa / Viagem = Access Point SSID de casa + DHCP Auto.)
2. **Kian nº 2 — religamento remoto:** na MC210 ou no roteador, só para desligar/religar em caso de travamento, **com programação de religar sozinha** (nunca ficar desligada por esquecimento). Também pode comandar luz noturna/umidificador em rotina no Smart Life.
3. **Hotspot reserva:** se o WA850RE for esquecido/falhar, o A22 ou o celular pessoal abre hotspot com o mesmo SSID/senha de casa e a MC210 se conecta nele (plano B; alguns celulares isolam os aparelhos no hotspot, por isso o WA850RE é o oficial).
4. **TakTark como reserva oficial:** telinha dela na sala/cozinha em casa (sistema independente de Wi-Fi) e, em viagens sem tomada/estrutura perto do berço, ela assume sozinha por rádio.

---

## 9. Resumo de custos

| Fase | Itens | Estimativa |
|---|---|---|
| **Fase 1 (agora)** | Mercusys MC210 (já comprada) + opcionais microSD Endurance e suporte | **R$ 105–475** |
| Fase 1.1 | Só desenvolvimento/ajustes | R$ 0 |
| Fase 2 (futuro, opcional) | Servidor Pi 4 (kit) **ou** mini PC N100/usado corporativo | ~R$ 600–2.000 conforme a escolha |
| Fase 3 (futuro, opcional) | Cada câmera extra MC210 + sensores conforme a necessidade | Por item |

---

## 10. Fontes

- Mercusys MC210 — Mercado Livre (loja oficial TP-Link): https://www.mercadolivre.com.br/mercusys-mc210-camera-seguranca-wifi-2k-3mp-360-por-tp-link/p/MLB65352564
- Mercusys MC210 — Amazon Brasil: https://www.amazon.com.br/dp/B0FLF4464M
- Mercusys MC210 — ficha oficial (RTSP/ONVIF): https://www.mercusys.com.br/product/smart-camera/mc210/
- Tapo C200 — Amazon Brasil: https://www.amazon.com.br/TP-Link-Tapo-C200-Movimentos-Armazenamento/dp/B0D4ZKZLMQ
- Tapo C210 — Amazon Brasil: https://www.amazon.com.br/C%C3%A2mera-Seguran%C3%A7a-TP-Link-Tapo-Resolu%C3%A7%C3%A3o/dp/B095CLQ1PT
- Tapo C210 — KaBuM!: https://www.kabum.com.br/produto/376871/camera-ip-tp-link-c210-wifi-3mp-full-hd-monitoramento-360-
- Tapo C100 — Amazon Brasil: https://www.amazon.com.br/dp/B083V41T6M
- Como ver a Tapo via RTSP/ONVIF (TP-Link Brasil): https://www.tp-link.com/br/support/faq/2680/
- Conta da Câmera Tapo: https://www.tapo.com/br/faqs/tapo-camera-account-how-to-create-change-or-delete-it
- SanDisk High Endurance 64 GB — Amazon: https://www.amazon.com.br/dp/B07P3D6Y5B
- Linha Kian Smart Trend (app Kian Smart / Tuya Smart): https://kian.com.br/blog/aprenda-a-usar-a-lampada-inteligente-da-kian
- TP-Link TL-WA850RE (modos Repetidor/Access Point, DHCP): https://www.tp-link.com/br/home-networking/range-extender/tl-wa850re/
- Mercusys MC210 via RTSP/ONVIF (FAQ oficial): https://www.mercusys.com.br/faq-1168/
- Mercusys — detecção de som/choro (FAQ oficial): https://www.mercusys.com.br/faq-1146/
- Organizador Roccamare 25 × 19 × 10 cm (Amazon): https://www.amazon.com.br/dp/B0C5GMKNN3
- Raspberry Pi 4 Model B: https://www.raspberrypi.com/products/raspberry-pi-4-model-b/
- TakTark BM812 (manual, rádio 2,4 GHz sem Wi-Fi): https://manuals.plus/taktark/bm812-baby-monitor-manual

---

## 11. Telas do app (aprovadas em 26/12/2026)

**6 telas essenciais + 2 estados.** Especificação completa em [`telas-do-app.md`](telas-do-app.md); protótipo visual navegável: https://cursor.com/canvas/store-78ec7032-4db8-4c4f-ab2b-ea09b6dbf42c/85aefb2b-127b-48c4-827a-fd8063c4ffe8

| # | Tela/estado | Função em uma linha |
|---|---|---|
| 1 | Ao Vivo (home) | Vídeo limpo em tela inteira; botão Menu flutuante abre folha inferior (falar, joystick PTZ, brilho, soneca, atalhos) |
| 2 | Configurar Câmera | Descoberta ONVIF sem IP fixo (casa/viagem), Conta da Câmera, teste antes de salvar |
| 3 | Vigia | Limiar de som, sensibilidade de movimento, tempo de tela acesa (30 s) |
| 4 | Máscara do Berço | Retângulo do berço sobre a imagem; só movimento ali acende a tela |
| 5 | Bateria e Tomada | Ciclo 30%–85% na Kian, segurança diária 06h, comando manual |
| 6 | Ajustes e Diagnóstico | Checklist One UI, fps/atraso/Wi-Fi, reconectar sem fechar o app |
| E1 | Estado Repouso | Tela apagada vigiando; toque mostra painel escuro de status |
| E2 | Estado Alerta | Acende sozinha no evento, com motivo e Ouvir/Falar/Silenciar 5 min |

Adiadas: Eventos da noite (Fase 1.1), Gravações (Fase 2), grade multi-câmeras (Fase 3).

*Documento gerado em 25/12/2026, atualizado em 26/12/2026. Preços e estoque variam — confirme nos links antes de comprar.*
