# WaxMatrix — Classificador de Matriz de Vinil & Decodificador de Deadwax

**WaxMatrix** é um aplicativo Android com foco offline, desenvolvido para audiófilos, colecionadores de discos e garimpeiros para decodificar gravações de sulcos de runout (deadwax), inspecionar dimensões de anéis de prensagem de vinil, calcular notas profissionais de condição Goldmine e gerenciar coleções de vinil localmente ou via sincronização opcional na nuvem.

## Principais Recursos

1. **Decodificador de Matriz Deadwax Offline**: Corresponde instantaneamente a stampers de runout gravados, fábricas de prensagem (Columbia Terre Haute, Monarch, Specialty, RCA, Capitol, RTI, QRP, GZ Media), engenheiros de corte de laca (RL, Porky, RVG, Wally, BG, KPG, TML) e eras de prensagem vintage.
2. **Mostrador Radial e Calibre de Anel do Prato de Toca-discos**: Mostrador tátil/ótico interativo de anéis de prensagem de vinil de 1.00" a 2.875" (`RCA Deep Groove`, `Columbia Eye`, `Capitol Press Ring`, `Monarch / Specialty`, `Flat / DMM`).
3. **Laboratório de Classificação Goldmine**: Mecanismo de classificação determinístico de Near-Mint (NM) a Poor (P) com deduções independentes de defeitos de mídia e capa e avaliação de substituição.
4. **Crate Vault & Widget de Tela Inicial**: Banco de dados Room local armazenando seus discos de vinil classificados com avaliação de substituição garantida, importação/exportação CSV segura por fórmula, exportação de livro-razão em texto simples e widget de tela inicial Jetpack Glance "Now Spinning & Crate Value".
5. **Leitor Pro Gemini 2.5 Flash Macro**: Leitura macro opcional de runout deadwax alimentada por IA (`gemini-2.5-flash` via Firebase AI Logic) para fotos com flash em ângulo de ranhuras de runout e selos centrais.
6. **Avaliação em PDF e Sincronização Opcional em Nuvem Multi-Tenant**: Relatórios de avaliação de Crate em PDF com marca para seguros e arquivos de espólio, além de login opcional via Google Credential Manager sincronizado com um banco de dados Cloud Firestore dedicado.

## Política de Privacidade

WaxMatrix está comprometido com a privacidade do usuário e armazenamento local offline.
Leia nossa política completa em [PRIVACY_POLICY.md](PRIVACY_POLICY.md) ou online em [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix).

## Instruções de Build

- **SDK**: `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17.
- **Compilar APK de Depuração**:
  ```bash
  ./gradlew assembleDebug
  ```
- **Compilar AAB de Versão Play**:
  ```bash
  ./gradlew bundleRelease
  ```

## Licença

Licenciado sob a Licença Apache, Versão 2.0. Consulte [LICENSE](LICENSE). Copyright 2026 Northfield Software LTD.
