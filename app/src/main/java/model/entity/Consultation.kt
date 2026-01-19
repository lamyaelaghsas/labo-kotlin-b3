package model.entity

import java.io.Serializable
import java.sql.Date
import java.sql.Time

class Consultation : Entity, Serializable
{

    companion object
    {
        private const val serialVersionUID: Long = 1L
    }

    //---------------attributs---------------
    override var id: Int? = null
    var doctorId: Int? = null
    var patientId: Int? = null
    var date: Date? = null
    var time: Time? = null
    var dateStr: String? = null
    var timeStr: String? = null
    var reason: String? = null
    var patientLastName: String? = null
    var patientFirstName: String? = null
    var doctorLastName: String? = null
    var doctorFirstName: String? = null
    var specialtyName: String? = null


    //---------------constructeur---------------

    // Constructeur defaut
    constructor() {
        this.id = null
        this.doctorId = null
        this.patientId = null
        this.date = null
        this.time = null
        this.reason = ""
    }

    // Constructeur init
    constructor(id: Int?, doctorId: Int?, patientId: Int?, date: Date?, time: Time?, reason: String?) {
        this.id = id
        this.doctorId = doctorId
        this.patientId = patientId
        this.date = date
        this.time = time
        this.reason = reason
    }

    //---------------methode---------------

    override fun toString(): String {
        return "Consultation[id=$id, doctorId=$doctorId, patientId=$patientId, date=$date, time=$time, reason=$reason]"
    }
}