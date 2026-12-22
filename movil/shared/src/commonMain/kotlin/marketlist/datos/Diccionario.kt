package marketlist.datos

/*
 * Palabras que identifican cada zona, por tipo de tienda. Da igual escribirlas con tilde o en plural.
 *   tomate frito  las dos palabras tienen que estar en el nombre, en cualquier orden
 *   !congelado    manda sobre el resto: "guisantes congelados"
 *   ?lata         solo cuenta si no se reconoce otra cosa: en "lata de cerveza" decide la cerveza
 */

private val palabrasDelSuper = mapOf(
    "Congelados" to """
        !congelado, !congelada, !ultracongelado, hielo, cubitos hielo, helado, polo helado, polos, sorbete, granizado, tarrina helado,
        nugget, varitas, varitas merluza, palitos merluza, croqueta, lasaña, canelón, canelones, salteado, salteado verduras, guisante,
        pizza, corneto, magnum, calippo, frigo, maxibon, patatas horno, patatas congeladas, menestra, empanadilla, san jacobo,
        flamenquín, aros cebolla, aros calamar, calamares romana, rollitos primavera, churros congelados, edamame, buñuelos bacalao,
        tequeño, rollitos, masa croquetas, bocaditos, delicias mar, ensaladilla congelada
    """,
    "Salsas" to """
        mayonesa, ketchup, kétchup, mostaza, salsa, salsa brava, salsa soja, salsa tomate, brava, soja, gajo, alioli, ali oli, tabasco,
        sriracha, teriyaki, pesto, boloñesa, carbonara, vinagreta, barbacoa, bbq, roquefort, miel mostaza, salsa yogur, salsa rosa,
        salsa queso, salsa césar, tahini, tahín, wasabi, mojo picón, chimichurri, curry pasta, salsa pesto, salsa trufa, salsa pimienta
    """,
    "Aperitivos" to """
        patatas bolsa, patatas fritas, patatas chips, papas, chips, snack, aperitivo, fruto seco, frutos secos, almendra, avellana, nuez,
        nueces, pistacho, pipas, palomitas, nachos, doritos, cheetos, pringles, lays, ruffles, tortillita, tortitas maíz, tortitas arroz,
        cortezas, cacahuete, anacardo, picos, picos pan, regañá, regañás, altramuz, altramuces, chochos, aceituna, oliva rellena,
        encurtido, pepinillo, banderilla, cebolletas vinagre, guindilla, alcaparra, berberechos, gublins, gusanitos, triskys, cóctel frutos,
        maíz frito, kikos, quicos, pasas, orejones, dátil, ciruelas pasas, grisines, cotufas, colines, crackers, galletas saladas, macadamia,
        barritas pan, bocabits, fritos barbacoa
    """,
    "Pescadería" to """
        pescado, pescadilla, merluza, bacalao, gamba, gambón, langostino, langosta, bogavante, cigala, nécora, centollo, buey mar, cangrejo,
        marisco, mejillón, pulpo, sepia, chipirón, calamar, dorada, lubina, emperador, pez espada, almeja, chirla, navajas, gula, angula,
        salmón, salmón ahumado, trucha, trucha ahumada, rodaballo, lenguado, rape, gallo, panga, perca, tilapia, boquerón, boquerones,
        sardinas frescas, sardina, caballa fresca, jurel, bonito fresco, atún fresco, rodaja atún, atún rojo, besugo, corvina, mero, cazón,
        raya, palometa, ostra, vieira, zamburiña, percebe, surimi, palitos cangrejo, anguila, huevas, caviar, filete merluza, lomos salmón,
        lomos bacalao, lomo merluza, lomos atún, salpicón, salpicón marisco, ventresca fresca
    """,
    "Despensa y Latas" to """
        atún, ?lata, conserva, ?bote, ?frasco, ?paquete, arroz, cuscús, quinoa, bulgur, vasito, vasitos arroz, ?tarrina, pasta, pasta sopa,
        macarrón, macarrones, espagueti, spaghetti, fideo, fideos, fideuá, tallarín, tallarines, noodles, ramen, tortellini, ravioli,
        raviolis, espirales, hélices, lazos pasta, penne, plumas pasta, ñoquis, gnocchi, placas lasaña, harina, maicena, aceite, aceite oliva,
        aceite girasol, vinagre, sal, sal gorda, azúcar, edulcorante, sacarina, stevia, panela, legumbre, lenteja, garbanzo, alubia,
        judías blancas, judías pintas, frijoles, fabes, fabada, cocido, caldo, caldo pollo, caldo verduras, caldo carne, avecrem,
        pastillas caldo, sopa, sopa sobre, sobre sopa, crema verduras, crema calabacín, crema calabaza, puré, puré patatas, especia, maíz,
        maíz dulce, tomate frito, tomate triturado, tomate concentrado, tomate natural lata, tomate pera lata, levadura, bicarbonato,
        gasificante, pan rallado, colorante, pimienta, pimienta negra, pimentón, orégano, comino, curry, canela, nuez moscada, clavo olor,
        azafrán, cúrcuma, jengibre molido, ajo polvo, ajo molido, cebolla polvo, laurel, tomillo, romero, albahaca seca, perejil seco,
        hierbas provenzales, sazonador, sésamo, chía, semillas, semillas chía, semillas lino, semillas sésamo, linaza, soja texturizada,
        espárragos blancos, espárragos lata, pimientos piquillo, pimientos asados, alcachofas lata, champiñones lata, piña lata,
        piña almíbar, melocotón almíbar, fruta almíbar, sardinas lata, sardinas aceite, caballa, melva, bonito norte, bonito, anchoa,
        mejillones escabeche, mejillones lata, calamares tinta, pulpo lata, berberechos lata, navajas lata, almejas lata, leche coco,
        obleas, papel arroz, algas nori, vinagre arroz, vinagre módena, tomate seco, setas secas, callos, albóndigas lata, pisto,
        macedonia lata, gelatina polvo, preparado paella, ventresca, ventresca atún, cebolla frita, cebolla crujiente, pimiento molido, vino cocinar, paellero, tempura, copos avena salados, garbanzos bote
    """,
    "Lácteos y Frío" to """
        yogur, yogurt, yogur griego, cuajada, mantequilla, margarina, kéfir, leche, leche avena, leche almendra, leche soja, leche arroz,
        leche condensada, leche evaporada, bebida avena, bebida soja, bebida almendra, bebida vegetal, avena líquida, batido, nata,
        nata montada, nata cocinar, hummus, guacamole, gelatina, postre, mozzarella, flan, natillas, arroz leche, mousse, masa,
        masa pizza, masa empanada, masa quebrada, hojaldre, base pizza, bebible, actimel, danacol, danone, activia, bífidus, petit,
        petit suisse, danonino, salmorejo, gazpacho, tortilla patata, tortilla patatas, tortilla española, tortilla, crema catalana, comida china, huevo, claras huevo, clara huevo,
        requesón, tofu, seitán, tempeh, heura, ensaladilla, ensaladilla rusa, sándwich preparado, plato preparado, comida preparada,
        pizza fresca, pasta fresca, sushi, crema leche, bechamel, besamel, dulce leche, profiteroles, tiramisú, skyr, proteínas yogur,
        batido chocolate, batido proteínas, cacaolat, smoothie
    """,
    "Frutería y Verdura" to """
        fruta, verdura, hortaliza, ensalada, ensalada bolsa, ?bolsa ensalada, brotes, brotes tiernos, canónigos, rúcula, espinaca, acelga,
        col, berza, grelo, acelgas, endrina, coles, coles bruselas, lombarda, repollo, coliflor, brócoli, brocoli, romanesco, kale, patata, patatas nuevas, cebolla,
        cebolleta, cebolla morada, chalota, ajo, ajos tiernos, ajete, puerro, apio, lechuga, cogollo, escarola, endivia, tomate,
        tomate cherry, tomate pera, tomate rama, tomate ensalada, pimiento, pimiento rojo, pimiento verde, pimientos padrón, pepino,
        calabacín, calabaza, berenjena, zanahoria, remolacha, nabo, rábano, chirivía, boniato, batata, yuca, jengibre, seta, champiñón,
        champi, boletus, níscalo, shiitake, alcachofa, espárrago, espárragos trigueros, judía verde, judías verdes, judía, haba, habas,
        habitas, tirabeques, mazorca, mazorca maíz, perejil, cilantro, albahaca, hierbabuena, menta, eneldo, cebollino, romero fresco,
        plátano, banana, manzana, pera, naranja, mandarina, clementina, limón, lima, pomelo, fresa, fresón, frambuesa, mora, moras,
        arándano, cereza, picota, uva, melón, sandía, melocotón, paraguayo, nectarina, albaricoque, ciruela, níspero, kiwi, piña, mango,
        papaya, aguacate, coco, granada, higo, breva, caqui, chirimoya, maracuyá, membrillo, frutos rojos, castaña, carambola, pitahaya,
        lichi, hierbas frescas, verduras caldo, avío
    """,
    "Carnicería" to """
        carne, carne picada, pollo, muslo pollo, muslos, contramuslo, pechuga, alitas, alita, ternera, cerdo, lomo, lomo cerdo, solomillo,
        entrecot, chuletón, chuleta, chuletas, costilla, secreto ibérico, presa ibérica, pluma ibérica, ?filete, bistec, hamburguesa,
        albóndiga, picada, pavo fresco, pechuga pavo fresca, filetes pavo, muslo pavo, cordero, cabrito, conejo, codorniz, pato, buey,
        vaca, morcillo, jarrete, carrillera, carrilleras, codillo, redondo, falda ternera, rabo toro, hígado, mollejas, riñones, lengua ternera,
        torrezno, panceta fresca, tocino, hueso jamón, huesos caldo, longaniza, butifarra, chorizo fresco, chorizo criollo, salchichas frescas,
        salchichas pollo frescas, pincho moruno, pinchos morunos, brocheta, kebab, sanjacobo, cachopo, escalope, milanesa, roti, pollo asado,
        churrasco, cochinillo, ragout, magro, aguja cerdo
    """,
    "Charcutería/Quesos" to """
        embutido, fiambre, chorizo, chóped, chopped, salchicha, salchichón, perrito caliente, frankfurt, mortadela, pavo, pechuga pavo,
        fiambre pavo, pavo lonchas, jamón, jamón york, jamón cocido, jamón serrano, jamón ibérico, paleta ibérica, paletilla, lomo embuchado,
        caña lomo, cecina, bacon, beicon, fuet, espetec, salami, pepperoni, panceta, morcilla, sobrasada, paté, foie, foie gras, lacón, cabeza jabalí,
        queso, queso rallado, queso fresco, queso lonchas, queso untar, queso crema, queso cabra, queso curado, quesito, queso azul, philadelphia, burgos,
        brie, camembert, parmesano, cheddar, gouda, havarti, emmental, edam, manchego, feta, burrata, provolone, gorgonzola, cabrales,
        tranchetes, lonchas, sándwich lonchas, taquitos jamón, tacos jamón, virutas jamón, mascarpone, ricotta, babybel
    """,
    "Panadería y Dulces" to """
        pan, pan molde, pan integral, pan hamburguesa, pan perrito, pan tostado, pan pita, pan ajo, pan centeno, ?barra, barra pan, baguette,
        chapata, hogaza, mollete, panecillo, bollo, bollería, bimbo, tostada, tostadas, biscote, wasa, croissant, cruasán, napolitana,
        ensaimada, caracola, galleta, galletas maría, oreo, digestive, bizcocho, magdalena, muffin, donut, dónut, berlina, gofre, crepe, crepes,
        tortitas, tortilla trigo, tortillas trigo, tortillas maíz, tortillas mexicanas, tortillas fajitas, fajitas, tacos, wraps, chocolate,
        chocolatina, tableta chocolate, kinder, kit kat, bombón, bombones, caramelo, gominola, golosina, chuche, chuches, chicle, regaliz,
        piruleta, nube, nubes, tarta, tarta queso, pastel, sobao, palmera, palmeritas, polvorón, mantecado, turrón, mazapán, roscón, torrijas,
        churro, porras, empanada, coca dulce, rosquilla, barquillo, brownie, cookies, pepito, donettes, tosta, tostas, phoskitos, pantera rosa, bollycao, velas cumpleaños,
        pepitas chocolate, chocolate fundir, chocolate negro, chocolate leche, fondant, azúcar glas, virutas chocolate, picatostes
    """,
    "Desayuno y Café" to """
        café, café molido, café grano, café soluble, café cápsulas, cápsulas, cápsulas café, nespresso, dolce gusto, tassimo, nescafé,
        descafeinado, marcilla, té, té verde, té rojo, té negro, infusión, manzanilla, poleo, poleo menta, tila, rooibos, matcha,
        cacao, cacao polvo, cola cao, colacao, nesquik, chocolate taza, chocolate polvo, crema cacao, crema avellanas, nocilla, nutella,
        crema cacahuete, mantequilla cacahuete, cereales, corn flakes, muesli, granola, avena, copos avena, copos maíz, salvado, barrita cereales,
        barritas cereales, barrita, barrita energética, mermelada, confitura, miel, sirope, sirope arce, sirope ágave, membrillo dulce,
        filtros café, special k, weetabix, chocapic, krispies
    """,
    "Bebidas y Bodega" to """
        agua, agua gas, agua mineral, ?garrafa, refresco, cola, coca cola, cocacola, pepsi, fanta, sprite, seven up, trina, nestea, aquarius,
        kas, schweppes, bitter, tónica, gaseosa, casera, limonada, cerveza, cerveza sin, mahou, estrella galicia, san miguel, alhambra, voll damm, cruzcampo, heineken, radler,
        vino, vino tinto, vino blanco, vino rosado, tinto, tinto verano, rioja, ribera duero, rueda, verdejo, albariño, manzanilla vino,
        fino, jerez, moscatel, cava, champán, sidra, sangría, vermut, vermú, zumo, zumo naranja, zumo piña, néctar, té helado, té frío, café frío, agua coco, mosto, horchata,
        bebida energética, bebida isotónica, energética, red bull, monster, burn, isotónica, powerade, gatorade, licor, ginebra, ron, whisky,
        whiskey, vodka, tequila, brandy, coñac, orujo, pacharán, anís, baileys, crema orujo, kombucha, siropes cóctel, bíter
    """,
    "Limpieza" to """
        detergente, detergente lavadora, cápsulas lavadora, pastillas lavavajillas, cápsulas lavavajillas, gel lavadora, jabón lavadora,
        jabón marsella, suavizante, suavizante ropa, quitamanchas, blanqueador, toallitas color, lavavajillas, fairy, mistol, abrillantador,
        sal lavavajillas, lejía, amoniaco, fregasuelos, friegasuelos, limpiador, limpiacristales, limpiasuelos, limpiahogar, limpia, limpia cristales,
        limpia baños, multiusos, estropajo, nanas, bayeta, gamuza, trapo, mopa, recambio mopa, fregona, recambio fregona, escoba, recogedor,
        cepillo barrer, cubo fregar, plumero, bolsa basura, bolsas basura, papel aluminio, aluminio, film, film transparente, papel film, papel horno,
        papel vegetal, papel cocina, rollo cocina, bolsas congelar, bolsas congelación, !bolsas congelador, !papel congelar, bolsas zip, bolsas cierre, desengrasante, quitagrasa, kh7, antical, viakal,
        desatascador, desinfectante, limpiador baño, wc, pato wc, pastillas wc, ambientador, insecticida, antipolillas, matamoscas, cucal, raid,
        trampas cucarachas, guantes limpieza, guantes goma, guantes fregar, cera suelo, limpiamuebles, pronto, limpieza, vinagre limpieza,
        alcohol limpieza, sosa, servilletas, servilleta, toallas papel, papel absorbente, pinzas ropa, desodorante zapatos, descalcificador
    """,
    "Higiene y Cuidado" to """
        papel higiénico, papel wc, papel váter, papel baño, polvos talco, talco, barra labios, cera, almohadillas, ?papel, pañuelo, pañuelos, pañuelos papel, kleenex, clínex, toallitas, toallitas húmedas, toallitas desmaquillantes,
        champú, champú seco, champú anticaspa, acondicionador, suavizante pelo, suavizante cabello, mascarilla, mascarilla pelo, gel, gel ducha,
        gel baño, gel manos, gel íntimo, gel hidroalcohólico, esponja, jabón, jabón manos, desodorante, colonia, perfume, ?crema, crema manos,
        crema solar, crema hidratante, crema facial, crema corporal, crema cara, crema dental, crema afeitar, body milk, nivea, protector solar, aftersun,
        protector labial, cacao labios, bálsamo labial, vaselina, pasta dientes, pasta dental, dentífrico, dientes, cepillo dientes, cepillo, cabezal cepillo,
        hilo dental, seda dental, enjuague, enjuague bucal, colutorio, listerine, cuchilla, cuchillas, cuchillas afeitar, maquinilla, maquinillas afeitar,
        espuma afeitar, gel afeitar, aftershave, cera depilatoria, crema depilatoria, bandas depilatorias, compresa, tampón, salvaslip, salva slip, protegeslip, copa menstrual,
        incontinencia, bastoncillos, bastoncillos oídos, algodón, discos algodón, discos desmaquillantes, desmaquillante, agua micelar, tónico facial, sérum,
        maquillaje, rímel, pintalabios, esmalte uñas, quitaesmalte, acetona, lima uñas, cortauñas, pinzas depilar, laca, laca pelo, gomina, espuma pelo,
        fijador, tinte, tinte pelo, peine, cepillo pelo, gomas pelo, coletero, horquilla, diadema, tiritas, alcohol, agua oxigenada, betadine, preservativo,
        condón, lubricante, aceite corporal, sales baño, repelente mosquitos, piojos
    """,
    "Bebé" to """
        !bebé, !recién nacido, pañal, pañales, dodot, huggies, toallitas bebé, potito, potitos, papilla, papilla cereales, leche infantil, leche fórmula,
        leche continuación, leche crecimiento, leche inicio, biberón, chupete, tetina, crema pañal, crema culito, bálsamo pañal, tarritos, tarrito fruta,
        babero, discos lactancia, empapadores bebé, bolsitas fruta, pouch fruta, mustela, nenuco, sonajero, mordedor
    """,
    "Mascotas" to """
        !perro, !perra, !perrito, !cachorro, !gato, !gata, !gatito, !mascota, !pájaro, !hámster, !tortuga, pienso, comida húmeda, comida seca, arena, arena aglomerante,
        latita, latitas, malta, rascador, antiparasitario, pipeta, collar, correa, churu, dentastix, snack dental, hueso prensado, whiskas, friskies, purina,
        pedigree, royal canin, felix, alpiste, comida peces, conejera, heno, empapadores, arnés, bozal, transportín, comedero, bebedero, arenero, barf
    """,
    "Hogar" to """
        pila, pilas, pilas aaa, pilas aa, bombilla, vela, velas, velas aromáticas, mechero, cerillas, encendedor, pastillas encendido, carbón, carbón barbacoa,
        leña, vaso plástico, vasos papel, vasos plástico, platos papel, platos plástico, platos desechables, cubiertos plástico, cubiertos madera, pajitas, palillos, mantel papel, mantel,
        táper, tupper, tuper, fiambrera, ?botella, cantimplora, sartén, olla, cazuela, percha, cesto ropa, tendedero, tabla planchar, plancha, molde horno,
        ?bolsa, bolsas tela, bolsa compra, cuaderno, libreta, bolígrafo, boli, lápiz, lápices, rotulador, folios, papel regalo, celo, pegamento, tijeras,
        cinta adhesiva, cinta aislante, alargador, regleta, planta, flor, flores, ramo flores, maceta, tierra plantas, abono, juguete, globos, revista, periódico,
        libro, regalo, tarjeta regalo, paraguas, cargador, cable
    """,
    "Ropa" to "",
)

