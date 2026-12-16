package marketlist.datos

const val ZONA_GENERAL = "General"

/**
 * Palabras que identifican cada zona del súper. El orden importa: gana la primera que coincide.
 * Son las mismas que usaba la web.
 */
private val palabrasPorZona: List<Pair<String, List<String>>> = listOf(
    "Congelados" to listOf(
        "congelad", "conge", "hielo", "helad", "sorbet", "nugget", "varit", "croquet", "lasaña", "canelon",
        "salteado", "guisante", "verdur congelad", "arroz congelado", "pizz", "corneto", "magnum",
    ),
    "Salsas" to listOf(
        "mayones", "ketchup", "mostaz", "brava", "soja", "gajo", "alioli", "salsa", "tabasco", "teriyaki",
        "pesto", "boloñesa", "carbonara", "vinagreta", "barbacoa", "bbq", "roquefort", "miel y mostaza",
    ),
    "Aperitivos" to listOf(
        "patat bolsa", "patatas bolsa", "papas", "snack", "fruto seco", "almendr", "avellan", "nueces",
        "pistacho", "pipas", "palomit", "nachos", "tortillita", "cortez", "cacahuete", "anacard", "picos",
        "regaña", "altramuz",
    ),
    "Pescadería" to listOf(
        "merluz", "bacala", "gamba", "langostin", "mejillon", "pulpo", "sepia", "calamar", "dorad", "lubin",
        "emperador", "almej", "gula", "salmon", "rodaballo", "dorada", "lubina",
    ),
    "Despensa y Latas" to listOf(
        "atun", "lata", "conserva", "bote", "frasco", "arroz", "cuscus", "vasito", "tarrina", "pasta",
        "macarr", "espague", "fideo", "harin", "aceit", "vinagr", "sal", "azucar", "legumbr", "lentej",
        "garbanz", "alubi", "cald", "especi", "frit", "maiz", "miel", "tomate frito", "levadura",
        "pan rallado", "colorante",
    ),
    "Lácteos y Frío" to listOf(
        "yogur", "cuajad", "mantequill", "kefir", "leche", "batid", "nat", "hummu", "guacamol", "gelatin",
        "postr", "mozzarel", "flan", "masa", "hojaldre", "quebrada", "base pizza", "bebible", "natillas",
        "salmorejo", "gazpacho", "margarina", "petit",
    ),
    "Frutería y Verdura" to listOf(
        "patat", "ceboll", "ajo", "lechug", "tomat", "platan", "manzan", "per", "frut", "verdur", "aguacat",
        "limon", "naranj", "fres", "uvas", "pimiento", "calabaci", "zanahori", "seta", "champi", "piña",
        "kiwi", "boniat", "bonia", "bata", "batata", "brocoli", "berenjena", "pepino",
    ),
    "Carnicería" to listOf(
        "poll", "terner", "cerd", "lomo", "filet", "hamburg", "alit", "carn", "pechug", "torrez", "picada",
        "pavo fresco", "cordero", "conejo",
    ),
    "Charcutería/Quesos" to listOf(
        "embuti", "chori", "salchich", "morta", "pav", "jamon", "bacon", "fuet", "pancet", "ques", "pate",
        "sobrasad", "brie", "parmesano", "cheddar", "gouda", "havarti", "chopped",
    ),
    "Panadería y Dulces" to listOf(
        "pan", "barr", "hogaz", "mold", "croiss", "napolitan", "gallet", "bizcoch", "magdalen", "donut",
        "tortit", "chocolat", "bombon", "caramel", "gominol", "tarta", "pastel", "sobao", "palmera",
        "cereales",
    ),
    "Bebidas y Bodega" to listOf(
        "agu", "refresc", "col", "fant", "cervez", "vin", "zum", "energet", "isoton", "tint", "sidr",
        "caser", "tonica", "bati", "gaseosa", "licor",
    ),
    "Limpieza" to listOf(
        "detergent", "suaviz", "lavavajill", "lejia", "fregasuel", "limpia", "estropaj", "bayet", "fregona",
        "escoba", "bolsa basura", "aluminio", "desengrasante", "antical", "pastillas lavavajillas", "film",
    ),
    "Higiene y Cuidado" to listOf(
        "papel", "higieni", "cocin", "servillet", "champu", "gel", "desodor", "dient", "cepill",
        "maquinill", "jabon", "crema", "colonia", "compresa", "tampon", "acondicionador", "mascarilla",
        "protector",
    ),
    "Mascotas" to listOf(
        "perr", "gat", "pienso", "mascot", "aren", "latit", "snack gato", "comida humeda", "malta",
        "rascador", "antiparasit", "pipet", "collar", "chuches", "chur", "churu", "dentastix",
        "juguete perro",
    ),
)

/** Zona del súper que corresponde a un producto según su nombre. */
fun zonaDe(nombre: String): String {
    val buscado = nombre.lowercase()
    return palabrasPorZona.firstOrNull { (_, palabras) -> palabras.any { it in buscado } }?.first ?: ZONA_GENERAL
}
