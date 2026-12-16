# A8: bancos temáticos y Palabra Misteriosa

El fichero `app/src/main/assets/campaign/es-ES/thematic_words_v2.json` aporta 151 términos en 10 mundos de juego. Cada objeto contiene la palabra visible (`word`), una cita bíblica localizada por capítulo y versículo (`ref`) y una pista original (`clue`). No se reescribe el texto bíblico. La referencia apunta al pasaje que apoya la pista; no implica que cada término moderno aparezca literalmente en la edición histórica. El banco guarda español legible (Moisés, María, Pañales); el motor adapta las letras a su cuadrícula sin alterar el texto editorial.

| Mundo | Términos | Aptos por largo para 6×6 |
|---|---:|---:|
| Creación | 15 | 12 |
| Orígenes | 14 | 10 |
| Diluvio | 15 | 14 |
| Patriarcas | 15 | 11 |
| Éxodo | 15 | 13 |
| Infancia de Jesús | 17 | 11 |
| Enseñanzas | 15 | 11 |
| Amigos de Jesús | 15 | 10 |
| Resurrección | 15 | 10 |
| Comunidad | 15 | 9 |

Criterio: personas, lugares, objetos y títulos que permitan distinguir historias; dificultad por familiaridad y largo, no por relleno. Para enriquecer una partida, alternar nombres y elementos narrativos; no tomar palabras de un mundo ajeno para llenar huecos. Elegibilidad por largo no prueba por sí sola que todas las combinaciones de un 6×6 se puedan colocar: eso es parte de QA del motor. Los nombres y la ortografía contemporánea pueden variar con la traducción. Ejemplo: Miriam aparece como María en Éxodo 15:20 (RV1909); se distingue de María, madre de Jesús. José es esposo de María (Mateo 1:16), no se le presenta como padre biológico de Jesús. Mateo 1:1 enlaza la historia de Abraham y David con Jesús sin mezclar a los personajes de ambos Testamentos en una misma escena.

## Propuestas de secuencias editoriales

Son resúmenes originales, no citas textuales ni nuevas soluciones publicadas. Orden por ID narrativo de nivel, nunca por el momento en que el jugador los gana. Guardar la puntuación como presentación, no como respuesta. Validar duplicados después de normalizar acentos y detectar variantes y sinónimos antes de incorporar otro nivel. Si el tablero o el acróstico no admite una palabra, ajustar el diseño del nivel; no reemplazarla silenciosamente por otra de un tema distinto.

- **Abraham:** DIOS (Génesis 17:1) → PROMETE (17:19) → ABRAHAM (15:6) → CREE (15:6) → ISAAC (21:3) → NACE (21:2–3). Final: «Dios promete; Abraham cree; Isaac nace.»
- **Infancia de Jesús:** MARÍA (Lucas 2:6–7) → ACUESTA (2:7) → A (conector, no es una solución de nivel) → JESÚS (Mateo 1:21; Lucas 2:7) → EN (conector, no es una solución de nivel) → UN (conector, no es una solución de nivel) → PESEBRE (Lucas 2:7). Final: «María acuesta a Jesús en un pesebre.» La secuencia de respuestas es MARÍA, ACUESTA, JESÚS, PESEBRE. Por el largo de PESEBRE, el último nivel requiere un tablero de al menos 7×7 si se usa el acróstico actual de una palabra por fila.

## Fuentes primarias

- [Génesis (Reina-Valera 1909)](https://biblicom.org/biblia/RV1909/Genesis/)
- [Éxodo 15 (Reina-Valera 1909)](https://es.wikisource.org/wiki/Biblia_Reina-Valera_1909/%C3%89xodo/15)
- [Mateo (Reina-Valera 1909)](https://biblicom.org/biblia/RV1909/Mateo/)
- [Lucas (Reina-Valera 1909)](https://biblicom.org/biblia/RV1909/Lucas/)
- [Juan 1 (Reina-Valera 1909)](https://www.bible.com/es/bible/1718/JHN.1.RVR09)
- [Hechos (Reina-Valera 1909)](https://biblicom.org/biblia/RV1909/Hechos/)
