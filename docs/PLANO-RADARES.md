# Plano: aviso de pardais

Situação: **aprovado em 26/12/2026.** O item 1 da ordem de execução está programado, mas o app
ainda não o usa: isso começa no item 2.

## O que o usuário vai perceber

Ao se aproximar de um radar fixo, o celular fala "Radar a 300 metros, limite 60" (no fone ou
intercomunicador, se houver) e, com rota ativa, o Pod mostra um pequeno pino com a distância.
Passou do radar, tudo volta ao normal. Não é preciso tocar em nada.

## 1. Dados

- Fonte: OpenStreetMap, `highway=speed_camera`. Medição de 26/12/2026 no Brasil: 10.323
  radares, 8.875 com limite de velocidade (86%), 2.013 com sentido informado (19%; só 714, ou 7%, em graus ou
  ponto cardeal, que é o que o app consegue usar), 3.435
  editados pela última vez em 2026 (33%).
- Por estado: SP 3.106, MG 1.330, PR 991, RJ 824, RS 623, SC 580, CE 564, GO 353, BA 331,
  PE 275, DF 273, ES 176, MT 127, PB 122, SE 113, MA 112, MS 100, RN 73, PA 71, AL 42, PI 41,
  TO 37, RO 27, RR 21, AM 11, AC 0, AP 0.
- Isso mede quantos estão cadastrados, não quantos existem. Falta comparar com radares conhecidos.
- A lista vai dentro do app (`app/src/main/assets/radares-br.csv`, 10.310 radares sem repetições).
  Para renová-la: `node tools/atualizar-radares.mjs` e gerar nova versão. O app continua **sem permissão de
  internet**, o que garante que a localização não sai do celular.
- Complemento a verificar: "Dados dos Radares" da ANTT (rodovias federais concedidas, licença
  Creative Commons Atribuição). O portal estava inacessível em 26/12/2026; falta confirmar se
  há coordenadas. Maparadar: termos de uso não encontrados, portanto não usar por ora.
- Crédito obrigatório no app: "© colaboradores do OpenStreetMap" (licença ODbL).

## 2. Detecção

- A cada leitura do GPS (1 por segundo), procurar radares próximos.
- Avisar só se o radar estiver à frente (diferença de rumo de até 25 graus) e perto da linha de
  deslocamento: até 30 m para o lado, mais 15% da distância. A folga evita perder radares em
  curvas suaves. Ruas paralelas muito próximas ainda podem gerar aviso falso.
- Exigir duas leituras seguidas, para não avisar no meio de uma conversão.
- Quando houver sentido cadastrado, usá-lo apenas para descartar vias transversais, porque o
  significado do campo varia entre os colaboradores.
- Distância do aviso conforme a velocidade: cerca de 15 segundos antes, entre 200 e 500 m.
- Um aviso por radar em cada passagem. Sem aviso com a moto parada, pois o rumo do GPS não é confiável.
- Os valores acima são pontos de partida, a ajustar com simulação e uso real.

## 3. Tela do Pod

- Método "Compatible" do wazetripper: ícone pequeno `[7] = 0x3C` (um pino) e distância do radar
  na linha de baixo `[11-13]`. O projeto declara o ícone verificado em um Pod de Meteor 350.
- A seta principal da rota nunca muda. A linha de baixo (chegada ou distância total) dá lugar à
  distância do radar por alguns segundos.
- A menos de 100 m de uma curva, a curva tem prioridade e o radar é avisado só por voz.
- Hoje `navFrame` só envia o ícone pequeno perto da manobra. Será preciso abrir exceção para o radar.
- **Sem rota ativa: só voz na primeira versão.** Ao sair de qualquer tela, o Pod derruba a conexão
  por alguns segundos antes de voltar ao relógio. Avaliar na moto antes de usar a tela nesse caso.

## 4. Voz

- Voz do próprio Android, em português, sem internet. Baixa a música durante a fala.
- Se o limite não estiver cadastrado: "Radar a 300 metros".

## 5. Ajustes no app

- Ligar ou desligar avisos de radar, voz e pino no Pod, separadamente.
- O GPS hoje só funciona com rota ativa. Com o aviso ligado, funcionará durante toda a conexão
  com o Pod, o que gasta mais bateria.

## Ordem de execução

1. Lista de radares e detecção, com testes automáticos. (sem moto)
2. Voz e tela de simulação: escolher um radar e "passar" por ele a certa velocidade. (sem moto)
3. Pino no Pod, com testes automáticos da mensagem enviada. (sem moto, até confirmar na tela real)
4. Teste parado e depois em trajeto conhecido. (com a moto)

## Limites conhecidos

- Não cobre radares móveis nem os que ninguém cadastrou. Silêncio não significa ausência de radar.
- Pode avisar radar da pista contrária, porque 93% não têm sentido aproveitável.
- O limite falado pode estar desatualizado. Vale sempre a placa.
- O pino foi visto em Meteor 350, não em Shotgun 650.
