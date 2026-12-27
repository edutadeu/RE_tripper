@AGENTS.md
@ANDAMENTO.md

# RE Tripper: diretrizes desta versão

Versão própria do [Cruizer](https://github.com/nxs-neo/Cruizer), app Android que envia
navegação curva a curva ao Tripper Pod das motos Royal Enfield. A moto de teste é uma
Shotgun 650. Objetivo principal: acrescentar avisos de radares fixos ("pardais").

O `AGENTS.md` importado acima é do projeto original e continua valendo para a parte técnica.
Não o edite, para facilitar receber atualizações. Onde ele divergir deste arquivo, vale este.

## Continuidade entre sessões (regra mais importante)

O trabalho pode alternar entre o app do Claude e o VS Code, sempre nesta mesma pasta.

- **Ao começar:** leia o `ANDAMENTO.md` e rode `git status` e `git log --oneline -5`. Se
  houver alteração não salva que o andamento não explica, pergunte antes de mexer nela.
- **Ao terminar cada etapa, ou antes de parar:** atualize o `ANDAMENTO.md` (o que foi feito,
  o que falta, o próximo passo exato, decisões novas) no mesmo commit do trabalho.
- Registre só o que foi verificado. Separe "feito", "testado na nuvem", "testado no celular"
  e "testado na moto".

## Como se comunicar

- Português do Brasil, passo a passo e sem jargão. Se um termo técnico for inevitável,
  explique em uma frase.
- Faça o que puder. Quando depender do dono do projeto, diga exatamente onde clicar.
- Uma etapa por vez, avançando só depois do ok dele.
- Antes de mudança grande, explique o que muda e por quê.

## Regras técnicas desta versão

- Não instalar o Android Studio nem o SDK do Android neste computador. Testes e APK são
  feitos no GitHub Actions. Os comandos `./gradlew` e `adb` do `AGENTS.md` não se aplicam aqui.
- O remoto `upstream` é o projeto original, só para receber atualizações. O `origin` é o fork.
  Nunca enviar nada ao original sem pedido expresso.
- Não alterar as mensagens enviadas ao Pod sem consultar `docs/PROTOCOL.md`.
- Não afirmar que algo funciona no Pod sem teste real na moto.
- Mudar o identificador do app (`applicationId`), mas manter `namespace` e os pacotes
  `site.casiopea.cruizer` do código, para não dificultar as atualizações.

## Segurança e licença

- O repositório é público. Nunca gravar nele senha, chave de assinatura, endereço, trajetos
  ou outros dados pessoais. A chave fica nos Secrets do GitHub, com cópia de segurança fora daqui.
- O app não deve exigir toque no celular durante a pilotagem.
- O app não envia a localização a nenhum servidor.
- Manter a licença GPL-3.0, os créditos originais e, quando usado, o crédito ao OpenStreetMap.
