# Datos de prueba de Territorio

Creados el 2026-12-01 en la base local del backend con la cuenta `tecnico.prueba@agrosoft.co`. Todos los nombres incluyen "Prueba". Para borrarlos hay que usar una cuenta Administrador (`DELETE` exige `AdminGuard`): primero cultivos, luego sublotes, lotes y unidades.

| Recurso | id | Nombre | Notas |
|---|---|---|---|
| `/unidades-productivas` | 1 | Unidad Prueba Pancoger | estado `activa` |
| `/lotes` | 1 | Lote Prueba 1 | unidad 1 |
| `/sublotes` | 1 | Sublote Prueba 1A | lote 1 |
| `/cultivos` | 1 | Cultivo Prueba Fríjol | sublote 1A, `activo` |
| `/sublotes` | 2 | Sublote Prueba 1B | lote 1 |
| `/cultivos` | 2 | Cultivo Prueba Maíz | sublote 1B, `en_desarrollo` |
| `/lotes` | 2 | Lote Prueba 2 | unidad 1 |
| `/sublotes` | 3 | Sublote Prueba 2A | lote 2 |
| `/cultivos` | 3 | Cultivo Prueba Tomate | sublote 2A, `finalizado` |
| `/unidades-productivas` | 2 | Unidad Prueba Frutales | estado `en_seguimiento` |
| `/lotes` | 3 | Lote Prueba 3 | unidad 2 |
| `/sublotes` | 4 | Sublote Prueba 3A | lote 3 |
| `/cultivos` | 4 | Cultivo Prueba Mora | sublote 3A, `activo` |

Estados de cultivo según la web (`data/territorio.ts`): `activo`, `en_desarrollo`, `finalizado`, `cancelado`.
