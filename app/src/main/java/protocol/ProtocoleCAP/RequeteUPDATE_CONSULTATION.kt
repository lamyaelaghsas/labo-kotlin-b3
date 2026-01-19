package protocol.ProtocoleCAP

import ServeurGeneriqueTCP.Requete
import model.entity.Consultation
import java.io.Serializable

class RequeteUPDATE_CONSULTATION : Requete, Serializable
{
    companion object
    {
        private const val serialVersionUID: Long = 1L
    }

    private val consultation: Consultation

    constructor(c: Consultation) {
        consultation = c
    }

    fun getConsultation(): Consultation = consultation
}