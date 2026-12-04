package com.agrosoft.app.feature.notificaciones

import com.agrosoft.app.core.ui.components.NoticeTone

/**
 * Color del aviso según el `tipo` que manda el backend: ámbar las actividades, rojo las contingencias y las
 * alertas, y verde todo lo demás (incluido un tipo nuevo que aún no se conozca).
 */
fun noticeTone(tipo: String?): NoticeTone = when (tipo) {
    "actividad_asignada", "actividad_proxima", "actividad_vencida" -> NoticeTone.Amber
    "contingencia_fitosanitaria", "alerta_sensor" -> NoticeTone.Red
    else -> NoticeTone.Green
}
