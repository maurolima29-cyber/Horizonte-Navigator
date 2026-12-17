# HORIZONTE — CHECKPOINT DE RETOMADA

Última atualização: 17/12/2026
Branch de trabalho atual: `development/maps-share-horizonte-context`
Base funcional preservada: `prototype/google-maps-host-phase-b`

## Regra obrigatória de retomada
1. Ler este arquivo antes de iniciar nova tarefa.
2. Conferir branch, HEAD, workflows e artefatos reais.
3. Consultar o diário de implementação e os testes físicos informados pelo usuário.
4. Retomar a próxima ação abaixo sem pedir ao usuário para repetir informações já registradas.
5. Distinguir implementação, compilação, artefato, instalação, teste físico e validação final.
6. Não afirmar execução em segundo plano nem monitoramento contínuo.
7. Atualizar este checkpoint ao final de cada ciclo significativo.

## Estado funcional anterior confirmado
- Usuário confirmou no Android 11 que o HUD flutua sobre o Google Maps, pode ser arrastado e fechado.
- A branch `prototype/google-maps-host-phase-b` contém modo compacto, latitude/longitude e altitude condicional.
- Workflow 108 passou no CI e gerou artefato `HorizonteNavigator-development-validation`, ID `17135150422` (18.722.994 bytes; não expirado na última consulta).
- Ainda falta confirmação do usuário de teste físico do APK 108 com modo compacto e instrumentos de posição/altitude.
- O Google Maps continua sendo o navegador principal; MapLibre permanece como alternativa.

## Atividade atual — interação Maps → Horizonte
**Branch isolada:** `development/maps-share-horizonte-context`

Implementado no código:
- HostActivity recebe `ACTION_SEND` / `text/plain`, tornando o Horizonte disponível no menu Compartilhar do Android.
- O texto/link recebido é preservado localmente.
- O app tenta extrair coordenadas de padrões de URL/texto de mapas e valida latitude/longitude.
- O HUD exibe o destino compartilhado.
- Com coordenadas e GPS, calcula distância geodésica aproximada e azimute inicial usando recursos Android locais.
- Se o conteúdo for um link curto sem coordenadas interpretáveis, informa indisponibilidade; não inventa distância nem destino.

Últimos commits de código: `a04cca5fb6d666bc69f6dfc998fff86293dfd34e` (correção do parser), `c6d513f095fc6ffd6a639aaa309459d331ba8292` (nome do local), `6e11cfbfc3b653025272c0737a8ee8e0b3ab04fe` (rótulo de distância direta) e `35efcfd4ab3079885f08b8c84cd7c00201188201` (fallback).
Diário: `docs/IMPLEMENTATION_LOG_2026-12-17_MAPS_SHARE.md`
Workflow 113 (commit anterior à correção do parser) passou, mas seu APK não é a versão candidata final.
Workflow 119 concluído com sucesso para o código `35efcfd4ab3079885f08b8c84cd7c00201188201`: build Gradle aprovado, assinatura APK v1/v2 verificada, metadados lidos (package `br.com.projetohorizonte.navigator.test9`, versionName `0.4.9-dev`, minSdk 23, targetSdk 30), APK ZIP íntegro, verificações de ausência de Accessibility Service/configuração aprovadas. Artefato `HorizonteNavigator-development-validation`, ID `17134624694`, 18.725.268 bytes, não expirado; URL `https://github.com/maurolima29-cyber/Horizonte-Navigator/actions/runs/50094765714/artifacts/17134624694`.
Testes locais de padrões de coordenadas passaram para URLs completas, padrão `!3d!4d`, par decimal e casos sem coordenadas. Ainda não houve instalação nem teste físico no Android 11. O APK foi extraído e disponibilizado para teste; SHA-256: `8810746b08aa06cb7831c05968eba1d74092b19e0880106dd03014276d01706f`.
Diário atualizado com a falha de escape encontrada e corrigida: `docs/IMPLEMENTATION_LOG_2026-12-17_MAPS_SHARE.md`.

## Próxima ação obrigatória
1. A compilação/validação automatizada do código atual já passou no run 119. O que falta para fechar esta integração é o teste físico no Android 11 com o APK gerado.
2. Se falhar, ler logs, corrigir, compilar novamente e repetir.
3. Se passar, verificar artefato, assinatura/metadados e ausência de Accessibility Service.
4. Solicitar teste físico no Android 11:
   - compartilhar um local do Google Maps com Horizonte;
   - confirmar recebimento do texto/destino;
   - verificar distância/direção quando coordenadas estiverem disponíveis;
   - testar link curto sem coordenadas e confirmar mensagem de indisponibilidade;
   - testar modo compacto, expandir, arrastar e fechar.
5. Registrar o resultado informado pelo usuário antes de declarar a integração validada.

## Limites da integração
- Compartilhamento explícito é a primeira interação real de entrada; não equivale a sincronização automática da rota ativa.
- Não ler ETA, manobras, trânsito ou estado interno do Maps.
- Não usar Accessibility Service, captura de tela ou scraping.
- O azimute é direção geográfica aproximada ao ponto, não instrução de rota.
- Tudo deve ser gratuito; sem APIs pagas, chaves ou assinaturas obrigatórias.

## Histórico
- `docs/IMPLEMENTATION_LOG_2026-12-17_MAPS_SHARE.md`
- `docs/IMPLEMENTATION_LOG_2026-12-17_PHASE_C.md`
- `docs/GOOGLE_MAPS_HOST_PHASE_B.md`
- `docs/GOOGLE_MAPS_HOST_ARCHITECTURE.md`
- `docs/COR_PUBLIC_INFORMATION_INTEGRATION.md`
