package com.agrosoft.app.core.permissions

/** Claves de permiso del backend que usa la navegación. Cada módulo agrega las suyas. */
object Permiso {
    const val TERRITORIO_VER = "territorio.ver"
    const val TERRITORIO_CREAR = "territorio.crear"
    const val TERRITORIO_EDITAR = "territorio.editar"
    const val ACTIVIDADES_VER = "actividades.ver"
    const val ACTIVIDADES_CREAR = "actividades.crear"
    const val ACTIVIDADES_EDITAR = "actividades.editar"
    const val FITOSANITARIO_VER = "fitosanitario.ver"
    const val FITOSANITARIO_CREAR = "fitosanitario.crear"
    const val VENTAS_VER = "ventas.ver"
    const val VENTAS_CREAR = "ventas.crear"
}

/**
 * Permisos del usuario. La interfaz se decide por estas claves y no por el nombre del rol.
 * Sin permisos cargados no se concede ninguno.
 */
@JvmInline
value class UserPermissions(private val keys: Set<String> = emptySet()) {
    fun can(key: String): Boolean = key in keys
}
