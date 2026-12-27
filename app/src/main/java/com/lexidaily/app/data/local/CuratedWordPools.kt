package com.lexidaily.app.data.local

import com.lexidaily.app.domain.model.WordLevel

/**
 * Curated pools of real, useful English base-form headwords across three practical levels.
 * Every chosen word is still looked up live via Free Dictionary API (api.dictionaryapi.dev)
 * for full definitions, IPA phonetics, example sentences, synonyms, and antonyms.
 */
object CuratedWordPools {

    val everyday: List<String> = listOf(
        "absorb", "accurate", "achieve", "admire", "admit", "afford", "alert", "allow",
        "amaze", "annoy", "anxious", "apology", "appear", "apply", "approach", "approve",
        "arrange", "arrive", "ashamed", "assume", "attend", "attract", "average", "avoid",
        "aware", "awkward", "balance", "bargain", "behave", "belong", "benefit", "blame",
        "blank", "blend", "bother", "bounce", "brave", "brief", "bright", "broad",
        "burden", "burst", "calm", "capable", "casual", "caution", "certain", "chance",
        "charge", "cheer", "chore", "clever", "clumsy", "comfort", "common", "commute",
        "compare", "complain", "concern", "confirm", "confuse", "connect", "consent", "consider",
        "contain", "content", "control", "convince", "cooperate", "courage", "crave", "create",
        "crowded", "curious", "custom", "damage", "decent", "decide", "declare", "decline",
        "defend", "delay", "delight", "demand", "depend", "deserve", "desire", "detail",
        "detect", "develop", "devote", "differ", "digest", "direct", "discuss", "doubt",
        "dread", "eager", "effort", "embrace", "emotion", "empty", "enable", "endure",
        "engage", "enhance", "enjoy", "enough", "ensure", "escape", "esteem", "exact",
        "exceed", "excite", "excuse", "exhaust", "expand", "expect", "expense", "explain",
        "explore", "express", "extend", "fairly", "familiar", "fancy", "fault", "favor",
        "feature", "fierce", "figure", "firmly", "flexible", "fluent", "focus", "forbid",
        "forgive", "former", "fortune", "fragile", "frequent", "fresh", "friendly", "gather",
        "generous", "gentle", "genuine", "glance", "gloomy", "grace", "gradual", "grateful",
        "greed", "greet", "grieve", "guilty", "habit", "handle", "harmful", "harmony",
        "harsh", "healthy", "hesitate", "honest", "honor", "humble", "humor", "hurry",
        "ignore", "imagine", "imitate", "impress", "improve", "include", "income", "increase",
        "inform", "injure", "insist", "inspire", "intend", "invite", "involve", "jealous",
        "joyful", "justice", "kindness", "lately", "latter", "lawful", "leisure", "likely",
        "limit", "linger", "lively", "loyal", "manage", "manner", "mature", "meaning",
        "mention", "mercy", "mild", "minor", "mirror", "modest", "moody", "motive",
        "mutual", "narrow", "natural", "nearby", "neat", "neglect", "nervous", "notice",
        "notify", "obtain", "obvious", "occur", "offend", "opinion", "oppose", "ordinary",
        "origin", "outline", "outlook", "panic", "partial", "patient", "pause", "peaceful",
        "permit", "persist", "plain", "pleasant", "plenty", "polite", "popular", "portion",
        "praise", "prefer", "prepare", "prevent", "privacy", "profit", "promise", "proper",
        "protect", "proud", "provide", "purpose", "pursue", "puzzle", "quiet", "rarely",
        "realize", "reason", "recall", "recent", "recover", "reduce", "refuse", "regard",
        "regret", "reject", "relax", "release", "reliable", "relief", "rely", "remain",
        "remark", "remind", "remote", "remove", "repair", "repeat", "replace", "reply",
        "report", "request", "require", "rescue", "respect", "respond", "restore", "result",
        "retain", "retire", "return", "reveal", "reward", "routine", "rude", "satisfy",
        "scarce", "scatter", "schedule", "search", "secure", "seldom", "select", "selfish",
        "sense", "sensible", "separate", "serious", "settle", "severe", "shelter", "shrink",
        "silent", "similar", "simple", "sincere", "smooth", "source", "spare", "stable",
        "steady", "strict", "stride", "strike", "strive", "strong", "struggle", "stubborn",
        "style", "submit", "succeed", "sudden", "suffer", "suggest", "suitable", "support",
        "suppose", "surprise", "suspect", "swift", "symbol", "talent", "target", "temper",
        "tempt", "tender", "thankful", "thorough", "thrift", "thrill", "tidy", "timely",
        "tolerate", "topic", "toward", "trace", "trust", "typical", "unable", "unfair",
        "unique", "unite", "update", "urgent", "useful", "usual", "vacant", "valid",
        "valuable", "value", "vanish", "variety", "verify", "virtue", "vivid", "wander",
        "warmth", "waste", "wealth", "weary", "welcome", "whisper", "wisdom", "wonder",
        "worry", "worth", "worthy", "youth"
    ).distinct()

