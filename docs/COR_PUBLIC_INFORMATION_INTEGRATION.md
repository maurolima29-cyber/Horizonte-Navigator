# Horizonte — integração gratuita com informações públicas do COR-Rio

Data da pesquisa: 16/12/2026
Branch: prototype/google-maps-host-phase-a
Estado: primeira integração de acesso externo implementada; integração direta por API ainda não comprovada.

## Decisão sobre câmeras

Não tentar capturar, copiar, fazer scraping autenticado ou retransmitir fluxos privados do Centro de Operações. A Prefeitura já disponibiliza gratuitamente o aplicativo oficial COR.Rio ao público, que oferece câmeras, alertas, ocorrências, condições de trânsito e transporte, previsão do tempo, radar meteorológico e dados de estações/pluviômetros.

O aplicativo oficial identificado na Google Play:
- Nome: COR.Rio
- Desenvolvedor: IplanRio / Empresa Municipal de Informática
- Package Android: bugarin.t.comando
- URL: https://play.google.com/store/apps/details?id=bugarin.t.comando
- Gratuito segundo a publicação oficial do COR de 06/07/2025.

## Alterações realizadas no aplicativo Horizonte

- Adicionado controle cockpit COR LIVE: abre o aplicativo COR.Rio se instalado; caso contrário, abre sua página oficial na Google Play.
- Adicionado controle INFORMES: abre a página pública de últimas notícias/informes do COR em https://cor.rio/ultimas-noticias/.
- Nenhuma permissão adicional foi solicitada.
- Nenhum serviço pago, chave de API ou assinatura foi incluído.
- Versão de teste incrementada para 0.4.6-dev, versionCode 13, identificador de teste .test6.

## O que esta integração faz e não faz

Faz:
- Oferece acesso direto, a partir do cockpit Horizonte, às câmeras e aos dados que a Prefeitura decidiu disponibilizar ao público no COR.Rio.
- Oferece acesso aos informes públicos do COR sobre trânsito, interdições, ocorrências, clima e operações especiais.

Ainda não faz:
- Não importa automaticamente imagens ou notificações do aplicativo COR.Rio para dentro do HUD.
- Não lê dados privados nem usa engenharia reversa do aplicativo.
- Não transforma boletins públicos em alertas georreferenciados automáticos dentro do Horizonte.
- Não afirma que cada câmera está online ou cobre o trajeto sem confirmação no aplicativo oficial.

## Próxima evolução técnica

1. Solicitar ao COR/IplanRio documentação de API, feed de ocorrências ou mecanismo oficial de compartilhamento de eventos para aplicativos de terceiros.
2. Investigar os conjuntos de dados públicos do DATA.RIO e os boletins públicos do COR, verificando formato, licença, frequência e campos de localização.
3. Integrar somente feeds documentados e acessíveis sem cobrança; guardar fonte, data/hora de publicação e última verificação.
4. Cruzar eventos georreferenciados com a posição GPS e, quando possível, com a rota confirmada pelo usuário.
5. Manter o app COR.Rio como complemento visual oficial enquanto não existir API pública autorizada.

## Fontes oficiais consultadas

- FAQ COR-Rio: https://cor.rio/faq/ — operação 24/7, integração de órgãos, dados de ocorrências, tráfego/transporte, radar meteorológico, estações, pluviômetros e notificações geolocalizadas; medições do Alerta Rio a cada 15 minutos.
- Aplicativo oficial COR.Rio: https://play.google.com/store/apps/details?id=bugarin.t.comando — publicado pela IplanRio; acesso gratuito; descrição das funções de dados e alertas.
- Publicação COR de 06/07/2025: https://cor.rio/centro-de-operacoes-e-resiliencia-da-prefeitura-do-rio-disponibiliza-nova-versao-do-aplicativo-cor-rio/ — app gratuito com câmeras municipais, trânsito, interdições, previsão, estágios operacionais e níveis de calor.
- Informes do COR: https://cor.rio/ultimas-noticias/
- Serviço municipal de desvios e interdições: https://carioca.rio/servicos/informacoes-sobre-desvios-e-interdicoes-de-vias/
- DATA.RIO: https://www.data.rio/

## Critério de validação

A compilação CI precisa passar. Depois, instalar o APK em Android 11 e verificar:
- controle COR abre o aplicativo oficial se instalado;
- se não instalado, abre a página Google Play;
- controle INFORMES abre a página pública;
- o Horizonte continua funcionando ao retornar do aplicativo COR;
- nenhum botão encobre controles essenciais nem interrompe a localização/HUD.

Acesso externo ao COR é uma integração inicial por aplicativo/portal oficial, não uma integração interna de API. Essa distinção deve permanecer explícita até autorização e testes de um feed direto.
## Atualização de pesquisa e atalhos municipais

A documentação pública atual do COR confirma:
- O aplicativo COR.Rio apresenta ocorrências, condições de tráfego/transporte, previsão do tempo, radar meteorológico, estações e pluviômetros; também envia notificações geolocalizadas.
- O Alerta Rio mantém 33 estações telemétricas, com envio de dados à central a cada 15 minutos.
- O portal COR publica notícias, previsão, radar e interdições.
- O DATA.RIO disponibiliza conjuntos de dados municipais e catálogo por tema; o Datalake possui orientação para acesso por BigQuery, Python, R e Power BI, mas pode exigir conta institucional para determinadas áreas. Não assumir que todo o Datalake é aberto sem credenciais.
- A parceria COR/PMERJ formaliza compartilhamento de dados e imagens entre instituições, não acesso irrestrito por aplicativos independentes.

Fontes oficiais verificadas em 16/12/2026:
- FAQ COR: https://cor.rio/faq/
- App COR: https://cor.rio/app/
- DATA.RIO: https://www.data.rio/
- Datalake: https://www.dados.rio/datalake
- Parcerias COR: https://cor.rio/parcerias/
- Política de privacidade/termos COR: https://cor.rio/politica-de-privacidade/

### Novos atalhos na faixa de controles

- ALERTA RIO: abre o portal oficial do sistema municipal de monitoramento de chuva.
- DADOS RIO: abre o portal municipal de dados abertos.
- Ambos são apenas atalhos para fontes públicas; nenhuma coleta automática ou API foi implementada nesta alteração.

### Restrição de uso de conteúdo COR

A política pública do COR estabelece restrições à reprodução, cópia, distribuição, transformação ou disponibilização de conteúdo sem autorização ou permissão legal. Por isso, o Horizonte abre o aplicativo/portal oficial e não copia nem retransmite imagens, conteúdo ou dados proprietários. Para integração automática, deve-se solicitar autorização ou identificar um conjunto de dados expressamente aberto.
### Segurança pública: fontes oficiais gratuitas

- ISP Dados (Instituto de Segurança Pública do RJ): https://www.ispdados.rj.gov.br/ — estatísticas e séries históricas de registros criminais.
- Portal de Dados Abertos do Estado / SEPM: https://www.dadosabertos.rj.gov.br/pt_BR/dataset/dados-incidencias-criminais — conjuntos de incidências e indicadores operacionais da PMERJ; a periodicidade declarada para a base é semestral e a licença aparece como não especificada.
- Esses dados são úteis para mapa de risco histórico e análise por área/período, mas não devem ser rotulados como alerta de crime em tempo real nem usados para afirmar que um crime ocorreu em determinado endereço quando a base não fornece precisão espacial suficiente.
- Adicionado o atalho SEGURANÇA na faixa de controles, abrindo o portal ISP Dados. Não há extração automática de dados nesta etapa.