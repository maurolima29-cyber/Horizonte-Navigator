# Horizonte Navigator — checkpoint de integração 0.5.1-dev

Data: 18/12/2026  
Branch de integração: `development/integration-0.5.1-security-weather`  
Base de código: `development/security-copilot-foundation` (commit inicial `4a67d73ffebef31f5898a13f5a2ae2761959ca4e`)

## O que foi feito nesta etapa

- Criada branch isolada de integração, sem sobrescrever `main` nem as branches históricas.
- Preservada a fundação mais recente do copiloto de segurança: `SecurityRouteAnalyzer.java`, HUD avançado com GNSS, altitude, posição, destino, distância/azimute e painel recolhível.
- Reintegrada a consulta meteorológica contextual no HUD avançado, sem substituir os instrumentos GNSS mais completos pela implementação mais antiga da Phase C.
- A consulta meteorológica é limitada a 15 minutos por sessão ou deslocamento de pelo menos 1,5 km; os resultados retornam à thread principal.
- Atualizada a identificação de desenvolvimento para `0.5.1-dev`, versionCode 18, applicationIdSuffix `.test11`.
- Atualizado o workflow para verificar a presença do analisador de segurança, as salvaguardas de indisponibilidade de dados e a ligação do clima ao HUD.
- Nenhuma ocorrência criminal fictícia foi adicionada.

## Resultado de CI desta integração — verificado em 19/12/2026

- Branch: `development/integration-0.5.1-security-weather`.
- HEAD verificado: `104e8ac2a0d42778013226bcba096042280480be`.
- Workflow `Build Android APK`, run `50377105772` (push), concluído com `success` em 18/12/2026.
- Job `build` concluído com sucesso: Checkout, Java 17, Android SDK, Gradle 8.7, `clean assembleDebug`, verificações do analisador de segurança e ligação do clima, assinatura/metadados do APK, ausência de Accessibility Service e upload do artefato.
- Este resultado comprova compilação e verificações estáticas/estruturais da branch; não comprova instalação nem funcionamento físico no Android 11.
- PR #1 continua aberto e não foi integrado à branch-base `development/security-copilot-foundation`.
- Artefato é de validação interna/debug; não é APK final de distribuição.

## Divergência entre branches e decisão de integração

A branch `development/phase-c-context-weather` e a branch `development/security-copilot-foundation` divergiram: a primeira contém oito commits que não estão na segunda, enquanto a segunda contém cinquenta commits que não estão na primeira. A integração foi seletiva para evitar sobrescrever o HUD GNSS mais avançado. A classe `WeatherClient` já existia na base de segurança; a ligação com o HUD foi restaurada nesta branch.

## Estado funcional — não confundir implementação com validação

### Implementado no código (ainda requer testes)
- Mapa MapLibre/OpenFreeMap e planejamento de rota por serviço público Valhalla.
- Alternativas de rota, instruções por voz, progressão de etapas e recálculo heurístico após desvio.
- Painel HUD com GNSS, velocidade, rumo, altitude, posição e destino compartilhado.
- Consulta meteorológica contextual no HUD.
- Núcleo de análise de ocorrências oficiais georreferenciadas, com deduplicação, corredor de rota, janelas de 30/90/365 dias e bloqueio do índice quando faltam cobertura, atualidade ou baseline calibrado.

