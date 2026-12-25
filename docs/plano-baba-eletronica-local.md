# Babá Eletrônica Local — Plano do Projeto

**Sistema próprio de babá eletrônica, só na rede de casa (Wi-Fi local, sem depender de nuvem)**
Versão 1.0 — 25 de dezembro de 2026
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
| Servidor (Pi 4 / mini PC N100) | — | **Não faz parte desta fase.** Só entra na expansão (várias câmeras) | ⏳ Futuro |

---

## 3. Lista de compras — Fase 1 (a única compra necessária)

### 3.1 Essencial

| # | Item | Por que esse modelo | Preço ref. (25/12/2026) | Links |
|---|---|---|---|---|
| 1 | **Câmera TP-Link Tapo C210** | Pan/Tilt 360°/114°, resolução 2K (3MP), visão noturna IR até 9 m, microfone + alto-falante (2 vias), detecção de movimento/pessoa/choro, Wi-Fi 2,4 GHz e o essencial: **protocolo RTSP/ONVIF aberto**, que permite o nosso app receber o vídeo na rede local sem depender da nuvem da TP-Link | Amazon: R$ 264,42 (R$ 251,20 no Pix, vendido pela Amazon) · Kabum: a partir de R$ 309 | [Amazon Brasil](https://www.amazon.com.br/C%C3%A2mera-Seguran%C3%A7a-TP-Link-Tapo-Resolu%C3%A7%C3%A3o/dp/B095CLQ1PT) · [KaBuM! cód. 376871](https://www.kabum.com.br/produto/376871/camera-ip-tp-link-c210-wifi-3mp-full-hd-monitoramento-360-) |

**Antes de pagar, conferir no anúncio:** modelo exatamente **Tapo C210** (não C200 se a diferença for pequena, o C210 é 2K); vendido/enviado por loja confiável (Amazon ou loja oficial TP-Link); Wi-Fi **2,4 GHz** (ela não usa 5 GHz); fonte incluída na caixa.

### 3.2 Opcional (melhora, não bloqueia o projeto)

| # | Item | Para quê | Preço ref. | Link |
|---|---|---|---|---|
| 2 | **Cartão microSD 64 GB linha Endurance** (SanDisk High Endurance / Max Endurance ou Samsung PRO Endurance) | Gravar na própria câmera mesmo se o Wi-Fi cair; cartão comum estraga rápido gravando 24h — tem que ser linha *Endurance* | A partir de ~R$ 120–250 conforme marca/loja | [SanDisk High Endurance 64 GB — Amazon](https://www.amazon.com.br/dp/B07P3D6Y5B) |
| 3 | **Suporte de mesa articulado para celular** | Deixar o Galaxy A22 firme e inclinado ao lado da cama, sem apoiar em livros | ~R$ 30–60 | [Buscar na Amazon](https://www.amazon.com.br/s?k=suporte+de+mesa+articulado+para+celular) |

### 3.3 Total estimado da Fase 1

- **Só o essencial: ~R$ 251–310** (câmera)
- **Com opcionais: ~R$ 400–620**

Nenhum outro gasto: celular-tela, tomadas, carregador e a TakTark já existem. Sem mensalidade.

---

## 4. Arquitetura do sistema (Fase 1, sem servidor)

```text
QUARTO DO BEBÊ                          QUARTO DOS PAIS
┌──────────────────┐   Wi-Fi 2,4 GHz   ┌──────────────────────────────┐
│  Tapo C210       │ ────────────────► │  Galaxy A22 (SM-A225M)       │
│  - vídeo 2K      │   RTSP local       │  NOSSO APP (tela dos pais):  │
│  - microfone     │   stream2: vigia   │  - vigia stream leve (360p)  │
│  - alto-falante  │   stream1: ao vivo │  - detecta SOM (volume)      │
│  - infravermelho │                    │  - detecta MOVIMENTO (berço) │
│  - microSD local │                    │  - evento? ACENDE a tela     │
└──────────────────┘                    │    com vídeo 1080p + som     │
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
App Tapo (celular pessoal) = configuração inicial e acesso manual eventual.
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

### Etapa 2 — Instalar a câmera Tapo C210
1. Ligar a câmera na **tomada comum** (nunca na tomada inteligente — ela não pode desligar), a 1,5–2,5 m do berço, fora do alcance do bebê.
2. App Tapo no celular pessoal → adicionar a C210 → conectar no Wi-Fi **2,4 GHz** de casa.
3. No roteador, **reservar um IP fixo** para a câmera (DHCP reservation pelo MAC) — anotar esse IP.
4. No app Tapo: câmera → Configurações → **Configurações Avançadas → Conta da Câmera** → criar usuário e senha próprios (6–32 caracteres, senha forte, diferente da conta Tapo). É isso que libera o RTSP. Referência oficial: https://www.tp-link.com/br/support/faq/2680/
5. Testar no computador/celular com VLC: `rtsp://USUARIO:SENHA@IP-DA-CAMERA:554/stream1` (imagem principal) e `.../stream2` (stream leve). Viu os dois? A base está pronta.
6. (Opcional) Inserir o microSD Endurance e ativar gravação por eventos na câmera.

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

- **Senhas diferentes** para: Wi-Fi, conta Tapo e Conta da Câmera (RTSP). Nunca reutilizar.
- RTSP/ONVIF só dentro da rede de casa. **Nunca** redirecionar porta 554/2020 para a internet.
- Celular-tela sem contas pessoais/bancárias, só com os apps do sistema.
- Bateria do A22: inspeção visual mensal (estufamento = trocar/aposentar). Carregador original, ventilação, longe de tecido/cama.
- A TakTark antiga segue como **reserva**: se Wi-Fi/internet cair à noite, ela continua funcionando de forma independente.
- Câmera fora do alcance do bebê, cabo de energia sem folga sobre o berço.

---

## 7. Planos para o futuro

### Fase 1.1 — Refinos (sem comprar servidor)
- Falar com o bebê pelo A22 (áudio de 2 vias) e Pan/Tilt da C210 pelo nosso app (ONVIF).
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
- Mais câmeras **Tapo com RTSP/ONVIF** (internas C210; externas da linha Tapo com fio), cada uma cadastrada na configuração — o app já nasce multi-câmeras (grade ao vivo).
- Rede preparada: servidor no cabo, Wi-Fi 2,4 GHz dedicado às câmeras (ponto de acesso próprio se passar de 3–4 câmeras) e, se o roteador permitir, rede separada (VLAN) para os dispositivos, com internet bloqueada para as câmeras.
- Periféricos só com protocolo aberto/local: **Matter, Zigbee ou compatível local com Home Assistant**. Para sensores a pilha (porta/janela, presença, temperatura do quarto do bebê), um **dongle Zigbee USB** no servidor (~R$ 150) — bateria dura anos e não congestiona o Wi-Fi.
- Gravação: eventos no SSD do servidor (gravar 24h contínuo consome ~21 GB/dia/câmera a 2 Mbps — por isso gravamos eventos, não tudo).
- Acesso de fora de casa (se um dia quiser): **somente via VPN** (ex.: Tailscale/WireGuard). Nunca expor câmera direto na internet.

### O que NÃO faremos
- Não vamos expor câmeras na internet nem pagar nuvem de fabricante para o básico.
- Não vamos comprar câmera/dispositivo "que só funciona no app da marca" sem RTSP/Matter — é o mesmo beco sem saída da TakTark BM812.

---

## 8. Resumo de custos

| Fase | Itens | Estimativa |
|---|---|---|
| **Fase 1 (agora)** | Tapo C210 (+ opcionais microSD Endurance e suporte) | **R$ 251–620** |
| Fase 1.1 | Só desenvolvimento/ajustes | R$ 0 |
| Fase 2 (futuro, opcional) | Servidor Pi 4 (kit) **ou** mini PC N100/usado corporativo | ~R$ 600–2.000 conforme a escolha |
| Fase 3 (futuro, opcional) | Cada câmera extra Tapo + sensores conforme a necessidade | Por item |

---

## 9. Fontes

- Tapo C210 — Amazon Brasil: https://www.amazon.com.br/C%C3%A2mera-Seguran%C3%A7a-TP-Link-Tapo-Resolu%C3%A7%C3%A3o/dp/B095CLQ1PT
- Tapo C210 — KaBuM!: https://www.kabum.com.br/produto/376871/camera-ip-tp-link-c210-wifi-3mp-full-hd-monitoramento-360-
- Como ver a Tapo via RTSP/ONVIF (TP-Link Brasil): https://www.tp-link.com/br/support/faq/2680/
- Conta da Câmera Tapo: https://www.tapo.com/br/faqs/tapo-camera-account-how-to-create-change-or-delete-it
- SanDisk High Endurance 64 GB — Amazon: https://www.amazon.com.br/dp/B07P3D6Y5B
- Linha Kian Smart Trend (app Kian Smart / Tuya Smart): https://kian.com.br/blog/aprenda-a-usar-a-lampada-inteligente-da-kian
- Raspberry Pi 4 Model B: https://www.raspberrypi.com/products/raspberry-pi-4-model-b/
- TakTark BM812 (manual, rádio 2,4 GHz sem Wi-Fi): https://manuals.plus/taktark/bm812-baby-monitor-manual

*Documento gerado em 25/12/2026. Preços e estoque variam — confirme nos links antes de comprar.*
