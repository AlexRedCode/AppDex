# AppDex

## Introducción

AppDex es una pokedex que incluye a todos los pokemons hasta 9ª generación. Esta pokedex ha sido creada mediante datos subidos a un FireBase y datos sacados directamente de pokeapi.co[pokeapi.co].
El proyecto fue creado como proyecto escolar para la asignatura de desarrollo móvil de DAMvi

## Despliegue

1. Clona el repositorio.
2. Sincroniza Gradle en Android Studio.
3. Ejecuta la app en tu emulador o dispositivo físico mediante USB.

## Créditos y Atribuciones

Este proyecto ha sido posible gracias a los siguientes recursos de la comunidad:
* **Desarrollado por:** Alex Redondo
* **Datos de Pokémon:** Información consumida a través de la API pública [PokeAPI](https://pokeapi.co/).
* **Sprites e Imágenes:** Imágenes de los Pokémon obtenidas del repositorio oficial de sprites de PokeAPI. La propiedad intelectual de estas pertenece a Nintendo, GameFreak y ThePokemonCompany
* **Librerías de Terceros:** * [Glide](https://github.com/bumptech/glide) para la carga y caché eficiente de imágenes.

*Nota de seguridad: La base de datos remota de Firebase ha sido configurada con reglas estrictas de solo lectura (`.write: false`) para proteger la integridad del catálogo global en producción, delegando la gestión y persistencia de equipos al almacenamiento local mediante SQLite.*
