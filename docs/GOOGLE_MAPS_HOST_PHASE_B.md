# Horizonte Navigator — Google Maps como aplicativo hospedeiro (Fase B)

Data: 2026-12-16  
Branch: `prototype/google-maps-host-phase-b`

## Mudança de arquitetura

A tela inicial do Horizonte deixa de ser o mapa MapLibre. O novo `HostActivity` passa a ser o centro de comando e oferece:
- **ABRIR GOOGLE MAPS**: abre o aplicativo Google Maps instalado diretamente, sem exigir que o destino seja digitado no Horizonte. O usuário pesquisa o destino e escolhe a rota no próprio Google Maps.
- **ATIVAR PAINEL HUD**: solicita autorização de sobreposição e localização precisa; inicia `HorizonHudService`. O usuário então abre o Maps e o HUD permanece como painel periférico.
- **MAPA ALTERNATIVO DO HORIZONTE**: abre a antiga `MainActivity` com MapLibre e seu planejador de rotas, preservados como alternativa.
- Atalhos para COR.Rio, informes do COR, Alerta Rio, DATA.RIO e ISP Dados.

## Correção de compatibilidade Android 11

O manifesto declara explicitamente em `<queries>` o pacote `com.google.android.apps.maps`. Isso permite que a consulta de visibilidade de pacotes usada por `getLaunchIntentForPackage()` encontre o Google Maps em aparelhos com Android 11 (API 30) e target SDK 30. Sem essa declaração, o app poderia não localizar o Maps instalado e cair indevidamente no caminho web.

## Limites técnicos

- O HUD é uma janela independente `TYPE_APPLICATION_OVERLAY`, não um componente embutido no Google Maps.
- O app não lê instruções, ETA, trânsito ou estado interno da navegação Google Maps.
- O botão Maps abre o aplicativo oficial; o usuário digita destino e seleciona rota dentro dele.
- O HUD exibe apenas velocidade, rumo e precisão GPS obtidos pelo Horizonte. GNSS/altitude e fontes públicas ainda precisam de integração própria ao serviço, com indicação de origem e confiabilidade.
- Se o Google Maps não estiver instalado, o botão abre a página web do Maps.
- A Activity antiga continua preservada como modo alternativo e não deve ser removida nesta fase.
- O HUD atual pode ser arrastado e fechado. O modo recolhido/minimizado ainda não foi implementado.

## Teste físico de aceitação — Android 11

**Resultado informado pelo usuário em 16/12/2026:**
1. APK instalado com sucesso.
2. HUD apareceu sobre o Google Maps.
3. HUD permaneceu flutuante durante o uso do Maps.
4. HUD pôde ser deslocado para outra posição.
5. HUD pôde ser desativado/fechado.

**Conclusão limitada:** sobreposição, arraste e fechamento foram confirmados no aparelho do usuário. Esse teste não comprova integração de dados de rota nem funcionamento de fontes públicas no HUD.

## Pesquisa técnica para a próxima fase — camada contextual

### Google Maps

A documentação oficial oferece Maps URLs e Android Intents para abrir mapa, pesquisar lugares e solicitar direções/navegação. Isso é integração de lançamento/solicitação, não uma API de retorno do estado da navegação em andamento. Não implementar leitura da interface, Accessibility Service ou captura de tela para extrair ETA/manobras. Fontes:
- https://developer.android.com/guide/components/google-maps-intents
- https://developers.google.com/maps/documentation/android-sdk/intents

### Dados públicos do Rio

- ISP Conecta informa que seus indicadores vêm de registros de ocorrência e são atualizados trimestralmente. Devem ser apresentados como contexto histórico/estatístico, nunca como ocorrência ao vivo: https://www.ispconecta.rj.gov.br/
- Portal estadual de dados abertos disponibiliza séries históricas do ISP em CSV e API de catálogo: https://www.dadosabertos.rj.gov.br/dataset/isp-estatisticas-de-seguranca-publica
- O serviço ArcGIS público da Prefeitura documenta a localização das 33 estações Alerta Rio e as zonas pluviométricas; os metadados consultados descrevem localização/geometria, não um feed público de leituras meteorológicas atuais: https://pgeo3.rio.rj.gov.br/arcgis/rest/services/Geotecnia/Estacoes_AlertaRio/FeatureServer
- O Alerta Rio declara que sua rede telemétrica envia leituras à central a cada cinco minutos, mas isso, por si só, não comprova que exista endpoint público autorizado para consumo direto por este aplicativo: https://www.sistema-alerta-rio.com.br/institucional/quem-somos/
- O DATA.RIO oferece conjuntos municipais em várias categorias, inclusive transporte e segurança: https://www.data.rio/

### Arquitetura proposta para a Fase C

1. Manter o Google Maps como navegador principal e o HUD como camada independente.
2. Criar um módulo de contexto geográfico que use a posição atual do Android, precisão, velocidade e rumo para consultar fontes públicas autorizadas.
3. Mostrar alertas próximos com distância, horário de atualização, fonte e classificação explícita: **ao vivo verificado**, **boletim oficial**, **histórico/estatístico** ou **indisponível**.
4. Começar por dados cujo endpoint, licença, atualização e campos tenham sido efetivamente verificados. Não simular ocorrências em tempo real com dados históricos.
5. Acrescentar modo compacto/minimizado do HUD e controles para categorias/raio de alertas.
6. Não declarar integração de rota do Maps. Se futuramente houver uma forma oficial de receber destino/rota sem ler a interface do Maps, avaliar separadamente e documentar suas limitações.

## Testes de aceitação

### Automatizados
- Build Android debug concluído com sucesso pela CI.
- Verificação de assinatura, metadados do pacote e ausência de Accessibility Service concluída com sucesso.
- Correção Android 11 de visibilidade do pacote Google Maps incluída no commit `dd8f28de96d1811d3b1904e198f5a61f67932b52`.

### Físicos confirmados
- Launcher/instalação no Android 11.
- HUD sobre o Google Maps.
- Arraste do HUD.
- Fechamento/desativação do HUD.

### Ainda pendentes
- Teste de localização contínua por período prolongado, consumo e estabilidade ao bloquear/desbloquear a tela.
- Modo recolhido/minimizado.
- Integração real de fontes públicas e atualização dos alertas.
- Validação de distâncias e notificações por proximidade.
- Testes de falsos positivos, dados vencidos e ausência de rede.

**Estado:** Fase B validada parcialmente no aparelho: host do Google Maps e HUD flutuante funcionam conforme os testes informados pelo usuário. A interação contextual inteligente é trabalho da Fase C e ainda não está implementada.
