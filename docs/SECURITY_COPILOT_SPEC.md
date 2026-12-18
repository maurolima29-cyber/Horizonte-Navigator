# Horizonte — Copiloto de Segurança

Status: fundação técnica em desenvolvimento  
Branch: `development/security-copilot-foundation`  
Base: `development/maps-share-horizonte-context` (referência 0.4.9-dev)

## Objetivo do produto

Quando o usuário escolhe uma rota e inicia a navegação, o Horizonte deve acompanhar o trajeto e apresentar informações de segurança úteis ao longo do deslocamento. A função é preventiva: informar com antecedência, sem alarmismo e sem afirmar que uma região é segura apenas porque não há registros disponíveis.

## Requisitos funcionais

1. Analisar o corredor geográfico da rota selecionada.
2. Apresentar contagens separadas de furtos, roubos, assaltos/violência, furtos de veículos e acidentes, conforme as categorias realmente fornecidas por cada fonte.
3. Distinguir:
   - estatísticas históricas consolidadas;
   - registros oficiais recentes;
   - alertas operacionais em tempo real, somente quando existir feed oficial com atualização e localização verificáveis.
4. Informar fonte, período coberto, data/hora da última atualização e limitações de cobertura.
5. Reavaliar alertas quando a posição avançar ou a rota for recalculada.
6. Avisar antes de uma área de atenção, respeitando distância de antecedência e evitando notificações repetitivas.
7. Comparar rotas por distância, duração e exposição documentada a ocorrências. Nunca alterar o destino ou desviar automaticamente sem confirmação do motorista.
8. Se não houver dados suficientes, exibir “dados insuficientes/indisponíveis”, nunca “risco baixo” ou “sem perigo”.

## Fundação de código entregue

`SecurityRouteAnalyzer.java` fornece um núcleo independente de interface para:
- validar ocorrências oficiais georreferenciadas;
- eliminar duplicatas por fonte e identificador;
- contar registros em janelas de 30, 90 e 365 dias;
- medir a proximidade das ocorrências em relação à geometria da rota;
- exigir cobertura mínima de 75%, fonte atualizada nos últimos 45 dias e referência estatística calibrada antes de liberar um índice numérico;
- retornar índice indisponível (-1 internamente) quando os requisitos não forem atendidos.

O índice é preliminar e só poderá ser exibido ao usuário depois de calibrado e validado com dados oficiais comparáveis. A classe não consulta serviços externos e não contém ocorrências fictícias.

## Política de fontes e qualidade

Fontes prioritárias para pesquisa e integração:
- Instituto de Segurança Pública do Estado do Rio de Janeiro (ISP-RJ): estatísticas oficiais e séries históricas;
- Data.Rio / Prefeitura do Rio: conjuntos municipais publicados e metadados de cobertura;
- COR-Rio e órgãos públicos responsáveis: alertas operacionais, apenas se houver interface/feed público documentado e atualização verificável;
- órgãos de trânsito competentes: acidentes e interdições, com data e localização verificáveis.

Não presumir que páginas públicas ofereçam API, dados em tempo real ou coordenadas por ocorrência. Antes de integrar, documentar formato, licença, periodicidade, geografia, granularidade, atraso e limitações. Dados agregados por bairro ou circunscrição não podem ser apresentados como ocorrência exata em uma rua.

## Próximas etapas técnicas

1. Compilar esta branch e corrigir qualquer incompatibilidade.
2. Catalogar os conjuntos oficiais disponíveis no RJ e no município do Rio, incluindo cobertura espacial e temporal.
3. Implementar adaptadores separados por fonte; manter a origem e a data em cada registro.
4. Definir a linha de base estatística comparável por área, período e categoria.
5. Integrar a análise à rota selecionada no modo de navegação do Horizonte.
6. Criar painel de segurança e alertas antecipados com controles de frequência.
7. Testar cenários com dados conhecidos, sem ocorrências, fonte desatualizada, localização imprecisa e perda de conexão.
8. Validar no Android 11 antes de gerar APK para teste físico.

## Critérios de aceitação

- Nenhum registro inventado ou não verificável.
- Histórico nunca rotulado como ocorrência em tempo real.
- Fonte e atualização visíveis.
- Índice numérico oculto quando cobertura, atualidade ou baseline forem insuficientes.
- Alertas não bloqueiam mapa, GPS ou instruções de navegação.
- Motorista mantém a decisão de aceitar uma rota alternativa.
- Compatibilidade e estabilidade verificadas no Android 11.