private val palabrasDeMascotas = mapOf(
    "Comida" to """
        pienso, comida, ?comida perro, comida húmeda, comida seca, comida gato, latas, lata, latita, latitas, sobres, sobre, paté, mousse, alimento, croquetas, tarrina, barf,
        heno, semillas, alpiste, mixtura, pellets, comida peces, escamas, gammarus, leche cachorro, leche gatitos, royal canin, acana, orijen, advance, ultima,
        purina, whiskas, friskies, felix, pedigree, hills, libra, brekkies, true origins, insectos, grillos, tenebrios, pasta cría, mijo
    """,
    "Premios" to """
        premio, snack, chuche, chuches, golosina, galleta, hueso, huesos, hueso prensado, hueso jamón, dentastix, stick, sticks, barrita, churu, palito, tira pollo, tiras,
        oreja cerdo, oreja, cuerno, cuerno ciervo, asta, nervio, nervio toro, salchicha, malta, hierba gatera, catnip, bocaditos
    """,
    "Higiene" to """
        arena, arena gato, arena aglomerante, arena sílice, lecho, viruta, arenero, ?bandeja, bandeja arena, pala, pala arena, champú, acondicionador, toallita, toallitas,
        cepillo, peine, carda, cortauñas, bolsa caca, bolsas caca, bolsas excrementos, bolsas, bolsa, empapador, empapadores, pañal, desodorante, colonia,
        limpiador, eliminaolores, quitapelos, rodillo pelo, pasta dientes, cepillo dientes, toalla, secador, tijeras, máquina cortar pelo, furminator, jabón
    """,
    "Salud" to """
        pipeta, antiparasitario, collar antiparasitario, collar isabelino, pastilla, pastillas, desparasitar, frontline, seresto, scalibor, bravecto, nexgard, advantix, vitamina, vitaminas,
        suplemento, condroprotector, probiótico, medicamento, medicina, aceite salmón, limpiador oídos, gotas ojos, suero, spray heridas, relajante, feliway, adaptil,
        omega 3, laxante, vacuna, repelente
    """,
    "Juguetes" to """
        juguete, pelota, ratón, peluche, cuerda, mordedor, kong, frisbee, caña, caña plumas, láser, puntero láser, túnel, rueda, rueda hámster, espejo, columpio,
        interactivo, rascador, árbol gato, árbol rascador, pluma
    """,
    "Accesorios" to """
        collar, correa, arnés, bozal, chapa, placa, cama, colchoneta, manta, cojín, caseta, transportín, mochila, bolso, jaula, acuario, pecera, terrario, filtro, bomba agua,
        calentador, termostato, lámpara, comedero, bebedero, fuente, plato, cuenco, abrigo, chubasquero, jersey, ropa, zapatos, impermeable, valla, puerta, gatera, rampa,
        cinturón, cinturón coche, funda coche, red ventana, percha, palo, nido, casita, plantas acuario, grava, comedero automático, gps, dispensador, alfombra, alfombra olfativa
    """,
)

