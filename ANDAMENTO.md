# Andamento

Atualizado em 26/12/2026. Atualize este arquivo sempre que terminar uma etapa ou parar.

## Próximo passo

Etapa 2: criar a receita do GitHub Actions que testa e gera o APK a cada envio. Antes, confirmar
que o Actions está ligado no fork (o GitHub costuma desligá-lo em cópias; aba "Actions" do site).

## Etapas

### 1. Preparar o projeto (concluída)
- [x] Código original baixado nesta pasta (versão 1.0.2, commit `07263ca`)
- [x] Projeto original configurado como `upstream`, com envio bloqueado
- [x] Diretrizes e andamento escritos
- [x] Fork criado no GitHub: https://github.com/gabrieland2-ops/Cruizer
- [x] Fork ligado como `origin` e primeiro commit enviado

### 2. Gerar o app na nuvem
- [ ] Receita separada no GitHub Actions: testes e APK a cada envio, sem publicar versão
- [ ] Chave de assinatura fixa nos Secrets, com cópia de segurança
- [ ] Identificador e nome próprios, para conviver com o Cruizer original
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

- O fork se chama `Cruizer` no GitHub e a pasta local se chama `RE_tripper`. É o mesmo projeto.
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
