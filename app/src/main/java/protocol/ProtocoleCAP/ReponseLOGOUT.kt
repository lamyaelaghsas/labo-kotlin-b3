package protocol.ProtocoleCAP

import ServeurGeneriqueTCP.Reponse
import java.io.Serializable

class ReponseLOGOUT : Reponse, Serializable
{
    companion object
    {
        private const val serialVersionUID: Long = 1L
    }

    constructor()
}