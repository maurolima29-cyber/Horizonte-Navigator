# Horizonte — integração de compartilhamento Google Maps → Horizonte

Data: 17/12/2026
Branch isolada: `development/maps-share-horizonte-context`
Base: `prototype/google-maps-host-phase-b` após o checkpoint atualizado.
Último commit de código: `7966bbbe3ac3a8f12f64b92f269531fce0efb6fe`

## Objetivo

Criar um canal explícito de entrada de um local/destino compartilhado pelo Google Maps para o Horizonte, sem ler a interface interna do Maps, sem Accessibility Service e sem APIs pagas.

## Implementado no código

1. Manifesto: HostActivity aceita Android `ACTION_SEND` com MIME `text/plain`, tornando Horizonte um destino no menu Compartilhar do Android.
2. HostActivity: recebe `Intent.EXTRA_TEXT`, guarda o conteúdo compartilhado localmente e tenta identificar coordenadas em formatos presentes em URLs/textos de mapas:
   - `@latitude,longitude`
   - `!3dlatitude!4dlongitude`
   - par decimal latitude,longitude.
3. O nome/texto associado ao local é preservado. Coordenadas só são aceitas após validação dos intervalos de latitude e longitude.
4. HorizonHudService: adiciona campos DESTINO e DISTÂNCIA / DIREÇÃO.
5. Quando existem coordenadas e fix GPS atual, o painel calcula distância geodésica aproximada e azimute inicial usando `Location.distanceBetween`.
6. Se não houver coordenadas interpretáveis ou GPS, o HUD informa indisponibilidade em vez de inventar distância.
7. Preferências locais preservam o último destino compartilhado para que o HUD possa exibi-lo ao ser ativado.

## Fontes técnicas consultadas

- Android Developers — recepção de dados por ACTION_SEND e filtros de Intent: https://developer.android.com/training/basics/intents/filters
- Android Developers — Intent.ACTION_SEND: https://developer.android.com/reference/android/content/Intent
- Google Maps URLs — estrutura documentada para pesquisa e direções: https://developers.google.com/maps/documentation/urls/get-started
- Google Maps Help — compartilhamento de locais/listas e direções no Android: https://support.google.com/maps/answer/9948049

## Limites conhecidos

- Esta é uma integração por compartilhamento explícito, não leitura automática da rota ativa.
- Links curtos (por exemplo, redirecionadores) podem não conter coordenadas no texto recebido. Nesses casos o Horizonte preserva o texto/link, mas não calcula distância/direção.
- O azimute exibido é a direção geográfica aproximada do ponto compartilhado, não uma manobra de rota nem instrução de condução.
- O Google Maps continua sendo responsável por navegação, ETA, trânsito e instruções.
- Nenhuma API paga, chave ou assinatura foi adicionada.

## Verificação e testes

- Código registrado na branch isolada.
- Workflow Android do commit `7966bbbe3ac3a8f12f64b92f269531fce0efb6fe`: run `50093809568`, nº 113.
- Estado na última consulta: em andamento, ainda na preparação do Android SDK. Build/artefato ainda não confirmados.
- Teste físico ainda pendente no Android 11.

### Teste físico de aceitação

1. Instalar APK gerado pelo workflow aprovado.
2. Abrir Google Maps, selecionar um local e usar Compartilhar.
3. Escolher Horizonte na lista de aplicativos.
4. Confirmar que o Horizonte abre e informa que recebeu o destino.
5. Ativar o HUD (ou, se já ativo, aguardar atualização de GPS).
6. Confirmar nome/texto do destino e, quando coordenadas estiverem presentes, distância e direção.
7. Repetir com um link curto sem coordenadas; o app deve informar indisponibilidade sem inventar dados.
8. Confirmar que recolher/expandir, arrastar e fechar continuam funcionando e que o Google Maps não perde seus controles.

## Próxima ação

Aguardar o workflow 113; corrigir qualquer erro de compilação, gerar novo APK e repetir CI. Só depois solicitar teste físico no Android 11. Não declarar a integração concluída antes desse teste.


## Revisão adicional antes do teste no aparelho (17/12/2026)

Após inspecionar o APK da execução 113, foi identificada uma falha lógica que a compilação não detecta: as expressões regulares tinham escape duplicado, então não reconheciam dígitos/coordenadas em execução. Corrigido em `a04cca5fb6d666bc69f6dfc998fff86293dfd34e`.

Melhorias adicionais:
- Extrair o nome do lugar do segmento `/place/` de URLs completas do Google Maps, quando disponível (commit `c6d513f095fc6ffd6a639aaa309459d331ba8292`).
- Renomear o indicador para `DISTÂNCIA DIRETA / AZIMUTE`, deixando claro que não é distância nem instrução da rota rodoviária (commit `6e11cfbfc3b653025272c0737a8ee8e0b3ab04fe`).
- Simplificar o texto de fallback para links sem nome interpretável (commit `35efcfd4ab3079885f08b8c84cd7c00201188201`).

Testes locais de padrão (validação lógica independente do Android):
- URL completa com `@lat,lon`: reconhecida.
- URL com `!3dlat!4dlon`: reconhecida.
- Par decimal latitude/longitude no texto: reconhecido.
- Link curto sem coordenadas: corretamente não gera coordenadas.
- Texto aleatório sem coordenadas: corretamente não gera coordenadas.

Limitação importante: estes testes de padrão não substituem execução do app Android. O APK da execução 113 (commit anterior à correção) passou CI, mas não deve ser usado como versão final da integração. A versão candidata válida deve ser gerada pelo workflow do HEAD mais recente (commit `35efcfd4ab3079885f08b8c84cd7c00201188201` ou posterior), com assinatura e metadados novamente verificados.


