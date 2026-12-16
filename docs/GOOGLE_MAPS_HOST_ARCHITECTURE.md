# Horizonte Navigator — arquitetura Google Maps + camada inteligente

Status: proposta técnica em validação (2026-12-16)
Branch de trabalho: development/horizonte-cockpit-open-stack

## Objetivo
Avaliar e implementar a arquitetura solicitada pelo usuário, inspirada no Robô 1746: preservar um aplicativo-base funcional e construir ao redor dele uma camada operacional própria. Para o Horizonte, o aplicativo-base será o Google Maps Android; o Horizonte será o painel/camada inteligente periférica.

## Diferença em relação à implementação atual
A implementação atual renderiza um mapa MapLibre dentro de MainActivity e implementa planejamento/visualização de rotas no próprio app. Isso não equivale a usar o Google Maps como tela principal. A proposta nova deve ser tratada como uma arquitetura alternativa, sem remover o modo MapLibre antes de existir um protótipo validado.

## Arquitetura candidata
1. Horizonte permanece como aplicativo Android independente.
2. Um comando do Horizonte abre o Google Maps por Maps URLs ou Android intents oficiais, passando destino e modo de transporte quando aplicável.
3. Uma camada HUD flutuante, opcional e recolhível, mostra apenas informações obtidas diretamente pelo próprio Horizonte: velocidade/GPS/GNSS/altitude/rumo, estado de conexão e alertas próprios.
4. A camada flutuante deve ser discreta, arrastável e não bloquear controles essenciais do Maps. Deve poder ser ocultada imediatamente.
5. A inteligência Horizonte (segurança, ocorrências, alertas e contexto da rota) é exibida no painel próprio. Não presumir acesso aos dados privados/internos do Google Maps.
6. O modo MapLibre atual deve ser preservado como alternativa/fallback até testes de uso, estabilidade e experiência demonstrarem que a arquitetura Google Maps + HUD é melhor.

## Fatos técnicos verificados
- Google Maps URLs podem abrir pesquisas, mapas e rotas, inclusive iniciar navegação quando suportado, sem chave de API. Abrir esses URLs não gera cobrança de uso da Google Maps Platform.
- No Android, uma janela sobre outros apps usa SYSTEM_ALERT_WINDOW / TYPE_APPLICATION_OVERLAY e requer concessão explícita do usuário nas configurações.
- Abrir uma rota por URL/intent não dá ao Horizonte acesso ao estado interno da navegação do Google Maps, instruções atuais, ETA interno ou tráfego em tempo real. Esses dados não devem ser inventados nem extraídos por meios frágeis.
- A sobreposição é um painel independente; não é incorporação oficial do Google Maps dentro da janela do Horizonte.
- A permissão de sobreposição tem implicações de segurança/usabilidade; explicar claramente por que é solicitada e oferecer modo sem sobreposição.

## Plano de validação
Fase A — prova técnica, sem substituir o app atual:
- Criar um protótipo separado/flag de teste que abre o Google Maps para um destino.
- Verificar retorno ao Horizonte, comportamento do botão voltar e continuidade da sessão.
- Implementar HUD mínimo com permissão opcional, primeiro apenas velocidade, rumo e estado do GPS.
- Testar Android 11, incluindo autorização, ocultação, arraste, fechamento e comportamento após troca de apps.
- Confirmar que o HUD não encobre botões essenciais nem interfere no toque do Maps.

Fase B — integração gradual:
- Adicionar painel de segurança/alertas do Horizonte, sempre distinguindo dados próprios, históricos e eventos confirmados.
- Integrar voz/comandos sem alegar que controlam funções internas do Maps.
- Avaliar consumo de bateria, estabilidade e legibilidade em uso real.

Fase C — decisão:
- Comparar a experiência com o modo MapLibre existente.
- Só então decidir se Google Maps + HUD vira o modo principal. Não apagar o modo atual nem publicar APK como concluído sem teste real no telefone.

## Restrições e honestidade funcional
- Não usar API paga do Google Maps para obter dados internos.
- Não prometer acesso ao ETA, tráfego, manobras ou eventos do Maps por meio de uma simples URL.
- Não usar Accessibility Service para ler ou automatizar a interface do Google Maps como atalho não confiável.
- Não desenhar alertas intrusivos nem cobrir a navegação.
- Não declarar a solução pronta antes de testar no aparelho real do usuário.

## Próxima tarefa
Auditar o ciclo de vida Android e o layout atual; preparar um protótipo isolado de abertura do Google Maps e HUD opcional, mantendo a implementação MapLibre intacta até validação.


## Diário de implementação — 2026-12-16
### Fase A.1 — entrega do destino ao Google Maps
- Criada a branch isolada `prototype/google-maps-host-phase-a`, derivada da branch de desenvolvimento principal.
- Adicionado botão `MAPS` ao painel atual sem remover nem alterar o fluxo MapLibre.
- O botão encaminha o endereço digitado ou coordenadas marcadas para o Google Maps por URL oficial (ACTION_VIEW + Maps URL).
- Modos encaminhados: carro, caminhada e transporte público. O modo moto é encaminhado como carro, com aviso explícito porque o link universal não garante modo motocicleta.
- O app não afirma ler ETA, trânsito, instruções ou estado interno do Google Maps.
- Ainda não implementado: HUD flutuante, permissão SYSTEM_ALERT_WINDOW e serviço de sobreposição. Isso permanece como próxima etapa após validar a abertura/retorno no Android 11.
- Estado: código registrado; compilação e teste no aparelho ainda pendentes.