private val palabrasDeRopa = mapOf(
    "Partes de arriba" to """
        camiseta, camiseta interior térmica, camisa, blusa, polo, top, body, jersey, suéter, jerséis, sudadera, cárdigan, rebeca, chaqueta punto, chaleco punto, tirantes, camisola,
        túnica, vestido, mono, peto, traje, americana, blazer, cuello alto, uniforme, bata, disfraz, conjunto, kimono, corpiño
    """,
    "Partes de abajo" to """
        pantalón, pantalones, pantalón corto, vaquero, vaqueros, tejano, tejanos, jeans, chinos, bermuda, shorts, falda, minifalda, leggings, leggins, mallas, pantalón vestir, cargo, joggers
    """,
    "Abrigo" to """
        abrigo, chaqueta, chaquetón, cazadora, anorak, plumas, plumífero, parka, gabardina, chubasquero, impermeable, cortavientos, chaleco, forro polar, polar, poncho, trenca, capa, softshell
    """,
    "Ropa interior" to """
        ropa interior, calcetín, calcetines, calzoncillo, bóxer, slip, braga, bragas, tanga, sujetador, bralette, medias, media, pantis, leotardos, pijama, camisón, batín, albornoz,
        camiseta interior, faja, combinación, picardías, lencería, calcetines deporte, pinkies
    """,
    "Calzado" to """
        zapatilla, zapatillas, zapatillas deporte, zapatillas correr, zapatillas running, zapato, bota, botas, botas agua, botas fútbol, botas montaña, botín, botines, sandalia, chancla, chanclas, chanclas piscina,
        mocasín, mocasines, bailarinas, tacones, alpargata, deportivas, tenis, bambas, sneakers, náuticos, zuecos, crocs, pantuflas, plantilla, plantillas, cordones, betún, crema zapatos,
        calzador, calzado, manoletinas, cuñas, converse, vans, katiuskas, esparteñas, spray impermeabilizante
    """,
    "Deporte" to """
        chándal, bañador, bikini, biquini, sujetador deportivo, camiseta deporte, camiseta deportiva, camiseta técnica, camiseta térmica, camiseta fútbol, camiseta running, pantalón chándal, pantalón deporte, mallas deporte, mallas running,
        culotte, maillot, equipación, espinilleras, neopreno, gorro piscina, gorro natación, gafas natación, gafas piscina, rodillera, muñequera, traje esquí, pantalón esquí, ropa deporte, kimono judo, balón, esterilla
    """,
    "Complementos" to """
        bolso, mochila, cartera, monedero, riñonera, maleta, cinturón, tirantes pantalón, gorro, gorra, sombrero, boina, bufanda, braga cuello, guantes, manoplas, pañuelo, fular, foulard,
        corbata, pajarita, gafas, gafas sol, reloj, pulsera, collar, pendiente, anillo, broche, diadema, coletero, paraguas, bandolera, neceser, llavero, gemelos, horquilla, joyero,
        tote bag, bolsa playa, bolsa deporte, pareo, visera
    """,
)

