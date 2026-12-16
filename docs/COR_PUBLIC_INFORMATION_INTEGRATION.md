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