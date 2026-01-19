package protocol.ProtocoleCAP

import ServeurGeneriqueTCP.Requete
import java.io.Serializable

class RequeteDELETE_CONSULTATION : Requete, Serializable
{
    companion object
    {
        private const val serialVersionUID: Long = 1L
    }

    private val consultationId: Int

    constructor(id: Int) {
        consultationId = id
    }

    fun getConsultationId(): Int = consultationId
}