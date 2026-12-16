package app.sopadeletras.core

/** Never sends a previously played word to the generator. Null requires explicit replay. */
fun freeBoardBank(words: List<String>, previous: Set<String>, params: GenParams): List<String>? =
    words.distinct().filter { it.length in 3..params.n && it !in previous }
        .takeIf { it.size >= params.words }
