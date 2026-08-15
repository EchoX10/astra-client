# Astra Client

Repositório público do Astra Client para distribuição de atualizações.

## Atualizações

O aplicativo consulta o arquivo [`upgrades/version.json`](upgrades/version.json). Quando `versionCode` é maior que a versão instalada, ele baixa o APK indicado e abre o instalador oficial do Android. A instalação sempre depende da autorização de fontes desconhecidas e da confirmação manual do usuário.

O APK grande é mantido com Git LFS para não entrar no histórico Git comum. A publicação de qualquer APK neste repositório deve respeitar os direitos de distribuição do conteúdo incluído.

## Estrutura

```text
upgrades/
├── AstraClient.apk
├── version.json
└── README.md
```

## Publicação de uma atualização

Substitua `upgrades/AstraClient.apk`, atualize `versionCode`, `versionName`, `sha256` e `notes` em `upgrades/version.json`, depois faça commit e push. O hash deve ser o SHA-256 do APK exatamente publicado.
