# Horizonte Navigator — Google Maps como aplicativo hospedeiro (Fase B)

Data: 2026-12-16  
Branch: `prototype/google-maps-host-phase-b`

## Mudança de arquitetura

A tela inicial do Horizonte deixa de ser o mapa MapLibre. O novo `HostActivity` passa a ser o centro de comando e oferece:
- **ABRIR GOOGLE MAPS**: abre o aplicativo Google Maps instalado diretamente, sem exigir que o destino seja digitado no Horizonte. O usuário pesquisa o destino e escolhe a rota no próprio Google Maps.
- **ATIVAR PAINEL HUD**: solicita autorização de sobreposição e localização precisa; inicia `HorizonHudService` enquanto a Activity está visível. O usuário então abre o Maps e o HUD permanece como painel periférico.
- **MAPA ALTERNATIVO DO HORIZONTE**: abre a antiga `MainActivity` com MapLibre e seu planejador de rotas, preservados como alternativa.
- Atalhos para COR.Rio, informes do COR, Alerta Rio, DATA.RIO e ISP Dados.

## Correção de compatibilidade Android 11

O manifesto declara explicitamente em `<queries>` o pacote `com.google.android.apps.maps`. Isso permite que a consulta de visibilidade de pacotes usada por `getLaunchIntentForPackage()` encontre o Google Maps em aparelhos com Android 11 (API 30) e target SDK 30. Sem essa declaração, o app poderia não localizar o Maps instalado e cair indevidamente no caminho web.

## Limites técnicos

- O HUD é uma janela independente `TYPE_APPLICATION_OVERLAY`, não um componente embutido no Google Maps.
- O app não lê instruções, ETA, trânsito ou estado interno da navegação Google Maps.
- O botão Maps abre a tela inicial do app oficial; o usuário digita destino e seleciona rota dentro dele.
- O HUD exibe apenas velocidade, rumo e precisão GPS obtidos pelo Horizonte. GNSS/altitude e fontes públicas ainda precisam de integração própria ao serviço, com indicação de origem e confiabilidade.
- Se o Google Maps não estiver instalado, o botão abre a página web do Maps.
- A Activity antiga continua preservada como modo alternativo e não deve ser removida nesta fase.
- O HUD atual pode ser arrastado e fechado, mas ainda não tem modo recolhido/minimizado. Esse acabamento permanece pendente e não deve ser anunciado como disponível.

## Permissões e fluxo

- A sobreposição exige concessão expressa em configurações Android (`SYSTEM_ALERT_WINDOW` / `TYPE_APPLICATION_OVERLAY`).
- A localização precisa exige autorização em tempo de execução.
- O serviço de localização em primeiro plano mantém notificação persistente.
- O HUD deve ser ativado a partir da tela visível do Horizonte antes de alternar para o Google Maps.
- O usuário pode fechar o HUD pelo controle `×` da janela.

## Testes de aceitação

### Verificações automatizadas concluídas no commit inicial da Fase B
1. Build Android debug concluído com sucesso pela CI.
2. Verificação de assinatura, metadados do pacote e ausência de Accessibility Service concluída com sucesso.
3. Artefato ZIP gerado e disponível para validação interna.

### Verificações ainda necessárias após a correção do manifesto
1. Reexecutar build e verificação automatizada com a declaração `<queries>`.
2. Instalar no Android 11.
3. Confirmar que o launcher abre o novo centro de comando, sem mostrar mapa MapLibre.
4. Confirmar que o botão abre o aplicativo Google Maps instalado (e não o navegador), sem inserir destino no Horizonte.
5. Ativar HUD, conceder as permissões e abrir Maps; verificar continuidade de GPS e sensores.
6. Confirmar que o HUD pode ser arrastado/fechado e que o Maps continua utilizável.
7. Confirmar acesso ao mapa alternativo.
8. Medir consumo, estabilidade e comportamento ao bloquear/desbloquear a tela.
9. Implementar e validar modo recolhido/minimizado do HUD antes de considerar o acabamento final completo.

**Estado:** arquitetura de launcher e centro de comando implementada; primeiro build da Fase B aprovado. A correção de visibilidade do pacote foi registrada e aguarda novo build. O teste em aparelho Android 11 ainda não foi realizado. Não declarar a experiência pronta antes desse teste.
