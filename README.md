# Horizonte Navigator — Assistente complementar 0.3.0

O Google Maps permanece como aplicativo real de navegação. O Horizonte adiciona um serviço Android opcional, habilitado manualmente pelo usuário.

## Implementado nesta versão
- Abre destinos no Google Maps usando URI nativo e alternativas compatíveis.
- Serviço AccessibilityService limitado ao pacote oficial `com.google.android.apps.maps`.
- Reage somente à mudança de janela para detectar quando o Maps entra em primeiro plano.
- Ao detectar o Maps, emite aviso por voz e tenta publicar notificação.
- Não lê o conteúdo das janelas, não captura destinos, não executa gestos, não toca em botões e não altera rotas.
- Ativação manual nas configurações de Acessibilidade.

## Como testar
1. Instale o APK e abra Horizonte Navigator.
2. Toque em **ATIVAR / CONFIGURAR ASSISTENTE**.
3. Nas configurações de Acessibilidade, selecione Horizonte — Assistente do Google Maps e habilite. Leia o aviso do Android e confirme apenas se concordar.
4. Volte ao Horizonte e confira se aparece “Assistente habilitado”.
5. Digite um destino e toque em **NAVEGAR NO GOOGLE MAPS**.
6. Ao abrir o Maps, o Horizonte deve emitir uma mensagem de voz e tentar exibir uma notificação. A permissão de notificações pode afetar a notificação, mas não a detecção nem o aviso de voz.

## Limitações
Esta é a primeira camada de acompanhamento do aplicativo Maps, não uma integração interna oficial. Ela detecta somente que o Maps está em primeiro plano. Não lê instruções de navegação, não conhece a rota ativa e não monitora trânsito, acidentes, roubos, bloqueios, obras, clima ou câmeras. Esses dados exigem fontes externas verificáveis e integração adicional. Eventos históricos não devem ser apresentados como alertas em tempo real.

O serviço não automatiza cliques nem altera a navegação. A permissão de Acessibilidade é sensível e permanece sob controle do usuário. Desativá-la nas configurações do Android interrompe o acompanhamento.

Android mínimo API 23; teste previsto no Android 11. GitHub Actions gera o APK de depuração em cada push para `main`, artefato `HorizonteNavigator-debug-apk`. Não substitui serviços de emergência.
