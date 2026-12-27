# Andamento

Atualizado em 26/12/2026. Atualize este arquivo sempre que terminar uma etapa ou parar.

## Próximo passo

O dono do projeto baixa o APK, instala e abre no celular (Android 12 ou mais novo):
https://github.com/gabrieland2-ops/RE_tripper/actions/runs/52032196421 (seção "Artifacts").
Confirmando que abriu, a etapa 2 termina. Como a moto ainda não chegou, seguir com o plano da
etapa 4 (pardais), que precisa de aprovação antes de programar.

## Etapas

### 1. Preparar o projeto (concluída)
- [x] Código original baixado nesta pasta (versão 1.0.2, commit `07263ca`)
- [x] Projeto original configurado como `upstream`, com envio bloqueado
- [x] Diretrizes e andamento escritos
- [x] Fork criado no GitHub: https://github.com/gabrieland2-ops/RE_tripper
- [x] Fork ligado como `origin` e primeiro commit enviado

### 2. Gerar o app na nuvem
- [x] Receita `.github/workflows/apk.yml`: testes e APK assinado passaram na nuvem
- [x] Chave de assinatura criada, guardada fora do repositório
- [x] Actions ligado e Secrets cadastrados pelo dono do projeto
- [ ] Cópia de segurança da chave feita pelo dono do projeto
- [x] Nome "RE Tripper" e identificador próprio: compilados na nuvem, ainda não vistos no celular
- [ ] APK instalado e aberto no celular (Android 12 ou mais novo)

### 3. Testar na moto (a moto ainda não chegou)
- [ ] Roteiro de teste com a moto parada
- [ ] Cruizer original testado: conexão, PIN, setas, distância, reconexão
- [ ] Nossa versão testada da mesma forma

### 4. Aviso de pardais
- [ ] Plano apresentado e aprovado
- [ ] Cobertura de radares do OpenStreetMap medida na região (perguntar qual é)
- [ ] Detecção por GPS, distância e sentido, com testes automáticos
- [ ] Modo de simulação sem a moto
- [ ] Aviso no Pod e reforço por som ou voz no celular

## Decisões

- O fork foi renomeado de `Cruizer` para `RE_tripper`, igual à pasta local.
- Identificador do app: `io.github.gabrieland2ops.retripper`. Não mudar mais, senão o Android o trata como outro app.
- A receita da nuvem numera cada APK sozinha. Não é preciso aumentar `versionCode` à mão.
- Não usar o `release.yml` do projeto original: ele publica versão oficial.
- Compilar na nuvem, sem o SDK do Android no computador.
- Partir do Cruizer em vez de criar um app do zero.
- Radares: começar pelo OpenStreetMap. Outras bases, só se a licença permitir.

## O que já se sabe

- O protocolo documentado do Pod não prevê texto livre nem ícone de radar. O aviso terá de
  combinar ícones existentes e distância, sem parecer uma curva.
- O projeto wazetripper (https://github.com/jnsdias/wazetripper) fez um experimento com radar.
  Falta estudá-lo.
- `.github/workflows/release.yml` já compila, mas publica versão oficial e, sem chave de
  assinatura, gera um APK que o Android não instala.
- Busca no código: nada encontrado que dependa do `applicationId` atual.
- Compatibilidade com a Shotgun 650 ainda não confirmada.