private val palabrasDeHogar = mapOf(
    "Muebles" to """
        mueble, sofá, sillón, butaca, puf, silla, silla oficina, silla escritorio, taburete, banco, mesa, mesa comedor, mesa centro, mesita, mesita noche, escritorio, estantería, balda, librería, aparador,
        cómoda, armario, vitrina, zapatero, recibidor, paragüero, televisión, mueble tv, mueble televisión, mueble baño, tocador, perchero, sofá cama, chaise longue, mesa auxiliar, cajonera, sinfonier, consola, trona, hamaca, tumbona, mesa jardín, silla jardín
    """,
    "Dormitorio" to """
        cama, colchón, somier, canapé, cabecero, litera, cuna, almohada, sábana, sábanas, juego sábanas, funda nórdica, nórdico, edredón, colcha, manta, funda almohada, funda colchón, protector colchón, topper, bajera, cubrecama,
        saco dormir, dosel, relleno nórdico, cubrecanapé
    """,
    "Cocina" to """
        sartén, olla, olla exprés, cazo, cazuela, cacerola, paellera, plancha cocina, parrilla, vajilla, plato, platos, cuenco, bol, ensaladera, bandeja horno, fuente horno, vaso, copa, taza, jarra, botella, termo,
        cubierto, cubertería, cuchara, tenedor, cuchillo, tijeras cocina, tabla cortar, espátula, cucharón, espumadera, batidor, rallador, pelador, abrelatas, sacacorchos, colador, escurridor, escurreplatos, embudo, molde, rodillo, mortero,
        táper, tupper, tuper, fiambrera, tarro, especiero, cafetera, tetera, hervidor, tostadora, batidora, licuadora, exprimidor, robot cocina, freidora, freidora aire, microondas, horno, vitrocerámica, frigorífico, nevera, lavavajillas,
        paño cocina, trapo cocina, delantal, manopla, manoplas horno, salvamanteles, mantel, servilletas, individual, posavasos, báscula cocina, cubo basura, aceitera, salero, huevera, panera, frutero, mandolina, sandwichera, gofrera
    """,
    "Baño" to """
        toalla, toallas, toalla baño, albornoz, alfombra baño, alfombrilla, alfombrilla baño, cortina baño, cortina ducha, escobilla, escobillero, portarrollos, jabonera, dispensador jabón, dosificador, toallero, espejo baño, mampara,
        alcachofa ducha, ducha, váter, inodoro, tapa váter, tapa wc, lavabo, papelera baño, portacepillos, báscula, báscula baño, cesto ropa, taburete ducha, estantería ducha
    """,
    "Iluminación" to """
        lámpara, lámpara mesa, lámpara pie, lámpara techo, bombilla, bombilla led, flexo, foco, plafón, aplique, tira led, guirnalda luces, luces, luz, luz noche, farol, pantalla lámpara, casquillo, portalámparas, downlight, luces navidad
    """,
    "Decoración" to """
        cuadro, marco, marco fotos, espejo, jarrón, florero, vela, velas, portavelas, candelabro, difusor, incienso, ambientador, cojín, funda cojín, relleno cojín, alfombra, felpudo, cortina, cortinas, estor, visillo, persiana, barra cortina, planta, planta artificial,
        flor artificial, flores, maceta, macetero, reloj, reloj pared, figura, adorno, adornos navidad, árbol navidad, belén, espumillón, lámina, póster, vinilo, papel pintado, plaid, manta sofá, funda sofá, guirnalda, corona
    """,
    "Organización" to """
        caja, caja almacenaje, cajas, cesta, cesto, organizador, separador cajones, percha, perchas, gancho, colgador, bolsas vacío, bolsa vacío, funda ropa, zapatero tela, carrito, revistero, archivador, papelera, contenedor,
        baúl, bandeja, tendedero, tabla planchar, plancha, plancha vapor, aspiradora, escalera, joyero, burro ropa, cubo ropa, etiquetas
    """,
)

