package com.duoc.mpazpro.navigation

object Routes {

    const val LOGIN = "login"

    object Estudiante {

        const val HOME = "estudiante/home"
        const val ASIGNATURAS = "estudiante/asignaturas"
        const val UNIDADES = "estudiante/unidades/{id}"
        const val OBJETIVOS = "estudiante/objetivos/{id}"
        const val LECCION = "estudiante/leccion/{id}"
        const val RECURSOS = "estudiante/recursos/{id}"
        const val EJEMPLO = "estudiante/ejemplo/{id}"
        const val ACTIVIDADES = "estudiante/actividades/{id}"
        const val DESAFIOS = "estudiante/desafios/{id}"
        const val EVALUACION = "estudiante/evaluacion/{id}"
        const val RESULTADOS = "estudiante/resultados/{id}"
        const val PROGRESO = "estudiante/progreso"
        const val DESCARGAS = "estudiante/descargas"
        const val DETALLE_DESCARGA = "estudiante/descarga/{id}"
        const val PERFIL = "estudiante/perfil"

        fun unidades(id: Long) = "estudiante/unidades/$id"
        fun objetivos(id: Long) = "estudiante/objetivos/$id"
        fun leccion(id: Long) = "estudiante/leccion/$id"
        fun recursos(id: Long) = "estudiante/recursos/$id"
        fun ejemplo(id: Long) = "estudiante/ejemplo/$id"
        fun actividades(id: Long) = "estudiante/actividades/$id"
        fun desafios(id: Long) = "estudiante/desafios/$id"
        fun evaluacion(id: Long) = "estudiante/evaluacion/$id"
        fun resultados(id: Long) = "estudiante/resultados/$id"
        fun descarga(id: Long) = "estudiante/descarga/$id"
    }

    object Docente {

        const val HOME = "docente/home"
        const val ASIGNATURAS = "docente/asignaturas"
        const val UNIDADES = "docente/unidades"
        const val DETALLE_UNIDAD = "docente/unidad/{id}"
        const val MATERIALES = "docente/materiales"
        const val CARGAR = "docente/cargar"
        const val EDITAR = "docente/editar/{id}"
        const val OBJETIVOS = "docente/objetivos"
        const val ACTIVIDADES = "docente/actividades"
        const val EVALUACIONES = "docente/evaluaciones"
        const val ESTUDIANTES = "docente/estudiantes"
        const val PROGRESO = "docente/progreso/{id}"
        const val RESULTADOS = "docente/resultados/{id}"
        const val INFORME = "docente/informe/{id}"
        const val VALIDAR_INFORME = "docente/validar/{id}"
        const val PERFIL = "docente/perfil"
    }

    object Utp {

        const val HOME = "utp/home"
        const val ASIGNATURAS = "utp/asignaturas"
        const val FORMULARIO_ASIGNATURA = "utp/asignatura/formulario"
        const val UNIDADES = "utp/unidades"
        const val FORMULARIO_UNIDAD = "utp/unidad/formulario"
        const val OBJETIVOS = "utp/objetivos"
        const val CARGAR = "utp/cargar"
        const val EDITAR = "utp/editar/{id}"
        const val ACTIVIDADES = "utp/actividades"
        const val DESAFIOS = "utp/desafios"
        const val EVALUACIONES = "utp/evaluaciones"
        const val REVISION = "utp/revision"
        const val DETALLE_REVISION = "utp/revision/{id}"
        const val AUTORIZAR = "utp/autorizar/{id}"
        const val PUBLICACIONES = "utp/publicaciones"
        const val HISTORIAL = "utp/historial"
        const val PERFIL = "utp/perfil"
    }
}