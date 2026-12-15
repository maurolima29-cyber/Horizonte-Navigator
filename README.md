# Horizonte Navigator — protótipo Android 0.1.0

Aplicativo Android inicial para teste em aparelho físico.

## O que esta versão faz
- Exibe uma tela inicial do Horizonte Navigator.
- Solicita permissão de localização e tenta ler a última localização conhecida.
- Abre uma rota no Google Maps a partir do destino digitado.

## O que ainda não faz
Não há monitoramento contínuo, alertas de segurança em tempo real, base de ocorrências, integração com câmeras, dados do COR.Rio, meteorologia ou conectividade via satélite. Esses recursos dependem de fontes, permissões, serviços e desenvolvimento adicionais.

## Gerar APK
O workflow em `.github/workflows/android.yml` compila o APK de depuração a cada envio à branch `main` e publica o arquivo como artefato do GitHub Actions.

Este protótipo não substitui serviços de emergência nem deve ser usado como sistema de segurança.