private val palabrasDeFarmacia = mapOf(
    "Medicamentos" to """
        medicamento, medicina, ?pastilla, ?pastillas, ?jarabe, paracetamol, ibuprofeno, aspirina, gelocatil, nurofen, espidifen, dalsy, apiretal, enantyum, antigripal, frenadol, couldina, antibiótico, amoxicilina, omeprazol, almax, antiácido,
        antihistamínico, ebastina, cetirizina, loratadina, jarabe tos, tos, strepsils, lizipaina, pastillas garganta, garganta, laxante, supositorio, fortasec, antidiarreico, biodramina, mareo, colirio, gotas, gotas ojos, spray nariz, spray nasal, nasal, utabon, rhinomer, voltaren,
        antiinflamatorio, réflex, anticonceptivo, receta, tratamiento, insulina, sintrom, relajante muscular, alergia, dolor, fiebre, resfriado, gases, aero red, buscapina, thrombocid, hemorroides, sal frutas, eno, vicks, vaporub
    """,
    "Botiquín" to """
        tirita, tiritas, venda, vendas, vendaje, gasa, esparadrapo, algodón, alcohol, agua oxigenada, betadine, yodo, cristalmina, clorhexidina, suero, suero fisiológico, termómetro, tensiómetro, mascarilla, mascarillas, guantes, guantes látex, guantes nitrilo,
        jeringuilla, jeringa, aguja, test, test embarazo, test covid, test antígenos, tobillera, rodillera, muñequera, faja, bolsa frío, bolsa calor, apósito, apósito ampollas, ampollas pie, compeed, pomada, pomada heridas, pomada quemaduras, afterbite, árnica,
        parche, parches calor, pastillero, repelente, repelente mosquitos, puntos sutura, glucómetro, tiras reactivas, collarín, muletas, botiquín, inhalador, cámara inhalación, crema heridas, crema quemaduras, medias compresión, plantilla, callicida
    """,
    "Higiene" to """
        champú, champú anticaspa, acondicionador, gel, gel ducha, gel íntimo, gel hidroalcohólico, jabón, desodorante, pasta dientes, pasta dental, dentífrico, pasta encías, cepillo, cepillo dientes, cepillo interdental, interdental, hilo dental, seda dental, colutorio, enjuague bucal,
        irrigador, compresa, tampón, salvaslip, copa menstrual, pañal adulto, pañales adulto, incontinencia, bastoncillos, toallitas, pañuelos, preservativo, condón, lubricante, piojos, champú piojos, loción piojos, lendrera, limpiador dentadura, corega, adhesivo dentadura, lentillas,
        líquido lentillas, tapones, tapones oídos, limpiador oídos, cortauñas, lima uñas, pinzas, esponja, colonia, anticaída, minoxidil, agua mar, cuchillas
    """,
    "Cosmética" to """
        ?crema, crema facial, crema hidratante, crema manos, crema pies, crema antiarrugas, antiarrugas, antiedad, contorno ojos, sérum, ácido hialurónico, retinol, vitamina c sérum, agua micelar, desmaquillante, limpiador facial, tónico, exfoliante, mascarilla facial, protector solar, crema solar,
        solar, fotoprotector, isdin, aftersun, after sun, protector labial, bálsamo labial, cacao labios, vaselina, body milk, loción corporal, aceite corporal, aceite rosa mosqueta, maquillaje, base maquillaje, corrector, rímel, pintalabios, esmalte, acné, antimanchas, celulitis,
        crema celulitis, reafirmante, antiestrías, aloe vera, avène, la roche posay, bioderma, cerave, eucerin, vichy, sensilis, perfume, agua termal, crema corporal, leche corporal
    """,
    "Bebé" to """
        !bebé, !lactancia, !recién nacido, ?pañal, ?pañales, dodot, chupete, biberón, tetina, leche infantil, leche fórmula, leche continuación, leche inicio, leche crecimiento, papilla, potito, crema pañal, pasta agua, mustela, sacaleches, aspirador nasal, mordedor, esterilizador, chupetero,
        blemil, almirón, nutribén, suavinex, toallitas bebé, colonia bebé, bálsamo pañal, eryplast, mitosyl
    """,
    "Vitaminas" to """
        vitamina, vitaminas, multivitamínico, complejo vitamínico, supradyn, pharmaton, berocca, suplemento, complemento alimenticio, magnesio, hierro, calcio, zinc, omega 3, omega, colágeno, proteína, creatina, probiótico, jalea real, propóleo, própolis, melatonina, valeriana, infusión, ácido fólico,
        equinácea, levadura cerveza, fibra, cúrcuma, ginseng, isotónico, suero oral, electrolitos, caramelos, juanola, adelgazar, quemagrasas, dormir, energía, defensas, memoria, biotina, espirulina, barritas
    """,
)

