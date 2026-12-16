# Horizonte Navigator — Fase C: contexto meteorológico no HUD

Data: 16/12/2026
Branch: `development/phase-c-context-weather`
Base: `prototype/google-maps-host-phase-b`

## Objetivo desta entrega

Começar a transformar o HUD periférico em um painel contextual, mantendo o Google Maps como navegador principal e sem ler/automatizar sua interface.

## Implementado no código

- O serviço HUD usa a localização GPS atual do Android como coordenada de consulta.
- O módulo `WeatherClient` consulta o endpoint público `https://api.open-meteo.com/v1/forecast` com condições atuais: temperatura, precipitação, código meteorológico, velocidade do vento e rajadas.
- O HUD exibe resumo do tempo, precipitação e intervalo, vento/rajadas, indicação de atenção baseada nos valores retornados, fonte e horário de validade retornado pela API.
- A consulta é executada em thread separada, com timeouts de conexão/leitura.
- Atualização limitada a uma consulta a cada 15 minutos, ou quando a posição se desloca pelo menos 1,5 km desde a última consulta, para reduzir consumo de rede/bateria.
- O resultado é entregue à interface pela thread principal.
- A atribuição Open-Meteo aparece no HUD.
- Versão de desenvolvimento: `0.5.0-dev`, versionCode 17, applicationIdSuffix `.test10`.

## Interpretação e limites

- Open-Meteo combina saídas de modelos meteorológicos. A condição atual é baseada em dados modelados, não necessariamente em uma estação física instalada exatamente na coordenada do usuário.
- O endpoint documenta condições atuais e intervalo de agregação; a resposta traz o horário de validade. A interface identifica a origem como modelo Open-Meteo.
- As mensagens de atenção são regras simples sobre o dado meteorológico recebido; não são alertas oficiais da Defesa Civil, COR ou Alerta Rio.
- A consulta depende de internet e de permissão de localização já concedida ao Horizonte.
- Nenhum dado de destino, ETA, manobra ou trânsito interno do Google Maps é lido.
- Nenhuma ocorrência criminal, acidente, alagamento ou interdição está sendo anunciada como evento ao vivo nesta versão.

## Fontes

- Documentação Open-Meteo: https://open-meteo.com/en/docs
- Especificação OpenAPI: https://github.com/open-meteo/open-meteo/blob/main/openapi/forecast.yml
- Android — serviços em primeiro plano: https://developer.android.com/develop/background-work/services
- Android — permissões de localização: https://developer.android.com/develop/sensors-and-location/location/permissions

## Testes necessários

### Automatizados / CI
- Compilar APK debug.
- Verificar assinatura e metadados do pacote.
- Confirmar ausência de Accessibility Service.
- Verificar integridade do APK.

### Aparelho Android 11
1. Instalar APK de teste 0.5.0-dev.
2. Ativar HUD e permitir localização precisa e sobreposição.
3. Aguardar posição GPS válida.
4. Confirmar que o bloco CLIMA deixa o estado de consulta e apresenta valores, fonte e horário.
5. Desligar a internet e confirmar mensagem de indisponibilidade sem travamento.
6. Reativar internet e aguardar nova consulta; forçar deslocamento superior a 1,5 km ou aguardar o ciclo de 15 min para validar atualização.
7. Confirmar que arraste e fechamento do HUD continuam funcionando e que Google Maps segue utilizável.

## Próximas integrações — ainda não implementadas

- Dados históricos de segurança do ISP: baixar e validar recursos CSV, dicionário, geografia de agregação, período coberto e licença; mostrar somente agregados históricos por área/período, nunca como ocorrências em tempo real.
- Alertas municipais oficiais de chuva/interdições: identificar endpoint aberto e autorizado com coordenadas, horário e periodicidade; sem endpoint comprovado, manter o aplicativo/portal COR como referência externa.
- Mapa de risco e alertas próximos: somente após validar a geografia, atualidade e licença de cada conjunto.
- Modo compacto/minimizado do HUD.
- Medição de consumo e estabilidade em uso prolongado.

## Resultado da compilação automatizada

- Workflow run 97: https://github.com/maurolima29-cyber/Horizonte-Navigator/actions/runs/49926721460
- Commit compilado: `7d910c7a013290f282724f9ccba22ebad56f6616`
- Build Android: sucesso.
- Verificação de assinatura v1/v2: sucesso.
- Metadados confirmados pelo aapt: package `br.com.projetohorizonte.navigator.test10`, versionCode 17, versionName `0.5.0-dev`, minSdk 23, targetSdk 30.
- Verificação de ausência de Accessibility Service: sucesso.
- Artefato: `HorizonteNavigator-development-validation`, artifact ID `17058806885`.
- SHA-256 do APK extraído: `86e4af929a4a814cb668392c362c617d8997d15228fe43bc2dc385d96d95a4dd`.

Houve tentativas de CI que falharam porque Maven Central respondeu HTTP 429 ao baixar MapLibre; a execução 97 foi concluída com sucesso. Foi acrescentado um espelho GCS de Maven Central como rota alternativa e verificações estáticas da integração contextual no workflow. A execução 100, já com o espelho GCS e a verificação estática específica da integração meteorológica, também concluiu com sucesso:
- Workflow run 100: https://github.com/maurolima29-cyber/Horizonte-Navigator/actions/runs/49926902746
- Commit compilado: `74fdf1473df9cf5136769d6f12275f583afcfe6f`
- Verificação contextual (WeatherClient ligado ao HUD, limitação de atualização, retorno à thread principal, endpoint e permissão INTERNET): sucesso.
- Verificações de assinatura, metadados, ausência de Accessibility Service e integridade do APK: sucesso.
- Artefato mais recente: ID `17059255032`.
- SHA-256 do APK: `1ae6a33541bb7473524020edca2a66f1634cdce144103d0dbd2b14371850aba8`.

**Estado:** implementação meteorológica compilada e aprovada nas verificações automatizadas da execução 97. Ainda não validada em aparelho Android 11; o teste real de rede, GPS, apresentação no HUD e continuidade do Maps permanece pendente.
