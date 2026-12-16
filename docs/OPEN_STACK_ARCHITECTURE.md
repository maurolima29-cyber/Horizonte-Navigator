# Horizonte Navigator — direção técnica e registro de desenvolvimento

## Regra de custo
O produto não poderá exigir assinatura, chave comercial, cobrança por rota, hospedagem paga ou serviço pago para suas funções essenciais. Serviços públicos gratuitos são dependências sujeitas a disponibilidade, limites e termos; não serão descritos como infraestrutura garantida ou ilimitada.

## Arquitetura em avaliação
- Renderização cartográfica integrada: MapLibre Native Android (BSD-2-Clause).
- Cartografia: OpenStreetMap / OpenMapTiles.
- Estilo e tiles sem chave: OpenFreeMap (instância pública gratuita; termos e limites próprios).
- Roteamento em desenvolvimento: Valhalla HTTP API pública da FOSSGIS, sem chave, acionada apenas por ação explícita do usuário; requer identificação X-Client-Id e fair use. Não há SLA e o acesso pode ser limitado. O motor é aberto e pode ser auto-hospedado, mas isso exigiria infraestrutura própria.
- Geocodificação inicial: Nominatim público, somente busca pontual acionada pelo usuário, sem autocomplete, com User-Agent identificável e intervalo mínimo local de 1,1 s. A política limita a aplicação inteira a 1 req/s; este limitador local não garante escala multiusuário. Para distribuição ampla, substituir por geocodificador próprio/offline ou serviço público com política compatível.
- Sensores: APIs Android locais (GNSS, rotação, bússola, acelerómetro/giroscópio quando presentes).
- Voz: Android TextToSpeech inicialmente; avaliar modelos abertos locais depois.
- Clima: Open-Meteo, sujeito às condições e limites publicados.
- Segurança/ocorrências: fontes oficiais abertas com origem, data, cobertura e estado de verificação visíveis. Estatística histórica nunca será exibida como ocorrência ao vivo.

## Implementação iniciada na branch development/horizonte-cockpit-open-stack
A primeira alteração substitui o formulário que apenas abria o Google Maps por uma tela Android nativa com MapLibre, mapa OpenFreeMap e painel visual de velocidade GNSS, precisão GPS e rumo da bússola. A segunda etapa adiciona seleção de destino por endereço ou toque prolongado no mapa, consulta de rota Valhalla com até duas alternativas, desenho da rota no mapa, comparação por distância/tempo e leitura por voz da primeira instrução. Isso ainda é prévia de rota, não navegação curva a curva contínua: faltam progressão automática das manobras, detecção de desvio e recálculo automático.

## Limitações técnicas e operacionais
- A API pública Valhalla da FOSSGIS é uma demonstração gratuita sob fair use, sem SLA. Para aplicativo publicado, a documentação solicita contato prévio por GitHub Discussions e cabeçalho X-Client-Id identificando o aplicativo. A consulta só deve ocorrer após ação do usuário.
- O serviço Valhalla calcula alternativas para origem/destino; alternativas podem não existir em certos percursos e não estão disponíveis para todos os tipos de rota. Transporte público depende de dados GTFS incorporados no servidor e pode não cobrir a região solicitada.
- A busca Nominatim pública tem limite de no máximo uma solicitação por segundo para a aplicação inteira, exige identificação do cliente e proíbe autocomplete no cliente. O controle local no aparelho não garante limite global em um app multiusuário.
- OpenFreeMap declara serviço público gratuito sem chave, mas sem SLA; offline é limitado a pacotes de até 3.000 tiles e 50 MB por solicitação, até quatro requisições paralelas, com User-Agent identificável.
- Não usar tiles padrão do tile.openstreetmap.org para pré-carregamento/offline; a política oficial proíbe bulk download e offline nesse servidor.
- OSRM público é demonstração com limites e sem garantia. A app deve mostrar indisponibilidade e não gerar cobrança como fallback.
- Leituras de altitude, inclinação e atitude dependem dos sensores reais do telefone; qualquer estimativa deve ser identificada como estimativa, nunca como instrumento aeronáutico certificado.
- Dados de crime, clima, tráfego e câmeras só serão apresentados com fonte e horário. Câmeras apenas quando o acesso for público e autorizado.

## Referências consultadas
- MapLibre Navigation Android (MIT): https://github.com/maplibre/maplibre-navigation-android
- MapLibre Native Android: https://maplibre.org/maplibre-native/android/examples/getting-started/
- OpenFreeMap: https://openfreemap.org/
- OpenFreeMap quick start: https://openfreemap.org/quick_start/
- OpenStreetMap tile usage policy: https://operations.osmfoundation.org/policies/tiles/
- Roadstr (referência de arquitetura de navegação aberta, licença MIT): https://github.com/roadstrapp/roadstr-app
- OpenStreetMap Android software index: https://wiki.openstreetmap.org/wiki/Android

