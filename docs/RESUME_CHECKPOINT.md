# HORIZONTE — CHECKPOINT DE RETOMADA

Última atualização: 17/12/2026
Branch de trabalho: `prototype/google-maps-host-phase-b`

## Regra obrigatória de retomada

Ao iniciar qualquer nova sessão de trabalho no Projeto Horizonte:
1. Ler este arquivo antes de propor ou iniciar uma nova tarefa.
2. Conferir o estado real da branch, o último commit e os workflows/artefatos associados.
3. Conferir o último registro de implementação e os testes relatados pelo usuário.
4. Retomar a atividade indicada em **Atividade em andamento**, sem pedir ao usuário para repetir informações já registradas.
5. Se o estado remoto divergir deste checkpoint, prevalece o estado verificável do repositório; reconciliar e atualizar este arquivo.
6. Antes de encerrar uma sessão de trabalho, atualizar este checkpoint com etapa, resultado, erros, pendências e próxima ação.
7. Nunca marcar como concluído algo que só foi implementado ou compilado. Distinguir implementação, compilação, instalação, teste físico e validação final.
8. Não afirmar execução em segundo plano nem monitoramento contínuo. A retomada ocorre quando uma nova interação/sessão permite consultar este registro.

## Atividade em andamento

**Projeto:** Horizonte Navigator — HUD flutuante sobre Google Maps.

**Entrega atual:** modo compacto do HUD, com controle para recolher/expandir os instrumentos.

**Branch:** `prototype/google-maps-host-phase-b`

**Commit de código:** `0cf63d3b7afb27840e158c8c9123116f1585cb8b`

**Workflow Android:** run `50086084238`
URL: https://github.com/maurolima29-cyber/Horizonte-Navigator/actions/runs/50086084238

**Resultado CI:** concluído com sucesso em 17/12/2026. Etapas de compilação, verificação de assinatura/metadados e upload do artefato passaram.

**Artefato:** `HorizonteNavigator-development-validation`, artifact ID `17129729581`, não expirado no momento da verificação.

## Estado comprovado

- O usuário já confirmou em teste anterior no Android 11: HUD sobre o Google Maps, flutuação, arraste e fechamento.
- O modo compacto foi implementado no código e compilado com sucesso.
- O APK do modo compacto foi produzido no workflow.
- Ainda NÃO há confirmação do usuário de instalação/teste físico do modo compacto.

## Próxima ação obrigatória

Solicitar/aguardar o teste físico do APK de validação no Android 11:
- instalar o APK;
- recolher o HUD e confirmar que os instrumentos desaparecem;
- expandir e confirmar que os instrumentos retornam;
- arrastar o HUD;
- fechar o HUD;
- confirmar que o Google Maps continua utilizável.

Depois do retorno do teste:
- se aprovado, registrar validação e avançar para o módulo de contexto geográfico;
- se falhar, reproduzir a falha, investigar, corrigir, gerar nova compilação e repetir o teste.

## Próxima frente técnica após validar o modo compacto

Módulo de contexto geográfico e alertas contextuais:
- usar localização do Android e fontes públicas verificadas;
- verificar endpoint, licença, frequência de atualização, precisão espacial e confiabilidade antes de integrar;
- exibir fonte, data/hora, distância e classe do dado;
- separar claramente ocorrência ao vivo confirmada, boletim oficial e estatística histórica;
- não alegar integração com dados internos, ETA ou instruções do Google Maps;
- preservar o modo MapLibre existente como alternativa.

## Histórico e limites

- Documento detalhado da entrega: `docs/IMPLEMENTATION_LOG_2026-12-17_PHASE_C.md`.
- Arquitetura e limites de integração: `docs/GOOGLE_MAPS_HOST_ARCHITECTURE.md`, `docs/GOOGLE_MAPS_HOST_PHASE_B.md` e `docs/COR_PUBLIC_INFORMATION_INTEGRATION.md`.
- Não alterar a estrutura aprovada do Maps/HUD ou remover MapLibre sem necessidade e validação.
- Não declarar a versão final enquanto o teste físico e os requisitos correspondentes não forem aprovados.
