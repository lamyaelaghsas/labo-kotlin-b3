package model.viewmodel

import java.io.Serializable
import java.sql.Time

class ConsultationSearchVM : Serializable
{
    companion object
    {
        private const val serialVersionUID: Long = 1L
    }

    //---------------attributs---------------
    var id: Int? = null
    var patientId: Int? = null
    var doctorId: Int? = null
    var dateMinStr: String? = null
    var dateMaxStr: String? = null
    var time: Time? = null
    var reason: String? = null
    var patientLastName: String? = null
    var patientFirstName: String? = null


    //---------------constructeur---------------
    constructor()
}