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

## Resultado de CI anterior confirmado

No commit `4a67d73ffebef31f5898a13f5a2ae2761959ca4e`, o GitHub Actions concluiu com sucesso o workflow `Build Android APK` (run 50339139797), incluindo build, verificação de assinatura, metadados, ausência do serviço Accessibility antigo e publicação de artefato de desenvolvimento. Esse resultado é da branch anterior e **não** valida automaticamente esta branch de integração.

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
1. Executar e inspecionar o CI desta branch 0.5.1-dev.
2. Corrigir todo erro de compilação, lint ou verificação apontado pelo CI.
3. Criar adaptadores de dados oficiais do ISP/Data.Rio com granularidade correta (estatísticas territoriais agregadas não podem virar pontos criminais exatos).
4. Integrar a análise ao fluxo de seleção/início de rota e desenhar painel de segurança.
5. Implementar um modelo separado para estatísticas por bairro/área administrativa, com fonte, período e atualização visíveis.
6. Investigar feeds operacionais públicos autorizados para incidentes em tempo real; não presumir que páginas ou aplicativos oficiais disponibilizem API aberta.
7. Criar testes automatizados para geometrias, deduplicação, cobertura, atualidade, ausência de dados e limites de distância.
8. Testar no aparelho Android 11: mapa, GPS, permissões, sensores, voz, rota, recálculo, HUD, perda de rede e estabilidade prolongada.
9. Gerar APK de validação para instalação e teste físico. Só depois preparar versão de distribuição.

## Regras de segurança de produto

- Estatística histórica nunca será apresentada como ocorrência ao vivo.
- Dados agregados por bairro/área não serão exibidos como eventos exatos em ruas.
- Sem dados suficientes, exibir “dados insuficientes/indisponíveis”; nunca inferir risco baixo.
- Não alterar destino nem desviar automaticamente sem confirmação do usuário.
- Exibir fonte, período e horário de atualização.
- Serviços públicos sem SLA podem ficar indisponíveis; não prometer disponibilidade contínua.
- APK debug/teste não é versão final de distribuição.

## Próximo checkpoint

Aguardar o resultado do workflow disparado pelo commit desta branch. Se aprovado, disponibilizar o APK de desenvolvimento como artefato de validação e iniciar a etapa de integração do painel de segurança à rota. A validação em telefone físico continua obrigatória.
