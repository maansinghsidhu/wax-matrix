# Política de Privacidade — WaxMatrix

**Data de Vigência:** 27 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (`Maani Singh`)  
**Endereço Registrado:** 89 Queens Head Road, Birmingham, Reino Unido  
**E-mail de Contato:** maanindersinghsidhu@gmail.com  
**URL da Política Online:** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix)

---

## 1. Armazenamento Local Prioritário Offline

WaxMatrix foi projetado para funcionar totalmente offline, sem exigir uma conta ou conexão com a internet:

- A análise de matriz deadwax, correspondência de anéis de prensagem, classificação de defeitos Goldmine e avaliação de crate rodam localmente no seu dispositivo.
- Os discos de vinil salvos e as preferências do usuário (como a cor dinâmica Material You) são armazenados localmente no seu dispositivo usando Android Room e Jetpack DataStore.
- O WaxMatrix não contém **nenhum SDK de publicidade de terceiros** e **nenhum rastreador de análise comportamental**.

## 2. Acesso à Câmera e Fotos (Opcional)

- **Permissão de Câmera (`android.permission.CAMERA`)**: Solicitada apenas quando você toca em **Capturar Foto** no Laboratório de Classificação Goldmine para fotografar ranhuras de runout de vinil ou selos centrais.
- **Seletor de Fotos**: Usa o Seletor de Fotos que preserva a privacidade do Android para que o WaxMatrix receba acesso apenas à imagem específica selecionada por você.
- As imagens selecionadas permanecem no seu dispositivo, a menos que você inicie explicitamente um **Escaneamento de IA Pro Gemini 2.5 Flash**.

## 3. Leitor Macro de Deadwax AI Opcional (Recurso Pro)

- Quando você é assinante do **WaxMatrix Pro** e toca manualmente em **Analisar Foto Deadwax**, sua foto selecionada e dica de bloco de notas opcional são enviadas via TLS através da Firebase AI Logic para o modelo `gemini-2.5-flash` do Google exclusivamente para extrair strings de matriz deadwax, detalhes da fábrica de prensagem e dicas de calibre de anel.
- Se você estiver offline ou não tiver preparado uma foto, o WaxMatrix recorre a um decodificador de visualização no dispositivo sem transmitir dados.

## 4. Sincronização em Nuvem Opcional e Autenticação

- Você pode optar por entrar opcionalmente com sua conta do Google via Android Credential Manager (inquilino Identity Platform `wax-matrix-cxeg5`) e fazer backup do seu Crate Vault para nosso banco de dados dedicado Cloud Firestore (`wax-matrix`).
- Os dados de sincronização em nuvem são escopados exclusivamente para o seu ID de usuário autenticado (`uid`) dentro do inquilino e banco de dados `wax-matrix`.
- Você pode sair a qualquer momento nas Configurações ou solicitar a exclusão de seus registros sincronizados na nuvem entrando em contato com `maanindersinghsidhu@gmail.com`.

## 5. Faturamento do Google Play

- Assinaturas no aplicativo (`waxmatrix_pro_monthly`, `waxmatrix_pro_yearly`) e passes vitalícios (`waxmatrix_pro_lifetime`) são processados de forma segura pelo **Faturamento do Google Play**. O WaxMatrix não coleta ou armazena números de cartões de pagamento ou endereços de cobrança.

## 6. Privacidade de Crianças e Contato

- O WaxMatrix destina-se ao público em geral e colecionadores e não coleta intencionalmente informações pessoais de crianças menores de 13 anos (ou a idade aplicável em sua jurisdição).

Para dúvidas sobre privacidade, solicitações de exclusão de dados ou suporte, entre em contato:  
**Northfield Software LTD**  
89 Queens Head Road, Birmingham, Reino Unido  
E-mail: `maanindersinghsidhu@gmail.com`
