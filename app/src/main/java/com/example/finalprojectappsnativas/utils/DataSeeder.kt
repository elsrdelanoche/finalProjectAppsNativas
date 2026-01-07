package com.example.finalprojectappsnativas.utils

import com.example.finalprojectappsnativas.data.model.Institution
import com.example.finalprojectappsnativas.data.model.Report
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*

object DataSeeder {

    private val db = FirebaseFirestore.getInstance()

    fun seedData() {
        seedInstitutions()
        seedReports()
    }

    private fun seedInstitutions() {
        val institutions = listOf(
            Institution("", "SSC - Secretaría de Seguridad Ciudadana", "Liverpool 136, Juárez, Cuauhtémoc", "5552425100", "https://www.ssc.cdmx.gob.mx/", "Seguridad", 19.4246, -99.1624, "24 horas"),
            Institution("", "Locatel CDMX", "Héroes de Ferrocarrileros 11, Buenavista", "5556581111", "https://311locatel.cdmx.gob.mx/", "Información", 19.4443, -99.1519, "24 horas"),
            Institution("", "SACMEX - Aguas", "Río de la Plata 48, Cuauhtémoc", "5556543210", "https://www.sacmex.cdmx.gob.mx/", "Agua", 19.4276, -99.1718, "08:00 - 15:00"),
            Institution("", "Fiscalía General de Justicia", "Gral. Gabriel Hernández 56, Doctores", "5552009000", "https://www.fgjcdmx.gob.mx/", "Seguridad", 19.4239, -99.1487, "24 horas"),
            Institution("", "C5 - Centro de Comando", "Cecilio Robelo 3, Del Parque, Venustiano Carranza", "911", "https://c5.cdmx.gob.mx/", "Emergencias", 19.4241, -99.1213, "24 horas"),
            Institution("", "Secretaría de las Mujeres", "Av. Morelos 20, Centro", "5555122836", "https://www.semujeres.cdmx.gob.mx/", "Género", 19.4344, -99.1458, "09:00 - 18:00"),
            Institution("", "Cruz Roja Polanco", "Ejército Nacional 1032, Polanco", "5553951111", "https://www.cruzrojamexicana.org.mx/", "Salud", 19.4395, -99.2045, "24 horas"),
            Institution("", "Hospital General de México", "Dr. Balmis 148, Doctores", "5527892000", "http://www.hgm.salud.gob.mx/", "Salud", 19.4146, -99.1504, "24 horas"),
            Institution("", "Protección Civil CDMX", "Abraham González 67, Juárez", "5551280000", "https://www.proteccioncivil.cdmx.gob.mx/", "Seguridad", 19.4298, -99.1517, "24 horas"),
            Institution("", "SEMOVI CDMX", "Álvaro Obregón 269, Roma Norte", "5552099913", "https://www.semovi.cdmx.gob.mx/", "Transporte", 19.4175, -99.1652, "09:00 - 18:00"),
            Institution("", "Bomberos CDMX (Estación Central)", "Av. Insurgentes Centro 95, San Rafael", "5557030323", "https://www.bomberos.cdmx.gob.mx/", "Emergencias", 19.4367, -99.1578, "24 horas"),
            Institution("", "Instituto de la Juventud (INJUVE)", "Calz. México-Tacuba 235, Un Hogar Para Nosotros", "5553417488", "https://www.injuve.cdmx.gob.mx/", "Apoyo Social", 19.4513, -99.1764, "09:00 - 19:00"),
            Institution("", "Procuraduría Ambiental (PAOT)", "Medellín 202, Roma Sur", "5552650780", "https://www.paot.org.mx/", "Ambiente", 19.4103, -99.1659, "09:00 - 18:00"),
            Institution("", "DIF CDMX", "San Francisco 1374, Tlacoquemécatl del Valle", "5556040127", "https://dif.cdmx.gob.mx/", "Apoyo Social", 19.3756, -99.1732, "09:00 - 18:00"),
            Institution("", "PROFECO", "Av. José Vasconcelos 208, Condesa", "5556256700", "https://www.gob.mx/profeco", "Consumidor", 19.4125, -99.1772, "09:00 - 18:00"),
            Institution("", "IMSS Hospital de Especialidades", "Av. Cuauhtémoc 330, Doctores", "5556276900", "http://www.imss.gob.mx/", "Salud", 19.4116, -99.1528, "24 horas"),
            Institution("", "ISSSTE Hospital Regional", "Av. Universidad 1321, Florida", "5551409617", "https://www.gob.mx/issste", "Salud", 19.3567, -99.1744, "24 horas"),
            Institution("", "Alcaldía Cuauhtémoc", "Aldama y Mina s/n, Buenavista", "5524523100", "https://alcaldiacuauhtemoc.mx/", "Gobierno", 19.4446, -99.1511, "09:00 - 15:00"),
            Institution("", "Alcaldía Benito Juárez", "Municipio Libre 1611, Sta Cruz Atoyac", "5554225300", "https://alcaldiabenitojuarez.gob.mx/", "Gobierno", 19.3707, -99.1581, "09:00 - 15:00"),
            Institution("", "Alcaldía Miguel Hidalgo", "Parque Lira 94, Observatorio", "5552767700", "https://miguelhidalgo.cdmx.gob.mx/", "Gobierno", 19.4068, -99.1923, "09:00 - 15:00"),
            Institution("", "Secretaría de Salud CDMX", "Altadena 23, Nápoles", "5551321200", "https://www.salud.cdmx.gob.mx/", "Salud", 19.3942, -99.1748, "08:00 - 16:00"),
            Institution("", "CONAGUA", "Av. Insurgentes Sur 2416, Copilco Bajo", "5551744000", "https://www.gob.mx/conagua", "Agua", 19.3364, -99.1895, "09:00 - 18:00"),
            Institution("", "INFO CDMX", "La Morena 865, Narvarte Poniente", "5556362120", "https://www.infocdmx.org.mx/", "Transparencia", 19.3986, -99.1574, "09:00 - 18:00"),
            Institution("", "Comisión de Derechos Humanos CDMX", "Av. Universidad 1449, Florida", "5552295600", "https://cdhcm.org.mx/", "Derechos", 19.3533, -99.1761, "09:00 - 18:00"),
            Institution("", "STFE CDMX (Trabajo)", "Calz. San Antonio Abad 32, Tránsito", "5557401202", "https://www.trabajo.cdmx.gob.mx/", "Trabajo", 19.4189, -99.1354, "09:00 - 15:00"),
            Institution("", "SEDEMA (Medio Ambiente)", "Av. Jalapa 15, Roma Norte", "5552789931", "https://www.sedema.cdmx.gob.mx/", "Ambiente", 19.4211, -99.1601, "09:00 - 15:00"),
            Institution("", "INVEA CDMX", "Carolina 132, Noche Buena", "5547470640", "https://www.invea.cdmx.gob.mx/", "Verificación", 19.3824, -99.1785, "09:00 - 18:00"),
            Institution("", "Secretaría de Cultura CDMX", "Av. de la Paz 26, San Ángel", "5517193000", "https://www.cultura.cdmx.gob.mx/", "Cultura", 19.3475, -99.1887, "09:00 - 18:00"),
            Institution("", "SEDECO (Economía)", "Av. Cuauhtémoc 898, Narvarte", "5556822096", "https://www.sedeco.cdmx.gob.mx/", "Economía", 19.3934, -99.1549, "09:00 - 15:00"),
            Institution("", "Juzgado Cívico", "Sullivan 133, San Rafael", "5555660421", "https://www.consejeria.cdmx.gob.mx/", "Justicia", 19.4341, -99.1628, "24 horas")
        )

        for (inst in institutions) {
            val docRef = db.collection("institutions").document()
            db.collection("institutions").document(docRef.id).set(inst.copy(id = docRef.id))
        }
    }

    private fun seedReports() {
        val categories = listOf("Servicios Públicos", "Robo o Asalto", "Corrupción u Omisión", "Violencia de Género", "Narcomenudeo", "Reporte General")
        val random = Random()

        for (i in 1..20) {
            val type = categories[random.nextInt(categories.size)]
            val lat = 19.3 + (19.5 - 19.3) * random.nextDouble()
            val lng = -99.2 + (-99.0 - -99.2) * random.nextDouble()
            
            val report = Report(
                id = "",
                type = type,
                description = "Reporte de prueba número $i para la categoría $type en CDMX.",
                latitude = lat,
                longitude = lng,
                imageUrl = "https://picsum.photos/200/300?random=$i", // Imagen aleatoria
                alias = "Ciudadano_${random.nextInt(1000)}",
                timestamp = Date(),
                extraData = mapOf("Urgencia" to "Media", "Zona" to "CDMX")
            )

            val docRef = db.collection("reports").document()
            db.collection("reports").document(docRef.id).set(report.copy(id = docRef.id))
        }
    }
}
