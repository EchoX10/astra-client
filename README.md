# Astra Client

O Astra Client é um **companion Android separado do Minecraft Bedrock**. Ele fornece a identidade Astra, a bolha flutuante arrastável e o painel de preferências sem reempacotar, assinar novamente ou modificar o APK oficial do jogo.

## Por que esta arquitetura foi escolhida

O APK do Bedrock enviado para os testes contém proteção de integridade/licença e bibliotecas nativas do motor. Reassinar esse arquivo para inserir Java, trocar o pacote ou alterar o manifesto provoca falha de instalação ou de validação. Por isso, esta versão não usa o APK do Minecraft como base e não depende de add-ons, behavior packs ou resource packs.

O companion usa uma janela de sobreposição do Android. As opções de perfil, HUD Astra, partículas, animações e modo foco ficam salvas localmente. O motor interno do Bedrock permanece intacto; portanto, ajustes internos reais de renderização, FPS ou partículas só podem ser aplicados quando existir uma integração compatível e autorizada com a versão do jogo.

## Instalação

1. Instale sua cópia oficial/licenciada do Minecraft Bedrock normalmente.
2. Instale [`updater/AstraUpdater.apk`](updater/AstraUpdater.apk) se quiser receber atualizações pelo GitHub.
3. Instale [`upgrades/AstraClient.apk`](upgrades/AstraClient.apk), que é o companion pequeno, com cerca de 2,4 MB.
4. Abra **Astra Client**, conceda a permissão **exibir sobre outros aplicativos** e toque em **Iniciar Astra sobre o Minecraft**.
5. Arraste a bolha com a letra **A** e toque nela para abrir o painel.

O Android pode solicitar a autorização de instalação de fontes desconhecidas para o atualizador. A instalação final é sempre confirmada pelo instalador oficial do Android.

## Atualizações

O aplicativo separado [`updater/AstraUpdater.apk`](updater/AstraUpdater.apk) consulta [`upgrades/version.json`](upgrades/version.json). Quando existe uma versão nova, ele baixa o APK pequeno indicado, confere o SHA-256 e abre o instalador oficial do Android. O atualizador não baixa nem substitui o APK oficial do Minecraft.

## Estrutura

```text
companion/
├── AndroidManifest.xml
├── res/
└── src/com/astra/client/

upgrades/
├── AstraClient.apk
├── version.json
└── README.md

updater/
├── AstraUpdater.apk
└── README.md
```

## Publicação de uma atualização

Substitua `upgrades/AstraClient.apk`, atualize `versionCode`, `versionName`, `sha256` e `notes` em `upgrades/version.json`, depois faça commit e push. O hash deve ser o SHA-256 do APK exatamente publicado. O arquivo de build anterior, baseado no APK protegido do jogo, não é mais a distribuição recomendada.

## Créditos e responsabilidade

A arquitetura de launcher/companion foi escolhida após estudar projetos open-source de launcher Bedrock, especialmente [LeviLaunchroid](https://github.com/LiteLDev/LeviLaunchroid), licenciado sob Apache-2.0. O Astra deste repositório é uma implementação independente do companion e deve ser usado somente com uma cópia legítima do Minecraft e de acordo com os termos aplicáveis.
