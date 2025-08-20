# Coinvert

Um aplicativo Android simples para conversão de moedas em tempo real.

## Sobre

Coinvert é um aplicativo de conversão de moedas que utiliza a API do [exchangerate-api.com](https://exchangerate-api.com) para fornecer taxas de câmbio atualizadas e precisas.

## Configuração

### Pré-requisitos

- Android Studio
- Conta no [exchangerate-api.com](https://exchangerate-api.com) para obter uma chave de API

### Instalação

1. Clone este repositório:
```bash
git clone https://github.com/seu-usuario/coinvert.git
cd coinvert
```

2. Abra o projeto no Android Studio

3. **Importante**: Crie um arquivo `local.properties` na raiz do projeto (se o Android Studio não criar automaticamente) e adicione sua chave de API:

```properties
EXCHANGE_RATE_API_KEY=sua_chave_api_aqui
```

4. Sincronize o projeto no Android Studio (File > Sync Project with Gradle Files)

5. Execute o aplicativo em um dispositivo ou emulador

## Como obter sua chave de API

1. Acesse [exchangerate-api.com](https://exchangerate-api.com)
2. Crie uma conta gratuita
3. Gere sua chave de API
4. Adicione a chave no arquivo `local.properties` conforme mostrado acima

## Funcionalidades

- Conversão de moedas em tempo real
- Interface intuitiva com spinners para seleção de moedas
- Suporte a múltiplas moedas
- Verificação de conectividade com a internet
- Tratamento de erros da API

## Tecnologias utilizadas

- Kotlin
- Android SDK
- Retrofit para chamadas de API
- OkHttp para logging (em modo debug)
- Gson para parsing de JSON

## Estrutura do projeto

```
app/src/main/java/com/example/coinvert/
├── MainActivity.kt          # Atividade principal
└── ui/theme/               # Arquivos de tema
    ├── Color.kt
    ├── Theme.kt
    └── Type.kt
```

## Licença

Este projeto é de código aberto e está disponível sob a licença MIT.

## Créditos

- **API de taxas de câmbio**: [exchangerate-api.com](https://exchangerate-api.com)
- **Desenvolvido por**: Henrique Nunes Prestes

## Suporte

Se você encontrar algum problema ou tiver dúvidas sobre a configuração, abra uma issue neste repositório.

---

**Nota**: Lembre-se de nunca compartilhar ou commitar sua chave de API no controle de versão e rotacioná-las com regularidade. O arquivo `local.properties` já está incluído no `.gitignore` para garantir que suas credenciais permaneçam seguras. 