# Horizonte Navigator — direção técnica e registro de desenvolvimento

## Regra de custo
O produto não poderá exigir assinatura, chave comercial, cobrança por rota, hospedagem paga ou serviço pago para suas funções essenciais. Serviços públicos gratuitos são dependências sujeitas a disponibilidade, limites e termos; não serão descritos como infraestrutura garantida ou ilimitada.

## Arquitetura em avaliação
- Renderização cartográfica integrada: MapLibre Native Android (BSD-2-Clause).
- Cartografia: OpenStreetMap / OpenMapTiles.
- Estilo e tiles sem chave: OpenFreeMap (instância pública gratuita; termos e limites próprios).
- Roteamento: OSRM e/ou Valhalla; avaliar uso público sob fair use e possibilidade de rotas offline.
- Geocodificação: Nominatim, sem autocomplete e com respeito ao limite de uso e identificação do cliente.
- Sensores: APIs Android locais (GNSS, rotação, bússola, acelerómetro/giroscópio quando presentes).
- Voz: Android TextToSpeech inicialmente; avaliar modelos abertos locais depois.
- Clima: Open-Meteo, sujeito às condições e limites publicados.
- Segurança/ocorrências: fontes oficiais abertas com origem, data, cobertura e estado de verificação visíveis. Estatística histórica nunca será exibida como ocorrência ao vivo.

## Implementação iniciada na branch development/horizonte-cockpit-open-stack
A primeira alteração substitui o formulário que apenas abria o Google Maps por uma tela Android nativa com MapLibre, mapa OpenFreeMap e painel visual de velocidade GNSS, precisão GPS e rumo da bússola. Ainda não é um produto concluído: não possui planejamento de rota, instruções curva a curva, alertas, camadas de segurança ou integração de clima.

## Limitações técnicas e operacionais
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
