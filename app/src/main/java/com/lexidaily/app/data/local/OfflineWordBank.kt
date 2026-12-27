package com.lexidaily.app.data.local

import com.lexidaily.app.domain.model.DictionaryWord
import com.lexidaily.app.domain.model.WordDefinition
import com.lexidaily.app.domain.model.WordMeaning
import com.lexidaily.app.domain.model.WordSource

/**
 * Curated offline fallback dictionary of 24 expressive English words.
 * Guarantees the app and home-screen widget always display a complete,
 * high-quality entry even without internet access or during API rate limits.
 */
object OfflineWordBank {

    data class SeedWord(
        val word: String,
        val phonetic: String,
        val partOfSpeech: String,
        val definition: String,
        val example: String,
        val synonyms: List<String>,
        val antonyms: List<String>
    )

    val entries: List<SeedWord> = listOf(
        SeedWord(
            word = "serendipity",
            phonetic = "/ˌsɛr.ənˈdɪp.ɪ.ti/",
            partOfSpeech = "noun",
            definition = "The occurrence of finding valuable or agreeable things by chance and good fortune.",
            example = "Finding that out-of-print novel in a tiny bookshop was pure serendipity.",
            synonyms = listOf("fortuity", "chance", "providence", "luck"),
            antonyms = listOf("misfortune", "mishap", "design")
        ),
        SeedWord(
            word = "ephemeral",
            phonetic = "/ɪˈfɛm.ər.əl/",
            partOfSpeech = "adjective",
            definition = "Lasting for a very short period of time; fleeting and transitory.",
            example = "The morning mist over the valley was ephemeral, vanishing minutes after sunrise.",
            synonyms = listOf("fleeting", "brief", "transient", "momentary"),
            antonyms = listOf("permanent", "enduring", "eternal")
        ),
        SeedWord(
            word = "mellifluous",
            phonetic = "/məˈlɪf.lu.əs/",
            partOfSpeech = "adjective",
            definition = "Sweet or musical; pleasant and smooth to hear.",
            example = "The cellist filled the quiet hall with a warm, mellifluous melody.",
            synonyms = listOf("melodious", "dulcet", "harmonious", "lyrical"),
            antonyms = listOf("harsh", "grating", "discordant")
        ),
        SeedWord(
            word = "resilient",
            phonetic = "/rɪˈzɪl.jənt/",
            partOfSpeech = "adjective",
            definition = "Able to withstand or recover quickly from difficult conditions or setbacks.",
            example = "Alpine wildflowers are remarkably resilient against frost and high winds.",
            synonyms = listOf("adaptable", "hardy", "buoyant", "tough"),
            antonyms = listOf("fragile", "brittle", "vulnerable")
        ),
        SeedWord(
            word = "lucid",
            phonetic = "/ˈluː.sɪd/",
            partOfSpeech = "adjective",
            definition = "Expressed clearly and easy to understand; bright or luminous in thought.",
            example = "She gave a remarkably lucid explanation of the complex climate model.",
            synonyms = listOf("clear", "articulate", "coherent", "intelligible"),
            antonyms = listOf("obscure", "muddled", "confusing")
        ),
        SeedWord(
            word = "sonder",
            phonetic = "/ˈsɒn.dər/",
            partOfSpeech = "noun",
            definition = "The realization that every passerby is living a life as vivid and complex as your own.",
            example = "Watching commuters cross the bridge, he was struck by a quiet sense of sonder.",
            synonyms = listOf("empathy", "awareness", "perspective"),
            antonyms = listOf("solipsism", "indifference")
        ),
        SeedWord(
            word = "alacrity",
            phonetic = "/əˈlæk.rɪ.ti/",
            partOfSpeech = "noun",
            definition = "Brisk and cheerful readiness; eager willingness to act.",
            example = "She accepted the invitation to lead the expedition with unmistakable alacrity.",
            synonyms = listOf("eagerness", "enthusiasm", "readiness", "promptness"),
            antonyms = listOf("reluctance", "apathy", "hesitation")
        ),
        SeedWord(
            word = "sanguine",
            phonetic = "/ˈsæŋ.ɡwɪn/",
            partOfSpeech = "adjective",
            definition = "Optimistic or positive, especially in an apparently difficult or uncertain situation.",
            example = "Despite the delayed launch, the engineers remained sanguine about the test results.",
            synonyms = listOf("optimistic", "hopeful", "confident", "buoyant"),
            antonyms = listOf("pessimistic", "gloomy", "cynical")
        ),
        SeedWord(
            word = "petrichor",
            phonetic = "/ˈpɛt.rɪ.kɔːr/",
            partOfSpeech = "noun",
            definition = "A pleasant, earthy scent produced when rain falls on dry soil.",
            example = "We opened the veranda windows just to breathe in the first petrichor of monsoon.",
            synonyms = listOf("earthy scent", "rain smell", "aroma"),
            antonyms = listOf("stench", "odorlessness")
        ),
        SeedWord(
            word = "ubiquitous",
            phonetic = "/juːˈbɪk.wɪ.təs/",
            partOfSpeech = "adjective",
            definition = "Present, appearing, or found everywhere at the same time.",
            example = "Paper lanterns became ubiquitous across the neighborhood during the festival.",
            synonyms = listOf("omnipresent", "pervasive", "universal", "widespread"),
            antonyms = listOf("rare", "scarce", "uncommon")
        ),
        SeedWord(
            word = "equanimity",
            phonetic = "/ˌiː.kwəˈnɪm.ɪ.ti/",
            partOfSpeech = "noun",
            definition = "Mental calmness, composure, and evenness of temper, especially under pressure.",
            example = "The captain handled the sudden squall with admirable equanimity.",
            synonyms = listOf("composure", "serenity", "poise", "calmness"),
            antonyms = listOf("agitation", "panic", "anxiety")
        ),
        SeedWord(
            word = "luminous",
            phonetic = "/ˈluː.mɪ.nəs/",
            partOfSpeech = "adjective",
            definition = "Full of or shedding steady light; radiant and deeply enlightening.",
            example = "A luminous crescent moon hung sharply above the quiet harbor.",
            synonyms = listOf("radiant", "shining", "glowing", "brilliant"),
            antonyms = listOf("dim", "dull", "opaque")
        ),
        SeedWord(
            word = "ameliorate",
            phonetic = "/əˈmiː.li.ə.reɪt/",
            partOfSpeech = "verb",
            definition = "To make something unsatisfactory or harmful better and more bearable.",
            example = "Planting street trees helped ameliorate the summer heat across the district.",
            synonyms = listOf("improve", "alleviate", "ease", "mitigate"),
            antonyms = listOf("worsen", "aggravate", "exacerbate")
        ),
        SeedWord(
            word = "quintessential",
            phonetic = "/ˌkwɪn.tɪˈsɛn.ʃəl/",
            partOfSpeech = "adjective",
            definition = "Representing the most perfect or typical example of a quality or class.",
            example = "That wooden corner bakery is the quintessential neighborhood gathering place.",
            synonyms = listOf("archetypal", "classic", "ideal", "model"),
            antonyms = listOf("atypical", "uncharacteristic", "flawed")
        ),
        SeedWord(
            word = "halcyon",
            phonetic = "/ˈhæl.si.ən/",
            partOfSpeech = "adjective",
            definition = "Denoting a period of time in the past that was idyllically happy and peaceful.",
            example = "They laughed while recalling the halcyon summers spent cycling by the lake.",
            synonyms = listOf("idyllic", "serene", "tranquil", "golden"),
            antonyms = listOf("turbulent", "stormy", "chaotic")
        ),
        SeedWord(
            word = "fastidious",
            phonetic = "/fæsˈtɪd.i.əs/",
            partOfSpeech = "adjective",
            definition = "Very attentive to and concerned about accuracy, cleanliness, and fine detail.",
            example = "The watchmaker remained fastidious about every microscopic gear alignment.",
            synonyms = listOf("meticulous", "scrupulous", "exacting", "thorough"),
            antonyms = listOf("careless", "sloppy", "casual")
        ),
        SeedWord(
            word = "laconic",
            phonetic = "/ləˈkɒn.ɪk/",
            partOfSpeech = "adjective",
            definition = "Using very few words; concise to the point of seeming brief or terse.",
            example = "His laconic reply—'Consider it done'—quieted the entire room.",
            synonyms = listOf("concise", "terse", "succinct", "pithy"),
            antonyms = listOf("verbose", "wordy", "loquacious")
        ),
        SeedWord(
            word = "perspicacious",
            phonetic = "/ˌpɜː.spɪˈkeɪ.ʃəs/",
            partOfSpeech = "adjective",
            definition = "Having a ready insight into things; keenly observant and perceptive.",
            example = "A perspicacious editor spotted the flaw in the opening argument within minutes.",
            synonyms = listOf("astute", "discerning", "shrewd", "insightful"),
            antonyms = listOf("oblivious", "obtuse", "unobservant")
        ),
        SeedWord(
            word = "verisimilitude",
            phonetic = "/ˌvɛr.ɪ.sɪˈmɪl.ɪ.tjuːd/",
            partOfSpeech = "noun",
            definition = "The appearance of being true or real; convincing authenticity in detail.",
            example = "Period letters and hand-drawn maps lent remarkable verisimilitude to the film.",
            synonyms = listOf("realism", "authenticity", "plausibility", "credibility"),
            antonyms = listOf("artificiality", "falseness", "implausibility")
        ),
        SeedWord(
            word = "solace",
            phonetic = "/ˈsɒl.ɪs/",
            partOfSpeech = "noun",
            definition = "Comfort or consolation in a time of distress, sorrow, or weariness.",
            example = "She found quiet solace in sketching coastal birds each evening.",
            synonyms = listOf("comfort", "consolation", "relief", "refuge"),
            antonyms = listOf("distress", "anguish", "torment")
        ),
        SeedWord(
            word = "sagacious",
            phonetic = "/səˈɡeɪ.ʃəs/",
            partOfSpeech = "adjective",
            definition = "Showing acute mental discernment and sound practical judgment; wise.",
            example = "Her sagacious advice saved the team months of unnecessary rework.",
            synonyms = listOf("wise", "judicious", "prudent", "shrewd"),
            antonyms = listOf("foolish", "reckless", "shortsighted")
        ),
        SeedWord(
            word = "labyrinth",
            phonetic = "/ˈlæb.ə.rɪnθ/",
            partOfSpeech = "noun",
            definition = "A complicated irregular network of passages or paths in which it is easy to get lost.",
            example = "The old spice market was a fragrant labyrinth of narrow stone alleys.",
            synonyms = listOf("maze", "network", "warren", "tangle"),
            antonyms = listOf("straightaway", "simplicity")
        ),
        SeedWord(
            word = "effervescent",
            phonetic = "/ˌɛf.ərˈvɛs.ənt/",
            partOfSpeech = "adjective",
            definition = "Giving off bubbles; vivacious, sparkling, and full of joyful energy.",
            example = "Her effervescent laughter lifted everyone's mood after a long flight.",
            synonyms = listOf("vivacious", "bubbly", "lively", "spirited"),
            antonyms = listOf("subdued", "flat", "lethargic")
        ),
        SeedWord(
            word = "wanderlust",
            phonetic = "/ˈwɒn.dər.lʌst/",
            partOfSpeech = "noun",
            definition = "A strong, enduring desire to travel and explore unfamiliar places.",
            example = "A postcard from the Himalayas rekindled his lifelong wanderlust.",
            synonyms = listOf("restlessness", "curiosity", "itch to travel"),
            antonyms = listOf("homebody", "complacency")
        )
    )

