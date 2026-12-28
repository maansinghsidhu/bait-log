# Política de Privacidade — BaitLog (`com.northfield.baitlog`)

**Data de Vigência:** 28 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (Maani Singh)  
**Endereço Registrado:** 89 Queens Head Road, Birmingham, Reino Unido  
**E-mail de Contato:** maanindersinghsidhu@gmail.com  
**Política Online:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bait-log

## 1. Armazenamento local e offline-first
O BaitLog armazena seus locais de atendimento, coordenadas de pins de estações de isca, marcadores de exclusão, registros de pulverização EPA, inventário químico e perfil de licença de aplicador **localmente no seu dispositivo** através do Android Room e DataStore. Cálculos de caldas, mapeamento perimetral, exportações CSV/JSON e relatórios PDF operam 100% offline sem necessidade de conta.

## 2. Login do Google e Sincronização em Nuvem opcional (Pro)
Se você optar por entrar com o Google nas Configurações para sincronizar registros entre dispositivos, o BaitLog se autentica via Google Credential Manager e um tenant isolado do Firebase Authentication (`bait-log-k8j5g`). Suas propriedades e registros são armazenados estritamente sob o seu ID de usuário (`/users/{uid}/...`) no Cloud Firestore (`bait-log`). Você pode sair a qualquer momento e continuar usando o BaitLog localmente.

## 3. Câmera e Scanner de rótulos com IA (Pro)
O BaitLog solicita `android.permission.CAMERA` apenas quando você toca em **Tirar foto** no scanner de rótulos e evidências EPA. Fotos capturadas ou selecionadas da galeria são enviadas exclusivamente para o Google Firebase AI Logic (`gemini-2.5-flash`) para extrair números de reg. EPA, ingredientes ativos, taxas de diluição e notas de tratamento, e não são utilizadas para fins publicitários.

## 4. Pagamentos (Google Play Billing)
Assinaturas opcionais do BaitLog Pro (`$5.99/mês`, `$39.99/ano`) e o desbloqueio vitalício (`$69.99`) são processados exclusivamente pelo Google Play Billing. A Northfield Software LTD nunca recebe ou armazena os dados do seu cartão de pagamento.

## 5. Exclusão de dados e contato
Para solicitar a exclusão de registros sincronizados na nuvem ou tirar dúvidas de privacidade, envie um e-mail para **maanindersinghsidhu@gmail.com**.
