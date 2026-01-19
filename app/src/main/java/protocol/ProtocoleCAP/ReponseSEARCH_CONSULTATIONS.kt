package protocol.ProtocoleCAP

import ServeurGeneriqueTCP.Reponse
import model.entity.Consultation
import java.io.Serializable

class ReponseSEARCH_CONSULTATIONS : Reponse, Serializable
{
    companion object
    {
        private const val serialVersionUID: Long = 1L
    }

    private val consultations: ArrayList<Consultation>

    constructor(c: ArrayList<Consultation>) {
        consultations = c
    }

    fun getConsultations(): ArrayList<Consultation> = consultations
}