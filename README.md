# Horizonte Navigator — desenvolvimento

O Horizonte Navigator está sendo reconstruído como navegador integrado com mapa aberto e painel de instrumentos inspirado em cockpit. O requisito é não exigir pagamentos, assinaturas ou APIs comerciais para as funções essenciais.

## Estado desta branch

Branch: `development/horizonte-cockpit-open-stack`

Implementado no código (aguardando compilação e validação desta etapa):
- MapLibre Native Android com renderizador OpenGL.
- Estilo cartográfico OpenFreeMap baseado em dados OpenStreetMap.
- Interface de navegação com mapa central amplo, com instrumentos de cockpit distribuídos nas laterais e painéis compactos sobrepostos.
- Cockpit terrestre em trilhos laterais: velocidade e rumo à esquerda; precisão GPS e satélites GNSS à direita; busca e modo de transporte no topo; painel compacto de rota na base.
- Instrução da próxima manobra, resumo da rota, alternativas e comandos de voz integrados ao painel.
- Centralização da posição.
- Seleção de destino por endereço (busca pontual) ou toque prolongado no mapa.
- Consulta de rotas ao motor aberto Valhalla, com até duas alternativas quando disponíveis.
- Modos carro, motocicleta beta, pedestre e transporte multimodal experimental.
- Comparação das opções por distância e duração estimada.
- Desenho da rota selecionada no mapa.
- Leitura local por voz das instruções de manobra conforme o GPS se aproxima dos pontos retornados pelo servidor.
- Progressão automática dos passos da rota com gatilho de proximidade.
- Detecção preliminar de afastamento do traçado e tentativa de recálculo automático, com intervalo mínimo de 30 segundos entre tentativas.
- Contagem de satélites GNSS visíveis/usados e resumo por constelação GPS, Galileo, GLONASS e BeiDou, quando suportado pelo aparelho.
- Condições meteorológicas atuais (temperatura, precipitação e vento) consultadas a cada 15 minutos, com atribuição Open-Meteo.

## Estado visual desta revisão

A tela foi reorganizada para aproximar a experiência de uso de um navegador de mapas: mapa em tela cheia, pesquisa no topo e painel de instrumentos sobreposto. Esta alteração ainda precisa de compilação CI e avaliação visual no Android 11; não é validação de usabilidade nem entrega final.

## O que ainda não está implementado

- Refinamento da progressão das manobras e detecção de desvio, com testes de campo em diferentes condições de GPS.
- Trânsito ao vivo, obras, bloqueios e acidentes.
- Camadas de segurança com ocorrências confirmadas e estatísticas históricas separadas.
- Clima, alagamentos e câmeras públicas autorizadas.
- Identificação detalhada por constelação GNSS (GPS, Galileo, GLONASS, BeiDou etc.) e qualidade por sinal.
- Mapas e roteamento offline.
- Testes de campo no aparelho Android 11 do usuário.

**Esta branch é desenvolvimento interno e não é um APK de entrega.** Nenhum build de desenvolvimento deve ser apresentado como o aplicativo completo solicitado.

## Fontes e custos

Consulte [docs/OPEN_STACK_ARCHITECTURE.md](docs/OPEN_STACK_ARCHITECTURE.md). As APIs públicas Valhalla e Nominatim são gratuitas sob fair use, mas têm limites e não oferecem SLA. A consulta meteorológica Open-Meteo é gratuita sem chave apenas para uso não comercial, limitada a 10.000 chamadas/dia e exige atribuição CC BY 4.0. A API Nominatim exige no máximo 1 requisição por segundo para a aplicação inteira e proíbe autocomplete no cliente; a limitação local não garante escala multiusuário. O serviço Valhalla pede identificação X-Client-Id e contato prévio quando o app for publicado. A disponibilidade de transporte público depende de dados GTFS no servidor.

## Build

O workflow Android valida compilação, assinatura de teste e metadados do APK. Um build bem-sucedido prova apenas que o pacote foi compilado; não prova a conclusão das funções nem substitui testes no aparelho.


### Revisão 0.4.4-dev — correções em validação

- Mapa continua como superfície principal, com trilhos laterais de velocidade, rumo, precisão GPS, GNSS e altitude quando fornecida pelo aparelho.
- O controle `COCKPIT: ON/OFF` agora existe na interface; a preferência é salva localmente.
- A seleção de uma alternativa apresenta somente uma prévia. A navegação e a primeira orientação por voz começam apenas após o toque explícito em `INICIAR`.
- Painel inferior foi compactado para liberar mais área útil ao mapa.
- Esta revisão ainda exige compilação CI e teste visual/funcional no Android 11. Não declarar a experiência aprovada apenas pela compilação.

### Limitações ainda abertas

Trânsito ao vivo, obras, bloqueios, acidentes, camadas de segurança, ocorrências recentes verificadas e estatísticas históricas ainda não estão integrados. Também faltam testes de campo de manobras, desvio, recálculo, qualidade GNSS e compatibilidade de transporte público. Conectividade via satélite depende de hardware, serviço e cobertura compatíveis; não é simulada pelo aplicativo.
