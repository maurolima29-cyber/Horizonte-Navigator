# Registro de implementação — Fase B do Google Maps Host

Data: 2026-12-16
Branch: `prototype/google-maps-host-phase-b`
Versão prevista: `0.4.9-dev` / versionCode 16 / pacote de teste `.test9`

## Alterações aplicadas
- Criada `HostActivity` como centro de comando inicial.
- Botão principal abre o aplicativo Google Maps instalado sem pedir destino no Horizonte; fallback para Google Maps web se o app não estiver instalado.
- HUD é ativado em ação separada, com autorização de sobreposição e permissão de localização.
- `MainActivity` e o mapa MapLibre foram preservados como alternativa acessível pelo centro de comando.
- Mantidos atalhos para COR.Rio, informes COR, Alerta Rio, DATA.RIO e ISP Dados.
- Manifesto atualizado para usar `HostActivity` como launcher e manter `MainActivity` como atividade alternativa.
- Criado documento `GOOGLE_MAPS_HOST_PHASE_B.md` com arquitetura, limites e testes.

## Estado de validação
- Alterações de código e manifesto registradas no Git.
- Aguardando build Android da revisão final da branch.
- Nenhum teste em aparelho físico foi realizado nesta etapa.
- A prova funcional final depende de instalar o APK no Android 11 e testar a alternância Maps/HUD, permissões, arraste e fechamento.

## Limitações mantidas explicitamente
O Horizonte não lê ETA, manobras, trânsito ou estado interno do Google Maps. O HUD é uma janela independente e exibe apenas dados obtidos pelo próprio Horizonte. Os atalhos de fontes públicas abrem aplicativos/sites; não constituem ainda ingestão automática de feeds.
