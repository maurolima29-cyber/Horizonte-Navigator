# Horizonte — Fase C, primeira entrega: HUD compacto

Data: 17/12/2026
Branch: `prototype/google-maps-host-phase-b`
Commit de implementação: `0cf63d3b7afb27840e158c8c9123116f1585cb8b`

## Objetivo desta entrega

Atender à lacuna de interação identificada após o teste físico do painel sobre o Google Maps, sem alterar o fluxo já aprovado de abertura do Maps, ativação, arraste e fechamento do HUD.

## Implementado

- Adicionado controle de recolher/expandir no cabeçalho do HUD flutuante.
- No modo compacto, os instrumentos de velocidade, rumo e GPS são ocultados, mantendo o cabeçalho e o controle de fechar visíveis.
- O controle alterna entre os símbolos de recolher (−) e expandir (+), com descrição de acessibilidade.
- O arraste continua associado ao cabeçalho.
- O fechamento continua encerrando o serviço e removendo a janela flutuante.
- Nenhuma nova permissão, API paga, chave ou assinatura foi introduzida.

## Limites desta entrega

- O modo compacto ainda precisa de teste físico em Android 11.
- Esta entrega não implementa feed automático de ocorrências, alertas de segurança georreferenciados nem leitura de dados internos do Google Maps.
- Não existe integração confirmada para importar automaticamente instruções, ETA ou trânsito da navegação Google Maps.
- Dados históricos/estatísticos não podem ser apresentados como ocorrências em tempo real.

## Verificação

- Alteração de código registrada no GitHub.
- A compilação Android é acionada pelo workflow `.github/workflows/android.yml` a cada push nesta branch.
- Resultado da compilação e artefato devem ser conferidos no Actions antes de declarar a entrega compilada.
- A validação final exige instalação e teste manual no Android 11: recolher, expandir, arrastar, fechar e confirmar que o Maps permanece utilizável.

## Próxima etapa técnica

Construir o módulo de contexto geográfico com localização Android e fontes públicas cuja licença, endpoint, frequência de atualização e precisão espacial sejam verificáveis. A primeira versão deve exibir a origem, horário, distância e classe de confiabilidade de cada aviso, mantendo explícita a diferença entre dado ao vivo confirmado, boletim oficial e estatística histórica. Não criar alertas automáticos a partir de fontes sem precisão/localização adequada.

## Protocolo permanente de suspensão e retomada ("sono")

Diretriz de continuidade solicitada pelo usuário em 17/12/2026:

- Ao encerrar uma sessão, tratar a atividade em andamento como suspensa, não como concluída.
- Registrar o ponto exato de interrupção: objetivo ativo, último passo executado, resultado observado, erros conhecidos, arquivos/commits/versões envolvidos e próxima ação concreta.
- Ao retomar uma conversa, identificar primeiro o projeto e consultar o registro mais recente e o estado real do repositório/CI antes de responder ou iniciar trabalho novo.
- Comparar o estado recuperado com o último registro; não presumir que uma compilação, teste ou alteração ainda está no mesmo estado.
- Retomar a próxima ação executável sem exigir que o usuário repita instruções já preservadas.
- Repetir execução, verificação, correção e novo teste até concluir o ciclo ou identificar um impedimento externo que dependa de acesso, dispositivo, autorização ou ação do usuário.
- Distinguir sempre trabalho salvo, compilação concluída, artefato disponível, teste físico realizado e validação final.
- Atualizar este registro ao final de cada ciclo significativo.

Limite operacional: a retomada só pode ocorrer quando uma nova interação/sessão for iniciada e o histórico e as ferramentas estiverem disponíveis. Não há execução autônoma durante o intervalo nem detecção garantida de retorno/bloqueio pelo assistente. O procedimento exige recuperar o estado ao receber a próxima mensagem; não autoriza afirmar que houve trabalho em segundo plano.

