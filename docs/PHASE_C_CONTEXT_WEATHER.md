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

**Estado:** implementação de consulta meteorológica contextual concluída no código e aguardando CI e teste físico Android 11. Não declarar recurso validado até executar os testes.
