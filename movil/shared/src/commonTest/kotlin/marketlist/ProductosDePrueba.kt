package marketlist

import marketlist.datos.TipoTienda

/** Productos como los escribiría la gente y la zona en la que se esperan, por tipo de tienda. */
val productosDePrueba: Map<TipoTienda, Map<String, String>> = mapOf(
    TipoTienda.SUPER to mapOf(
        "Congelados" to "Guisantes congelados, Helado de chocolate, Croquetas de jamón, Pizza, Pizza barbacoa, Lasaña de carne, Hielo, Bolsa de hielo, Varitas de merluza, Nuggets de pollo, Gambas congeladas, Espinacas congeladas, Pan congelado, Polos de limón, San jacobos, Verdura congelada, Empanadillas de atún, Aros de cebolla, Canelones, Tarrinas de helado, Rollitos",
        "Salsas" to "Mayonesa, Kétchup, Ketchup, Mostaza, Salsa de soja, Salsa brava, Alioli, Pesto, Tabasco, Salsa barbacoa, Vinagreta, Salsa de tomate, Salsa de queso, Miel y mostaza",
        "Aperitivos" to "Patatas fritas, Patatas bolsa, Palomitas, Almendras, Nueces, Pistachos, Pipas, Aceitunas, Aceitunas rellenas de anchoa, Cacahuetes, Frutos secos, Nachos, Doritos, Picos, Altramuces, Pepinillos, Berberechos, Pasas, Dátiles, Avellanas, Anacardos, Guindillas, Regañás",
        "Pescadería" to "Merluza, Filetes de merluza, Salmón, Lomos de salmón, Salmón ahumado, Gambas, Langostinos, Mejillones, Calamares, Sepia, Pulpo, Dorada, Lubina, Boquerones, Bacalao, Almejas, Gulas, Palitos de cangrejo, Pescado, Trucha, Atún fresco, Lenguado, Rape, Lomos de atún, Salpicón",
        "Despensa y Latas" to "Atún, Atun, Latas de atún, Arroz, Pasta, Macarrones, Espaguetis, Fideos, Lentejas, Garbanzos, Alubias, Aceite de oliva, Aceite, Vinagre, Sal, Azúcar, Harina, Tomate frito, Tomate triturado, Caldo de pollo, Pan rallado, Levadura, Maíz, Pimentón, Orégano, Canela, Sopa de sobre, Quinoa, Cuscús, Sardinas en lata, Puré de patatas, Leche de coco, Ñoquis, Laurel, Colorante, Pimienta negra, Anchoas, Edulcorante, Bote de garbanzos, Arroz integral, Comino, Ventresca, Cebolla frita, Pimientos del piquillo, Mejillones en escabeche, Fruta en almíbar",
        "Lácteos y Frío" to "Leche, Leche desnatada, Leche sin lactosa, Leche de avena, Yogures, Yogur griego, Yogur de fresa, Yogures de limón, Mantequilla, Margarina, Nata, Nata para montar, Huevos, Docena de huevos, Natillas, Flan, Flanes de huevo, Hummus, Guacamole, Gazpacho, Mozzarella, Hojaldre, Masa de pizza, Tortilla de patatas, Tofu, Kéfir, Batido de chocolate, Arroz con leche, Actimel, Gelatina de fresa, Postres, Salmorejo, Bebida de soja, Crema catalana, Huevos camperos, Tortilla",
        "Frutería y Verdura" to "Patatas, Cebollas, Ajos, Lechuga, Tomates, Tomates cherry, Plátanos, Manzanas, Peras, Naranjas, Limones, Fresas, Uvas, Pimientos, Pimiento rojo, Calabacín, Zanahorias, Champiñones, Setas, Piña, Kiwis, Brócoli, Berenjena, Pepino, Espinacas, Coliflor, Judías verdes, Aguacates, Melón, Sandía, Melocotones, Mandarinas, Ensalada, Bolsa de ensalada, Perejil, Puerros, Apio, Espárragos, Col, Repollo, Alcachofas, Cerezas, Arándanos, Mango, Calabaza, Jengibre, Remolacha, Fruta, Granada, Coles de Bruselas, Boniato, Rúcula, Canónigos, Tomate rallado, Grelos",
        "Carnicería" to "Pollo, Pechugas de pollo, Pechuga de pollo, Filetes, Filetes de pollo, Filetes de ternera, Carne picada, Hamburguesas, Hamburguesas de pollo, Lomo, Lomo de cerdo, Chuletas, Costillas, Alitas de pollo, Cordero, Conejo, Albóndigas, Solomillo, Pavo fresco, Muslos de pollo, Ternera, Torreznos, Entrecot, Carne, Salchichas frescas, Longanizas",
        "Charcutería/Quesos" to "Jamón, Jamón serrano, Jamón york, Jamón de york, Chorizo, Salchichas, Salchichón, Mortadela, Pavo, Pechuga de pavo, Bacon, Fuet, Queso, Queso rallado, Queso fresco, Queso de cabra, Queso en lonchas, Queso para untar, Paté, Sobrasada, Lomo embuchado, Embutido, Parmesano, Morcilla, Chopped, Quesitos, Panceta, Queso feta",
        "Panadería y Dulces" to "Pan, Barra de pan, Barras de pan, Pan de molde, Pan integral, Pan de ajo, Pan de hamburguesa, Galletas, Galletas María, Galletas de chocolate, Galletas de avena, Magdalenas, Croissants, Chocolate, Chocolate con leche, Chocolate negro, Bizcocho, Donuts, Tarta de queso, Gominolas, Caramelos, Chicles, Bombones, Turrón, Tostadas, Tortillas de trigo, Napolitanas, Empanada, Sobaos, Tortitas, Bollos, Palmeras, Fajitas, Empanada de atún, Turrón de chocolate",
        "Desayuno y Café" to "Café, Café molido, Cápsulas de café, Café descafeinado, Té, Té verde, Infusiones, Manzanilla, Cola Cao, Nesquik, Cereales, Cereales de chocolate, Avena, Copos de avena, Mermelada, Mermelada de fresa, Miel, Nocilla, Crema de cacao, Crema de cacahuete, Muesli, Poleo menta, Barritas de cereales, Filtros de café, Cacao en polvo",
        "Bebidas y Bodega" to "Agua, Agua con gas, Botella de agua, Garrafa de agua, Coca cola, Coca cola zero, Fanta de naranja, Fanta limón, Cerveza, Latas de cerveza, Cerveza sin alcohol, Vino, Vino tinto, Vino blanco, Zumo, Zumo de naranja, Zumo de piña, Refrescos, Tónica, Gaseosa, Sidra, Ginebra, Ron, Aquarius, Cava, Horchata, Mosto, Tinto de verano, Bebida energética, Agua 5l, Nestea, Té helado, Agua de coco, San Miguel",
        "Limpieza" to "Detergente, Suavizante, Lejía, Lavavajillas, Pastillas lavavajillas, Pastillas para el lavavajillas, Fregasuelos, Friegasuelos, Limpiacristales, Estropajos, Bayetas, Fregona, Escoba, Bolsas de basura, Papel de aluminio, Papel de cocina, Papel film, Papel de horno, Servilletas, Amoniaco, Ambientador, Insecticida, Antical, Desengrasante, Guantes de fregar, Limpiador de baño, Rollo de cocina, Sal para lavavajillas, Bolsas de congelar, Bolsas para el congelador, Toallas de papel, Detergente en cápsulas, Quitamanchas",
        "Higiene y Cuidado" to "Papel higiénico, Papel de váter, Champú, Champu, Champú anticaspa, Gel, Gel de ducha, Gel de baño, Desodorante, Pasta de dientes, Cepillo de dientes, Cepillos de dientes, Maquinillas, Cuchillas de afeitar, Jabón de manos, Crema de manos, Crema solar, Colonia, Compresas, Tampones, Acondicionador, Mascarilla del pelo, Toallitas, Toallitas húmedas, Pañuelos, Enjuague bucal, Bastoncillos, Tiritas, Protector solar, Espuma de afeitar, Tinte de pelo, Paracetamol, Ibuprofeno, Esponja, Barra de labios, Polvos de talco",
        "Bebé" to "Pañales, Pañales talla 4, Toallitas de bebé, Potitos, Papilla, Leche infantil, Champú de bebé, Crema para el bebé, Chupete, Biberón, Pañales para recién nacido",
        "Mascotas" to "Pienso, Pienso para perros, Comida de gato, Comida para gatos, Arena para gatos, Arena, Collar, Champú para perros, Galletas para perro, Rascador, Snacks para gatos, Juguete para el perro, Pipetas, Alpiste, Comida húmeda",
        "Hogar" to "Pilas, Bombillas, Velas, Mechero, Carbón, Tuppers, Sartén, Vasos de plástico, Platos desechables, Bolígrafos, Cuaderno, Percha, Flores, Cojín, Toallas, Sábanas, Tornillos, Silla, Lámpara, Cinta aislante, Mesa, Colchón, Sofá, Palillos",
        "Ropa" to "Camiseta, Pantalón, Pantalones, Calcetines, Jerséis, Zapatillas, Zapatillas de deporte, Pijama, Bragas, Calzoncillos, Medias, Camisa, Bufanda, Chanclas, Abrigo, Vestido, Zapatos",
        "General" to "Xyz, Cosa rara, Lo de mamá",
    ),
    TipoTienda.MASCOTAS to mapOf(
        "Comida" to "Pienso, Pienso para gatos, Comida húmeda, Comida para perros, Latas, Latitas de atún, Sobres, Alpiste, Heno, Royal Canin, Comida para peces, Pienso de cachorro",
        "Premios" to "Premios, Snacks, Galletas, Galletas para perro, Hueso, Huesos prensados, Dentastix, Churu, Chuches, Malta",
        "Higiene" to "Arena, Arena para gatos, Champú, Bolsas para cacas, Bolsas, Cepillo, Empapadores, Arenero, Toallitas, Cortauñas, Peine",
        "Salud" to "Pipetas, Pipeta para perro, Collar antiparasitario, Pastillas, Vitaminas, Seresto, Collar isabelino, Antiparasitario",
        "Juguetes" to "Juguete, Pelota, Pelotas, Rascador, Ratón de juguete, Kong, Cuerda, Mordedor, Rueda para hámster",
        "Accesorios" to "Collar, Correa, Arnés, Cama, Cama para perro, Transportín, Comedero, Bebedero, Jaula, Acuario, Bozal, Manta, Pecera",
    ),
    TipoTienda.ROPA to mapOf(
        "Partes de arriba" to "Camiseta, Camisetas blancas, Camisa, Camisa de cuadros, Jersey, Sudadera, Sudadera con capucha, Vestido, Vestido de flores, Blusa, Polo, Top, Traje, Peto",
        "Partes de abajo" to "Pantalón, Pantalones cortos, Pantalones vaqueros, Vaqueros, Falda, Leggings, Mallas, Bermudas, Shorts, Jeans",
        "Abrigo" to "Abrigo, Abrigo de lana, Chaqueta, Chaqueta vaquera, Cazadora, Chubasquero, Plumas, Chaleco, Forro polar, Parka",
        "Ropa interior" to "Calcetines, Calzoncillos, Bragas, Sujetador, Pijama, Pijama de invierno, Medias, Bóxers, Camiseta interior, Tanga",
        "Calzado" to "Zapatillas, Zapatillas de deporte, Zapatillas de running, Zapatos, Zapatos de tacón, Botas, Botas de agua, Botines, Sandalias, Chanclas, Tacones, Plantillas, Cordones, Zapatillas de casa",
        "Deporte" to "Chándal, Bañador, Bikini, Sujetador deportivo, Camiseta de fútbol, Gorro de piscina, Pantalón de chándal, Mallas de deporte",
        "Complementos" to "Cinturón, Bolso, Mochila, Gorra, Gorro, Bufanda, Guantes, Corbata, Gafas de sol, Reloj, Cartera, Paraguas, Pendientes, Collar",
    ),
    TipoTienda.HOGAR to mapOf(
        "Muebles" to "Sofá, Sofá cama, Silla, Sillas de comedor, Mesa, Mesa de centro, Mesita de noche, Estantería, Armario, Escritorio, Cómoda, Sillón, Taburete, Zapatero, Mueble de baño",
        "Dormitorio" to "Cama, Colchón, Almohada, Almohadas, Sábanas, Edredón, Funda nórdica, Manta, Somier, Cuna, Canapé, Colcha",
        "Cocina" to "Sartén, Sartenes, Olla, Platos, Vasos, Vaso, Tazas, Cubiertos, Cuchillos, Cafetera, Microondas, Tabla de cortar, Tupper, Trapos de cocina, Freidora de aire, Copas de vino, Cuchara de madera, Bol, Mantel, Tostadora",
        "Baño" to "Toallas, Toalla de baño, Alfombra de baño, Cortina de ducha, Escobilla, Jabonera, Espejo de baño, Báscula, Portarrollos",
        "Iluminación" to "Lámpara, Lámpara de pie, Lámpara de mesa, Bombillas, Bombilla led, Flexo, Tira led, Luces de navidad",
        "Decoración" to "Cuadro, Marco de fotos, Espejo, Jarrón, Velas, Cojines, Cojín, Alfombra, Cortinas, Planta, Maceta, Reloj de pared, Árbol de navidad, Funda de cojín",
        "Organización" to "Caja, Cajas de almacenaje, Cesta, Cestas, Perchas, Organizador, Tendedero, Tabla de planchar, Papelera, Escalera",
    ),
    TipoTienda.FARMACIA to mapOf(
        "Medicamentos" to "Paracetamol, Ibuprofeno, Aspirina, Aspirinas, Omeprazol, Jarabe para la tos, Antibiótico, Pastillas para la garganta, Gotas para los ojos, Spray para la nariz, Medicinas, Almax, Voltaren, Pastillas",
        "Botiquín" to "Tiritas, Vendas, Gasas, Alcohol, Agua oxigenada, Betadine, Termómetro, Mascarillas, Suero fisiológico, Test de embarazo, Esparadrapo, Pomada, Repelente de mosquitos, Rodillera",
        "Higiene" to "Champú, Pasta de dientes, Cepillo de dientes, Colutorio, Gel hidroalcohólico, Compresas, Preservativos, Hilo dental, Champú antipiojos, Desodorante, Líquido de lentillas, Pasta para encías, Tapones para los oídos",
        "Cosmética" to "Crema, Crema hidratante, Crema solar, Protector solar, Sérum, Agua micelar, Protector labial, Crema de manos, Maquillaje, Contorno de ojos, Isdin, After sun",
        "Bebé" to "Pañales, Chupete, Chupetes, Biberón, Leche infantil, Crema para el bebé, Papilla, Champú de bebé, Leche de continuación",
        "Vitaminas" to "Vitamina C, Vitaminas, Magnesio, Omega 3, Colágeno, Melatonina, Hierro, Probióticos, Supradyn, Jalea real, Ácido fólico",
    ),
    TipoTienda.BRICOLAJE to mapOf(
        "Herramientas" to "Martillo, Destornillador, Taladro, Brocas, Alicates, Sierra, Llave inglesa, Llaves allen, Metro, Lija, Cúter, Nivel, Escalera, Caja de herramientas, Papel de lija, Guantes de trabajo, Broca de madera",
        "Tornillería" to "Tornillos, Tornillos para madera, Tuercas, Tacos, Tacos de pared, Clavos, Bisagras, Alcayatas, Bridas, Candado, Escuadras, Arandelas, Cerradura, Pomo de puerta",
        "Pintura" to "Pintura, Pintura blanca, Brocha, Brochas, Rodillo, Barniz, Silicona, Cinta de carrocero, Tubo de silicona, Aguarrás, Masilla, Cemento, Pegamento, Yeso, Tablero de madera, Espuma de poliuretano",
        "Electricidad" to "Bombillas, Bombillas led, Cable, Enchufe, Enchufes, Interruptor, Alargador, Regleta, Pilas, Cinta aislante, Linterna, Fusibles, Ladrón",
        "Fontanería" to "Grifo, Grifo de cocina, Tubería, Teflón, Cinta de teflón, Desatascador, Sifón, Cisterna, Latiguillo, Junta de goma, Tubo de pvc, Alcachofa de ducha, Tapa de váter",
        "Jardín" to "Tierra, Tierra para plantas, Macetas, Manguera, Semillas, Semillas de césped, Abono, Césped artificial, Plantas, Regadera, Tijeras de podar, Barbacoa, Cloro, Cloro para la piscina, Sombrilla, Rastrillo",
    ),
    TipoTienda.OTROS to mapOf(
        "Frutería y Verdura" to "Manzanas",
        "Partes de arriba" to "Camiseta",
        "Muebles" to "Sofá",
        "Herramientas" to "Taladro",
        "General" to "Xyz",
    ),
).mapValues { (_, zonas) ->
    zonas.flatMap { (zona, nombres) -> nombres.split(", ").filter { it.isNotEmpty() }.map { it to zona } }.toMap()
}
