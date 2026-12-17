# HORIZONTE — CHECKPOINT DE RETOMADA

Última atualização: 17/12/2026
Branch de trabalho: `prototype/google-maps-host-phase-b`
Commit verificado: `e2641aa472395084818a91af122143a3369ba729`

## Regra obrigatória de retomada
1. Ler este arquivo antes de propor ou iniciar nova tarefa.
2. Conferir branch, último commit, workflow e artefato reais.
3. Consultar o último registro de implementação e os testes físicos relatados pelo usuário.
4. Retomar a atividade indicada em **Atividade em andamento**, sem pedir dados já registrados.
5. Se o repositório divergir deste checkpoint, prevalece o estado verificável; reconciliar e atualizar.
6. Distinguir implementação, compilação, artefato, instalação, teste físico e validação final.
7. Não afirmar execução em segundo plano nem monitoramento contínuo.
8. Ao encerrar cada ciclo significativo, atualizar este checkpoint.

## Atividade em andamento
**Projeto:** Horizonte Navigator — Google Maps como navegador principal e Horizonte como camada periférica inteligente.

**Entrega de código mais recente:** HUD compacto com instrumentos de posição e altitude.

- Branch: `prototype/google-maps-host-phase-b`
- Commit de código do modo compacto: `0cf63d3b7afb27840e158c8c9123116f1585cb8b`
- Commit de código de posição/altitude: `17b307e2265a6269c1d4528d9cd1066b872d9c7b`
- HEAD verificado: `e2641aa472395084818a91af122143a3369ba729`
- Workflow mais recente: run `50092184387` (nº 108)
- Resultado CI: concluído com sucesso; job build concluído com sucesso.
- Artefato: `HorizonteNavigator-development-validation`, ID `17135150422`, 18.722.994 bytes, não expirado na última consulta.
- URL do workflow: https://github.com/maurolima29-cyber/Horizonte-Navigator/actions/runs/50092184387

## Estado comprovado
- Usuário confirmou anteriormente no Android 11 que o HUD aparece sobre o Google Maps, pode ser arrastado e fechado.
- Modo compacto implementado: recolher/expandir instrumentos.
- Posição (latitude/longitude) e altitude condicional implementadas.
- Build mais recente passou no CI e gerou artefato.
- **Pendente:** usuário ainda não confirmou instalação e teste físico desta versão atualizada.

## Próxima ação imediata
Solicitar o teste físico do artefato da execução 108 no Android 11:
1. Instalar e abrir.
2. Ativar HUD e abrir Google Maps.
3. Conferir atualização de velocidade, rumo, precisão GPS e coordenadas.
4. Verificar altitude quando disponível; caso contrário, deve aparecer como indisponível.
5. Recolher e expandir o HUD.
6. Arrastar o painel e fechá-lo.
7. Confirmar que os controles essenciais do Maps continuam utilizáveis.

## Próxima tarefa de integração real Maps ↔ Horizonte
O HUD atual é uma sobreposição independente e não recebe dados internos da navegação Google Maps. Não afirmar que lê ETA, manobras, trânsito ou rota ativa.

Implementar uma primeira interação explícita e tecnicamente sustentável:
- Permitir que o usuário compartilhe um lugar/destino do Google Maps com o Horizonte pelo menu Compartilhar do Android.
- Receber o texto/link compartilhado por Intent Android (ACTION_SEND).
- Extrair coordenadas ou nome/endereço quando os dados estiverem presentes e forem interpretáveis.
- Mostrar no Horizonte o destino compartilhado e, quando houver coordenadas válidas, calcular distância e direção aproximadas a partir da localização do aparelho.
- Quando o link for curto ou não puder ser interpretado, informar a limitação sem inventar destino.
- Preservar a decisão do usuário de manter o Google Maps como navegador principal e o HUD como painel periférico.
- Não usar Accessibility Service, captura de tela, scraping da interface nem API paga.
- Pesquisar documentação oficial de Android Intents e formatos de compartilhamento do Google Maps antes da implementação.
- Criar branch isolada para esta integração e manter a versão funcional atual preservada.

## Restrições permanentes
- Tudo deve ser gratuito; sem APIs pagas, assinaturas ou licenças obrigatórias. Preferir soluções públicas/open source.
- Manter MapLibre como alternativa.
- Manter interface de cockpit legível, personalizada e sem botões Android genéricos.
- Não declarar recurso concluído apenas por compilar. Testar no Android 11 e registrar o resultado.
- Separar ocorrências ao vivo verificadas, boletins oficiais e estatísticas históricas; não simular alertas em tempo real.

## Histórico de referência
- `docs/IMPLEMENTATION_LOG_2026-12-17_PHASE_C.md`
- `docs/GOOGLE_MAPS_HOST_PHASE_B.md`
- `docs/GOOGLE_MAPS_HOST_ARCHITECTURE.md`
- `docs/COR_PUBLIC_INFORMATION_INTEGRATION.md`