private val palabrasDeBricolaje = mapOf(
    "Herramientas" to """
        herramienta, martillo, maza, destornillador, juego destornilladores, llave, llave inglesa, llave allen, llaves allen, llave fija, alicate, alicates, tenaza, sierra, serrucho, segueta, taladro, taladradora, atornillador, broca, brocas, puntas atornillador, lijadora, lija, papel lija, amoladora, radial, disco corte, disco,
        caladora, fresadora, cepillo carpintero, formón, lima, escofina, nivel, metro, cinta métrica, flexómetro, cúter, cutter, tijeras, grapadora, pistola silicona, pistola calor, soldador, estaño, escalera, caja herramientas, cinturón herramientas, guantes, guantes trabajo, gafas protección, gafas protectoras,
        mascarilla, casco, tapones oídos, rodilleras, banco trabajo, sargento, gato, polea, cuerda, espátula, paleta, llana, cubo, carretilla, compresor, multiherramienta, dremel, generador, hidrolimpiadora
    """,
    "Tornillería" to """
        tornillo, tornillos madera, tuerca, arandela, clavo, clavos, taco, tacos, tacos pared, alcayata, hembrilla, gancho, escarpia, bisagra, escuadra, escuadras, perno, varilla, varilla roscada, remache, grapas, candado, cerradura, bombín, cerrojo, pestillo, pomo, manilla, tirador, tiradores, rueda, ruedas mueble,
        cadena, mosquetón, brida, bridas, abrazadera, soporte, soporte balda, guía cajón, guías cajón, tope, tope puerta, imán, pletina, pasador, chincheta, cáncamo, tensor, alambre, muelle
    """,
    "Pintura" to """
        pintura, pintura plástica, pintura blanca, esmalte, esmalte sintético, barniz, imprimación, laca, lasur, tinte madera, aceite teca, spray pintura, spray, brocha, pincel, rodillo, cubeta, cubeta pintura, bandeja pintura, cinta carrocero, cinta pintor, plástico cubrir, plástico pintar, aguarrás, disolvente, decapante,
        masilla, aguaplast, yeso, escayola, cemento, mortero, tubo silicona, cola, cola blanca, cola contacto, pegamento, superglue, loctite, silicona, sellador, espuma poliuretano, adhesivo, no más clavos, cinta doble cara, cinta adhesiva, cinta americana, antihumedad, antioxidante, papel pintado, azulejo, baldosa, lechada, junta azulejo, resina, madera, tablón, tablero,
        listón, contrachapado, parquet, tarima, rodapié, ladrillo, arena, arena obra, pladur, aislante, burlete, saco cemento
    """,
    "Electricidad" to """
        bombilla, bombilla led, led, tubo led, fluorescente, foco, lámpara, plafón, aplique, linterna, frontal, cable, cable eléctrico, enchufe, enchufe inteligente, interruptor, pulsador, alargador, alargadera, regleta, ladrón, clavija, base enchufe, adaptador, cinta aislante, aislante eléctrico, magnetotérmico, diferencial, fusible, portalámparas, casquillo, caja empalmes,
        regleta conexión, canaleta, tubo corrugado, pila, pilas, batería, cargador, transformador, timbre, sensor, sensor movimiento, detector humo, termostato, temporizador, programador enchufe, multímetro, buscapolos, antena, cable hdmi, cable red, cámara vigilancia, alarma, mando, mando garaje, calefactor, radiador eléctrico, ventilador, wago
    """,
    "Fontanería" to """
        grifo, grifo cocina, grifo baño, monomando, latiguillo, llave paso, llave escuadra, tubería, tubo, tubo pvc, tubo cobre, codo, codo pvc, racor, manguito, sifón, válvula, desagüe, tapón, tapón fregadero, junta, juntas, junta goma, teflón, cinta teflón, cisterna, mecanismo cisterna, descargador, flotador, flotador cisterna, flexo ducha, alcachofa ducha, ducha, plato ducha, mampara,
        inodoro, tapa inodoro, tapa wc, tapa váter, váter, asiento wc, lavabo, fregadero, bidé, bañera, desatascador, sosa, sosa cáustica, termo, calentador, caldera, purgador, radiador, filtro grifo, filtro agua, aireador, bomba agua, bomba, rejilla, silicona baño, silicona sanitaria
    """,
    "Jardín" to """
        planta, plantas, flor, flores, maceta, macetero, jardinera, tierra, tierra plantas, sustrato, turba, compost, mantillo, abono, fertilizante, semilla, semillas, semillas césped, césped, césped artificial, bulbo, árbol, arbusto, seto, manguera, manguera jardín, pistola riego, pistola manguera, aspersor, riego, riego goteo, goteo, gotero, programador riego, regadera, cortacésped, desbrozadora, hilo desbrozadora,
        motosierra, cortasetos, soplador, tijeras podar, podadora, sierra podar, rastrillo, azada, pala, pico, guantes jardín, insecticida, herbicida, fungicida, antihormigas, trampa ratones, raticida, malla, malla sombreo, valla, brezo, toldo, sombrilla, tumbona, mesa jardín, silla jardín, barbacoa, carbón, leña, piscina, cloro, cloro piscina, alguicida, limpiafondos, depuradora, sal piscina, luz solar, lámpara solar, tutor, tutores, invernadero, piedras, grava, corteza pino
    """,
)

/** Zonas de cada tipo de tienda, en el orden en que se ofrecen, con sus palabras. */
internal val palabrasPorZona: Map<TipoTienda, Map<String, String>> = mapOf(
    TipoTienda.SUPER to palabrasDelSuper,
    TipoTienda.MASCOTAS to palabrasDeMascotas,
    TipoTienda.ROPA to palabrasDeRopa,
    TipoTienda.HOGAR to palabrasDeHogar,
    TipoTienda.FARMACIA to palabrasDeFarmacia,
    TipoTienda.BRICOLAJE to palabrasDeBricolaje,
)
