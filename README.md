# Horizonte Navigator — desenvolvimento

O Horizonte Navigator está sendo reconstruído para ser um navegador integrado com mapa aberto e painel de instrumentos inspirado em cockpit. O requisito de produto é não exigir pagamentos, assinaturas ou APIs comerciais para as funções essenciais.

## Estado desta branch

Branch: `development/horizonte-cockpit-open-stack`

Primeira base técnica implementada:
- MapLibre Native Android com renderizador OpenGL, para compatibilidade ampla com Android 11.
- Estilo cartográfico OpenFreeMap, baseado em dados OpenStreetMap e sem chave comercial.
- Painel inicial com leitura de velocidade e precisão obtidas do GPS do aparelho.
- Indicador de rumo obtido do sensor de rotação do aparelho.
- Centralização do mapa na última localização disponível.
- Permissões de localização solicitadas ao usuário.

## O que ainda não está implementado nesta branch

- Planejamento de rotas e escolha entre alternativas.
- Orientação curva a curva e voz de navegação.
- Recálculo automático de rota.
- Modos de transporte completos.
- Camadas de trânsito, obras, bloqueios, acidentes e riscos.
- Dados de segurança, clima, alagamentos e câmeras autorizadas.
- GNSS multi-constelação com diagnóstico detalhado.
- Pacotes offline e persistência de mapas.
- Testes de campo no aparelho Android 11 do usuário.

**Esta branch é desenvolvimento interno e não é um APK de entrega.** Nenhum build de desenvolvimento deve ser apresentado como o aplicativo completo solicitado.

## Arquitetura e custos

Consulte [docs/OPEN_STACK_ARCHITECTURE.md](docs/OPEN_STACK_ARCHITECTURE.md). As fontes públicas podem impor limites, alterar condições ou ficar indisponíveis; o aplicativo deve informar falhas sem recorrer automaticamente a serviços pagos.

## Build

O workflow Android valida compilação, assinatura de teste e metadados do APK. Um build bem-sucedido prova apenas que o pacote foi compilado; não prova a conclusão das funções nem substitui testes no aparelho.