## Critérios para qualquer APK final
1. Build reproduzível e assinatura consistente.
2. Instalação e abertura no Android 11.
3. Mapa carrega, movimenta e mantém atribuição cartográfica.
4. Sensores só exibem valores reais e disponibilidade correta.
5. Rota, recálculo e orientação por voz testados em trajetos de teste.
6. Testes de indisponibilidade de rede e serviços públicos.
7. Recursos de segurança validam origem, timestamp e status.
8. Nenhuma chave ou serviço com cobrança obrigatória.
9. APK final único, completo e instalável; builds de desenvolvimento não serão apresentados ao usuário como entrega final.


## Etapa de rotas implementada no código (ainda aguardando build e testes)
- `RoutePlanner.java`: geocodificação pontual por Nominatim; POST para Valhalla; retorno de alternativas, distância, duração, geometria e passos; decodificação de polyline6 como fallback.
- `MainActivity.java`: campo de destino, seleção de modo (carro, moto beta, pedestre, multimodal experimental), marcação por toque prolongado no mapa, botões de alternativas, desenho da rota e TextToSpeech local para a primeira instrução.
- A etapa seguinte adicionou progressão automática dos passos por proximidade GPS (gatilho de 140 m), fala local da manobra seguinte, contagem GNSS de satélites visíveis/usados e tentativa de recálculo quando a distância ao traçado supera 75 m por três leituras consecutivas, com intervalo mínimo de 30 s entre consultas. A identificação detalhada por constelação ainda não foi implementada. Esses limiares são heurísticos preliminares e exigem teste de campo; a distância ao traçado usa a proximidade dos pontos da geometria recebida e pode sofrer influência da precisão do GPS. O recálculo usa o último ponto final da rota como destino. O build desta alteração ainda precisa ser confirmado.
\n## Incrementos recentes do painel\n- A distância de desvio passou a ser estimada em relação ao segmento mais próximo da geometria da rota, em vez de comparar somente com os vértices. É uma aproximação plana local e ainda requer validação em campo.\n- O painel consulta condições meteorológicas atuais por coordenadas, no máximo uma vez a cada 15 minutos por sessão, com temperatura, precipitação, vento e atribuição Open-Meteo. Os dados são de modelo meteorológico e não substituem alertas oficiais da Defesa Civil/INMET. A API gratuita do Open-Meteo é somente para uso não comercial; se a distribuição pretendida for comercial, essa fonte não poderá ser usada no plano gratuito.\n
## Fontes oficiais pesquisadas para trânsito, clima severo e segurança no Rio
- O COR-Rio confirma que o aplicativo oficial COR.Rio oferece ocorrências, condições de tráfego/transporte, previsão do tempo, radar meteorológico e notificações geolocalizadas em tempo real. Isso confirma a existência dos dados no serviço oficial, mas não confirma uma API pública irrestrita para aplicativos de terceiros. Não fazer scraping nem reutilizar feeds privados. A integração direta no Navigator depende de endpoint/documentação pública ou autorização formal.
- Em chamada pública do Desafio COR, a Prefeitura descreve dados que podem ser disponibilizados aos participantes, incluindo histórico de ocorrências meteorológicas, dados de chuva do Alerta Rio em tempo real, localização e influência de pluviômetros, suscetibilidade a deslizamentos, GPS de ônibus e GTFS. A disponibilidade é condicionada ao programa/desafio e não deve ser tratada como API aberta permanente.
- O ISP Dados disponibiliza séries oficiais de registros criminais e atividade policial. As estatísticas são consolidadas e revisadas; os indicadores gerais são divulgados mensalmente e o ISP Conecta informa atualização trimestral após erratas. A geografia pública é agregada por áreas de segurança (AISP/CISP etc.); a localização exata de crimes é reservada às forças de segurança. Portanto, o Navigator poderá exibir estatísticas históricas agregadas com período, área e fonte, mas não inventar pinos de crimes em endereços nem rotular esses dados como alertas ao vivo.
- Fontes oficiais consultadas: https://cor.rio/faq/ ; https://cor.rio/wp-content/uploads/2025/12/Chamada-Publica-VIII-Desafio-COR-Versao17072025-Rev-PG_PADM-VERSAO-1_101125.pdf ; https://www.ispdados.rj.gov.br/ ; https://ispconecta.rj.gov.br/ ; https://www.ispdados.rj.gov.br/metodDivulDados.html
