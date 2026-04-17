# RecipeBook_Droid

Projeto acadêmico de nível iniciante desenvolvido em Android nativo com Kotlin.

O objetivo deste app é consumir a API [TheMealDB](https://www.themealdb.com/) e apresentar receitas de forma simples, usando o padrão `MVVM`.

## Funcionalidades

- Listagem de categorias de receitas
- Listagem de meals por categoria
- Tela de detalhe da receita
- Botão para abrir o vídeo da receita no YouTube
- Lista de receitas favoritas em `MyRecipes`

## Tecnologias utilizadas

- Kotlin
- Android Studio
- Jetpack Compose
- Material 3
- Retrofit
- Coroutines
- MVVM

## Endpoints utilizados

- `categories.php`
- `filter.php?c=Seafood`
- `lookup.php?i=52772`

Base URL:

```text
https://www.themealdb.com/api/json/v1/1/
```

## Estrutura do projeto

- `data/remote`: comunicação com a API
- `data`: repositório da aplicação
- `domain`: modelos de dados
- `ui`: telas, navegação e viewmodels

## Navegação do app

1. Tela inicial com categorias
2. Tela com meals da categoria selecionada
3. Tela de detalhes da receita
4. Tela `MyRecipes` com receitas favoritadas

## Observação

Atualmente, as receitas favoritas são mantidas apenas em memória durante a execução do app. Ao fechar a aplicação, essa lista é perdida.

## Como executar

1. Abrir o projeto no Android Studio
2. Sincronizar o Gradle
3. Executar em um emulador ou dispositivo Android

## Autor

Matheus Santos
