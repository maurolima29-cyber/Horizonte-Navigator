# Horizonte Navigator — teste de integração com Google Maps 0.2.0

## Objetivo desta versão
O Google Maps permanece como aplicativo real de navegação. O Horizonte é um assistente complementar e envia o destino ao Google Maps instalado no aparelho.

## Alterações
- Abre primeiro o URI nativo `google.navigation:` direcionado ao pacote oficial do Google Maps.
- Usa alternativas compatíveis (URL do Maps e URI geográfica) se a primeira abertura falhar.
- Evita depender exclusivamente de `resolveActivity()`, que pode ser afetado pelas regras de visibilidade de pacotes do Android 11.
- Declara a visibilidade do pacote Google Maps no manifesto.
- A consulta da última localização só ocorre após ação do usuário e autorização.
- Corrige a leitura do resultado de permissão quando o usuário concede localização aproximada.

## Limites conhecidos
Esta versão testa somente o encaminhamento da rota ao Google Maps e a consulta pontual da última localização conhecida. Ela ainda não injeta recursos na interface interna do Maps, não monitora continuamente a rota e não possui feeds de trânsito, acidentes, segurança, câmeras, clima ou satélite. Uma futura camada complementar de acessibilidade/notificações exigirá permissões explícitas do usuário e desenvolvimento/testes separados.

## Compatibilidade e compilação
- Android mínimo: API 23.
- Teste pretendido: Android 11.
- APK de depuração gerado pelo GitHub Actions em cada push para `main`.
- Artefato: `HorizonteNavigator-debug-apk`.

Não substitui serviços de emergência.
