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
 *
 * Con [readOnly] (el Aprendiz) solo cuentan las claves `.ver`, aunque el servidor le haya dado otras
 * (`crear`, `editar`...): el modo de solo lectura tiene prioridad sobre los permisos. Además se oculta
 * Ventas, que el diseño del Aprendiz no tiene.
 */
data class UserPermissions(private val keys: Set<String> = emptySet(), val readOnly: Boolean = false) {
    fun can(key: String): Boolean {
        if (key !in keys) return false
        return !readOnly || (key.endsWith(VIEW_SUFFIX) && key !in HIDDEN_WHEN_READ_ONLY)
    }

    private companion object {
        const val VIEW_SUFFIX = ".ver"
        val HIDDEN_WHEN_READ_ONLY = setOf(Permiso.VENTAS_VER)
    }
}