    fun pickWord(
        excludedWords: Set<String>,
        shownDate: String,
        fetchedAtMillis: Long,
        isDailyWord: Boolean
    ): DictionaryWord {
        val normalizedExcluded = excludedWords.map { it.lowercase() }.toSet()
        val available = entries.filterNot { it.word.lowercase() in normalizedExcluded }
        val chosen = if (available.isNotEmpty()) available.random() else entries.random()
        return chosen.toDomain(shownDate, fetchedAtMillis, isDailyWord)
    }

    private fun SeedWord.toDomain(
        shownDate: String,
        fetchedAtMillis: Long,
        isDailyWord: Boolean
    ): DictionaryWord {
        return DictionaryWord(
            word = word,
            phonetic = phonetic,
            partOfSpeech = partOfSpeech,
            primaryDefinition = definition,
            primaryExample = example,
            meanings = listOf(
                WordMeaning(
                    partOfSpeech = partOfSpeech,
                    definitions = listOf(
                        WordDefinition(
                            definition = definition,
                            example = example,
                            synonyms = synonyms,
                            antonyms = antonyms
                        )
                    ),
                    synonyms = synonyms,
                    antonyms = antonyms
                )
            ),
            synonyms = synonyms,
            antonyms = antonyms,
            source = WordSource.OFFLINE_FALLBACK,
            isFavorite = false,
            isDailyWord = isDailyWord,
            shownDate = shownDate,
            fetchedAtMillis = fetchedAtMillis
        )
    }
}