    val expressive: List<String> = listOf(
        "accelerate", "accessible", "accommodate", "accountable", "accumulate", "acknowledge",
        "acquire", "adaptable", "adequate", "adjacent", "adjust", "advocate", "aesthetic",
        "affirm", "agile", "align", "alleviate", "allocate", "alternate", "ambiguous",
        "ambitious", "amplify", "analogy", "analyze", "anticipate", "apparent", "appeal",
        "aptitude", "articulate", "aspire", "assertive", "assess", "assurance", "astonish",
        "attain", "authentic", "autonomous", "benchmark", "beneficial", "bias", "bolster",
        "bottleneck", "breakthrough", "brisk", "broaden", "calibrate", "candid", "capability",
        "catalyst", "cease", "chronicle", "clarify", "coherent", "collaborate", "commence",
        "compelling", "compensate", "competent", "complement", "compliant", "comprehensive",
        "compromise", "conceive", "concise", "conclude", "concrete", "concur", "conducive",
        "confer", "confide", "confront", "consensus", "consequent", "consolidate", "constraint",
        "constructive", "contemplate", "context", "contingency", "contradict", "contribute",
        "convey", "convincing", "correlate", "credible", "criteria", "crucial", "cultivate",
        "curate", "curtail", "decisive", "deduce", "default", "defer", "definitive", "delegate",
        "deliberate", "demonstrate", "depict", "derive", "designate", "deter", "devise",
        "dilemma", "diligent", "diminish", "discern", "disclose", "discrete", "discretion",
        "disrupt", "distinct", "diverse", "dominant", "durable", "dynamic", "economical",
        "elaborate", "elevate", "eligible", "eloquent", "emerge", "empathy", "emphasize",
        "empirical", "empower", "endeavor", "endorse", "enlighten", "enrich", "entail",
        "envision", "equitable", "equivalent", "escalate", "essence", "evaluate", "evident",
        "evolve", "exemplify", "exhaustion", "explicit", "facilitate", "feasible", "finite",
        "flourish", "fluctuate", "formulate", "foster", "framework", "frugal", "fulfill",
        "fundamental", "gauge", "generate", "gratitude", "groundwork", "guideline", "hinder",
        "holistic", "hypothesis", "illustrate", "immense", "impact", "impartial", "imperative",
        "implement", "implicit", "incentive", "inclined", "inclusive", "incorporate", "inevitable",
        "infer", "influence", "inherent", "initiate", "initiative", "innovate", "insight",
        "integrate", "integrity", "intent", "interim", "interpret", "intricate", "intuitive",
        "invoke", "iterate", "justify", "keynote", "leverage", "liable", "lucid", "magnitude",
        "maintain", "mandatory", "manifest", "marginal", "mediocre", "mentor", "merit",
        "methodical", "milestone", "mindful", "minimal", "mitigate", "moderate", "momentum",
        "navigate", "negotiate", "neutral", "nimble", "notable", "notion", "nuance", "nurture",
        "objective", "oblige", "obscure", "obstacle", "optimal", "optimistic", "orchestrate",
        "outcome", "overcome", "overlook", "override", "paradigm", "parallel", "parameter",
        "pending", "perceive", "persistent", "perspective", "persuade", "pertinent", "pivotal",
        "plausible", "poised", "postpone", "potential", "pragmatic", "precedent", "precise",
        "predict", "premature", "prevalent", "priority", "proactive", "proficient", "profound",
        "prominent", "prompt", "proportion", "prospect", "protocol", "prudent", "rationale",
        "reassure", "reconcile", "redundant", "refine", "reflect", "reinforce", "relevant",
        "reluctant", "remedy", "renowned", "replicate", "resilient", "resolve", "resourceful",
        "respective", "restraint", "revamp", "revisit", "rigorous", "robust", "scalable",
        "scope", "scrutinize", "seamless", "segment", "significant", "simplify", "skeptical",
        "solidify", "specify", "spontaneous", "stabilize", "stagnant", "stakeholder", "strategic",
        "streamline", "subtle", "sufficient", "summarize", "surpass", "sustain", "synergy",
        "tackle", "tactful", "tangible", "tedious", "tentative", "threshold", "thrive", "tolerant",
        "transparent", "trigger", "turbulent", "uncertain", "undermine", "underscore", "unfold",
        "unified", "uphold", "validate", "versatile", "viable", "vigilant", "vital", "volatile",
        "warrant", "withstand", "yield"
    ).distinct()

