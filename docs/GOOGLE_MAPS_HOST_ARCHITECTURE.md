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


## Pesquisa técnica e acadêmica — 2026-12-16

A pesquisa deve ser contínua, baseada em documentação primária, padrões oficiais, manuais de fabricantes, artigos revisados por pares e testes reproduzíveis. Não tratar resultados de busca ou material promocional como prova de funcionamento.

### Fontes primárias verificadas nesta etapa
1. Google Maps URLs — documentação oficial:
   https://developers.google.com/maps/documentation/urls/get-started
   - URLs universais abrem Google Maps no Android quando instalado, sem exigir chave de API para o uso do URL.
   - `api=1` é obrigatório.
   - Modos documentados incluem `driving`, `walking`, `bicycling`, `transit` e `two-wheeler`; este último é para veículos motorizados de duas rodas e sua cobertura depende do país.
2. Google Maps Intents para Android:
   https://developers.google.com/maps/documentation/android-sdk/intents
   - Alternativa Android específica; a documentação recomenda Maps URLs como abordagem universal.
3. Android `SYSTEM_ALERT_WINDOW`:
   https://developer.android.com/reference/android/Manifest.permission
   - Sobreposição `TYPE_APPLICATION_OVERLAY` exige autorização explícita do usuário em configurações; verificar com `Settings.canDrawOverlays()`.
4. Android `GnssStatus`:
   https://developer.android.com/reference/android/location/GnssStatus
   - API expõe estado de satélites e tipos de constelação (GPS, GLONASS, Galileo, BeiDou, QZSS, IRNSS e SBAS), sujeito ao hardware, Android e dados disponibilizados pelo dispositivo.
5. Estudo revisado por pares, Applied Ergonomics (2021), PMID 33721620:
   https://pubmed.ncbi.nlm.nih.gov/33721620/
   - Estudo de simulador com 59 participantes comparou HUD convencional e AR; os resultados reforçam que a apresentação de informação afeta carga mental e comportamento.
6. Estudo de rastreamento ocular sobre posição e texto em HUD de navegação (2026):
   https://www.mdpi.com/2220-9964/15/4/153
   - A posição do HUD e o volume de texto influenciam medidas de carga e desempenho; não presumir que mais informação melhora a segurança.

### Correção técnica derivada da documentação
- A primeira implementação encaminhava o modo motocicleta como carro por cautela. A documentação oficial confirma o parâmetro `travelmode=two-wheeler`; o protótipo foi corrigido para usar esse modo.
- A cobertura de duas rodas não é universal. O app deve informar quando o Google Maps não oferecer rota compatível, sem substituir silenciosamente por carro.

### Matriz de pesquisa contínua
- Android: ciclo de vida Activity/Service, janelas overlay, permissões especiais, foreground service, notificações, Doze/bateria, Android 11 e versões posteriores.
- Google Maps: Maps URLs, intents, cobertura por país, limitações de integração, políticas e parâmetros de rotas.
- GNSS: GnssStatus, Location, sensores, bússola/rumo, altitude, precisão, constelações e limitações de hardware.
- Segurança viária/HCI: carga cognitiva, distração visual, legibilidade, tamanho/posição dos elementos, uso por motociclistas e pedestres.
- Dados de risco: proveniência, atualização, georreferenciamento, privacidade, validação e distinção entre histórico, notícia e evento confirmado.
- Engenharia: arquitetura modular, testes unitários/instrumentados, acessibilidade, consumo energético, compatibilidade, CI, assinatura e rastreabilidade dos APKs.

### Critério de aceitação
Cada recurso deverá ter: fonte técnica, hipótese, dependências, limitações, implementação identificável, teste reproduzível e resultado registrado. Recurso sem fonte ou teste será marcado como experimental, não como concluído.

### Estado da pesquisa nesta sessão
- Fontes acima consultadas e registradas.
- Ajuste de modo motocicleta aplicado no código.
- HUD flutuante ainda não implementado.
- Build da branch de protótipo deve ser validado antes de qualquer APK ser apresentado para teste.


## Fase A.2 — HUD flutuante mínimo (protótipo de código)
- Criado `HorizonHudService`, serviço Android separado que exibe uma janela `TYPE_APPLICATION_OVERLAY` com velocidade derivada do GPS, precisão do fix e rumo derivado do sensor de rotação.
- O painel é iniciado pelo botão `HUD` no Horizonte. A primeira ativação solicita a permissão especial de sobreposição por meio das configurações Android; se o usuário negar, o aplicativo continua disponível sem HUD.
- O serviço usa notificação persistente e tipo de serviço em primeiro plano `location` para manter explícito que a leitura de localização continua enquanto o Maps está em primeiro plano. O usuário pode fechar o painel pelo botão `×`; encerrar o serviço remove a janela e libera sensores/localização.
- O cabeçalho permite arrastar o painel. A janela é independente do Google Maps e ocupa uma pequena área de toque; essa área pode interceptar toques no mapa sob o painel. O usuário deve posicioná-la fora de controles essenciais.
- O HUD não lê instruções, ETA, trânsito ou eventos internos do Google Maps. Mostra somente dados próprios do dispositivo e indica GPS/precisão.
- Compatibilidade de permissão e restrições de localização em segundo plano variam por versão Android/fabricante. O serviço foi direcionado para iniciar enquanto a Activity está visível; ainda é necessário validar no Android 11 real e observar notificações, estabilidade, consumo e continuidade da localização.
- Estado: implementação registrada na branch de protótipo; build CI pendente após estes commits; sem validação em aparelho físico. O painel ainda é uma prova mínima, não o cockpit final.


## Diretriz visual — controles estilo cockpit (2026-12-16)
- Pedido do usuário: não reutilizar os botões padrão Android da versão anterior; adotar comandos mais elegantes, inspirados em painéis de aviação/cockpit.
- Na branch de protótipo, os botões padrão da MainActivity foram substituídos por controles próprios com fundo em gradiente escuro, borda azul técnica, cantos discretamente arredondados, texto compacto e realce ao toque.
- Aplicado aos comandos IR, MAPS, COCKPIT, HUD, INICIAR, VOZ e CENTRALIZAR. O botão de fechar do HUD também recebeu estilo correspondente.
- A aparência final ainda depende de compilação e teste em tela real. A escolha tipográfica, ícones vetoriais consistentes, estados ativo/inativo e adaptação a diferentes densidades/tamanhos de tela permanecem pontos de refinamento visual.
- Critério: painel de instrumentos limpo, legível e discreto; evitar aparência de botões Android genéricos, excesso de brilho e controles que distraiam durante a condução.