### Ainda pendente
1. **Integração funcional do copiloto de segurança:** ligar `SecurityRouteAnalyzer` ao fluxo real de escolha/início de rota e criar painel com estados de dados válidos/insuficientes, fonte e período.
2. **Modelo territorial separado:** representar estatísticas agregadas por bairro/área sem criar pinos de crimes em endereços; mostrar limites geográficos e período.
3. **Adaptadores de dados:** catalogar ISP/Data.Rio e implementar somente conjuntos baixáveis/documentados, com licença, periodicidade, granularidade e data de atualização. Dados históricos devem continuar rotulados como históricos.
4. **Alertas operacionais:** pesquisar feed/API oficial aberto ou autorização COR-Rio/órgãos; enquanto não houver interface autorizada, manter acesso aos canais oficiais e não simular tempo real.
5. **Testes automatizados:** geometrias, deduplicação, cobertura, atualidade, dados vazios, dados inválidos, limites de distância, linha de base e cálculo do índice.
6. **Roteamento:** verificar progressão automática de manobras, recálculo e comportamento quando Valhalla/Nominatim estiverem indisponíveis; avaliar alternativa GraphHopper/OSRM sem depender de instâncias públicas como SLA.
7. **GNSS/HUD:** validar contagem de satélites, precisão vertical, valores inválidos, painel compacto/arrastável e ciclo de vida do serviço.
8. **Android 11 físico:** mapa, GPS, permissões, sensores, voz, rota, recálculo, HUD, perda de rede e estabilidade prolongada. Esta etapa exige aparelho físico e confirmação/capturas do usuário.
9. **Distribuição:** gerar APK final assinado de forma consistente, verificar metadados/permissões e testar instalação/atualização. APK debug não será chamado de final.

## Regras de segurança de produto

- Estatística histórica nunca será apresentada como ocorrência ao vivo.
- Dados agregados por bairro/área não serão exibidos como eventos exatos em ruas.
- Sem dados suficientes, exibir “dados insuficientes/indisponíveis”; nunca inferir risco baixo.
- Não alterar destino nem desviar automaticamente sem confirmação do usuário.
- Exibir fonte, período e horário de atualização.
- Serviços públicos sem SLA podem ficar indisponíveis; não prometer disponibilidade contínua.
- APK debug/teste não é versão final de distribuição.

## Próxima execução prioritária

1. Implementar primeiro a ligação do analisador de segurança ao fluxo de rota e os testes unitários correspondentes, sem inventar dados.
2. Implementar o modelo territorial agregado separado e documentar a fonte efetivamente importada.
3. Executar CI após cada alteração e inspecionar logs/artefato, não apenas o estado geral.
4. Preparar APK de validação para o teste Android 11 quando as funções estiverem integradas.
5. Não declarar conclusão enquanto faltar validação física; registrar exatamente o que depende do aparelho do usuário.

## Registro de retomada — 19/12/2026

- A retomada confirmou que a branch 0.5.1 já tem CI aprovado, contrariando o texto antigo que ainda dizia “aguardar CI”.
- A compilação passou, mas o painel de segurança e os adaptadores oficiais ainda não estão ligados ao fluxo da rota; essa é a principal pendência de código.
- A integração com eventos criminais em tempo real depende de feed oficial aberto/autorizado; não é tecnicamente correto fabricar essa capacidade a partir de estatísticas trimestrais.
- Não há execução contínua em segundo plano nesta conversa. Cada ciclo de trabalho deve registrar commit, workflow, artefato e pendências verificadas.

## Retomada de 19/12/2026 — integração visível do status de segurança

- Commit de integração da interface: `c107724916b114ced20788c828e1c08fb992485b`.
- `MainActivity` agora chama `SecurityRouteAnalyzer` ao selecionar uma rota e apresenta o estado de qualidade dos dados no painel inferior.
- Enquanto não houver adaptador de fonte oficial georreferenciada, cobertura mínima e baseline estatístico calibrado, a interface informa explicitamente que o índice está indisponível. Não exibe zero, não inventa ocorrências e não transforma estatísticas agregadas em pontos.
- A execução CI anterior `50499921409` concluiu com sucesso, incluindo `testDebugUnitTest`, verificação do analisador e clima, validação do APK debug e upload do artefato interno.
- A alteração de interface está em validação na execução `50506704435`; resultado ainda pendente neste checkpoint.
- Ainda faltam: adaptador real de dados oficiais com cobertura/linhas de tempo documentadas; baseline calibrado; validação de navegação e alertas em uso real; testes físicos Android 11; APK de distribuição assinado e validado.
- A aprovação da compilação não equivale a teste físico nem a conclusão do produto.
