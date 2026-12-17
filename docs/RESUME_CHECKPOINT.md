# HORIZONTE — CHECKPOINT DE RETOMADA

Última atualização: 17/12/2026 — teste físico parcial recebido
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
- O usuário forneceu captura real do HUD sobre o Google Maps: painel sobreposto, posição, precisão GPS, rumo e altitude aparecem. O teste físico do compartilhamento do destino também foi exercitado, mas a obtenção das coordenadas do destino falhou; integração ainda não concluída.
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

Últimos commits de código: `307a6b541994abb546f348ec8daa7adf7011f38d` (exibe link curto) e `b1e19e00bc7b8a3f4a9ae8d05d896fd30997a075` (tentativa de resolver redirecionamentos de links curtos).
Diário: `docs/IMPLEMENTATION_LOG_2026-12-17_MAPS_SHARE.md`
Workflow 113 (commit anterior à correção do parser) passou, mas seu APK não é a versão candidata final.
Workflow 127 concluído com sucesso para o código `b1e19e00bc7b8a3f4a9ae8d05d896fd30997a075`: build Gradle aprovado, assinatura APK v1/v2 verificada, metadados lidos (package `br.com.projetohorizonte.navigator.test9`, versionName `0.4.9-dev`, minSdk 23, targetSdk 30), APK íntegro e verificações do workflow aprovadas. Artefato `HorizonteNavigator-development-validation`, ID `17135569175`, 18.724.995 bytes, não expirado; URL `https://github.com/maurolima29-cyber/Horizonte-Navigator/actions/runs/50095688940/artifacts/17135569175`.
Testes locais de padrões de coordenadas passaram para URLs completas, padrão `!3d!4d`, par decimal e casos sem coordenadas. Ainda não houve instalação nem teste físico no Android 11. O APK candidato mais recente foi extraído e disponibilizado para teste; SHA-256: `4e1ee8924167a1b827cb70b97ffabbe089ddfbb6a255c68f8ffef9bc4aeec2a5`.
Diário atualizado com a falha de escape encontrada e corrigida: `docs/IMPLEMENTATION_LOG_2026-12-17_MAPS_SHARE.md`.

## Resultado do teste físico — captura do usuário (17/12/2026)
- Google Maps permaneceu como tela principal e o HUD do Horizonte apareceu sobre o mapa.
- O painel exibiu velocidade, rumo, precisão GPS (±5 m), posição (-22.86338, -43.26765) e altitude (16 m).
- O destino compartilhado foi exibido como “R. Alm. Saddock de Sá - Ipanema, Rio de Janeiro - RJ, 22411-040”.
- Falha observada: o nome/endereço chegou, mas as coordenadas do destino não; distância direta/azimute ficaram indisponíveis.
- O aviso anterior “sem coordenadas ou GPS” era ambíguo/incorreto neste caso, pois o GPS estava ativo. Corrigido para distinguir “aguardando coordenadas do destino” de “aguardando sinal GPS”.
- Implementado fallback de geocodificação Android (Geocoder) do endereço compartilhado, sem API paga/chave. A resolução depende da disponibilidade do serviço de geocodificação no aparelho/rede.
- Novo código: HostActivity commit 1c02420df6e978c6b736361ca5c1d62227d4937c; HUD commit 8eccae7e92e00f1c21638cd46b2eeb5aa6fb62cf.
- **Pendente:** compilar e validar CI desta correção; depois gerar novo APK e repetir o compartilhamento no Android 11 para verificar se o endereço vira coordenadas e o HUD calcula distância/azimute.

## Próxima ação obrigatória
1. Verificar workflow acionado pelos dois commits de correção.
2. Se build/validação falhar, corrigir e repetir.
3. Se passar, verificar artefato, assinatura/metadados e ausência de Accessibility Service.
4. Entregar o APK corrigido e pedir novo teste físico do mesmo destino ou de outro endereço conhecido.
5. Só declarar a integração concluída quando o HUD mostrar distância/azimute calculados a partir de coordenadas de destino confirmadas.


## Build da correção Geocoder — 17/12/2026
- Workflow run 50105817651: concluído com sucesso. Job build e etapas “Verify APK signature, package metadata, and no Accessibility service” e upload do artefato passaram.
- Commit de código HUD: 8eccae7e92e00f1c21638cd46b2eeb5aa6fb62cf; HostActivity: 1c02420df6e978c6b736361ca5c1d62227d4937c.
- Artefato: 17141401924 (HorizonteNavigator-development-validation), extraído e APK colocado em /mnt/data/Horizonte-Navigator-0.4.10-dev-MapsShare-Geocoder.apk.
- SHA-256 do APK entregue: 7880f8fe88b1109eacf1b2c8e4a4797427b3b24c0737d7661212df759f6c49d1.
- Metadados do projeto: applicationId br.com.projetohorizonte.navigator.test9, versionCode 16, versionName 0.4.9-dev, minSdk 23, targetSdk 30. APK debug/teste.
- O CI confirmou assinatura/metadata e ausência de Accessibility Service. O teste real anterior confirmou HUD e GPS, mas o novo fallback Geocoder ainda precisa ser validado no aparelho; não declarar integração concluída antes dessa confirmação.