## Ajuste final da versão candidata (17/12/2026)

- Se o texto compartilhado for apenas um link curto sem nome de lugar e sem coordenadas, o HUD agora exibe o próprio link (truncado visualmente quando necessário), em vez de substituir por um rótulo genérico. O link integral continua preservado em `destination_raw`.
- Commit: `307a6b541994abb546f348ec8daa7adf7011f38d`.
- Workflow 123: `50095294570`, concluído com sucesso.
- Artefato: `HorizonteNavigator-development-validation`, ID `17134648519`, 18.725.280 bytes.
- Package: `br.com.projetohorizonte.navigator.test9`; versionName `0.4.9-dev`; minSdk 23; targetSdk 30.
- Assinatura debug v1/v2 verificada; validações do workflow concluídas; arquivo APK íntegro.
- SHA-256 do APK extraído: `fac629fec8a713d09b27c676a05572872af4b27a03e6390ff99aaee9627fc5a4`.
- Testes de padrão executados em Java local: três formatos com coordenadas reconhecidos e dois casos sem coordenadas corretamente rejeitados.
- **Pendente para encerrar:** instalação e teste físico pelo usuário no Android 11. Sem isso, a integração não deve ser declarada validada em aparelho.


## Resolução de links curtos — etapa adicional (17/12/2026)

- Implementada tentativa de expansão de links `maps.app.goo.gl` e `goo.gl` via HTTPS, seguindo redirecionamentos HTTP, com timeouts de 8 segundos e sem chave/API paga.
- A tentativa ocorre em thread separada; a tela não fica bloqueada.
- Se o redirecionamento levar a uma URL com coordenadas reconhecíveis, o destino é atualizado e o HUD poderá calcular distância direta/azimute.
- Se a rede falhar, o link não redirecionar ou a URL final não trouxer coordenadas, o Horizonte preserva e exibe o link recebido e informa a limitação. Não inventa coordenadas.
- O matcher de URL foi revisado e corrigido para o escape Java correto em `b1e19e00bc7b8a3f4a9ae8d05d896fd30997a075`.
- Teste local Java do matcher de URL: link curto extraído corretamente, removendo pontuação final.
- Workflow 127: `50095688940`, concluído com sucesso no commit `b1e19e00bc7b8a3f4a9ae8d05d896fd30997a075`.
- Artefato: ID `17135569175`, 18.724.995 bytes. Package `br.com.projetohorizonte.navigator.test9`, versionName `0.4.9-dev`, minSdk 23, targetSdk 30. Assinatura APK v1/v2 e verificações do workflow aprovadas.
- SHA-256 do APK extraído: `4e1ee8924167a1b827cb70b97ffabbe089ddfbb6a255c68f8ffef9bc4aeec2a5`.
- **Pendente:** teste físico no Android 11, especialmente confirmar se o domínio do link compartilhado realmente redireciona para uma URL com coordenadas. A expansão depende da resposta real do Google e da conectividade.


## Teste físico e correção orientada pela captura (17/12/2026)

Captura fornecida pelo usuário confirma que o Google Maps permaneceu visível e o HUD flutuante funcionou no aparelho: posição, precisão GPS, rumo e altitude foram exibidos. O compartilhamento também entregou o nome/endereço do destino (“R. Alm. Saddock de Sá - Ipanema, Rio de Janeiro - RJ, 22411-040”), mas não entregou coordenadas reconhecíveis; por isso o cálculo de distância direta/azimute não ocorreu.

Correções aplicadas:
- HostActivity: quando o conteúdo compartilhado não contém coordenadas, tenta expandir links curtos reconhecidos e, como fallback, geocodificar o endereço/texto do local com o serviço Android Geocoder em thread de fundo. Se o serviço não estiver disponível ou não localizar o endereço, mantém a indisponibilidade explícita. Não há API paga nem chave.
- HorizonHudService: mensagem agora diferencia destino sem coordenadas de ausência de sinal GPS.
- Commits: 1c02420df6e978c6b736361ca5c1d62227d4937c e 8eccae7e92e00f1c21638cd46b2eeb5aa6fb62cf.

Validação ainda necessária:
- CI/build Android para os commits acima.
- Teste no Android 11 com novo APK: compartilhar endereço e verificar se coordenadas são obtidas; confirmar distância/azimute.
- Geocoder é dependente do serviço/rede do dispositivo; o teste local de código não comprova disponibilidade do backend no aparelho.


## Segundo teste físico e correção do link curto — 17/12/2026
- Nova captura do usuário confirma: HUD e GPS continuam operacionais (posição exibida, precisão aproximada ±6 m); o texto recebido foi somente a URL curta maps.app.goo.gl e o destino ficou sem coordenadas.
- Diagnóstico no código: a expressão regular do extrator de URL estava escapada em excesso no literal Java, fazendo o matcher procurar a sequência literal \\S em vez de caracteres não brancos. Assim, o resolvedor HTTP nem chegava a ser chamado. Este defeito explica a falha observada, apesar do build anterior aprovado.
- Corrigido em HostActivity: matcher URL usa agora o escape Java correto; extractPlaceLabel também tenta ler q/query/destination da URL expandida. Ajustado escape da expressão que distingue uma query de coordenadas.
- Commits: fe05db5c2adaad0b2d2185bace3780cc4edfc0f7 e c8775802102720db93a47d272d4d35dea02d5273.
- **Pendente:** CI/build após esta correção; em seguida novo APK e teste físico para confirmar redirecionamento e cálculo. O build Geocoder anterior não corrigia o matcher que impedia o link curto de ser processado.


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