    val advanced: List<String> = listOf(
        "abate", "aberration", "abstain", "acclaim", "acumen", "admonish", "adroit", "affable",
        "alacrity", "allege", "aloof", "altruistic", "amalgamate", "ameliorate", "anachronism",
        "analogous", "antithesis", "apathy", "apex", "apocryphal", "arbitrary", "arcane",
        "arduous", "ascetic", "assuage", "astute", "audacious", "augment", "auspicious",
        "austere", "avarice", "banal", "belligerent", "benevolent", "blight", "bolster",
        "buoyant", "cacophony", "cajole", "callous", "capricious", "castigate", "caustic",
        "censure", "chicanery", "circumspect", "clairvoyant", "cogent", "commensurate",
        "complacent", "conciliatory", "conundrum", "copious", "corroborate", "credulous",
        "cryptic", "culpable", "cursory", "cynical", "dearth", "debacle", "decorum",
        "deference", "deleterious", "demure", "denounce", "deride", "desultory", "diatribe",
        "dichotomy", "didactic", "diffident", "digress", "disdain", "disparage", "disparate",
        "dogmatic", "dubious", "ebullient", "eclectic", "edify", "effervescent", "efficacy",
        "effrontery", "egregious", "elucidate", "emulate", "enigma", "ennui", "ephemeral",
        "equanimity", "equivocal", "erudite", "esoteric", "ethereal", "eulogy", "euphemism",
        "evanescent", "exacerbate", "exculpate", "exemplary", "exonerate", "expedient", "extol",
        "facetious", "fallacy", "fastidious", "fatuous", "fervent", "fickle", "flippant",
        "florid", "fortitude", "frivolous", "garrulous", "gregarious", "guile", "hackneyed",
        "halcyon", "harbinger", "hegemony", "iconoclast", "idiosyncrasy", "ignominious",
        "immutable", "impasse", "impecunious", "impetuous", "implacable", "impugn", "inane",
        "incisive", "indelible", "indigent", "indolent", "ineffable", "inexorable", "ingenuous",
        "innocuous", "insipid", "insolent", "intrepid", "inure", "invective", "irascible",
        "juxtapose", "laconic", "languid", "largesse", "laudable", "lethargic", "loquacious",
        "lugubrious", "luminous", "magnanimous", "malevolent", "malleable", "mellifluous",
        "mendacious", "mercurial", "meticulous", "misanthrope", "mollify", "morose", "mundane",
        "munificent", "nebulous", "nefarious", "nonchalant", "nostalgia", "obdurate", "obfuscate",
        "obsequious", "obstinate", "obtuse", "officious", "ominous", "onerous", "opaque",
        "opulent", "ostentatious", "palliate", "panacea", "paradox", "paragon", "parsimonious",
        "pedantic", "pejorative", "pellucid", "penchant", "pernicious", "perspicacious",
        "pertinacious", "pervasive", "petrichor", "philanthropy", "pithy", "placate", "platitude",
        "plethora", "polemic", "polymath", "portent", "precarious", "preclude", "predilection",
        "prescient", "proclivity", "prodigal", "profligate", "proliferate", "propensity",
        "propitious", "prosaic", "protean", "pugnacious", "punctilious", "quandary", "quixotic",
        "raconteur", "rancor", "recalcitrant", "recondite", "redoubtable", "refute", "relegate",
        "repudiate", "rescind", "reticent", "reverent", "sagacious", "salient", "sanctimonious",
        "sanguine", "sardonic", "scintillating", "scrupulous", "serendipity", "solace",
        "soliloquy", "somber", "sophistry", "spurious", "stoic", "strident", "stupefy",
        "supercilious", "surreptitious", "sycophant", "taciturn", "temerity", "tenacious",
        "tenuous", "timorous", "torpor", "tractable", "transient", "truculent", "ubiquitous",
        "umbrage", "unequivocal", "urbane", "vacillate", "venal", "venerate", "veracious",
        "verbose", "verisimilitude", "vex", "vicarious", "vilify", "vindicate", "virtuoso",
        "vitriol", "vociferous", "voracious", "wary", "whimsical", "zealous"
    ).distinct()

    fun poolFor(level: WordLevel): List<String> = when (level) {
        WordLevel.EVERYDAY -> everyday
        WordLevel.EXPRESSIVE -> expressive
        WordLevel.ADVANCED -> advanced
        WordLevel.WILDCARD -> emptyList()
    }

    fun pickCandidates(
        level: WordLevel,
        excludedWords: Set<String>,
        count: Int = 4
    ): List<String> {
        val pool = poolFor(level)
        if (pool.isEmpty()) return emptyList()
        val normalizedExcluded = excludedWords.map { it.lowercase() }.toSet()
        val unseen = pool.filterNot { it in normalizedExcluded }
        val source = if (unseen.size >= count) unseen else pool
        return source.shuffled().take(count)
    }

    /**
     * Filters awkward inflections/plurals returned by Random Word API in Wildcard mode
     * (e.g., "misedited", "peopling", "lyricised", "subheads").
     */
    fun isCleanWildcardCandidate(word: String): Boolean {
        val w = word.trim().lowercase()
        if (w.length < 4 || !w.all(Char::isLetter)) return false
        if (w.endsWith("ing") || w.endsWith("ised") || w.endsWith("ized")) return false
        if (w.endsWith("ed") && w.length > 5) return false
        if (w.endsWith("ly") && w.length > 5) return false
        if (w.endsWith("s") && !w.endsWith("ss") && !w.endsWith("us") && !w.endsWith("is") && !w.endsWith("as")) {
            return false
        }
        return true
    }
}