## Segundo teste físico e correção do link curto — 17/12/2026
- Nova captura do usuário confirma: HUD e GPS continuam operacionais (posição exibida, precisão aproximada ±6 m); o texto recebido foi somente a URL curta maps.app.goo.gl e o destino ficou sem coordenadas.
- Diagnóstico no código: a expressão regular do extrator de URL estava escapada em excesso no literal Java, fazendo o matcher procurar a sequência literal \\S em vez de caracteres não brancos. Assim, o resolvedor HTTP nem chegava a ser chamado. Este defeito explica a falha observada, apesar do build anterior aprovado.
- Corrigido em HostActivity: matcher URL usa agora o escape Java correto; extractPlaceLabel também tenta ler q/query/destination da URL expandida. Ajustado escape da expressão que distingue uma query de coordenadas.
- Commits: fe05db5c2adaad0b2d2185bace3780cc4edfc0f7 e c8775802102720db93a47d272d4d35dea02d5273.
- **Pendente:** CI/build após esta correção; em seguida novo APK e teste físico para confirmar redirecionamento e cálculo. O build Geocoder anterior não corrigia o matcher que impedia o link curto de ser processado.


## Build da correção do link curto — 17/12/2026
- Workflow run 50115264244 concluído com sucesso; todas as etapas do job build passaram, incluindo assinatura, metadados e verificação de ausência de Accessibility Service.
- Artefato GitHub: 17143918492 (HorizonteNavigator-development-validation), APK extraído e verificado no ambiente de trabalho.
- APK entregue: Horizonte-Navigator-0.4.11-dev-MapsShare-Fix.apk; SHA-256 92ce24a749b91bd2288ddf8bfeb02f05535a27bc9d463d009717e169697051b4.
- Correção de matcher URL e extração de parâmetros query incluída. Build aprovado não substitui o novo teste físico: ainda é necessário compartilhar o mesmo local do Google Maps e confirmar coordenadas, distância e azimute no HUD.


## Teste físico aprovado — compartilhamento Google Maps (17/12/2026)
- Captura do usuário após instalar o APK 0.4.11-dev confirma que o Horizonte recebeu e interpretou o destino “R. Alm. Saddock de Sá - Ipanema, Rio de Janeiro - RJ, 22411-040”.
- HUD exibiu posição atual -22.86337, -43.26768; precisão GPS aproximada ±7 m; velocidade 1 km/h; rumo 191°; distância direta 14,6 km; azimute 153°.
- Resultado: compartilhamento Google Maps → Horizonte, obtenção de coordenadas do destino e cálculo de distância direta/azimute aprovados em teste real no aparelho.
- Limite funcional: 14,6 km é distância em linha reta, não distância/tempo por ruas. O azimute 153° é direção geográfica direta ao destino, não instrução de navegação viária.
- Observação separada: altitude mostrada nesta captura foi -10 m; deve ser investigada em etapa de calibração/qualidade GNSS, sem invalidar o teste de compartilhamento.
- A integração Maps Share (recebimento do destino, coordenadas, distância direta e azimute) está validada no aparelho. Navegação viária curva a curva e cálculo de rota não foram comprovados por esta captura.


## Marco validado — Maps Share (17/12/2026)
- Teste físico com APK 0.4.11-dev aprovado: destino do Google Maps foi interpretado; HUD calculou 14,6 km em linha reta e azimute 153° com GPS ativo. Posição reportada -22.86337, -43.26768 e precisão horizontal aproximada ±7 m.
- Não confundir distância direta com rota viária ou ETA. O teste não comprova navegação curva a curva.
- Captura indicou altitude -10 m; valor isolado não foi tratado como erro confirmado, mas motivou melhoria de transparência da precisão vertical.

## Próxima frente de desenvolvimento — Qualidade GNSS no HUD
- Código adicionado em HorizonHudService: contagem de satélites GNSS visíveis e usados no fix (Android API 24+); callback é removido no encerramento do serviço.
- Altitude agora deve apresentar precisão vertical quando Android 8+ fornecer Location.hasVerticalAccuracy(); quando não fornecer, identifica explicitamente “precisão vertical n/d”, em vez de sugerir precisão inexistente.
- Commit de código: 676206fecd4083eae0dab0f50708abdfac980f7f.
- Status: código enviado; compilação CI ainda precisa ser localizada/confirmada. Depois, testar no aparelho se a contagem GNSS aparece e se a altitude informa corretamente a disponibilidade da precisão vertical.
- Próximas fases após esse marco: melhorar painel cockpit e ergonomia do HUD; então integrar dados públicos de trânsito/alertas e mapa de riscos com fonte, data/hora e distinção entre histórico e evento atual. Não declarar dados em tempo real sem feed técnico validado.


## Correção do build GNSS — 17/12/2026
- Primeiro build 50124160684 falhou na compilação Java porque duas quebras de linha foram gravadas literalmente como barra-n em HorizonHudService.java (linhas 46 e 132). Não foi falha da API GNSS.
- Corrigido no commit 5c6343163696a7bd0990d77322b9ede1b70f73bb: substituídos os caracteres literais por quebras de linha reais.
- Novo build push 50125114696 em execução; ainda não aprovado.
- Regra de qualidade: não distribuir APK GNSS até CI completar build, assinatura, metadados e inspeção de permissões.
